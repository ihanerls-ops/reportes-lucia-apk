"""Widgets visuales reutilizables de la aplicacion de reportes."""

from __future__ import annotations

from kivy.graphics import Color, Line, Rectangle, RoundedRectangle
from kivy.metrics import dp
from kivy.properties import ListProperty, NumericProperty
from kivy.uix.boxlayout import BoxLayout
from kivy.uix.button import Button
from kivy.uix.label import Label
from kivy.uix.spinner import Spinner, SpinnerOption

from app import theme


def readable_label(
    text="",
    *,
    font_size=14,
    bold=False,
    color=None,
    halign="left",
    valign="middle",
    **kwargs,
):
    label = Label(
        text=str(text),
        font_size=dp(font_size),
        bold=bold,
        color=color or theme.TEXT,
        halign=halign,
        valign=valign,
        **kwargs,
    )

    def resize(widget, size):
        widget.text_size = (
            max(0, size[0] - dp(10)),
            max(0, size[1] - dp(4)),
        )

    label.bind(size=resize)
    return label


class RoundedPanel(BoxLayout):
    background_color = ListProperty(theme.SURFACE)
    border_color = ListProperty(theme.BORDER_SOFT)
    radius = NumericProperty(dp(9))
    border_width = NumericProperty(1)

    def __init__(self, **kwargs):
        super().__init__(**kwargs)
        with self.canvas.before:
            self._fill_color = Color(rgba=self.background_color)
            self._fill = RoundedRectangle(
                pos=self.pos,
                size=self.size,
                radius=[self.radius],
            )
        with self.canvas.after:
            self._line_color = Color(rgba=self.border_color)
            self._line = Line(
                rounded_rectangle=(
                    self.x,
                    self.y,
                    self.width,
                    self.height,
                    self.radius,
                ),
                width=self.border_width,
            )
        self.bind(
            pos=self._update_canvas,
            size=self._update_canvas,
            radius=self._update_canvas,
            border_width=self._update_canvas,
            background_color=self._update_colors,
            border_color=self._update_colors,
        )

    def _update_canvas(self, *_args):
        self._fill.pos = self.pos
        self._fill.size = self.size
        self._fill.radius = [self.radius]
        self._line.rounded_rectangle = (
            self.x,
            self.y,
            self.width,
            self.height,
            self.radius,
        )
        self._line.width = max(0.1, self.border_width)

    def _update_colors(self, *_args):
        self._fill_color.rgba = self.background_color
        self._line_color.rgba = (
            self.border_color if self.border_width > 0 else (0, 0, 0, 0)
        )


class ThemedButton(Button):
    fill_color = ListProperty(theme.NAVY)
    outline_color = ListProperty(theme.NAVY_DARK)
    radius = NumericProperty(dp(8))

    def __init__(self, **kwargs):
        kwargs.setdefault("background_normal", "")
        kwargs.setdefault("background_down", "")
        kwargs.setdefault("background_color", (0, 0, 0, 0))
        kwargs.setdefault("color", theme.SURFACE)
        kwargs.setdefault("font_size", dp(16))
        kwargs.setdefault("bold", True)
        kwargs.setdefault("halign", "center")
        kwargs.setdefault("valign", "middle")
        super().__init__(**kwargs)
        with self.canvas.before:
            self._fill_color_instruction = Color(rgba=self.fill_color)
            self._fill = RoundedRectangle(
                pos=self.pos,
                size=self.size,
                radius=[self.radius],
            )
        with self.canvas.after:
            self._outline_color_instruction = Color(rgba=self.outline_color)
            self._outline = Line(
                rounded_rectangle=(
                    self.x,
                    self.y,
                    self.width,
                    self.height,
                    self.radius,
                ),
                width=1,
            )
        self.bind(
            pos=self._update_canvas,
            size=self._update_canvas,
            radius=self._update_canvas,
            fill_color=self._update_fill,
            outline_color=self._update_outline,
            state=self._update_fill,
        )
        self.bind(
            size=lambda widget, size: setattr(
                widget,
                "text_size",
                (max(0, size[0] - dp(18)), max(0, size[1] - dp(8))),
            )
        )

    def _update_canvas(self, *_args):
        self._fill.pos = self.pos
        self._fill.size = self.size
        self._fill.radius = [self.radius]
        self._outline.rounded_rectangle = (
            self.x,
            self.y,
            self.width,
            self.height,
            self.radius,
        )

    def _update_fill(self, *_args):
        factor = 0.86 if self.state == "down" else 1.0
        self._fill_color_instruction.rgba = [
            self.fill_color[0] * factor,
            self.fill_color[1] * factor,
            self.fill_color[2] * factor,
            self.fill_color[3],
        ]

    def _update_outline(self, *_args):
        self._outline_color_instruction.rgba = self.outline_color


class SheetCell(Label):
    """Celda rectangular: replica la apariencia de la plantilla Java/Excel."""

    background_color = ListProperty(theme.SURFACE)
    border_color = ListProperty(theme.BORDER)
    border_width = NumericProperty(0.75)

    def __init__(self, **kwargs):
        kwargs.setdefault("font_size", dp(11.5))
        kwargs.setdefault("color", theme.TEXT)
        kwargs.setdefault("halign", "center")
        kwargs.setdefault("valign", "middle")
        super().__init__(**kwargs)
        with self.canvas.before:
            self._fill_color = Color(rgba=self.background_color)
            self._fill = Rectangle(pos=self.pos, size=self.size)
        with self.canvas.after:
            self._line_color = Color(rgba=self.border_color)
            self._line = Line(
                rectangle=(self.x, self.y, self.width, self.height),
                width=self.border_width,
            )
        self.bind(
            pos=self._update_canvas,
            size=self._update_canvas,
            background_color=self._update_colors,
            border_color=self._update_colors,
            border_width=self._update_canvas,
        )

    def _update_canvas(self, *_args):
        self._fill.pos = self.pos
        self._fill.size = self.size
        self._line.rectangle = (self.x, self.y, self.width, self.height)
        self._line.width = self.border_width
        self.text_size = (max(0, self.width - dp(6)), max(0, self.height - dp(2)))

    def _update_colors(self, *_args):
        self._fill_color.rgba = self.background_color
        self._line_color.rgba = self.border_color


class LargeSpinnerOption(SpinnerOption):
    def __init__(self, **kwargs):
        kwargs.setdefault("height", dp(48))
        kwargs.setdefault("font_size", dp(15))
        kwargs.setdefault("background_normal", "")
        kwargs.setdefault("background_color", theme.SURFACE)
        kwargs.setdefault("color", theme.TEXT)
        super().__init__(**kwargs)


class DataSpinner(Spinner):
    def __init__(self, **kwargs):
        kwargs.setdefault("option_cls", LargeSpinnerOption)
        kwargs.setdefault("font_size", dp(15))
        kwargs.setdefault("bold", True)
        kwargs.setdefault("background_normal", "")
        kwargs.setdefault("background_color", theme.SURFACE)
        kwargs.setdefault("color", theme.TEXT)
        super().__init__(**kwargs)


def cell_row(items, *, height=25, spacing=0):
    """Crea una fila con anchos relativos.

    Cada item es un diccionario compatible con SheetCell y puede incluir
    ``weight`` para controlar el ancho.
    """

    row = BoxLayout(
        orientation="horizontal",
        size_hint_y=None,
        height=dp(height),
        spacing=dp(spacing),
    )
    for item in items:
        options = dict(item)
        weight = options.pop("weight", 1)
        options.setdefault("text", "")
        cell = SheetCell(size_hint_x=weight, **options)
        row.add_widget(cell)
    return row


def paint_background(widget, color):
    """Fondo rectangular sencillo para TextInput y otros controles."""

    with widget.canvas.before:
        instruction_color = Color(rgba=color)
        rectangle = RoundedRectangle(pos=widget.pos, size=widget.size, radius=[dp(7)])

    def update(*_args):
        instruction_color.rgba = color
        rectangle.pos = widget.pos
        rectangle.size = widget.size

    widget.bind(pos=update, size=update)
    return widget
