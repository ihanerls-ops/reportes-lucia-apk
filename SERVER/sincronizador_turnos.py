#!/usr/bin/env python3
"""
Sincronizador local de Estaciones Lucia S.A.C.

Vigila C:\\Galonajes\\SERVER\\datos\\turnos.txt y
C:\\Galonajes\\SERVER\\datos\\registros_galonajes.txt. Mantiene Cloud
Firestore actualizado sin crear documentos duplicados. Cada turno usa
ID_REGISTRO como identificador. Cada medición usa fecha, hora y turno como
identificador estable. Los bloques RESULTADO_BOLETEO se incorporan al mismo
turno mediante ID_REGISTRO_ORIGEN.

Modos de uso:
    python sincronizador_turnos.py --validar
    python sincronizador_turnos.py --una-vez
    python sincronizador_turnos.py

Dependencia:
    py -m pip install firebase-admin
"""

from __future__ import annotations

import argparse
import ctypes
import hashlib
import logging
from logging.handlers import RotatingFileHandler
import os
from pathlib import Path
import re
import signal
import sys
import time
from datetime import datetime, timedelta, timezone
from typing import Any


DIRECTORIO_SERVIDOR_PREDETERMINADO = Path(r"C:\Galonajes\SERVER")
ARCHIVO_TURNOS_PREDETERMINADO = (
    DIRECTORIO_SERVIDOR_PREDETERMINADO / "datos" / "turnos.txt"
)
ARCHIVO_GALONAJES_PREDETERMINADO = (
    DIRECTORIO_SERVIDOR_PREDETERMINADO / "datos" / "registros_galonajes.txt"
)
CREDENCIAL_PREDETERMINADA = Path(
    r"C:\ProgramData\EstacionesLucia\firebase-service-account.json"
)
LOG_PREDETERMINADO = Path(
    r"C:\Galonajes\SERVER\datos\sincronizador.log"
)

COLECCION_TURNOS = "turnos"
COLECCION_GALONAJES = "galonajes"
COLECCION_SISTEMA = "sistema"
DOCUMENTO_BASE_HOROMETROS = "base_horometros"

INTERVALO_REVISION_SEGUNDOS = 1.0
INTERVALO_REINTENTO_SEGUNDOS = 15.0
ESPERA_ESTABILIDAD_SEGUNDOS = 0.8
INTENTOS_ESTABILIDAD = 12
# Perú usa UTC-5 durante todo el año. Se utiliza una zona fija para que el
# programa funcione en Windows sin instalar la base adicional "tzdata".
ZONA_HORARIA = timezone(timedelta(hours=-5), name="America/Lima")

MARCA_INICIO_TURNO = "========== REGISTRO_TURNO =========="
MARCA_FIN_TURNO = "========== FIN_REGISTRO_TURNO =========="
MARCA_INICIO_BOLETEO = "========== RESULTADO_BOLETEO =========="
MARCA_FIN_BOLETEO = "========== FIN_RESULTADO_BOLETEO =========="
MARCA_INICIO_BASE = "========== BASE_HOROMETROS =========="
MARCA_FIN_BASE = "========== FIN_BASE_HOROMETROS =========="

PATRON_NUMERO = re.compile(r"^-?(?:\d+(?:\.\d+)?|\.\d+)$")


def crear_logger(ruta_log: Path, mostrar_consola: bool = True) -> logging.Logger:
    logger = logging.getLogger("sincronizador_turnos")
    logger.setLevel(logging.INFO)
    logger.handlers.clear()

    formato = logging.Formatter(
        "%(asctime)s | %(levelname)s | %(message)s",
        datefmt="%d/%m/%Y %H:%M:%S",
    )

    try:
        ruta_log.parent.mkdir(parents=True, exist_ok=True)
        manejador_archivo = RotatingFileHandler(
            ruta_log,
            maxBytes=2_000_000,
            backupCount=3,
            encoding="utf-8",
        )
        manejador_archivo.setFormatter(formato)
        logger.addHandler(manejador_archivo)
    except OSError as exc:
        print(f"ADVERTENCIA: no se pudo crear el log {ruta_log}: {exc}")

    # pythonw.exe no dispone de consola; en ese caso toda la información queda
    # únicamente en sincronizador.log.
    if mostrar_consola and sys.stdout is not None:
        manejador_consola = logging.StreamHandler(sys.stdout)
        manejador_consola.setFormatter(formato)
        logger.addHandler(manejador_consola)

    return logger


def obtener_mutex_windows(nombre: str) -> Any:
    """Impide que existan dos sincronizadores al mismo tiempo en Windows."""
    if os.name != "nt":
        return None

    kernel32 = ctypes.windll.kernel32
    kernel32.CreateMutexW.argtypes = [ctypes.c_void_p, ctypes.c_bool, ctypes.c_wchar_p]
    kernel32.CreateMutexW.restype = ctypes.c_void_p

    manejador = kernel32.CreateMutexW(
        None,
        False,
        rf"Global\{nombre}",
    )
    if not manejador:
        raise OSError("Windows no pudo crear el bloqueo del sincronizador.")

    ERROR_ALREADY_EXISTS = 183
    if kernel32.GetLastError() == ERROR_ALREADY_EXISTS:
        kernel32.CloseHandle(manejador)
        raise RuntimeError("Ya existe otro sincronizador de turnos ejecutándose.")

    return manejador


def liberar_mutex_windows(manejador: Any) -> None:
    if os.name == "nt" and manejador:
        ctypes.windll.kernel32.CloseHandle(manejador)


def leer_texto(ruta: Path) -> str:
    datos = ruta.read_bytes()
    for codificacion in ("utf-8-sig", "utf-8", "cp1252"):
        try:
            return datos.decode(codificacion)
        except UnicodeDecodeError:
            continue
    return datos.decode("utf-8", errors="replace")


def resolver_credencial(ruta_configurada: Path) -> Path:
    """Localiza la clave sin exigir que el usuario cambie su nombre original."""
    if ruta_configurada.is_file():
        return ruta_configurada

    candidatos_fijos = [
        DIRECTORIO_SERVIDOR_PREDETERMINADO / "firebase-service-account.json",
        (
            DIRECTORIO_SERVIDOR_PREDETERMINADO
            / "datos"
            / "firebase-service-account.json"
        ),
    ]
    candidatos_encontrados = [ruta for ruta in candidatos_fijos if ruta.is_file()]

    for directorio in (
        DIRECTORIO_SERVIDOR_PREDETERMINADO,
        DIRECTORIO_SERVIDOR_PREDETERMINADO / "datos",
    ):
        if directorio.is_dir():
            candidatos_encontrados.extend(
                ruta
                for ruta in directorio.glob("*firebase-adminsdk*.json")
                if ruta.is_file()
            )

    candidatos_unicos: list[Path] = []
    rutas_vistas: set[str] = set()
    for candidato in candidatos_encontrados:
        clave = str(candidato.resolve()).lower()
        if clave not in rutas_vistas:
            rutas_vistas.add(clave)
            candidatos_unicos.append(candidato)

    if len(candidatos_unicos) == 1:
        return candidatos_unicos[0]
    if len(candidatos_unicos) > 1:
        rutas = "\n - ".join(str(ruta) for ruta in candidatos_unicos)
        raise RuntimeError(
            "Se encontraron varias credenciales de Firebase. "
            "Conserve solo la correcta o indique --credencial:\n - " + rutas
        )

    return ruta_configurada


def leer_archivo_estable(ruta: Path) -> str:
    """Espera a que Java termine de escribir antes de leer el archivo."""
    ultimo_error: Exception | None = None

    for _ in range(INTENTOS_ESTABILIDAD):
        try:
            estado_1 = ruta.stat()
            time.sleep(ESPERA_ESTABILIDAD_SEGUNDOS)
            estado_2 = ruta.stat()

            estable = (
                estado_1.st_size == estado_2.st_size
                and estado_1.st_mtime_ns == estado_2.st_mtime_ns
            )
            if estable:
                return leer_texto(ruta)
        except (FileNotFoundError, PermissionError, OSError) as exc:
            ultimo_error = exc
            time.sleep(ESPERA_ESTABILIDAD_SEGUNDOS)

    if ultimo_error:
        raise OSError(f"No se pudo leer el TXT de forma estable: {ultimo_error}")
    raise OSError("El TXT continúa cambiando y todavía no se puede sincronizar.")


def extraer_bloques(texto: str, inicio: str, fin: str) -> list[str]:
    patron = re.compile(
        re.escape(inicio) + r"\s*(.*?)\s*" + re.escape(fin),
        re.DOTALL,
    )
    return [coincidencia.group(1).strip() for coincidencia in patron.finditer(texto)]


def normalizar_clave(clave: str) -> str:
    return clave.strip().lower()


def analizar_bloque_con_secciones(contenido: str) -> tuple[dict[str, str], dict[str, dict[str, str]]]:
    generales: dict[str, str] = {}
    secciones: dict[str, dict[str, str]] = {}
    seccion_actual: str | None = None

    for linea_original in contenido.splitlines():
        linea = linea_original.strip()
        if not linea:
            continue

        if linea.startswith("[") and linea.endswith("]"):
            seccion_actual = normalizar_clave(linea[1:-1])
            secciones.setdefault(seccion_actual, {})
            continue

        if "=" not in linea:
            continue

        clave, valor = linea.split("=", 1)
        clave_normalizada = normalizar_clave(clave)
        valor = valor.strip()

        if seccion_actual is None:
            generales[clave_normalizada] = valor
        else:
            secciones[seccion_actual][clave_normalizada] = valor

    return generales, secciones


def analizar_bloque_simple(contenido: str) -> dict[str, str]:
    datos: dict[str, str] = {}
    for linea_original in contenido.splitlines():
        linea = linea_original.strip()
        if not linea or "=" not in linea:
            continue
        clave, valor = linea.split("=", 1)
        datos[normalizar_clave(clave)] = valor.strip()
    return datos


def texto_a_numero(valor: str | None) -> int | float | None:
    if valor is None:
        return None
    limpio = valor.strip().replace(",", "")
    if not limpio or not PATRON_NUMERO.fullmatch(limpio):
        return None
    if "." not in limpio:
        try:
            return int(limpio)
        except ValueError:
            return None
    try:
        return float(limpio)
    except ValueError:
        return None


def texto_a_booleano(valor: str | None) -> bool | None:
    if valor is None or not valor.strip():
        return None
    normalizado = valor.strip().upper()
    if normalizado in {"SI", "SÍ", "TRUE", "1"}:
        return True
    if normalizado in {"NO", "FALSE", "0"}:
        return False
    return None


def fecha_a_iso(valor: str | None) -> str | None:
    if not valor:
        return None
    for formato in ("%d/%m/%Y", "%d/%m/%y"):
        try:
            return datetime.strptime(valor.strip(), formato).date().isoformat()
        except ValueError:
            continue
    return None


def fecha_hora_a_datetime(valor: str | None) -> datetime | None:
    if not valor:
        return None
    for formato in ("%d/%m/%Y %H:%M:%S", "%d/%m/%y %H:%M:%S"):
        try:
            fecha = datetime.strptime(valor.strip(), formato)
            return fecha.replace(tzinfo=ZONA_HORARIA)
        except ValueError:
            continue
    return None


def hash_sha256(texto: str) -> str:
    return hashlib.sha256(texto.encode("utf-8")).hexdigest()


def valor_seccion(
    secciones: dict[str, dict[str, str]],
    seccion: str,
    clave: str,
) -> str | None:
    return secciones.get(seccion, {}).get(clave)


def construir_documento_turno(
    contenido: str,
    generales: dict[str, str],
    secciones: dict[str, dict[str, str]],
    resultados_boleteo: list[dict[str, str]],
) -> dict[str, Any]:
    datos_generales = secciones.get("datos_generales", {})
    horometros = secciones.get("horometros", {})
    ventas_g90 = secciones.get("ventas_combustible_g90", {})
    ventas_b5 = secciones.get("ventas_combustible_b5", {})
    ajustes = secciones.get("ajustes_y_cierre", {})

    ultimo_resultado = resultados_boleteo[-1] if resultados_boleteo else None
    estado_boleteo = generales.get("estado_boleteo", "")
    if ultimo_resultado and ultimo_resultado.get("estado"):
        estado_boleteo = ultimo_resultado["estado"]

    contenido_hash = contenido
    if resultados_boleteo:
        contenido_hash += "\n" + repr(resultados_boleteo)

    fecha_operativa = datos_generales.get("fecha_operativa", "")
    fecha_hora_real_texto = datos_generales.get("fecha_hora_real", "")

    return {
        "id_registro": generales["id_registro"],
        "version_formato": generales.get("version_formato", ""),
        "tipo_registro": generales.get("tipo_registro", ""),
        "cierre_definitivo": texto_a_booleano(generales.get("cierre_definitivo")),
        "estado_boleteo": estado_boleteo,
        "fecha_operativa": fecha_operativa,
        "fecha_operativa_iso": fecha_a_iso(fecha_operativa),
        "fecha_hora_real_texto": fecha_hora_real_texto,
        "fecha_hora_real": fecha_hora_a_datetime(fecha_hora_real_texto),
        "nombre": datos_generales.get("nombre", ""),
        "turno": datos_generales.get("turno", ""),
        "galones": {
            "g90": texto_a_numero(horometros.get("galones_total_g90")),
            "b5": texto_a_numero(horometros.get("galones_total_b5")),
        },
        "totales": {
            "soles_g90": texto_a_numero(ventas_g90.get("total_soles_g90")),
            "soles_b5": texto_a_numero(ventas_b5.get("total_soles_b5")),
            "general_combustibles": texto_a_numero(
                ventas_b5.get("total_general_combustibles")
            ),
            "total_en_turno": texto_a_numero(ajustes.get("total_en_turno")),
            "efectivo_entregado_final": texto_a_numero(
                valor_seccion(
                    secciones,
                    "kristalina",
                    "efectivo_entregado_final",
                )
            ),
        },
        "datos_principales": generales,
        "secciones": secciones,
        "resultado_boleteo": ultimo_resultado,
        "historial_resultados_boleteo": resultados_boleteo,
        "contenido_txt": (
            MARCA_INICIO_TURNO
            + "\n"
            + contenido
            + "\n"
            + MARCA_FIN_TURNO
        ),
        "hash_fuente": hash_sha256(contenido_hash),
        "origen": "turnos.txt",
    }


def analizar_turnos(texto: str, logger: logging.Logger) -> tuple[dict[str, dict[str, Any]], dict[str, Any] | None]:
    bloques_turno = extraer_bloques(
        texto,
        MARCA_INICIO_TURNO,
        MARCA_FIN_TURNO,
    )
    bloques_boleteo = extraer_bloques(
        texto,
        MARCA_INICIO_BOLETEO,
        MARCA_FIN_BOLETEO,
    )
    bloques_base = extraer_bloques(
        texto,
        MARCA_INICIO_BASE,
        MARCA_FIN_BASE,
    )

    resultados_por_turno: dict[str, list[dict[str, str]]] = {}
    for bloque in bloques_boleteo:
        resultado = analizar_bloque_simple(bloque)
        id_origen = resultado.get("id_registro_origen", "").strip()
        if not id_origen:
            logger.warning("Se ignoró RESULTADO_BOLETEO sin ID_REGISTRO_ORIGEN.")
            continue
        resultados_por_turno.setdefault(id_origen, []).append(resultado)

    documentos: dict[str, dict[str, Any]] = {}
    for bloque in bloques_turno:
        generales, secciones = analizar_bloque_con_secciones(bloque)
        id_registro = generales.get("id_registro", "").strip()
        if not id_registro:
            logger.warning("Se ignoró REGISTRO_TURNO completo sin ID_REGISTRO.")
            continue

        if id_registro in documentos:
            logger.warning(
                "ID_REGISTRO repetido en el TXT: %s. Se conservará su última versión.",
                id_registro,
            )

        documentos[id_registro] = construir_documento_turno(
            bloque,
            generales,
            secciones,
            resultados_por_turno.get(id_registro, []),
        )

    ids_huerfanos = sorted(set(resultados_por_turno) - set(documentos))
    for id_huerfano in ids_huerfanos:
        logger.warning(
            "Existe RESULTADO_BOLETEO para %s, pero no existe su REGISTRO_TURNO completo.",
            id_huerfano,
        )

    base_horometros: dict[str, Any] | None = None
    if bloques_base:
        datos_base = analizar_bloque_simple(bloques_base[-1])
        base_horometros = {
            "id_base": datos_base.get("id_base", ""),
            "tipo_registro": datos_base.get("tipo_registro", ""),
            "fecha_operativa": datos_base.get("fecha_operativa", ""),
            "fecha_operativa_iso": fecha_a_iso(datos_base.get("fecha_operativa")),
            "datos": datos_base,
            "contenido_txt": (
                MARCA_INICIO_BASE
                + "\n"
                + bloques_base[-1]
                + "\n"
                + MARCA_FIN_BASE
            ),
            "hash_fuente": hash_sha256(bloques_base[-1]),
            "origen": "turnos.txt",
        }

    inicios_turno = texto.count(MARCA_INICIO_TURNO)
    finales_turno = texto.count(MARCA_FIN_TURNO)
    if inicios_turno != finales_turno:
        logger.warning(
            "Hay un REGISTRO_TURNO incompleto en escritura (inicios=%d, finales=%d). "
            "No se enviará hasta que esté completo.",
            inicios_turno,
            finales_turno,
        )

    inicios_boleteo = texto.count(MARCA_INICIO_BOLETEO)
    finales_boleteo = texto.count(MARCA_FIN_BOLETEO)
    if inicios_boleteo != finales_boleteo:
        logger.warning(
            "Hay un RESULTADO_BOLETEO incompleto (inicios=%d, finales=%d).",
            inicios_boleteo,
            finales_boleteo,
        )

    return documentos, base_horometros


def analizar_galonajes(
    texto: str,
    logger: logging.Logger,
) -> dict[str, dict[str, Any]]:
    """Convierte cada fila válida del TXT en un documento estable."""
    documentos: dict[str, dict[str, Any]] = {}
    encabezado_encontrado = False

    for numero_linea, linea_original in enumerate(texto.splitlines(), start=1):
        linea = linea_original.strip()
        if not linea:
            continue

        columnas = [columna.strip() for columna in linea.split("|")]
        if not encabezado_encontrado:
            encabezado = [columna.upper() for columna in columnas]
            if encabezado == ["FECHA", "HORA", "TURNO", "GASOLINA", "PETROLEO"]:
                encabezado_encontrado = True
                continue
            logger.warning(
                "Encabezado inesperado en registros_galonajes.txt: %s",
                linea,
            )
            encabezado_encontrado = True

        if len(columnas) != 5:
            logger.warning(
                "Se ignoró la línea %d de galonajes: se esperaban 5 columnas.",
                numero_linea,
            )
            continue

        fecha, hora, turno, gasolina_texto, petroleo_texto = columnas
        fecha_iso = fecha_a_iso(fecha)
        fecha_hora = fecha_hora_a_datetime(f"{fecha} {hora}:00")
        gasolina = texto_a_numero(gasolina_texto)
        petroleo = texto_a_numero(petroleo_texto)
        turno = turno.upper()

        if (
            fecha_iso is None
            or fecha_hora is None
            or not turno
            or gasolina is None
            or petroleo is None
        ):
            logger.warning(
                "Se ignoró la línea %d de galonajes por datos inválidos: %s",
                numero_linea,
                linea,
            )
            continue

        id_galonaje = "GAL-{}-{}-{}".format(
            fecha_iso.replace("-", ""),
            hora.replace(":", ""),
            re.sub(r"[^A-Z0-9_-]", "", turno),
        )

        if id_galonaje in documentos:
            logger.warning(
                "Medición repetida %s en la línea %d. Se conservará la última.",
                id_galonaje,
                numero_linea,
            )

        documentos[id_galonaje] = {
            "id_galonaje": id_galonaje,
            "fecha": fecha,
            "fecha_iso": fecha_iso,
            "hora": hora,
            "fecha_hora": fecha_hora,
            "turno": turno,
            "gasolina": gasolina,
            "petroleo": petroleo,
            "galones": {
                "g90": gasolina,
                "b5": petroleo,
            },
            "contenido_txt": linea,
            "hash_fuente": hash_sha256(linea),
            "origen": "registros_galonajes.txt",
        }

    if not encabezado_encontrado:
        raise ValueError("registros_galonajes.txt está vacío.")

    return documentos


class SincronizadorFirestore:
    def __init__(
        self,
        archivo_turnos: Path,
        archivo_galonajes: Path,
        credencial: Path,
        logger: logging.Logger,
    ) -> None:
        self.archivo_turnos = archivo_turnos
        self.archivo_galonajes = archivo_galonajes
        self.credencial = credencial
        self.logger = logger
        self.db: Any = None
        self.firestore_modulo: Any = None
        self.hashes_enviados: dict[str, str] = {}
        self.hashes_galonajes_enviados: dict[str, str] = {}
        self.hash_base_enviado: str | None = None

    def conectar(self) -> None:
        if self.db is not None:
            return
        if not self.credencial.is_file():
            raise FileNotFoundError(
                f"No existe la credencial de Firebase: {self.credencial}"
            )

        try:
            import firebase_admin
            from firebase_admin import credentials, firestore
        except ImportError as exc:
            raise RuntimeError(
                "Falta firebase-admin. Ejecute: py -m pip install firebase-admin"
            ) from exc

        try:
            firebase_admin.get_app()
        except ValueError:
            credencial = credentials.Certificate(str(self.credencial))
            firebase_admin.initialize_app(credencial)

        self.db = firestore.client()
        self.firestore_modulo = firestore
        self.logger.info("Conexión con Cloud Firestore preparada.")

    def sincronizar_textos(self, texto_turnos: str, texto_galonajes: str) -> bool:
        self.conectar()
        documentos, base_horometros = analizar_turnos(texto_turnos, self.logger)
        documentos_galonajes = analizar_galonajes(texto_galonajes, self.logger)

        if not documentos:
            raise ValueError("turnos.txt no contiene ningún REGISTRO_TURNO completo.")
        if not documentos_galonajes:
            raise ValueError("registros_galonajes.txt no contiene mediciones válidas.")

        pendientes = 0
        actualizados = 0
        errores = 0

        if base_horometros is not None:
            hash_base = base_horometros["hash_fuente"]
            if hash_base != self.hash_base_enviado:
                try:
                    datos_base = dict(base_horometros)
                    datos_base["sincronizado_en"] = self.firestore_modulo.SERVER_TIMESTAMP
                    self.db.collection(COLECCION_SISTEMA).document(
                        DOCUMENTO_BASE_HOROMETROS
                    ).set(datos_base, timeout=20)
                    self.hash_base_enviado = hash_base
                    actualizados += 1
                    self.logger.info("Base de horómetros actualizada.")
                except Exception as exc:  # La librería Firebase expone varias excepciones.
                    errores += 1
                    self.logger.error("No se pudo actualizar la base de horómetros: %s", exc)
                    return False

        for id_registro, documento in documentos.items():
            hash_actual = documento["hash_fuente"]
            if self.hashes_enviados.get(id_registro) == hash_actual:
                continue

            pendientes += 1
            try:
                datos_envio = dict(documento)
                datos_envio["sincronizado_en"] = self.firestore_modulo.SERVER_TIMESTAMP

                # ID_REGISTRO es el ID fijo: set() actualiza el mismo documento.
                # No se usa add(), por lo tanto no se generan duplicados.
                self.db.collection(COLECCION_TURNOS).document(id_registro).set(
                    datos_envio,
                    timeout=20,
                )
                self.hashes_enviados[id_registro] = hash_actual
                actualizados += 1
                self.logger.info(
                    "Turno sincronizado: %s | fecha=%s | turno=%s | boleteo=%s",
                    id_registro,
                    documento.get("fecha_operativa", ""),
                    documento.get("turno", ""),
                    documento.get("estado_boleteo", ""),
                )
            except Exception as exc:  # Permite reintentar cualquier corte de red.
                errores += 1
                self.logger.error("Falló el envío de %s: %s", id_registro, exc)
                # Un corte de red normalmente afectará todos los documentos.
                # Se detiene este ciclo y se continúa desde aquí en el reintento.
                break

        if errores == 0:
            for id_galonaje, documento in documentos_galonajes.items():
                hash_actual = documento["hash_fuente"]
                if self.hashes_galonajes_enviados.get(id_galonaje) == hash_actual:
                    continue

                pendientes += 1
                try:
                    datos_envio = dict(documento)
                    datos_envio["sincronizado_en"] = (
                        self.firestore_modulo.SERVER_TIMESTAMP
                    )

                    # Fecha + hora + turno forman un ID fijo. Si cambian los
                    # galones, set() reemplaza el mismo documento.
                    self.db.collection(COLECCION_GALONAJES).document(
                        id_galonaje
                    ).set(datos_envio, timeout=20)
                    self.hashes_galonajes_enviados[id_galonaje] = hash_actual
                    actualizados += 1
                    self.logger.info(
                        "Galonaje sincronizado: %s | G90=%s | B5=%s",
                        id_galonaje,
                        documento.get("gasolina"),
                        documento.get("petroleo"),
                    )
                except Exception as exc:
                    errores += 1
                    self.logger.error(
                        "Falló el envío del galonaje %s: %s",
                        id_galonaje,
                        exc,
                    )
                    break

        if pendientes == 0 and errores == 0:
            self.logger.info(
                "Firestore ya estaba actualizado (%d turnos y %d galonajes).",
                len(documentos),
                len(documentos_galonajes),
            )
        else:
            self.logger.info(
                "Sincronización terminada: %d actualizados, %d errores, "
                "%d turnos y %d galonajes totales.",
                actualizados,
                errores,
                len(documentos),
                len(documentos_galonajes),
            )

        return errores == 0


def ejecutar_validacion(
    archivo_turnos: Path,
    archivo_galonajes: Path,
    logger: logging.Logger,
) -> int:
    for archivo in (archivo_turnos, archivo_galonajes):
        if not archivo.is_file():
            logger.error("No existe el archivo: %s", archivo)
            return 2

    try:
        texto_turnos = leer_archivo_estable(archivo_turnos)
        texto_galonajes = leer_archivo_estable(archivo_galonajes)
        documentos, base = analizar_turnos(texto_turnos, logger)
        galonajes = analizar_galonajes(texto_galonajes, logger)
    except Exception as exc:
        logger.error("No se pudo validar el archivo: %s", exc)
        return 3

    cierres = sum(
        1 for documento in documentos.values() if documento.get("cierre_definitivo") is True
    )
    boleteados = sum(
        1
        for documento in documentos.values()
        if documento.get("estado_boleteo") == "BOLETEADO_CORRECTAMENTE"
    )

    print("\nVALIDACIÓN DEL TXT CORRECTA")
    print(f"Archivo:             {archivo_turnos}")
    print(f"Base de horómetros:  {'SÍ' if base else 'NO'}")
    print(f"Turnos completos:    {len(documentos)}")
    print(f"Cierres definitivos: {cierres}")
    print(f"Turnos boleteados:   {boleteados}")
    print(f"Galonajes válidos:   {len(galonajes)}")
    return 0


def ejecutar_una_vez(
    sincronizador: SincronizadorFirestore,
    logger: logging.Logger,
) -> int:
    try:
        texto_turnos = leer_archivo_estable(sincronizador.archivo_turnos)
        texto_galonajes = leer_archivo_estable(sincronizador.archivo_galonajes)
        correcto = sincronizador.sincronizar_textos(
            texto_turnos,
            texto_galonajes,
        )
        return 0 if correcto else 4
    except Exception as exc:
        logger.exception("No se pudo realizar la sincronización: %s", exc)
        return 3


def ejecutar_continuo(
    sincronizador: SincronizadorFirestore,
    logger: logging.Logger,
) -> int:
    detener = False

    def solicitar_detencion(_numero: int, _marco: Any) -> None:
        nonlocal detener
        detener = True

    signal.signal(signal.SIGINT, solicitar_detencion)
    if hasattr(signal, "SIGTERM"):
        signal.signal(signal.SIGTERM, solicitar_detencion)

    logger.info("Sincronizador iniciado.")
    logger.info("Vigilando turnos: %s", sincronizador.archivo_turnos)
    logger.info("Vigilando galonajes: %s", sincronizador.archivo_galonajes)
    logger.info(
        "Colecciones Firestore: %s, %s",
        COLECCION_TURNOS,
        COLECCION_GALONAJES,
    )

    ultimo_hash_confirmado: str | None = None
    proximo_reintento = 0.0

    while not detener:
        try:
            archivos_faltantes = [
                archivo
                for archivo in (
                    sincronizador.archivo_turnos,
                    sincronizador.archivo_galonajes,
                )
                if not archivo.is_file()
            ]
            if archivos_faltantes:
                for archivo in archivos_faltantes:
                    logger.error("No existe %s. Se volverá a comprobar.", archivo)
                time.sleep(INTERVALO_REINTENTO_SEGUNDOS)
                continue

            texto_turnos_actual = leer_texto(sincronizador.archivo_turnos)
            texto_galonajes_actual = leer_texto(sincronizador.archivo_galonajes)
            hash_actual = hash_sha256(
                texto_turnos_actual + "\0GALONAJES\0" + texto_galonajes_actual
            )
            ahora = time.monotonic()

            debe_sincronizar = (
                hash_actual != ultimo_hash_confirmado
                and ahora >= proximo_reintento
            )

            if debe_sincronizar:
                texto_turnos = leer_archivo_estable(sincronizador.archivo_turnos)
                texto_galonajes = leer_archivo_estable(
                    sincronizador.archivo_galonajes
                )
                hash_estable = hash_sha256(
                    texto_turnos + "\0GALONAJES\0" + texto_galonajes
                )
                correcto = sincronizador.sincronizar_textos(
                    texto_turnos,
                    texto_galonajes,
                )

                if correcto:
                    ultimo_hash_confirmado = hash_estable
                    proximo_reintento = 0.0
                else:
                    proximo_reintento = (
                        time.monotonic() + INTERVALO_REINTENTO_SEGUNDOS
                    )
                    logger.warning(
                        "Quedaron envíos pendientes. Se reintentará en %.0f segundos.",
                        INTERVALO_REINTENTO_SEGUNDOS,
                    )

        except Exception as exc:
            logger.error("Error temporal del sincronizador: %s", exc)
            proximo_reintento = time.monotonic() + INTERVALO_REINTENTO_SEGUNDOS

        time.sleep(INTERVALO_REVISION_SEGUNDOS)

    logger.info("Sincronizador detenido correctamente.")
    return 0


def crear_argumentos() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description=(
            "Sincroniza turnos.txt y registros_galonajes.txt con "
            "Cloud Firestore sin duplicados."
        )
    )
    parser.add_argument(
        "--archivo",
        type=Path,
        default=ARCHIVO_TURNOS_PREDETERMINADO,
        help=f"Ruta de turnos.txt (predeterminado: {ARCHIVO_TURNOS_PREDETERMINADO})",
    )
    parser.add_argument(
        "--galonajes",
        type=Path,
        default=ARCHIVO_GALONAJES_PREDETERMINADO,
        help=(
            "Ruta de registros_galonajes.txt "
            f"(predeterminado: {ARCHIVO_GALONAJES_PREDETERMINADO})"
        ),
    )
    parser.add_argument(
        "--credencial",
        type=Path,
        default=CREDENCIAL_PREDETERMINADA,
        help=f"Ruta de la cuenta de servicio (predeterminado: {CREDENCIAL_PREDETERMINADA})",
    )
    parser.add_argument(
        "--log",
        type=Path,
        default=LOG_PREDETERMINADO,
        help=f"Ruta del log (predeterminado: {LOG_PREDETERMINADO})",
    )
    grupo = parser.add_mutually_exclusive_group()
    grupo.add_argument(
        "--validar",
        action="store_true",
        help="Valida y resume el TXT sin conectarse a Firebase.",
    )
    grupo.add_argument(
        "--una-vez",
        action="store_true",
        help="Sincroniza una sola vez y termina.",
    )
    return parser.parse_args()


def main() -> int:
    argumentos = crear_argumentos()
    logger = crear_logger(argumentos.log)

    if argumentos.validar:
        return ejecutar_validacion(
            argumentos.archivo,
            argumentos.galonajes,
            logger,
        )

    mutex = None
    try:
        argumentos.credencial = resolver_credencial(argumentos.credencial)
        mutex = obtener_mutex_windows("EstacionesLucia_SincronizadorTurnos")
        sincronizador = SincronizadorFirestore(
            argumentos.archivo,
            argumentos.galonajes,
            argumentos.credencial,
            logger,
        )
        if argumentos.una_vez:
            return ejecutar_una_vez(sincronizador, logger)
        return ejecutar_continuo(sincronizador, logger)
    except Exception as exc:
        logger.exception("El sincronizador no pudo iniciar: %s", exc)
        return 1
    finally:
        liberar_mutex_windows(mutex)


if __name__ == "__main__":
    raise SystemExit(main())
