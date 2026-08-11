"""Colores del sistema Java de Estaciones Lucia, adaptados a pantalla movil."""

from kivy.utils import get_color_from_hex


def color(value: str):
    return get_color_from_hex(value)


BACKGROUND = color("#F5F8FB")
SURFACE = color("#FFFFFF")
CELL = color("#F7F7F7")
TEXT = color("#17212B")
MUTED = color("#5B6875")
BORDER = color("#263746")
BORDER_SOFT = color("#9BAEBD")

NAVY = color("#1E456F")
NAVY_DARK = color("#173652")
BLUE = color("#355D98")
BLUE_PALE = color("#DFEAF5")

GREEN = color("#96B956")
GREEN_DARK = color("#5F8C48")
GREEN_PALE = color("#DCECD5")
LIME = color("#C3FF5B")

ORANGE = color("#C7560A")
ORANGE_PALE = color("#F6B184")
ORANGE_SOFT = color("#FDEADD")

PURPLE = color("#7333A0")
LAVENDER = color("#E4DCEF")
YELLOW = color("#FFF200")
YELLOW_SOFT = color("#FFF8B8")
GRAY = color("#E6E6E6")
GRAY_PALE = color("#F2F4F5")

RED = color("#C62828")
RED_PALE = color("#FBE0E0")
AMBER = color("#A96400")
AMBER_PALE = color("#FFF0CE")

STATUS_COLORS = {
    "BOLETEADO": (GREEN_DARK, GREEN_PALE),
    "PENDIENTE": (AMBER, AMBER_PALE),
    "ERROR DE BOLETEO": (RED, RED_PALE),
    "NO APLICA": (MUTED, GRAY_PALE),
}
