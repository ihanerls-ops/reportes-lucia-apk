#!/usr/bin/env python3
"""
Boleteo automático de un cierre operativo de Estaciones Lucia S.A.C.

Flujo:
1. Consulta dos veces ``parameters.quantity`` de G90 y B5.
2. Compara Nova contra los galones acumulados del cierre recibidos desde Java.
3. Genera únicamente el faltante usando la lógica Playwright de All.py.
4. Vuelve a consultar dos veces y solo termina correctamente si la diferencia
   queda dentro de la tolerancia configurada.

No recorre páginas ni suma los elementos de ``list``. El único galonaje leído
desde Nova es ``parameters.quantity``.

Uso desde Java o consola:

    python boleteo_nova.py --fecha 2026-08-07 --g90 621.020 --b5 584.336

Prueba segura (consulta y compara, pero no genera boletas):

    python boleteo_nova.py --fecha 2026-08-07 --g90 621.020 --b5 584.336 \
        --solo-verificar
"""

from __future__ import print_function

import argparse
import json
import os
import sys
import time
import traceback
from datetime import datetime
from decimal import Decimal, InvalidOperation, ROUND_HALF_UP
from http.cookies import SimpleCookie
from pathlib import Path
from urllib.parse import urlparse

try:
    import requests
except ImportError:
    print("ERROR: falta instalar la libreria requests.")
    print("Ejecute: pip install requests")
    sys.exit(10)


BASE_URL = "https://estacioneslucia.01034.nova-system.vip"
URL_LISTA_VENTAS = BASE_URL + "/admin/sale-product/list"
URL_REFERENCIA = BASE_URL + "/admin/sale-product/index"
VERSION_SCRIPT = "2026-08-09-V14-ESPERA-GUARDADO-NOVA"

# Sesion proporcionada por el propietario para esta prueba local.
# Nunca se imprime en consola ni se incluye en mensajes de error.
COOKIE_NOVA = (
    "_identity-backend=69dc0da0101fd6685435a21e1730bed6dc7a7507e59f02cb58e3ff53b0f3f85ba"
    "%3A2%3A%7Bi%3A0%3Bs%3A17%3A%22_identity-backend%22%3Bi%3A1%3Bs%3A46%3A%22"
    "%5B4%2C%22gflxW9hpn5TTC7M_uQmAic0aViWY3p3e%22%2C2592000%5D%22%3B%7D; "
    "advanced-backend=8d2656ad84a14382c279a51299ac6449; "
    "_csrf=44df09db6419937e0cf2afce8cc908705d933a2cdad274343d9763c889b8974ca"
    "%3A2%3A%7Bi%3A0%3Bs%3A5%3A%22_csrf%22%3Bi%3A1%3Bs%3A32%3A%22"
    "sHEPjqVlLeF6qNHPWj3CNlWebgXZ1lLQ%22%3B%7D"
)

HORA_INICIO = "00:00:00"
HORA_FIN = "23:59:59"

PRODUCTOS = (
    {
        "codigo": "G90",
        "nombre": "GASOLINA REGULAR ADITIVADA",
        "id": "157",
    },
    {
        "codigo": "B5",
        "nombre": "DIESEL B5 PETROPERU UV",
        "id": "143",
    },
)

TIMEOUT_CONEXION_SEGUNDOS = 20
TIMEOUT_LECTURA_SEGUNDOS = 90
PAUSA_ENTRE_VERIFICACIONES = 2
ESPERAS_REINTENTO = (2, 5, 10, 20, 30)
MAXIMO_BYTES_JSON = 25 * 1024 * 1024
TOLERANCIA_TECNICA = Decimal("0.000001")
TRES_DECIMALES = Decimal("0.001")

# Diferencias de hasta 2 galones se consideran operativamente aceptables,
# tal como se definió para el cierre. Se puede cambiar desde Java/consola con
# --tolerancia sin tocar el generador.
TOLERANCIA_OPERATIVA_PREDETERMINADA = Decimal("2.000")

# Evita un bucle infinito si Nova o el generador cambian su comportamiento.
# Cada ciclo siempre vuelve a leer Nova antes de decidir qué falta.
MAXIMO_CICLOS_GENERACION = 8
PAUSA_DESPUES_DE_GUARDAR = 8

# El generador puede tardar bastante cuando prepara muchas boletas. All.py
# usaba 25 segundos en los últimos controles; se conserva el mismo flujo y
# solamente se amplía la espera para no abortar mientras Nova aún trabaja.
TIMEOUT_RESUMEN_GENERADOR_MS = 180000
TIMEOUT_PROCESAMIENTO_TABLA_MS = 600000
TIMEOUT_GUARDADO_FINAL_MS = 600000
INTERVALO_REVISION_TABLA_MS = 2000
LECTURAS_ESTABLES_REQUERIDAS = 6

# Nova muestra las cantidades del resumen con dos decimales. Esta tolerancia
# sirve únicamente para comprobar lo mostrado en el modal antes de guardar;
# la validación final real continúa haciéndose con parameters.quantity.
TOLERANCIA_RESUMEN_MODAL = Decimal("0.011")
PAUSA_REINTENTO_RESUMEN_MS = 4000

# Datos del generador conservados desde All.py.
RUTA_CHROME = r"C:\Program Files\Google\Chrome\Application\chrome.exe"
CARPETA_PERFIL_NOVA = r"C:\NovaGeneradorPerfil"
USUARIO_NOVA = "wiliam"
CLAVE_NOVA = "9343222J"
URL_GENERADOR = BASE_URL + "/admin/generate/index"
HORA_GENERACION_INICIO = "02:00"
HORA_GENERACION_FIN = "23:59"
LIMITE_GALONES_PARA_120_SEGUNDOS = Decimal("600")
SEGUNDOS_CANTIDAD_NORMAL = "120"
SEGUNDOS_CANTIDAD_ALTA = "60"
NOMBRE_PRODUCTO_G90 = "GASOLINA REGULAR ADITIVADA"
NOMBRE_PRODUCTO_B5 = "DIESEL B5"

# El generador se controla en una sola página por proceso.
MENSAJES_DIALOGO_NOVA = []
CONFIRMACIONES_GENERACION_NOVA = []
MENSAJES_EXITO_NOVA = []


class ErrorConsultaNova(Exception):
    """La consulta no debe usarse como un resultado válido."""


class ErrorAutenticacionNova(ErrorConsultaNova):
    """La cookie expiró o Nova rechazó la sesión."""


class ErrorEstructuraNova(ErrorConsultaNova):
    """Nova cambió o devolvió una estructura JSON incoherente."""


class ErrorGeneracionNova(Exception):
    """No se pudo confirmar una generación de boletas."""


class ErrorGalonesPorDemas(ErrorGeneracionNova):
    """Nova contiene más galones que el cierre fuera de la tolerancia."""


def normalizar_fecha(texto):
    texto = (texto or "").strip()
    fecha = None

    for formato in ("%Y-%m-%d", "%d/%m/%Y", "%d/%m/%y"):
        try:
            fecha = datetime.strptime(texto, formato).date()
            break
        except ValueError:
            continue

    if fecha is None:
        raise ValueError(
            "Fecha invalida. Use DD/MM/AAAA o AAAA-MM-DD. Ejemplo: 02/08/2026"
        )

    if fecha > datetime.now().date():
        raise ValueError("No se permite consultar una fecha futura.")

    return fecha.strftime("%Y-%m-%d")


def esperar_reintento(numero_intento):
    posicion = min(max(numero_intento - 1, 0), len(ESPERAS_REINTENTO) - 1)
    segundos = ESPERAS_REINTENTO[posicion]
    print("Reintentando automaticamente en %d segundos..." % segundos)
    time.sleep(segundos)


def obtener_cookie_sesion():
    cookie = COOKIE_NOVA.strip()

    if not cookie:
        raise ErrorAutenticacionNova("La cookie de Nova esta vacia.")

    if "\n" in cookie or "\r" in cookie:
        raise ErrorAutenticacionNova("La cookie contiene saltos de linea.")

    return cookie


def crear_sesion(cookie_cruda):
    cookies = SimpleCookie()

    try:
        cookies.load(cookie_cruda)
    except Exception as exc:
        raise ErrorAutenticacionNova(
            "No se pudo interpretar la cookie de Nova."
        ) from exc

    if not cookies or "_identity-backend" not in cookies:
        raise ErrorAutenticacionNova(
            "La cookie no contiene una sesion valida de Nova."
        )

    sesion = requests.Session()
    sesion.headers.update(
        {
            "Accept": "application/json, text/plain, */*",
            "Accept-Language": "es-ES,es;q=0.8",
            "Cache-Control": "no-cache, no-store, max-age=0",
            "Pragma": "no-cache",
            "Referer": URL_REFERENCIA,
            "User-Agent": (
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                "AppleWebKit/537.36 (KHTML, like Gecko) "
                "Chrome/151.0.0.0 Safari/537.36"
            ),
        }
    )

    for nombre, valor in cookies.items():
        sesion.cookies.set(
            nombre,
            valor.value,
            domain="estacioneslucia.01034.nova-system.vip",
            path="/",
        )

    return sesion


def construir_parametros(fecha, producto_id):
    paginacion = {
        "is_count": True,
        "init": True,
        "range": "50",
        "page": 1,
        "pages": 0,
        "count": 0,
        "step": 50,
    }

    busqueda = {
        "name": "",
        "code": "",
        "subsidiary_id": "",
        "employee_id": "",
        "voucher_id": "",
        "start_date": fecha,
        "end_date": fecha,
        "start_hour": HORA_INICIO,
        "end_hour": HORA_FIN,
        "consolidation": "0",
        "affects_stock": "",
        "use_hour": True,
        "product_id": str(producto_id),
    }

    return {
        "pagination": json.dumps(paginacion, separators=(",", ":")),
        "search": json.dumps(busqueda, separators=(",", ":")),
    }


def convertir_decimal(valor, campo):
    try:
        numero = Decimal(str(valor))
    except (InvalidOperation, ValueError) as exc:
        raise ErrorEstructuraNova(
            "Nova devolvio un valor no numerico en %s: %r" % (campo, valor)
        ) from exc

    if not numero.is_finite() or numero < 0:
        raise ErrorEstructuraNova(
            "Nova devolvio un valor invalido en %s." % campo
        )

    return numero


def convertir_count(valor):
    try:
        count = int(str(valor))
    except (TypeError, ValueError) as exc:
        raise ErrorEstructuraNova("El campo count no es numerico.") from exc

    if count < 0:
        raise ErrorEstructuraNova("El campo count no puede ser negativo.")

    return count


def extraer_quantity(datos):
    """Extrae exclusivamente parameters.quantity."""

    if not isinstance(datos, dict):
        raise ErrorEstructuraNova("La raiz del JSON no es un objeto.")

    parametros = datos.get("parameters")
    if not isinstance(parametros, dict):
        raise ErrorEstructuraNova("Falta el objeto parameters en el JSON.")

    if "quantity" not in parametros:
        raise ErrorEstructuraNova("Falta parameters.quantity en el JSON.")

    quantity = parametros["quantity"]

    # Nova representa una consulta legítimamente vacía con:
    # list=[], count=0 y parameters.quantity=null.
    if quantity is None or quantity == "":
        if "count" not in datos or "list" not in datos:
            raise ErrorEstructuraNova(
                "quantity es null, pero faltan count o list para confirmar el cero."
            )

        count = convertir_count(datos["count"])
        lista = datos["list"]

        if count != 0 or lista != []:
            raise ErrorEstructuraNova(
                "quantity es null, pero la respuesta no representa una consulta vacia."
            )

        return Decimal("0")

    return convertir_decimal(quantity, "parameters.quantity")


def consultar_quantity(sesion, fecha, producto):
    """Reintenta errores de red y solo retorna después de HTTP 200 + JSON válido."""

    numero_intento = 0
    errores_json = 0
    estados_temporales = {408, 425, 429, 500, 502, 503, 504}

    while True:
        numero_intento += 1

        try:
            respuesta = sesion.get(
                URL_LISTA_VENTAS,
                params=construir_parametros(fecha, producto["id"]),
                timeout=(TIMEOUT_CONEXION_SEGUNDOS, TIMEOUT_LECTURA_SEGUNDOS),
                allow_redirects=False,
            )
        except requests.RequestException as exc:
            print("[%s] Error de red: %s" % (producto["codigo"], exc))
            esperar_reintento(numero_intento)
            continue

        codigo = respuesta.status_code
        razon = (respuesta.reason or "").strip() or "OK"

        if codigo in estados_temporales:
            print("[%s] HTTP %d %s" % (producto["codigo"], codigo, razon))
            esperar_reintento(numero_intento)
            continue

        if codigo in (401, 403) or 300 <= codigo < 400:
            raise ErrorAutenticacionNova(
                "Nova rechazo o redirigio la sesion: HTTP %d %s."
                % (codigo, razon)
            )

        if codigo != 200:
            raise ErrorConsultaNova(
                "Nova respondio HTTP %d %s para %s."
                % (codigo, razon, producto["codigo"])
            )

        direccion = urlparse(respuesta.url)
        esperada = urlparse(URL_LISTA_VENTAS)
        if (
            direccion.scheme.lower() != "https"
            or direccion.hostname != esperada.hostname
            or direccion.path != esperada.path
        ):
            raise ErrorAutenticacionNova(
                "La respuesta HTTP 200 no provino del endpoint esperado de Nova."
            )

        contenido_tipo = respuesta.headers.get("Content-Type", "").lower()
        if "application/json" not in contenido_tipo:
            raise ErrorAutenticacionNova(
                "Nova respondio HTTP 200, pero el contenido no es JSON."
            )

        contenido = respuesta.content
        if not contenido:
            print("[%s] HTTP 200 sin contenido." % producto["codigo"])
            esperar_reintento(numero_intento)
            continue

        if len(contenido) > MAXIMO_BYTES_JSON:
            raise ErrorEstructuraNova("La respuesta JSON es demasiado grande.")

        try:
            datos = respuesta.json()
        except ValueError:
            errores_json += 1
            if errores_json >= 3:
                raise ErrorEstructuraNova(
                    "Nova devolvio tres respuestas HTTP 200 con JSON invalido."
                )
            print("[%s] HTTP 200, pero el JSON llego incompleto." % producto["codigo"])
            esperar_reintento(errores_json)
            continue

        quantity = extraer_quantity(datos)
        milisegundos = int(respuesta.elapsed.total_seconds() * 1000)

        print(
            "[%s] HTTP 200 OK - parameters.quantity=%s (%d ms)"
            % (producto["codigo"], quantity, milisegundos)
        )

        return quantity


def consultar_ambos(sesion, fecha):
    return {
        producto["codigo"]: consultar_quantity(sesion, fecha, producto)
        for producto in PRODUCTOS
    }


def lecturas_coinciden(primera, segunda):
    return all(
        abs(primera[producto["codigo"]] - segunda[producto["codigo"]])
        <= TOLERANCIA_TECNICA
        for producto in PRODUCTOS
    )


def consultar_hasta_coincidir(sesion, fecha):
    ciclo = 0

    while True:
        ciclo += 1
        print()
        print("VERIFICACION FINAL N. %d" % ciclo)
        print("Primera consulta...")
        primera = consultar_ambos(sesion, fecha)

        print(
            "Esperando %d segundos para volver a comprobar..."
            % PAUSA_ENTRE_VERIFICACIONES
        )
        time.sleep(PAUSA_ENTRE_VERIFICACIONES)

        print("Segunda consulta...")
        segunda = consultar_ambos(sesion, fecha)

        if lecturas_coinciden(primera, segunda):
            return segunda

        print("Los quantities cambiaron entre ambas consultas:")
        for producto in PRODUCTOS:
            codigo = producto["codigo"]
            print("  %s: %s -> %s" % (codigo, primera[codigo], segunda[codigo]))
        esperar_reintento(ciclo)


def convertir_galones_entrada(valor, nombre):
    numero = convertir_decimal(valor, nombre)
    return numero.quantize(TRES_DECIMALES, rounding=ROUND_HALF_UP)


def mostrar_comparacion(totales, actuales, tolerancia):
    print()
    print("COMPARACION CONTRA EL CIERRE")
    print("Tolerancia permitida: %s galones" % tolerancia)

    for codigo in ("G90", "B5"):
        diferencia = totales[codigo] - actuales[codigo]
        print(
            "  %s | cierre=%s | Nova=%s | diferencia=%s"
            % (codigo, totales[codigo], actuales[codigo], diferencia)
        )


def calcular_faltantes(totales, actuales, tolerancia):
    faltantes = {}

    for codigo in ("G90", "B5"):
        total_cierre = totales[codigo]
        total_nova = actuales[codigo]
        exceso = total_nova - total_cierre

        if exceso > tolerancia:
            raise ErrorGalonesPorDemas(
                "GALONES POR DEMAS EN %s: Nova=%s, cierre=%s, exceso=%s. "
                "No se generó ninguna boleta adicional."
                % (codigo, total_nova, total_cierre, exceso)
            )

        faltante = total_cierre - total_nova
        if faltante <= tolerancia:
            faltante = Decimal("0")

        faltantes[codigo] = faltante.quantize(
            TRES_DECIMALES,
            rounding=ROUND_HALF_UP,
        )

    return faltantes


def cantidades_aumentaron(antes, despues, faltantes_generados):
    for codigo in ("G90", "B5"):
        if faltantes_generados[codigo] <= 0:
            continue
        if despues[codigo] > antes[codigo] + TOLERANCIA_TECNICA:
            return True
    return False


# ============================================================================
# GENERADOR NOVA REUTILIZADO DE All.py
# ============================================================================

def cargar_playwright():
    try:
        from playwright.sync_api import sync_playwright
    except ImportError as exc:
        raise ErrorGeneracionNova(
            "Falta Playwright. Ejecute: pip install playwright && "
            "playwright install chromium"
        ) from exc

    return sync_playwright


def calcular_segundos_generacion(faltante_g90, faltante_b5):
    """Selecciona el intervalo usando el total que realmente se boleteará."""

    total_faltante = Decimal(faltante_g90) + Decimal(faltante_b5)

    if total_faltante <= LIMITE_GALONES_PARA_120_SEGUNDOS:
        segundos = SEGUNDOS_CANTIDAD_NORMAL
    else:
        segundos = SEGUNDOS_CANTIDAD_ALTA

    print(
        "Intervalo del generador: G90 %s + B5 %s = %s galones -> %s segundos"
        % (faltante_g90, faltante_b5, total_faltante, segundos)
    )
    return segundos


def manejar_dialogo_nova(dialogo):
    """Acepta los diálogos y separa confirmaciones, éxitos y errores."""

    mensaje = str(dialogo.message or "").strip()
    normalizado = " ".join(mensaje.lower().split())

    if "realmente desea generar" in normalizado:
        CONFIRMACIONES_GENERACION_NOVA.append(mensaje)
        print("CONFIRMACION MOSTRADA POR NOVA: %s" % mensaje)
    elif "correctamente" in normalizado or "éxito" in normalizado or "exito" in normalizado:
        MENSAJES_EXITO_NOVA.append(mensaje)
        print("MENSAJE DE EXITO MOSTRADO POR NOVA: %s" % mensaje)
    else:
        MENSAJES_DIALOGO_NOVA.append(mensaje)
        print("ALERTA MOSTRADA POR NOVA: %s" % mensaje)

    dialogo.accept()


def limpiar_alertas_nova():
    del MENSAJES_DIALOGO_NOVA[:]


def limpiar_estado_guardado_nova():
    del MENSAJES_DIALOGO_NOVA[:]
    del CONFIRMACIONES_GENERACION_NOVA[:]
    del MENSAJES_EXITO_NOVA[:]


def verificar_alertas_nova(etapa):
    if not MENSAJES_DIALOGO_NOVA:
        return

    mensajes = " | ".join(MENSAJES_DIALOGO_NOVA)
    limpiar_alertas_nova()
    raise ErrorGeneracionNova(
        "Nova rechazó la etapa %s y mostró esta alerta: %s"
        % (etapa, mensajes)
    )


def forzar_chrome_visible(context, page):
    """
    Restaura y maximiza la ventana real de Chrome mediante Chromium/CDP.
    Esto funciona incluso si el perfil persistente recuerda que la ventana
    quedó minimizada en la ejecución anterior.
    """

    sesion_cdp = None

    try:
        page.bring_to_front()
        sesion_cdp = context.new_cdp_session(page)
        informacion = sesion_cdp.send("Browser.getWindowForTarget")
        window_id = informacion.get("windowId")

        if window_id is None:
            raise ErrorGeneracionNova(
                "Chrome no devolvió el identificador de su ventana."
            )

        # Primero NORMAL restaura una ventana minimizada. Después MAXIMIZED
        # garantiza que quede visible ocupando la pantalla.
        sesion_cdp.send(
            "Browser.setWindowBounds",
            {
                "windowId": window_id,
                "bounds": {"windowState": "normal"},
            },
        )
        sesion_cdp.send(
            "Browser.setWindowBounds",
            {
                "windowId": window_id,
                "bounds": {"windowState": "maximized"},
            },
        )
        page.bring_to_front()
        print("Google Chrome restaurado, maximizado y visible.")

    except Exception as exc:
        print("AVISO: no se pudo forzar la ventana de Chrome: %s" % exc)

    finally:
        try:
            if sesion_cdp is not None:
                sesion_cdp.detach()
        except Exception:
            pass


def abrir_navegador(playwright):
    print("Abriendo Google Chrome VISIBLE para observar todo el generador...")

    if os.name == "nt" and not os.path.isfile(RUTA_CHROME):
        raise ErrorGeneracionNova(
            "No se encontró Chrome en: %s" % RUTA_CHROME
        )

    context = playwright.chromium.launch_persistent_context(
        user_data_dir=CARPETA_PERFIL_NOVA,
        executable_path=RUTA_CHROME,
        headless=False,
        slow_mo=100,
        no_viewport=True,
        args=[
            "--start-maximized",
            "--window-position=0,0",
            "--disable-infobars",
            "--disable-notifications",
        ],
    )

    # El perfil persistente ya suele crear una pestaña. La prueba aislada que
    # funcionó utilizó esa misma pestaña en lugar de abrir otra adicional.
    page = context.pages[0] if context.pages else context.new_page()
    page.on("dialog", manejar_dialogo_nova)
    forzar_chrome_visible(context, page)
    print("Chrome permanecerá visible durante todo el proceso.")

    return context, page


def asegurar_login(page):
    print("Verificando acceso al generador Nova...")
    page.goto(URL_GENERADOR, wait_until="domcontentloaded")
    page.wait_for_timeout(2500)
    forzar_chrome_visible(page.context, page)

    if page.locator("#loginform-username").count() > 0:
        print("Nova solicitó iniciar sesión.")
        page.fill("#loginform-username", USUARIO_NOVA)
        page.fill("#loginform-password", CLAVE_NOVA)
        page.click("button[name='login-button']")
        page.wait_for_timeout(4000)
        page.goto(URL_GENERADOR, wait_until="domcontentloaded")
        page.wait_for_timeout(3500)
        forzar_chrome_visible(page.context, page)
    else:
        print("Sesión del generador activa.")

    if page.locator("#loginform-username").count() > 0:
        raise ErrorGeneracionNova(
            "Nova no aceptó el inicio de sesión del generador."
        )


def seleccionar_producto(page, tipo):
    if tipo == "gasolina":
        producto = NOMBRE_PRODUCTO_G90
    elif tipo == "petroleo":
        producto = NOMBRE_PRODUCTO_B5
    else:
        raise ErrorGeneracionNova("Producto inválido: %s" % tipo)

    print("Seleccionando producto: %s" % producto)
    selector = "input[placeholder='Seleccione Producto']"
    page.click(selector)
    page.wait_for_timeout(400)
    page.click("tr:has-text('%s')" % producto)
    page.wait_for_timeout(500)

    producto_visible = page.input_value(selector).strip()
    print("Producto visible en el campo: %s" % producto_visible)

    if producto.upper() not in producto_visible.upper():
        raise ErrorGeneracionNova(
            "Nova no conservó el producto seleccionado. Esperado=%s | campo=%s"
            % (producto, producto_visible)
        )


def llenar_datos_base_generador(page, fecha, segundos):
    print("Cargando datos del generador...")
    # asegurar_login() ya dejó esta misma pestaña en el generador. No se
    # vuelve a navegar ni se reinicia el modelo Angular.
    forzar_chrome_visible(page.context, page)
    page.wait_for_selector(
        "#kardexsearch-start_date",
        timeout=TIMEOUT_RESUMEN_GENERADOR_MS,
    )
    page.fill("#kardexsearch-start_date", fecha)
    page.fill("#kardexsearch-start_hour", HORA_GENERACION_INICIO)
    page.fill("#kardexsearch-end_hour", HORA_GENERACION_FIN)
    page.fill("#kardexsearch-seconds", str(segundos))
    page.wait_for_timeout(500)

    print("Fecha cargada:   %s" % page.input_value("#kardexsearch-start_date"))
    print(
        "Horario cargado: %s - %s"
        % (
            page.input_value("#kardexsearch-start_hour"),
            page.input_value("#kardexsearch-end_hour"),
        )
    )
    print("Segundos cargados: %s" % page.input_value("#kardexsearch-seconds"))


def cargar_cantidad_generador(page, cantidad):
    cantidad_texto = format(cantidad, ".3f")
    page.fill("#kardexsearch-quantity", cantidad_texto)
    page.wait_for_timeout(300)

    valor_visible = page.input_value("#kardexsearch-quantity").strip()
    print("Cantidad visible antes del clic: %s" % valor_visible)

    try:
        cantidad_visible = Decimal(valor_visible)
    except InvalidOperation as exc:
        raise ErrorGeneracionNova(
            "Nova devolvió una cantidad inválida en el campo: %s"
            % valor_visible
        ) from exc

    if cantidad_visible != Decimal(cantidad):
        raise ErrorGeneracionNova(
            "Nova cambió la cantidad antes del clic. Esperado=%s | campo=%s"
            % (cantidad, valor_visible)
        )


def mostrar_filas_generador(page, etapa):
    """Deja trazabilidad de lo que Nova creó después de cada botón."""

    print("FILAS VISIBLES DESPUÉS DE %s:" % etapa)
    filas = page.locator("table:visible tbody tr")
    encontradas = 0

    for indice in range(min(filas.count(), 30)):
        texto = " | ".join(filas.nth(indice).inner_text().split())
        if not texto:
            continue
        encontradas += 1
        print("   %02d. %s" % (encontradas, texto))

    if encontradas == 0:
        print("   No hay filas con contenido visible.")


def obtener_estado_tabla_generador(page):
    """Obtiene una huella de toda la tabla, incluso si Nova la reconstruye."""

    tablas = page.locator("table:visible").filter(has_text="Tipo Opera.")
    if tablas.count() == 0:
        return {
            "disponible": False,
            "filas": 0,
            "boletas": 0,
            "gasolina": False,
            "petroleo": False,
            "huella": "SIN_TABLA",
        }

    tabla = tablas.first

    try:
        return tabla.evaluate(
            r"""
            (table) => {
                const textos = Array.from(table.querySelectorAll('tbody tr'))
                    .map((fila) => (fila.innerText || '')
                        .replace(/\s+/g, ' ')
                        .trim());

                const contenido = textos.join('\n').toUpperCase();
                let hash = 2166136261;

                for (let i = 0; i < contenido.length; i++) {
                    hash ^= contenido.charCodeAt(i);
                    hash = Math.imul(hash, 16777619);
                }

                return {
                    disponible: true,
                    filas: textos.filter(Boolean).length,
                    boletas: textos.filter((texto) =>
                        texto.toUpperCase().includes('BOLETA')).length,
                    gasolina: contenido.includes('GASOLINA REGULAR ADITIVADA'),
                    petroleo: contenido.includes('DIESEL B5'),
                    huella: String(hash >>> 0) + ':' + String(textos.length),
                    ultima_fila: textos.length
                        ? textos[textos.length - 1].slice(0, 240)
                        : ''
                };
            }
            """
        )
    except Exception:
        return {
            "disponible": False,
            "filas": 0,
            "boletas": 0,
            "gasolina": False,
            "petroleo": False,
            "huella": "TABLA_RECONSTRUYENDOSE",
        }


def esperar_tabla_estable(page, etapa, productos_requeridos):
    """Espera que toda la tabla permanezca 12 segundos sin modificaciones."""

    print("Esperando que Nova termine de procesar %s..." % etapa)
    inicio = time.monotonic()
    huella_anterior = None
    lecturas_estables = 0
    numero_lectura = 0

    while True:
        transcurrido_ms = int((time.monotonic() - inicio) * 1000)
        if transcurrido_ms >= TIMEOUT_PROCESAMIENTO_TABLA_MS:
            captura = Path.cwd() / (
                "boleteo_timeout_%s.png" % etapa.lower().replace(" ", "_")
            )
            try:
                page.screenshot(path=str(captura), full_page=True)
            except Exception:
                pass

            raise ErrorGeneracionNova(
                "Nova no terminó de estabilizar la tabla durante %d segundos "
                "en la etapa %s. Captura: %s"
                % (
                    TIMEOUT_PROCESAMIENTO_TABLA_MS // 1000,
                    etapa,
                    captura,
                )
            )

        estado = obtener_estado_tabla_generador(page)
        numero_lectura += 1

        requisitos_ok = estado["disponible"] and estado["filas"] >= 2
        for producto in productos_requeridos:
            requisitos_ok = requisitos_ok and bool(estado[producto])
        requisitos_ok = requisitos_ok and estado["boletas"] > 0

        if requisitos_ok and estado["huella"] == huella_anterior:
            lecturas_estables += 1
        else:
            lecturas_estables = 0

        if estado["huella"] != huella_anterior or numero_lectura % 5 == 0:
            print(
                "%s | filas=%d | boletas=%d | estable=%d/%d"
                % (
                    etapa,
                    estado["filas"],
                    estado["boletas"],
                    lecturas_estables,
                    LECTURAS_ESTABLES_REQUERIDAS,
                )
            )

        if requisitos_ok and lecturas_estables >= LECTURAS_ESTABLES_REQUERIDAS:
            print(
                "Nova terminó %s: tabla estable con %d filas y %d boletas."
                % (etapa, estado["filas"], estado["boletas"])
            )
            return estado

        huella_anterior = estado["huella"]
        page.wait_for_timeout(INTERVALO_REVISION_TABLA_MS)


def generar_primer_producto(page, tipo, cantidad):
    print("PASO 1 - GENERAR PRIMER PRODUCTO: %s = %s" % (tipo, cantidad))

    # Orden idéntico al archivo de prueba que funcionó en Nova.
    cargar_cantidad_generador(page, cantidad)
    seleccionar_producto(page, tipo)

    page.wait_for_selector(
        "#button-generate:not([disabled])",
        timeout=TIMEOUT_RESUMEN_GENERADOR_MS,
    )
    limpiar_alertas_nova()
    page.click("#button-generate")
    page.wait_for_timeout(300)
    verificar_alertas_nova("GENERAR")
    print("Clic realizado en GENERAR (#button-generate).")
    esperar_tabla_estable(page, "GENERAR", (tipo,))
    mostrar_filas_generador(page, "GENERAR")


def agregar_segundo_producto(page, tipo, cantidad):
    print("PASO 2 - AGREGAR SEGUNDO PRODUCTO: %s = %s" % (tipo, cantidad))

    # Orden idéntico al archivo de prueba que funcionó en Nova.
    cargar_cantidad_generador(page, cantidad)
    seleccionar_producto(page, tipo)

    page.wait_for_selector(
        "#button-add:not([disabled])",
        timeout=TIMEOUT_RESUMEN_GENERADOR_MS,
    )
    limpiar_alertas_nova()
    page.click("#button-add")
    page.wait_for_timeout(300)
    verificar_alertas_nova("AGREGAR")
    print("Clic realizado en AGREGAR (#button-add).")
    esperar_tabla_estable(
        page,
        "AGREGAR",
        ("gasolina", "petroleo"),
    )
    mostrar_filas_generador(page, "AGREGAR")


def alternar_si_corresponde(page, cantidad_productos):
    if cantidad_productos < 2:
        print("Solo existe un producto faltante; no se alternan productos.")
        return

    print("PASO 3 - ALTERNAR G90 Y B5")
    page.wait_for_selector(
        "#button-alternate:not([disabled])",
        timeout=TIMEOUT_RESUMEN_GENERADOR_MS,
    )
    limpiar_alertas_nova()
    page.click("#button-alternate")
    page.wait_for_timeout(300)
    verificar_alertas_nova("ALTERNAR")
    print("Clic realizado en ALTERNAR (#button-alternate).")
    esperar_tabla_estable(
        page,
        "ALTERNAR",
        ("gasolina", "petroleo"),
    )
    mostrar_filas_generador(page, "ALTERNAR")


def esperar_control_resumen(page, selector, etapa, state="visible"):
    """Espera un control del flujo original y deja un error identificable."""

    print("Esperando: %s" % etapa)

    try:
        return page.wait_for_selector(
            selector,
            state=state,
            timeout=TIMEOUT_RESUMEN_GENERADOR_MS,
        )
    except Exception as exc:
        raise ErrorGeneracionNova(
            "ETAPA DEL GENERADOR: %s | SELECTOR: %s | %s"
            % (etapa, selector, exc)
        ) from exc


def convertir_decimal_resumen(texto):
    """Convierte cantidades visuales de Nova, por ejemplo ``3,242.00``."""

    limpio = str(texto or "").replace("\xa0", "").replace(" ", "").strip()
    if not limpio:
        raise ErrorGeneracionNova("El modal mostró una cantidad vacía.")

    # En el resumen actual Nova usa coma para miles y punto para decimales.
    limpio = limpio.replace(",", "")

    try:
        return Decimal(limpio)
    except InvalidOperation as exc:
        raise ErrorGeneracionNova(
            "Cantidad inválida en el resumen de Nova: %r" % texto
        ) from exc


def identificar_producto_resumen(nombre):
    texto = " ".join(str(nombre or "").upper().split())

    if "GASOLINA REGULAR ADITIVADA" in texto:
        return "G90"
    if "DIESEL B5" in texto:
        return "B5"
    return None


def leer_galones_resumen_modal(page):
    """Lee y suma las filas que Angular colocó realmente en el modal."""

    filas = page.locator(".GenerateSummary #tableWrap tbody tr")
    totales = {"G90": Decimal("0"), "B5": Decimal("0")}
    filas_leidas = []

    for indice in range(filas.count()):
        celdas = filas.nth(indice).locator("td")
        if celdas.count() < 3:
            continue

        nombre = celdas.nth(1).inner_text().strip()
        cantidad_texto = celdas.nth(2).inner_text().strip()

        if not nombre or not cantidad_texto:
            continue

        codigo = identificar_producto_resumen(nombre)
        if codigo is None:
            raise ErrorGeneracionNova(
                "El resumen contiene un producto no reconocido: %s" % nombre
            )

        cantidad = convertir_decimal_resumen(cantidad_texto)
        totales[codigo] += cantidad
        filas_leidas.append((codigo, nombre, cantidad))

    return totales, filas_leidas


def validar_galones_resumen_modal(page, esperado_g90, esperado_b5):
    """Impide guardar si el modal está vacío o contiene galones incorrectos."""

    esperados = {
        "G90": Decimal(esperado_g90),
        "B5": Decimal(esperado_b5),
    }
    totales, filas = leer_galones_resumen_modal(page)

    if not filas:
        return False, "El modal RESUMEN está vacío.", totales

    errores = []
    for codigo in ("G90", "B5"):
        esperado = esperados[codigo]
        mostrado = totales[codigo]

        if esperado <= 0 and mostrado != 0:
            errores.append(
                "%s no debía generarse, pero el modal muestra %s"
                % (codigo, mostrado)
            )
            continue

        if esperado > 0 and abs(mostrado - esperado) > TOLERANCIA_RESUMEN_MODAL:
            errores.append(
                "%s esperado=%s, modal=%s, diferencia=%s"
                % (codigo, esperado, mostrado, mostrado - esperado)
            )

    if errores:
        return False, " | ".join(errores), totales

    return True, "", totales


def cerrar_modal_resumen_para_reintentar(page):
    """Cierra solamente el resumen; no cancela ni guarda ninguna boleta."""

    try:
        resumen = page.locator(".GenerateSummary").last
        contenido = resumen.locator(
            "xpath=ancestor::div[contains(@class, 'modal-content')][1]"
        )
        boton_cerrar = contenido.locator("button.close").first
        boton_cerrar.click(timeout=5000)
        page.wait_for_timeout(500)
        return
    except Exception:
        pass

    try:
        page.keyboard.press("Escape")
        page.wait_for_timeout(500)
    except Exception:
        pass


def esperar_confirmacion_y_respuesta_guardado(page, respuestas_guardado):
    """
    Mantiene Chrome abierto hasta que Nova acepte la confirmación y responda
    al envío final. Así no se cancela el proceso por cerrar el navegador a los
    pocos segundos cuando deben generarse muchas boletas.
    """

    limite = time.monotonic() + (TIMEOUT_GUARDADO_FINAL_MS / 1000.0)
    proximo_aviso = time.monotonic() + 10

    while time.monotonic() < limite:
        if MENSAJES_DIALOGO_NOVA:
            mensajes = " | ".join(MENSAJES_DIALOGO_NOVA)
            raise ErrorGeneracionNova(
                "Nova rechazó el GUARDAR final y mostró: %s" % mensajes
            )

        if CONFIRMACIONES_GENERACION_NOVA and respuestas_guardado:
            respuesta = respuestas_guardado[-1]
            estado = respuesta["status"]
            metodo = respuesta["method"]
            ruta = respuesta["path"]

            print("Confirmación final aceptada automáticamente.")
            print(
                "RESPUESTA DEL GUARDADO NOVA: HTTP %s | %s %s"
                % (estado, metodo, ruta)
            )

            if estado < 200 or estado >= 300:
                raise ErrorGeneracionNova(
                    "El guardado final respondió HTTP %s en %s." % (estado, ruta)
                )

            if MENSAJES_EXITO_NOVA:
                print("Nova confirmó: %s" % MENSAJES_EXITO_NOVA[-1])

            # Pequeño margen para que Angular termine de actualizar la vista.
            page.wait_for_timeout(3000)
            print("Nova terminó de responder al GUARDAR final.")
            return

        ahora = time.monotonic()
        if ahora >= proximo_aviso:
            transcurridos = int(
                (TIMEOUT_GUARDADO_FINAL_MS / 1000.0) - (limite - ahora)
            )
            print(
                "Nova continúa generando las boletas... %d segundos transcurridos."
                % transcurridos
            )
            proximo_aviso = ahora + 10

        page.wait_for_timeout(1000)

    if not CONFIRMACIONES_GENERACION_NOVA:
        detalle = "no apareció la confirmación final de Nova"
    elif not respuestas_guardado:
        detalle = "Nova no respondió al envío final dentro de 10 minutos"
    else:
        detalle = "no se pudo confirmar el término del guardado"

    raise ErrorGeneracionNova("GUARDAR final incompleto: %s." % detalle)


def guardar_resumen_modal(page, esperado_g90, esperado_b5):
    """
    Reproduce el tramo que funcionó en la prueba externa y solo después valida
    y ejecuta el GUARDAR final del modal.
    """

    forzar_chrome_visible(page.context, page)
    print("PASO 4 - GUARDAR EXTERIOR Y ABRIR RESUMEN")

    esperar_control_resumen(
        page,
        "#button-send:not([disabled])",
        "GUARDAR EXTERIOR HABILITADO",
    )
    page.click("#button-send")
    print("Clic realizado en GUARDAR exterior (#button-send).")

    esperar_control_resumen(
        page,
        ".GenerateSummary",
        "MODAL RESUMEN VISIBLE",
    )
    esperar_control_resumen(
        page,
        ".GenerateSummary #tableWrap tbody tr",
        "FILAS DEL MODAL RESUMEN",
    )

    correcto, detalle_error, totales_modal = validar_galones_resumen_modal(
        page,
        esperado_g90,
        esperado_b5,
    )

    if not correcto:
        try:
            page.screenshot(path="diagnostico_resumen_nova.png", full_page=True)
        except Exception:
            pass

        raise ErrorGeneracionNova(
            "SEGURIDAD: no se pulsó el GUARDAR final porque el resumen no "
            "coincide. %s" % detalle_error
        )

    print("RESUMEN NOVA VALIDADO ANTES DE GUARDAR:")
    print("   G90 esperado: %s | modal: %s" % (esperado_g90, totales_modal["G90"]))
    print("   B5 esperado:  %s | modal: %s" % (esperado_b5, totales_modal["B5"]))

    print("PASO 5 - GUARDAR FINAL DEL MODAL")

    esperar_control_resumen(
        page,
        "#button-save:not([disabled])",
        "GUARDAR FINAL HABILITADO",
    )

    respuestas_guardado = []
    guardado_iniciado = [False]

    def registrar_respuesta_guardado(respuesta):
        if not guardado_iniciado[0]:
            return

        try:
            solicitud = respuesta.request
            metodo = str(solicitud.method or "").upper()
            recurso = str(solicitud.resource_type or "").lower()
            direccion = urlparse(respuesta.url)

            if direccion.netloc != urlparse(BASE_URL).netloc:
                return
            if metodo in ("GET", "HEAD", "OPTIONS"):
                return
            if recurso not in ("xhr", "fetch", "document", "other"):
                return

            dato = {
                "status": int(respuesta.status),
                "method": metodo,
                "path": direccion.path or "/",
            }
            respuestas_guardado.append(dato)
            print(
                "Nova respondió al envío final: HTTP %s | %s %s"
                % (dato["status"], dato["method"], dato["path"])
            )
        except Exception as exc:
            print("AVISO: no se pudo leer una respuesta del guardado: %s" % exc)

    limpiar_estado_guardado_nova()
    page.on("response", registrar_respuesta_guardado)

    try:
        # Click real para que Angular ejecute ng-click="sendSale()".
        guardado_iniciado[0] = True
        page.click("#button-save")
        print("Clic realizado en GUARDAR final (#button-save).")
        print(
            "Esperando que Nova confirme y termine de generar las boletas; "
            "Chrome permanecerá abierto."
        )
        esperar_confirmacion_y_respuesta_guardado(page, respuestas_guardado)
    finally:
        try:
            page.remove_listener("response", registrar_respuesta_guardado)
        except Exception:
            pass

    print("Guardado final respondido. Ahora se comprobarán los galones en Nova.")


def generar_en_nova(fecha, faltante_g90, faltante_b5):
    productos = []

    if faltante_g90 > 0:
        productos.append(("gasolina", faltante_g90))
    if faltante_b5 > 0:
        productos.append(("petroleo", faltante_b5))

    if not productos:
        return

    sync_playwright = cargar_playwright()
    playwright = None
    context = None

    try:
        playwright = sync_playwright().start()
        context, page = abrir_navegador(playwright)
        asegurar_login(page)
        segundos_generacion = calcular_segundos_generacion(
            faltante_g90,
            faltante_b5,
        )
        llenar_datos_base_generador(
            page,
            fecha,
            segundos_generacion,
        )

        tipo_1, cantidad_1 = productos[0]
        generar_primer_producto(page, tipo_1, cantidad_1)

        if len(productos) == 2:
            tipo_2, cantidad_2 = productos[1]
            agregar_segundo_producto(page, tipo_2, cantidad_2)

        alternar_si_corresponde(page, len(productos))
        guardar_resumen_modal(
            page,
            esperado_g90=faltante_g90,
            esperado_b5=faltante_b5,
        )

    finally:
        try:
            if context is not None:
                context.close()
        except Exception:
            pass

        try:
            if playwright is not None:
                playwright.stop()
        except Exception:
            pass


def esperar_reflejo_en_nova(
    sesion,
    fecha,
    cantidades_antes,
    faltantes_generados,
):
    """
    Da tiempo a Nova para reflejar el guardado. No vuelve a generar el mismo
    faltante mientras la API siga mostrando exactamente los valores anteriores.
    Eso evita duplicar boletas por una actualización lenta del servidor.
    """

    pausas = (PAUSA_DESPUES_DE_GUARDAR, 10, 20, 30)
    ultima_lectura = cantidades_antes

    for numero, segundos in enumerate(pausas, start=1):
        print(
            "Esperando %d segundos antes de comprobar el guardado (%d/%d)..."
            % (segundos, numero, len(pausas))
        )
        time.sleep(segundos)
        ultima_lectura = consultar_hasta_coincidir(sesion, fecha)

        if cantidades_aumentaron(
            cantidades_antes,
            ultima_lectura,
            faltantes_generados,
        ):
            return ultima_lectura

    raise ErrorGeneracionNova(
        "Nova no reflejó ningún aumento después del guardado. El proceso se "
        "detuvo sin repetir la misma generación para evitar boletas duplicadas."
    )


def ejecutar_boleteo(
    fecha,
    total_g90,
    total_b5,
    tolerancia,
    solo_verificar=False,
):
    totales = {"G90": total_g90, "B5": total_b5}
    sesion = crear_sesion(obtener_cookie_sesion())

    print("============================================================")
    print(" CIERRE Y BOLETEO AUTOMATICO NOVA")
    print("============================================================")
    print("VERSION SCRIPT:        %s" % VERSION_SCRIPT)
    print("Fecha operativa: %s" % fecha)
    print("Galones del cierre G90: %s" % total_g90)
    print("Galones del cierre B5:  %s" % total_b5)
    print("Tolerancia:             %s galones" % tolerancia)

    for ciclo in range(1, MAXIMO_CICLOS_GENERACION + 1):
        print()
        print("============================================================")
        print(" CICLO DE BOLETEO N. %d" % ciclo)
        print("============================================================")
        print("1. Verificando galones existentes en Nova...")

        actuales = consultar_hasta_coincidir(sesion, fecha)
        mostrar_comparacion(totales, actuales, tolerancia)
        faltantes = calcular_faltantes(totales, actuales, tolerancia)

        if faltantes["G90"] == 0 and faltantes["B5"] == 0:
            print()
            print("BOLETEADO CORRECTAMENTE")
            print("La comparación final quedó dentro de la tolerancia.")
            print(
                "RESULTADO_FINAL|OK|G90=%s|B5=%s"
                % (actuales["G90"], actuales["B5"])
            )
            return actuales

        print()
        print("2. Galones faltantes detectados:")
        print("   G90 faltante: %s" % faltantes["G90"])
        print("   B5 faltante:  %s" % faltantes["B5"])

        if solo_verificar:
            raise ErrorGeneracionNova(
                "MODO SOLO VERIFICAR: existen galones faltantes y no se "
                "generó ninguna boleta."
            )

        print("3. Generando únicamente los galones faltantes...")
        try:
            generar_en_nova(
                fecha=fecha,
                faltante_g90=faltantes["G90"],
                faltante_b5=faltantes["B5"],
            )
        except Exception as exc:
            print("El generador informó un error: %s" % exc)
            print("Se comprobará Nova antes de declarar el proceso fallido.")
            time.sleep(PAUSA_DESPUES_DE_GUARDAR)
            posteriores = consultar_hasta_coincidir(sesion, fecha)
            if cantidades_aumentaron(actuales, posteriores, faltantes):
                print("Nova sí registró nuevos galones; continúa la validación.")
            else:
                raise ErrorGeneracionNova(
                    "Falló el generador y Nova no mostró nuevos galones: %s"
                    % exc
                ) from exc
        else:
            print("4. Esperando y comprobando lo realmente registrado...")
            posteriores = esperar_reflejo_en_nova(
                sesion,
                fecha,
                actuales,
                faltantes,
            )

        mostrar_comparacion(totales, posteriores, tolerancia)
        restantes = calcular_faltantes(totales, posteriores, tolerancia)

        if restantes["G90"] == 0 and restantes["B5"] == 0:
            print()
            print("============================================================")
            print(" BOLETEADO CORRECTAMENTE")
            print(" VERIFICACION FINAL DE GALONES APROBADA")
            print("============================================================")
            print(
                "RESULTADO_FINAL|OK|G90=%s|B5=%s"
                % (posteriores["G90"], posteriores["B5"])
            )
            return posteriores

        print("Aún existe un faltante real; se calculará solo el restante.")

    raise ErrorGeneracionNova(
        "Se alcanzó el máximo de %d ciclos sin lograr la coincidencia final."
        % MAXIMO_CICLOS_GENERACION
    )


def mostrar_resultados(resultados):
    print()
    print("------------------------------------------------------------")

    for producto in PRODUCTOS:
        codigo = producto["codigo"]
        quantity = resultados[codigo]
        print("%s parameters.quantity: %s" % (codigo, quantity))
        print(
            "%s galones (3 decimales): %s"
            % (codigo, quantity.quantize(TRES_DECIMALES, rounding=ROUND_HALF_UP))
        )

    print("------------------------------------------------------------")


def ejecutar(argumentos=None):
    parser = argparse.ArgumentParser(
        description=(
            "Compara los galones del cierre con parameters.quantity de Nova "
            "y genera únicamente el faltante."
        )
    )
    parser.add_argument(
        "--version",
        action="version",
        version=VERSION_SCRIPT,
    )
    parser.add_argument(
        "--fecha",
        required=True,
        help="Fecha operativa DD/MM/AAAA o AAAA-MM-DD.",
    )
    parser.add_argument(
        "--g90",
        required=True,
        help="Galones G90 acumulados del cierre.",
    )
    parser.add_argument(
        "--b5",
        required=True,
        help="Galones B5 acumulados del cierre.",
    )
    parser.add_argument(
        "--tolerancia",
        default=str(TOLERANCIA_OPERATIVA_PREDETERMINADA),
        help="Diferencia aceptable en galones. Predeterminado: 2.000.",
    )
    parser.add_argument(
        "--solo-verificar",
        action="store_true",
        help="Consulta y compara, pero nunca genera boletas.",
    )
    opciones = parser.parse_args(argumentos)

    fecha = normalizar_fecha(opciones.fecha)
    total_g90 = convertir_galones_entrada(opciones.g90, "--g90")
    total_b5 = convertir_galones_entrada(opciones.b5, "--b5")
    tolerancia = convertir_galones_entrada(
        opciones.tolerancia,
        "--tolerancia",
    )

    return ejecutar_boleteo(
        fecha=fecha,
        total_g90=total_g90,
        total_b5=total_b5,
        tolerancia=tolerancia,
        solo_verificar=opciones.solo_verificar,
    )


def detalle_en_una_linea(valor):
    """Evita perder el selector de Playwright al enviarlo de Python a Java."""

    return " | ".join(
        parte.strip()
        for parte in str(valor).replace("\r", "\n").split("\n")
        if parte.strip()
    )


def main():
    try:
        ejecutar()
        return 0
    except ErrorGalonesPorDemas as exc:
        print()
        print("============================================================")
        print(" ERROR: GALONES POR DEMAS")
        print(" %s" % exc)
        print("============================================================")
        print(
            "RESULTADO_FINAL|ERROR_GALONES_POR_DEMAS|%s"
            % detalle_en_una_linea(exc)
        )
        return 2
    except (ValueError, ErrorConsultaNova) as exc:
        print()
        print("============================================================")
        print(" CONSULTA NO VALIDA")
        print(" %s" % exc)
        print(" No se utilizaron estos datos como galonaje valido.")
        print("============================================================")
        print(
            "RESULTADO_FINAL|ERROR_CONSULTA|%s"
            % detalle_en_una_linea(exc)
        )
        return 3
    except ErrorGeneracionNova as exc:
        print()
        print("============================================================")
        print(" BOLETEO NO CONFIRMADO")
        print(" %s" % exc)
        print(" No se mostrará BOLETEADO CORRECTAMENTE.")
        print("============================================================")
        print(
            "RESULTADO_FINAL|ERROR_GENERACION|%s"
            % detalle_en_una_linea(exc)
        )
        return 4
    except Exception as exc:
        print()
        print("============================================================")
        print(" ERROR INESPERADO EN EL PROCESO")
        print(" %s" % exc)
        print("============================================================")
        traceback.print_exc()
        print(
            "RESULTADO_FINAL|ERROR_INESPERADO|%s"
            % detalle_en_una_linea(exc)
        )
        return 5
    except KeyboardInterrupt:
        print("\nProceso detenido por el usuario.")
        return 130


if __name__ == "__main__":
    sys.exit(main())