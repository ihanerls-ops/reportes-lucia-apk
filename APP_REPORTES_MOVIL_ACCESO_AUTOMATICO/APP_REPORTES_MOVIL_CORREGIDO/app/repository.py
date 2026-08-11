"""Lectura directa de Cloud Firestore con el JSON de cuenta de servicio.

No existe pantalla de acceso ni sesion de usuario. La aplicacion utiliza el
JSON de cuenta de servicio ubicado junto a ``main.py`` y consulta las
colecciones reales ``turnos`` y ``galonajes``.
"""

from __future__ import annotations

import json
import re
import time
from datetime import datetime, timezone
from pathlib import Path
from typing import Any


class RepositoryError(RuntimeError):
    pass


class ConfigurationError(RepositoryError):
    pass


class NetworkError(RepositoryError):
    pass


def decode_firestore_value(value: dict | None):
    if not value:
        return None
    if "nullValue" in value:
        return None
    if "stringValue" in value:
        return value["stringValue"]
    if "booleanValue" in value:
        return bool(value["booleanValue"])
    if "integerValue" in value:
        try:
            return int(value["integerValue"])
        except (TypeError, ValueError):
            return value["integerValue"]
    if "doubleValue" in value:
        return float(value["doubleValue"])
    if "timestampValue" in value:
        return value["timestampValue"]
    if "referenceValue" in value:
        return value["referenceValue"]
    if "bytesValue" in value:
        return value["bytesValue"]
    if "geoPointValue" in value:
        return dict(value["geoPointValue"])
    if "arrayValue" in value:
        return [
            decode_firestore_value(item)
            for item in value["arrayValue"].get("values", [])
        ]
    if "mapValue" in value:
        return decode_firestore_fields(value["mapValue"].get("fields", {}))
    return None


def decode_firestore_fields(fields: dict) -> dict:
    return {key: decode_firestore_value(value) for key, value in fields.items()}


def decode_firestore_document(document: dict) -> dict:
    decoded = decode_firestore_fields(document.get("fields", {}))
    decoded["id"] = str(document.get("name", "")).rsplit("/", 1)[-1]
    decoded["_update_time"] = document.get("updateTime")
    return decoded


class FirestoreRepository:
    COLLECTION_TURNOS = "turnos"
    COLLECTION_GALONAJES = "galonajes"
    PAGE_SIZE = 300
    FIRESTORE_SCOPE = "https://www.googleapis.com/auth/datastore"

    def __init__(
        self,
        credential_path: Path | str,
        storage_dir: Path | str,
    ):
        self.credential_path = Path(credential_path)
        self.storage_dir = Path(storage_dir)
        self.storage_dir.mkdir(parents=True, exist_ok=True)
        self.cache_path = self.storage_dir / "reportes_cache.json"
        self.configuration_error = (
            ""
            if self.credential_path.is_file()
            else f"No se encontro {self.credential_path.name} junto a main.py."
        )
        self._credentials = None
        self._http = None
        self._project_id = ""
        self._turnos: list[dict] = []
        self._galonajes: list[dict] = []
        self.last_updated: datetime | None = None
        self.from_cache = False
        self._load_cache()

    @property
    def is_configured(self) -> bool:
        return self.credential_path.is_file()

    @property
    def has_cached_data(self) -> bool:
        return bool(self._turnos or self._galonajes)

    def refresh(self) -> None:
        """Descarga ambas colecciones; nunca deja una actualizacion parcial."""

        self._ensure_credentials()
        try:
            turnos_raw = self._read_collection(self.COLLECTION_TURNOS)
            galonajes_raw = self._read_collection(self.COLLECTION_GALONAJES)
        except Exception as exc:
            raise NetworkError(
                "No se pudo consultar Firestore. Revise la conexion a internet."
            ) from exc
        turnos = [self._normalize_turn(item) for item in turnos_raw]
        galonajes = [self._normalize_galonaje(item) for item in galonajes_raw]
        self._turnos = [item for item in turnos if item is not None]
        self._galonajes = [item for item in galonajes if item is not None]
        self.last_updated = datetime.now().astimezone()
        self.from_cache = False
        self._save_cache()

    def report_dates(self) -> list[str]:
        return sorted(
            {item["fecha"] for item in self._turnos if item.get("fecha")},
            reverse=True,
        )

    def report_turns(self, fecha: str) -> list[str]:
        present = {
            item.get("turno") or "SIN TURNO"
            for item in self._turnos
            if item.get("fecha") == fecha
        }
        ordered = [turn for turn in ("DIA", "NOCHE") if turn in present]
        ordered.extend(sorted(present - set(ordered)))
        return ordered

    def reports(self, fecha: str, turno: str) -> list[dict]:
        selected = [
            item
            for item in self._turnos
            if item.get("fecha") == fecha
            and (item.get("turno") or "SIN TURNO") == turno
        ]
        selected.sort(key=lambda item: item.get("sort_key", ""))
        result = []
        for index, item in enumerate(selected, start=1):
            copy_item = _deep_copy(item)
            copy_item["corte_numero"] = index
            result.append(copy_item)
        return result

    def galonaje_dates(self) -> list[str]:
        return sorted(
            {item["fecha"] for item in self._galonajes if item.get("fecha")},
            reverse=True,
        )

    def galonajes(self, fecha: str = "", turno: str = "TODOS") -> list[dict]:
        selected = [
            item
            for item in self._galonajes
            if (not fecha or item.get("fecha") == fecha)
            and (turno == "TODOS" or item.get("turno") == turno)
        ]
        return sorted(selected, key=lambda item: item.get("sort_key", ""), reverse=True)

    def consolidate(self, records: list[dict]) -> dict | None:
        if not records:
            return None
        ordered = sorted(records, key=lambda item: item.get("sort_key", ""))
        final = next(
            (item for item in reversed(ordered) if item.get("cierre_definitivo")),
            ordered[-1],
        )

        horometer_groups: dict[str, list[dict]] = {}
        for record in ordered:
            for row in record.get("horometros", []):
                horometer_groups.setdefault(row["codigo"], []).append(row)
        horometros = []
        for code in HOROMETER_ORDER:
            rows = horometer_groups.get(code, [])
            if not rows:
                continue
            horometros.append(
                {
                    "codigo": code,
                    "titulo": rows[0]["titulo"],
                    "combustible": rows[0]["combustible"],
                    "inicio": _first_not_none(rows, "inicio"),
                    "final": _last_not_none(rows, "final"),
                    "galones": round(sum(_as_float(row.get("galones")) for row in rows), 3),
                }
            )

        lubricants = []
        for product in LUBRICANT_ORDER:
            rows = [
                row
                for record in ordered
                for row in record.get("lubricantes", [])
                if row.get("producto") == product
            ]
            if rows:
                lubricants.append(
                    {
                        "producto": product,
                        "vendido": sum(_as_float(row.get("vendido")) for row in rows),
                        "quedan": _last_not_none(rows, "quedan"),
                        "ingresos": sum(_as_float(row.get("ingresos")) for row in rows),
                        "total": round(sum(_as_float(row.get("total")) for row in rows), 2),
                    }
                )

        payments = {
            "yape_transferencia": _sum_nested(ordered, "pagos", "yape_transferencia"),
            "efectivo_entregado": _sum_nested(ordered, "pagos", "efectivo_entregado"),
            "pagos_total": _sum_nested(ordered, "pagos", "pagos_total"),
            "deudas_total": _sum_nested(ordered, "pagos", "deudas_total"),
            "clientes_pagos": [
                row for item in ordered for row in item["pagos"]["clientes_pagos"]
            ],
            "clientes_deben": [
                row for item in ordered for row in item["pagos"]["clientes_deben"]
            ],
        }
        ventas_g90 = [row for item in ordered for row in item["ventas"]["g90"]]
        ventas_b5 = [row for item in ordered for row in item["ventas"]["b5"]]
        total_turno = _sum_nested(ordered, "ajustes", "total_turno")
        efectivo_final = _sum_nested(ordered, "kristalina", "efectivo_entregado_final")
        tiene_efectivo_final = any(
            item["kristalina"].get("tiene_efectivo_final") for item in ordered
        )

        observations = []
        for index, item in enumerate(ordered, start=1):
            text = str(item.get("observaciones") or "").strip()
            if text:
                observations.append(
                    f"CORTE {index} - {item.get('hora_corte') or '—'} - "
                    f"{item['datos_generales'].get('responsable') or 'SIN NOMBRE'}:\n{text}"
                )

        return {
            "id": "CONSOLIDADO",
            "fecha": ordered[-1]["fecha"],
            "turno": ordered[-1]["turno"],
            "corte_numero": len(ordered),
            "hora_corte": ordered[-1].get("hora_corte", ""),
            "tipo_corte": "CONSOLIDADO",
            "cierre_definitivo": any(item.get("cierre_definitivo") for item in ordered),
            "cortes_incluidos": [item["id"] for item in ordered],
            "boleteo": _deep_copy(final["boleteo"]),
            "datos_generales": {
                "responsable": _unique_join(
                    item["datos_generales"].get("responsable") for item in ordered
                ),
                "precio_g90": _summarize_values(
                    item["datos_generales"].get("precio_g90") for item in ordered
                ),
                "precio_b5": _summarize_values(
                    item["datos_generales"].get("precio_b5") for item in ordered
                ),
            },
            "horometros": horometros,
            "totales_galones": {
                "g90": round(sum(_as_float(item["totales_galones"].get("g90")) for item in ordered), 3),
                "b5": round(sum(_as_float(item["totales_galones"].get("b5")) for item in ordered), 3),
            },
            "lubricantes": lubricants,
            "total_lubricantes": round(sum(_as_float(item.get("total_lubricantes")) for item in ordered), 2),
            "pagos": payments,
            "ventas": {"g90": ventas_g90, "b5": ventas_b5},
            "totales_ventas": {
                "g90": _sum_nested(ordered, "totales_ventas", "g90"),
                "b5": _sum_nested(ordered, "totales_ventas", "b5"),
                "general": _sum_nested(ordered, "totales_ventas", "general"),
            },
            "ajustes": {
                "total_combustibles": _sum_nested(ordered, "ajustes", "total_combustibles"),
                "pagos_clientes": _sum_nested(ordered, "ajustes", "pagos_clientes"),
                "yape_transferencia": _sum_nested(ordered, "ajustes", "yape_transferencia"),
                "efectivo_entregado": _sum_nested(ordered, "ajustes", "efectivo_entregado"),
                "clientes_deben": _sum_nested(ordered, "ajustes", "clientes_deben"),
                "lubricantes": _sum_nested(ordered, "ajustes", "lubricantes"),
                "total_turno": total_turno,
                "diferencia_texto": _difference_text(total_turno, efectivo_final, tiene_efectivo_final),
            },
            "kristalina": {
                "movimientos": [
                    row for item in ordered for row in item["kristalina"]["movimientos"]
                ],
                "efectivo_entregado_final": efectivo_final,
                "tiene_efectivo_final": tiene_efectivo_final,
            },
            "observaciones": "\n\n".join(observations) or "SIN OBSERVACIONES.",
        }

    def _ensure_credentials(self):
        if self._credentials is not None and self._http is not None:
            return self._credentials
        if not self.credential_path.is_file():
            raise ConfigurationError(self.configuration_error)

        try:
            import requests
            from google.oauth2 import service_account
        except ImportError as exc:
            raise ConfigurationError(
                "Faltan las dependencias de Firebase. Ejecute: "
                "py -m pip install -r requirements.txt"
            ) from exc

        try:
            self._credentials = service_account.Credentials.from_service_account_file(
                str(self.credential_path),
                scopes=[self.FIRESTORE_SCOPE],
            )
            self._project_id = str(self._credentials.project_id or "").strip()
            if not self._project_id:
                raise ValueError("El JSON no contiene project_id.")
            self._http = requests.Session()
        except Exception as exc:
            raise ConfigurationError(
                "No se pudo iniciar Firebase con el JSON configurado."
            ) from exc
        return self._credentials

    def _access_token(self, *, force=False) -> str:
        credentials = self._ensure_credentials()
        if force:
            credentials.token = None
        if not credentials.valid or not credentials.token:
            try:
                from google.auth.transport.requests import Request as GoogleAuthRequest

                credentials.refresh(GoogleAuthRequest())
            except Exception as exc:
                raise NetworkError(
                    "No se pudo obtener acceso a Firebase. Revise el internet."
                ) from exc
        return str(credentials.token)

    def _read_collection(self, collection: str) -> list[dict]:
        documents: list[dict] = []
        page_token = ""
        while True:
            params = {"pageSize": str(self.PAGE_SIZE)}
            if page_token:
                params["pageToken"] = page_token
            url = (
                "https://firestore.googleapis.com/v1/projects/"
                f"{self._project_id}/databases/(default)/documents/{collection}"
            )
            response = None
            for attempt in range(3):
                try:
                    response = self._http.get(
                        url,
                        params=params,
                        headers={"Authorization": f"Bearer {self._access_token()}"},
                        timeout=30,
                    )
                    if response.status_code == 401 and attempt == 0:
                        self._access_token(force=True)
                        continue
                    response.raise_for_status()
                    break
                except Exception as exc:
                    if attempt == 2:
                        raise NetworkError(
                            "Firestore no respondio correctamente."
                        ) from exc
                    time.sleep(1.5 * (attempt + 1))
            try:
                payload = response.json()
            except ValueError as exc:
                raise NetworkError("Firestore devolvio una respuesta invalida.") from exc
            documents.extend(
                decode_firestore_document(item)
                for item in payload.get("documents", [])
            )
            page_token = str(payload.get("nextPageToken") or "")
            if not page_token:
                break
        return documents

    def _normalize_turn(self, document: dict) -> dict | None:
        sections = _lower_mapping(document.get("secciones") or {})
        general = _lower_mapping(sections.get("datos_generales") or {})
        horometers = _lower_mapping(sections.get("horometros") or {})
        lubricants_section = _lower_mapping(sections.get("lubricantes") or {})
        payments_section = _lower_mapping(sections.get("pagos_y_deudas") or {})
        sales_g90 = _lower_mapping(sections.get("ventas_combustible_g90") or {})
        sales_b5 = _lower_mapping(sections.get("ventas_combustible_b5") or {})
        adjustments = _lower_mapping(sections.get("ajustes_y_cierre") or {})
        kristalina_section = _lower_mapping(sections.get("kristalina") or {})
        observations = _lower_mapping(sections.get("observaciones") or {})

        fecha = str(document.get("fecha_operativa_iso") or "").strip()
        if not fecha:
            fecha = _date_to_iso(
                str(document.get("fecha_operativa") or general.get("fecha_operativa") or "")
            )
        if not fecha:
            return None

        turn = str(document.get("turno") or general.get("turno") or "").strip().upper()
        if not turn:
            turn = "SIN TURNO"
        real_text = str(
            document.get("fecha_hora_real_texto") or general.get("fecha_hora_real") or ""
        )
        sort_key = _datetime_sort_key(document.get("fecha_hora_real"), real_text, fecha)
        hour = _extract_hour(real_text, sort_key)

        horometer_rows = []
        for code, title, fuel in HOROMETER_DEFINITIONS:
            key = code.lower()
            horometer_rows.append(
                {
                    "codigo": code,
                    "titulo": title,
                    "combustible": fuel,
                    "inicio": _nullable_number(horometers.get(key + "_inicio")),
                    "final": _nullable_number(horometers.get(key + "_final")),
                    "galones": _nullable_number(horometers.get(key + "_galones")),
                }
            )

        lubricant_rows = []
        for product in LUBRICANT_ORDER:
            prefix = product.lower()
            sold = _nullable_number(lubricants_section.get(prefix + "_vendido"))
            unit_price = _nullable_number(lubricants_section.get(prefix + "_precio_unitario"))
            lubricant_rows.append(
                {
                    "producto": product,
                    "vendido": sold,
                    "quedan": _nullable_number(lubricants_section.get(prefix + "_quedan")),
                    "ingresos": _nullable_number(lubricants_section.get(prefix + "_ingresos")),
                    "total": round(_as_float(sold) * _as_float(unit_price), 2),
                }
            )

        client_payments = _client_rows(payments_section, "pago_cliente")
        client_debts = _client_rows(payments_section, "cliente_debe")
        cash_during = _nullable_number(
            adjustments.get("efectivo_entregado_durante_turno")
        )
        if cash_during is None:
            cash_during = _nullable_number(payments_section.get("efectivo_entregado_cabecera"))

        ventas_g90 = _sales_rows(sales_g90, "g90")
        ventas_b5 = _sales_rows(sales_b5, "b5")
        kristalina_rows = _kristalina_rows(kristalina_section)
        final_cash_raw = kristalina_section.get("efectivo_entregado_final")
        final_cash = _nullable_number(final_cash_raw)
        total_turno = _number(adjustments.get("total_en_turno"))

        result = document.get("resultado_boleteo")
        if not isinstance(result, dict):
            result = {}
        boleteo = _normalize_boleteo(
            str(document.get("estado_boleteo") or ""),
            result,
            bool(document.get("cierre_definitivo")),
        )

        return {
            "id": document.get("id_registro") or document.get("id") or "",
            "fecha": fecha,
            "fecha_texto": document.get("fecha_operativa") or general.get("fecha_operativa") or "",
            "turno": turn,
            "sort_key": sort_key,
            "hora_corte": hour,
            "cierre_definitivo": document.get("cierre_definitivo") is True,
            "tipo_corte": "CIERRE" if document.get("cierre_definitivo") is True else "CORTE",
            "boleteo": boleteo,
            "datos_generales": {
                "responsable": document.get("nombre") or general.get("nombre") or "",
                "precio_g90": _nullable_number(
                    general.get("precio_g90_general") or general.get("precio_g90")
                ),
                "precio_b5": _nullable_number(
                    general.get("precio_b5_general") or general.get("precio_b5")
                ),
            },
            "horometros": horometer_rows,
            "totales_galones": {
                "g90": _number(horometers.get("galones_total_g90")),
                "b5": _number(horometers.get("galones_total_b5")),
            },
            "lubricantes": lubricant_rows,
            "total_lubricantes": _number(lubricants_section.get("total_lubricantes_soles")),
            "pagos": {
                "yape_transferencia": _number(payments_section.get("yape_transferencia")),
                "efectivo_entregado": _as_float(cash_during),
                "pagos_total": _number(payments_section.get("pagos_clientes_total")),
                "deudas_total": _number(payments_section.get("clientes_deben_total")),
                "clientes_pagos": client_payments,
                "clientes_deben": client_debts,
            },
            "ventas": {"g90": ventas_g90, "b5": ventas_b5},
            "totales_ventas": {
                "g90": _number(sales_g90.get("total_soles_g90")),
                "b5": _number(sales_b5.get("total_soles_b5")),
                "general": _number(sales_b5.get("total_general_combustibles")),
            },
            "ajustes": {
                "total_combustibles": _number(adjustments.get("total_soles_combustibles")),
                "pagos_clientes": _number(adjustments.get("pagos_clientes")),
                "yape_transferencia": _number(adjustments.get("yape_transferencia")),
                "efectivo_entregado": _as_float(cash_during),
                "clientes_deben": _number(adjustments.get("clientes_que_deben")),
                "lubricantes": _number(adjustments.get("lubricantes")),
                "total_turno": total_turno,
                "diferencia_texto": str(adjustments.get("ajuste_diferencia") or "INCOMPLETO"),
            },
            "kristalina": {
                "movimientos": kristalina_rows,
                "efectivo_entregado_final": _as_float(final_cash),
                "tiene_efectivo_final": final_cash_raw not in (None, ""),
            },
            "observaciones": str(observations.get("texto") or "").replace("\\n", "\n"),
        }

    @staticmethod
    def _normalize_galonaje(document: dict) -> dict | None:
        fecha = str(document.get("fecha_iso") or "").strip()
        if not fecha:
            fecha = _date_to_iso(str(document.get("fecha") or ""))
        if not fecha:
            return None
        gallons = document.get("galones") if isinstance(document.get("galones"), dict) else {}
        hour = str(document.get("hora") or "").strip()
        turn = str(document.get("turno") or "").strip().upper()
        return {
            "id": document.get("id_galonaje") or document.get("id") or "",
            "fecha": fecha,
            "fecha_texto": document.get("fecha") or "",
            "hora": hour,
            "turno": turn,
            "g90": _nullable_number(document.get("gasolina") if document.get("gasolina") is not None else gallons.get("g90")),
            "b5": _nullable_number(document.get("petroleo") if document.get("petroleo") is not None else gallons.get("b5")),
            "sort_key": f"{fecha}T{hour or '00:00'}:00",
        }

    def _save_cache(self) -> None:
        try:
            self.cache_path.write_text(
                json.dumps(
                    {
                        "updated_at": self.last_updated.isoformat() if self.last_updated else "",
                        "turnos": self._turnos,
                        "galonajes": self._galonajes,
                    },
                    ensure_ascii=False,
                    separators=(",", ":"),
                ),
                encoding="utf-8",
            )
        except OSError:
            pass

    def _load_cache(self) -> None:
        if not self.cache_path.is_file():
            return
        try:
            payload = json.loads(self.cache_path.read_text(encoding="utf-8"))
            self._turnos = payload.get("turnos", [])
            self._galonajes = payload.get("galonajes", [])
            updated = payload.get("updated_at")
            if updated:
                self.last_updated = datetime.fromisoformat(updated)
            self.from_cache = bool(self._turnos or self._galonajes)
        except (OSError, ValueError, TypeError):
            self._turnos = []
            self._galonajes = []

HOROMETER_DEFINITIONS = (
    ("BLOQUE1_G90", "GASOLINA G90", "G90"),
    ("BLOQUE2_PETROLEO_S1_L1", "PETROLEO S1-L1", "B5"),
    ("BLOQUE3_PETROLEO_S1_L2", "PETROLEO S1-L2", "B5"),
    ("BLOQUE4_G90", "GASOLINA G90", "G90"),
    ("BLOQUE5_G90_S2_L1", "GASOLINA S2-L1", "G90"),
    ("BLOQUE6_PETROLEO_S2_L2", "PETROLEO S2-L2", "B5"),
)
HOROMETER_ORDER = tuple(item[0] for item in HOROMETER_DEFINITIONS)
LUBRICANT_ORDER = ("STIHL", "MOBIL", "HUSQVARNA", "SHELL")
NUMERIC_PATTERN = re.compile(r"^-?(?:\d+(?:\.\d+)?|\.\d+)$")


def _lower_mapping(value: Any) -> dict:
    if not isinstance(value, dict):
        return {}
    return {str(key).lower(): item for key, item in value.items()}


def _nullable_number(value):
    if value is None or value == "":
        return None
    if isinstance(value, (int, float)):
        return value
    clean = str(value).strip().replace(",", "")
    if not clean or not NUMERIC_PATTERN.fullmatch(clean):
        return None
    try:
        return int(clean) if "." not in clean else float(clean)
    except ValueError:
        return None


def _number(value) -> float:
    return _as_float(_nullable_number(value))


def _as_float(value) -> float:
    try:
        return float(value or 0)
    except (TypeError, ValueError):
        return 0.0


def _date_to_iso(value: str) -> str:
    for format_value in ("%d/%m/%Y", "%d/%m/%y", "%Y-%m-%d"):
        try:
            return datetime.strptime(value.strip(), format_value).date().isoformat()
        except ValueError:
            continue
    return ""


def _datetime_sort_key(timestamp_value, text_value: str, fallback_date: str) -> str:
    if timestamp_value:
        return str(timestamp_value)
    for format_value in ("%d/%m/%Y %H:%M:%S", "%d/%m/%y %H:%M:%S"):
        try:
            return datetime.strptime(text_value.strip(), format_value).isoformat()
        except ValueError:
            continue
    return fallback_date + "T00:00:00"


def _extract_hour(text_value: str, sort_key: str) -> str:
    match = re.search(r"\b(\d{2}:\d{2})(?::\d{2})?\b", text_value)
    if match:
        return match.group(1)
    match = re.search(r"T(\d{2}:\d{2})", sort_key)
    return match.group(1) if match else ""


def _client_rows(section: dict, prefix: str) -> list[dict]:
    rows = []
    for index in range(1, 7):
        name = str(section.get(f"{prefix}_{index}_nombre") or "").strip()
        amount_raw = section.get(f"{prefix}_{index}_monto")
        amount = _nullable_number(amount_raw)
        if name or amount_raw not in (None, ""):
            rows.append({"nombre": name or "SIN NOMBRE", "monto": _as_float(amount)})
    return rows


def _sales_rows(section: dict, fuel: str) -> list[dict]:
    rows = []
    for index in range(1, 10):
        prefix = f"{fuel}_fila_{index}"
        gallons_raw = section.get(prefix + "_galones")
        price_raw = section.get(prefix + "_precio")
        total_raw = section.get(prefix + "_total")
        if any(value not in (None, "") for value in (gallons_raw, price_raw, total_raw)):
            rows.append(
                {
                    "galones": _nullable_number(gallons_raw),
                    "precio": _nullable_number(price_raw),
                    "total": _nullable_number(total_raw),
                }
            )
    return rows


def _kristalina_rows(section: dict) -> list[dict]:
    rows = []
    for index in range(1, 5):
        detail = str(section.get(f"kristalina_{index}_detalle") or "").strip()
        payment_raw = section.get(f"kristalina_{index}_pago")
        debt_raw = section.get(f"kristalina_{index}_debe")
        if detail or payment_raw not in (None, "") or debt_raw not in (None, ""):
            rows.append(
                {
                    "detalle": detail,
                    "pago": _nullable_number(payment_raw),
                    "debe": _nullable_number(debt_raw),
                }
            )
    return rows


def _normalize_boleteo(raw_state: str, result: dict, definitive: bool) -> dict:
    result_state = str(result.get("estado") or "").strip().upper()
    state = result_state or raw_state.strip().upper()
    if "BOLETEADO_CORRECTAMENTE" in state or state in {"OK", "BOLETEADO"}:
        visible = "BOLETEADO"
    elif "ERROR" in state or "FALL" in state:
        visible = "ERROR DE BOLETEO"
    elif state in {"EN_PROCESO", "PENDIENTE", "PROCESANDO"}:
        visible = "PENDIENTE"
    elif state in {"NO_APLICA", "NO APLICA", ""}:
        visible = "PENDIENTE" if definitive else "NO APLICA"
    else:
        visible = "PENDIENTE" if definitive else "NO APLICA"
    detail = str(result.get("detalle") or "").strip()
    return {"estado": visible, "estado_original": state, "detalle": detail}


def _first_not_none(rows: list[dict], key: str):
    return next((row.get(key) for row in rows if row.get(key) is not None), None)


def _last_not_none(rows: list[dict], key: str):
    return next((row.get(key) for row in reversed(rows) if row.get(key) is not None), None)


def _sum_nested(records: list[dict], section: str, key: str) -> float:
    return round(sum(_as_float(item.get(section, {}).get(key)) for item in records), 3)


def _unique_join(values) -> str:
    unique = []
    for value in values:
        text = str(value or "").strip()
        if text and text not in unique:
            unique.append(text)
    return " / ".join(unique)


def _summarize_values(values):
    unique = []
    for value in values:
        if value is None or value == "":
            continue
        if value not in unique:
            unique.append(value)
    if not unique:
        return None
    return unique[0] if len(unique) == 1 else "VARIOS"


def _difference_text(total_turn: float, final_cash: float, exists: bool) -> str:
    if not exists:
        return "INCOMPLETO"
    difference = round(total_turn - final_cash, 2)
    if difference > 0:
        return f"FALTA S/ {difference:,.2f}"
    if difference < 0:
        return f"SOBRA S/ {abs(difference):,.2f}"
    return "CUADRA"


def _deep_copy(value):
    return json.loads(json.dumps(value, ensure_ascii=False))
