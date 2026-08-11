"""Pantallas Kivy: inicio directo, reporte plantilla y galonajes reales."""

from __future__ import annotations

import threading
from datetime import datetime

from kivy.app import App
from kivy.clock import Clock
from kivy.metrics import dp
from kivy.uix.boxlayout import BoxLayout
from kivy.uix.gridlayout import GridLayout
from kivy.uix.label import Label
from kivy.uix.screenmanager import Screen
from kivy.uix.scrollview import ScrollView
from kivy.uix.widget import Widget

from app import theme
from app.widgets import (
    DataSpinner,
    RoundedPanel,
    SheetCell,
    ThemedButton,
    cell_row,
    readable_label,
)


EM_DASH = "—"


def run_async(work, success, failure):
    def runner():
        try:
            result = work()
        except Exception as exc:  # La UI convierte el error en un mensaje visible.
            Clock.schedule_once(lambda _dt, error=exc: failure(error), 0)
            return
        Clock.schedule_once(lambda _dt: success(result), 0)

    threading.Thread(target=runner, daemon=True).start()


def display_date(iso_date: str) -> str:
    try:
        return datetime.strptime(iso_date, "%Y-%m-%d").strftime("%d/%m/%Y")
    except (TypeError, ValueError):
        return iso_date or EM_DASH


def quantity(value, decimals=3) -> str:
    if value is None or value == "":
        return ""
    if isinstance(value, str):
        return value
    result = f"{float(value):,.{decimals}f}"
    return result.rstrip("0").rstrip(".") if "." in result else result


def amount(value) -> str:
    if value is None or value == "":
        return ""
    if isinstance(value, str):
        return value
    return f"{float(value):,.2f}"


def page_root():
    return RoundedPanel(
        orientation="vertical",
        background_color=theme.BACKGROUND,
        border_color=theme.BACKGROUND,
        border_width=0,
        radius=0,
    )


def spacer(height=6):
    return Widget(size_hint_y=None, height=dp(height))


def app_header(title: str, back_callback, refresh_callback=None):
    bar = RoundedPanel(
        orientation="horizontal",
        size_hint_y=None,
        height=dp(48),
        padding=(dp(8), dp(5)),
        spacing=dp(8),
        background_color=theme.NAVY,
        border_color=theme.NAVY,
        border_width=0,
        radius=0,
    )
    back = ThemedButton(
        text="‹",
        size_hint_x=None,
        width=dp(48),
        font_size=dp(28),
        fill_color=theme.NAVY_DARK,
        outline_color=theme.BLUE_PALE,
    )
    back.bind(on_release=lambda *_args: back_callback())
    bar.add_widget(back)
    bar.add_widget(
        readable_label(
            title,
            font_size=20,
            bold=True,
            color=theme.SURFACE,
            halign="left",
        )
    )
    bar.add_widget(
        readable_label(
            "ESTACIONES LUCIA S.A.C.",
            font_size=12,
            bold=True,
            color=theme.BLUE_PALE,
            halign="right",
            size_hint_x=0.65,
        )
    )
    if refresh_callback:
        refresh = ThemedButton(
            text="ACTUALIZAR",
            size_hint_x=None,
            width=dp(112),
            font_size=dp(13),
            fill_color=theme.GREEN_DARK,
            outline_color=theme.GREEN_PALE,
        )
        refresh.bind(on_release=lambda *_args: refresh_callback())
        bar.add_widget(refresh)
    return bar


class HomeScreen(Screen):
    def __init__(self, repository, **kwargs):
        super().__init__(**kwargs)
        self.repository = repository
        self._initial_load_started = False
        root = page_root()
        root.padding = (dp(26), dp(18))
        root.spacing = dp(12)

        top = BoxLayout(orientation="horizontal", size_hint_y=None, height=dp(72))
        top.add_widget(
            readable_label(
                "ESTACIONES LUCIA S.A.C.\nREPORTES",
                font_size=25,
                bold=True,
                color=theme.NAVY,
                halign="left",
            )
        )
        self.connection = readable_label(
            "",
            font_size=13,
            bold=True,
            color=theme.GREEN_DARK,
            halign="right",
        )
        top.add_widget(self.connection)
        logout = ThemedButton(
            text="CERRAR APP",
            size_hint_x=None,
            width=dp(112),
            font_size=dp(13),
            fill_color=theme.GRAY,
            outline_color=theme.BORDER_SOFT,
            color=theme.TEXT,
        )
        logout.bind(on_release=lambda *_args: self._close_app())
        top.add_widget(logout)
        root.add_widget(top)

        actions = BoxLayout(orientation="horizontal", spacing=dp(18))
        turns = ThemedButton(
            text="REPORTE DE TURNOS\nVer plantilla completa",
            font_size=dp(21),
            fill_color=theme.GREEN_PALE,
            outline_color=theme.GREEN_DARK,
            color=theme.NAVY,
        )
        turns.bind(on_release=lambda *_args: setattr(self.manager, "current", "turnos"))
        gallons = ThemedButton(
            text="CONTROL DE GALONAJES\nHistorial de mediciones del tanque",
            font_size=dp(21),
            fill_color=theme.ORANGE_SOFT,
            outline_color=theme.ORANGE,
            color=theme.NAVY,
        )
        gallons.bind(on_release=lambda *_args: setattr(self.manager, "current", "galonajes"))
        actions.add_widget(turns)
        actions.add_widget(gallons)
        root.add_widget(actions)

        bottom = BoxLayout(orientation="horizontal", size_hint_y=None, height=dp(46))
        self.summary = readable_label(
            "",
            font_size=14,
            color=theme.MUTED,
            halign="left",
        )
        refresh = ThemedButton(
            text="ACTUALIZAR AHORA",
            size_hint_x=None,
            width=dp(190),
            fill_color=theme.NAVY,
            outline_color=theme.NAVY_DARK,
            font_size=dp(14),
        )
        refresh.bind(on_release=lambda *_args: self._refresh(refresh))
        bottom.add_widget(self.summary)
        bottom.add_widget(refresh)
        root.add_widget(bottom)
        self.add_widget(root)

    def on_pre_enter(self, *_args):
        self.update_status()
        if self._initial_load_started:
            return
        self._initial_load_started = True
        if not self.repository.is_configured:
            self.connection.text = self.repository.configuration_error
            self.connection.color = theme.RED
            return
        self.connection.text = "CONECTANDO DIRECTAMENTE CON FIRESTORE..."
        self.connection.color = theme.NAVY
        run_async(
            self.repository.refresh,
            self._initial_load_success,
            self._initial_load_failure,
        )

    def _initial_load_success(self, _result):
        self.connection.color = theme.GREEN_DARK
        self.update_status()

    def _initial_load_failure(self, error):
        if self.repository.has_cached_data:
            self.update_status()
            self.connection.text += "\nSIN INTERNET · USANDO COPIA LOCAL"
            self.connection.color = theme.AMBER
            return
        self.connection.text = str(error)
        self.connection.color = theme.RED

    def update_status(self):
        updated = (
            self.repository.last_updated.strftime("%d/%m/%Y %H:%M")
            if self.repository.last_updated
            else "SIN ACTUALIZAR"
        )
        origin = "COPIA LOCAL" if self.repository.from_cache else "FIRESTORE"
        self.connection.text = f"CONECTADO · {origin}\nULTIMA ACTUALIZACION: {updated}"
        self.summary.text = (
            f"{len(self.repository.report_dates())} FECHAS CON TURNOS   ·   "
            f"{len(self.repository.galonajes())} MEDICIONES DE GALONAJE"
        )

    def _refresh(self, button):
        button.disabled = True
        button.text = "ACTUALIZANDO..."

        def success(_result):
            button.disabled = False
            button.text = "ACTUALIZAR AHORA"
            self.update_status()

        def failure(error):
            button.disabled = False
            button.text = "REINTENTAR"
            self.connection.text = str(error)
            self.connection.color = theme.RED

        run_async(self.repository.refresh, success, failure)

    @staticmethod
    def _close_app():
        """Cierra la aplicacion sin borrar la sesion recordada."""

        App.get_running_app().stop()


class ReportScreen(Screen):
    def __init__(self, repository, **kwargs):
        super().__init__(**kwargs)
        self.repository = repository
        self._updating = False
        self._date_map = {}
        self._view_map: dict[str, dict] = {}

        root = page_root()
        root.add_widget(app_header("REPORTE DE TURNOS", self._go_home, self._refresh))
        root.add_widget(self._build_filters())

        self.report_scroll = ScrollView(
            do_scroll_x=False,
            do_scroll_y=True,
            bar_width=dp(8),
            scroll_type=["bars", "content"],
        )
        self.sheet_host = GridLayout(
            cols=1,
            size_hint_y=None,
            padding=(dp(7), dp(7), dp(12), dp(10)),
        )
        self.sheet_host.bind(minimum_height=self.sheet_host.setter("height"))
        self.report_scroll.add_widget(self.sheet_host)
        root.add_widget(self.report_scroll)
        self.add_widget(root)

    def _build_filters(self):
        bar = RoundedPanel(
            orientation="horizontal",
            size_hint_y=None,
            height=dp(56),
            padding=(dp(10), dp(6)),
            spacing=dp(7),
            background_color=theme.BLUE_PALE,
            border_color=theme.BORDER_SOFT,
            radius=0,
        )
        bar.add_widget(readable_label("FECHA", font_size=13, bold=True, color=theme.NAVY, halign="right", size_hint_x=None, width=dp(52)))
        self.date_spinner = DataSpinner(size_hint_x=None, width=dp(145))
        self.date_spinner.bind(text=lambda *_args: self._date_changed())
        bar.add_widget(self.date_spinner)
        bar.add_widget(readable_label("TURNO", font_size=13, bold=True, color=theme.NAVY, halign="right", size_hint_x=None, width=dp(58)))
        self.turn_spinner = DataSpinner(size_hint_x=None, width=dp(125))
        self.turn_spinner.bind(text=lambda *_args: self._turn_changed())
        bar.add_widget(self.turn_spinner)
        bar.add_widget(readable_label("VISTA", font_size=13, bold=True, color=theme.NAVY, halign="right", size_hint_x=None, width=dp(52)))
        self.view_spinner = DataSpinner(size_hint_x=None, width=dp(190))
        self.view_spinner.bind(text=lambda *_args: self._show_selected_view())
        bar.add_widget(self.view_spinner)
        self.boleteo_badge = RoundedPanel(
            orientation="horizontal",
            size_hint_x=None,
            width=dp(178),
            padding=(dp(8), dp(2)),
            background_color=theme.GRAY_PALE,
            border_color=theme.BORDER_SOFT,
        )
        self.boleteo_label = readable_label("SIN DATOS", font_size=13, bold=True, color=theme.MUTED, halign="center")
        self.boleteo_badge.add_widget(self.boleteo_label)
        bar.add_widget(self.boleteo_badge)
        return bar

    def on_pre_enter(self, *_args):
        self._populate_dates()

    def _go_home(self):
        self.manager.current = "inicio"

    def _refresh(self):
        self.boleteo_label.text = "ACTUALIZANDO..."
        run_async(self.repository.refresh, lambda _result: self._populate_dates(), self._show_error)

    def _show_error(self, error):
        self.boleteo_label.text = "ERROR DE CONEXION"
        self.boleteo_label.color = theme.RED
        self.boleteo_badge.background_color = theme.RED_PALE
        self.sheet_host.clear_widgets()
        self.sheet_host.add_widget(self._message_panel(str(error)))

    def _populate_dates(self):
        dates = self.repository.report_dates()
        self._updating = True
        displayed = [display_date(value) for value in dates]
        self._date_map = dict(zip(displayed, dates))
        previous = self.date_spinner.text
        self.date_spinner.values = displayed
        self.date_spinner.text = previous if previous in displayed else (displayed[0] if displayed else "SIN DATOS")
        self._updating = False
        self._date_changed()

    def _date_changed(self):
        if self._updating:
            return
        date = self._date_map.get(self.date_spinner.text, "")
        turns = self.repository.report_turns(date) if date else []
        self._updating = True
        previous = self.turn_spinner.text
        self.turn_spinner.values = turns
        self.turn_spinner.text = previous if previous in turns else (turns[0] if turns else "SIN TURNO")
        self._updating = False
        self._turn_changed()

    def _turn_changed(self):
        if self._updating:
            return
        date = self._date_map.get(self.date_spinner.text, "")
        turn = self.turn_spinner.text
        records = self.repository.reports(date, turn) if date else []
        consolidated = self.repository.consolidate(records)
        self._view_map = {}
        labels = []
        if consolidated:
            label = f"CONSOLIDADO ({len(records)} CORTE{'S' if len(records) != 1 else ''})"
            labels.append(label)
            self._view_map[label] = consolidated
        for record in reversed(records):
            label = f"CORTE {record['corte_numero']} · {record.get('hora_corte') or EM_DASH}"
            labels.append(label)
            self._view_map[label] = record
        self._updating = True
        self.view_spinner.values = labels
        self.view_spinner.text = labels[0] if labels else "SIN REGISTROS"
        self._updating = False
        self._show_selected_view()

    def _show_selected_view(self):
        if self._updating:
            return
        report = self._view_map.get(self.view_spinner.text)
        self.sheet_host.clear_widgets()
        if not report:
            self._set_boleteo("NO APLICA")
            self.sheet_host.add_widget(self._message_panel("NO HAY DATOS PARA ESE TURNO."))
            return
        self._set_boleteo(report.get("boleteo", {}).get("estado", "PENDIENTE"))
        self.sheet_host.add_widget(self._build_report_sheet(report))
        self.report_scroll.scroll_y = 1

    def _set_boleteo(self, state):
        foreground, background = theme.STATUS_COLORS.get(state, (theme.MUTED, theme.GRAY_PALE))
        self.boleteo_label.text = state
        self.boleteo_label.color = foreground
        self.boleteo_badge.background_color = background
        self.boleteo_badge.border_color = foreground

    @staticmethod
    def _message_panel(message):
        panel = RoundedPanel(size_hint_y=None, height=dp(120), padding=dp(14), background_color=theme.SURFACE)
        panel.add_widget(readable_label(message, font_size=17, bold=True, color=theme.RED, halign="center"))
        return panel

    def _build_report_sheet(self, report):
        sheet = RoundedPanel(
            orientation="vertical",
            size_hint_y=None,
            height=dp(800),
            padding=dp(3),
            spacing=0,
            background_color=theme.SURFACE,
            border_color=theme.BORDER,
            radius=0,
        )
        general = report.get("datos_generales", {})
        sheet.add_widget(cell_row([
            _cell("FECHA", 1.0, theme.GREEN_PALE, bold=True),
            _cell("NOMBRE", 1.65, theme.GRAY_PALE, bold=True),
            _cell("G90", 0.68, theme.GREEN_PALE, bold=True),
            _cell("B-5", 0.68, theme.GREEN_PALE, bold=True),
            _cell("TURNO", 2.45, theme.GREEN_PALE, bold=True),
        ], height=25))
        sheet.add_widget(cell_row([
            _cell(display_date(report.get("fecha", "")), 1.0, theme.CELL, bold=True, font=13),
            _cell(general.get("responsable") or EM_DASH, 1.65, theme.CELL, bold=True, font=13),
            _cell(amount(general.get("precio_g90")), 0.68, theme.CELL, bold=True, font=13),
            _cell(amount(general.get("precio_b5")), 0.68, theme.CELL, bold=True, font=13),
            _cell(report.get("turno") or EM_DASH, 2.45, theme.CELL, bold=True, font=13),
        ], height=28))
        sheet.add_widget(spacer(6))

        upper = BoxLayout(orientation="horizontal", size_hint_y=None, height=dp(292), spacing=dp(3))
        upper.add_widget(self._meters_and_lubricants(report))
        upper.add_widget(self._payments_and_debts(report))
        sheet.add_widget(upper)
        sheet.add_widget(spacer(6))

        lower = BoxLayout(orientation="horizontal", size_hint_y=None, height=dp(438), spacing=dp(3))
        lower.add_widget(self._sales_and_observations(report))
        lower.add_widget(self._adjustments_and_kristalina(report))
        sheet.add_widget(lower)
        return sheet

    def _meters_and_lubricants(self, report):
        container = BoxLayout(orientation="vertical", size_hint_x=1.62, spacing=dp(3))
        rows = {row["codigo"]: row for row in report.get("horometros", [])}
        first_codes = ("BLOQUE1_G90", "BLOQUE2_PETROLEO_S1_L1", "BLOQUE3_PETROLEO_S1_L2", "BLOQUE4_G90")
        container.add_widget(cell_row([
            _fuel_title(rows.get(code, {}).get("titulo", EM_DASH), rows.get(code, {}).get("combustible"))
            for code in first_codes
        ], height=24))
        for key in ("inicio", "final", "galones"):
            container.add_widget(cell_row([
                _cell(quantity(rows.get(code, {}).get(key)), 1, theme.CELL, bold=key == "galones", font=11.5)
                for code in first_codes
            ], height=25))
        container.add_widget(spacer(5))

        bottom = BoxLayout(orientation="horizontal", spacing=0)
        hoses = BoxLayout(orientation="vertical", size_hint_x=1)
        last_codes = ("BLOQUE5_G90_S2_L1", "BLOQUE6_PETROLEO_S2_L2")
        hoses.add_widget(cell_row([
            _fuel_title(rows.get(code, {}).get("titulo", EM_DASH), rows.get(code, {}).get("combustible"))
            for code in last_codes
        ], height=24))
        for key in ("inicio", "final", "galones"):
            hoses.add_widget(cell_row([
                _cell(quantity(rows.get(code, {}).get(key)), 1, theme.CELL, bold=key == "galones", font=11.5)
                for code in last_codes
            ], height=24))
        totals = report.get("totales_galones", {})
        hoses.add_widget(cell_row([
            _cell("GALONES TOTAL G90", 1, theme.GREEN_PALE, bold=True, font=10.5),
            _cell(quantity(totals.get("g90")), 1, theme.YELLOW, bold=True, font=13),
        ], height=24))
        hoses.add_widget(cell_row([
            _cell("GALONES TOTAL B-5", 1, theme.ORANGE_PALE, bold=True, font=10.5),
            _cell(quantity(totals.get("b5")), 1, theme.YELLOW, bold=True, font=13),
        ], height=24))

        lubes = BoxLayout(orientation="vertical", size_hint_x=1)
        lubes.add_widget(cell_row([_cell("LUBRICANTES", 1, theme.PURPLE, bold=True, color=theme.SURFACE, font=12)], height=24))
        lubes.add_widget(cell_row([
            _cell("PRODUCTO", 1.15, theme.LAVENDER, bold=True, font=9.5),
            _cell("VEND.", 0.8, theme.LAVENDER, bold=True, font=9.5),
            _cell("QUEDAN", 0.9, theme.LAVENDER, bold=True, font=9.5),
            _cell("INGR.", 0.8, theme.LAVENDER, bold=True, font=9.5),
            _cell("TOTAL S/.", 0.95, theme.LAVENDER, bold=True, font=9.5),
        ], height=22))
        lubricant_map = {item["producto"]: item for item in report.get("lubricantes", [])}
        for product in ("STIHL", "MOBIL", "HUSQVARNA", "SHELL"):
            item = lubricant_map.get(product, {})
            lubes.add_widget(cell_row([
                _cell(product, 1.15, theme.CELL, bold=True, halign="left", font=9.5),
                _cell(quantity(item.get("vendido"), 0), 0.8, theme.CELL, font=10),
                _cell(quantity(item.get("quedan"), 0), 0.9, theme.CELL, font=10),
                _cell(quantity(item.get("ingresos"), 0), 0.8, theme.CELL, font=10),
                _cell(amount(item.get("total")), 0.95, theme.CELL, font=10),
            ], height=24))
        lubes.add_widget(cell_row([
            _cell("TOTAL LUBRICANTES", 3.65, theme.GRAY, bold=True, font=10),
            _cell(amount(report.get("total_lubricantes")), 0.95, theme.YELLOW, bold=True, font=12),
        ], height=24))
        bottom.add_widget(hoses)
        bottom.add_widget(lubes)
        container.add_widget(bottom)
        return container

    def _payments_and_debts(self, report):
        container = BoxLayout(orientation="vertical", size_hint_x=1, spacing=0)
        payments = report.get("pagos", {})
        container.add_widget(cell_row([
            _cell("YAPE / TRANSFERENCIA", 1, theme.BLUE, bold=True, color=theme.SURFACE, font=11),
            _cell("EFECTIVO ENTREGADO", 1, theme.PURPLE, bold=True, color=theme.SURFACE, font=11),
        ], height=24))
        container.add_widget(cell_row([
            _cell(amount(payments.get("yape_transferencia")), 1, theme.LIME, bold=True, font=13),
            _cell(amount(payments.get("efectivo_entregado")), 1, theme.LIME, bold=True, font=13),
        ], height=28))
        container.add_widget(cell_row([
            _cell("PAGOS DE CLIENTES", 1, theme.GRAY_PALE, bold=True, font=10.5),
            _cell("CLIENTES QUE DEBEN", 1, theme.GRAY_PALE, bold=True, font=10.5),
        ], height=24))
        container.add_widget(cell_row([
            _cell("NOMBRE", 1.45, theme.CELL, bold=True, color=theme.BLUE, font=9.5),
            _cell("MONTO", 0.55, theme.CELL, bold=True, color=theme.BLUE, font=9.5),
            _cell("NOMBRE", 1.45, theme.CELL, bold=True, color=theme.BLUE, font=9.5),
            _cell("MONTO", 0.55, theme.CELL, bold=True, color=theme.BLUE, font=9.5),
        ], height=22))
        client_payments = payments.get("clientes_pagos", [])
        client_debts = payments.get("clientes_deben", [])
        for index in range(6):
            paid = client_payments[index] if index < len(client_payments) else {}
            debt = client_debts[index] if index < len(client_debts) else {}
            container.add_widget(cell_row([
                _cell(paid.get("nombre", ""), 1.45, theme.CELL, halign="left", font=9.5),
                _cell(amount(paid.get("monto")), 0.55, theme.CELL, font=10),
                _cell(debt.get("nombre", ""), 1.45, theme.CELL, halign="left", font=9.5),
                _cell(amount(debt.get("monto")), 0.55, theme.CELL, font=10),
            ], height=24))
        container.add_widget(cell_row([
            _cell("TOTAL", 1.45, theme.GRAY_PALE, bold=True, font=10),
            _cell(amount(payments.get("pagos_total")), 0.55, theme.LIME, bold=True, font=11),
            _cell("TOTAL", 1.45, theme.GRAY_PALE, bold=True, font=10),
            _cell(amount(payments.get("deudas_total")), 0.55, theme.LIME, bold=True, font=11),
        ], height=25))
        return container

    def _sales_and_observations(self, report):
        container = BoxLayout(orientation="vertical", size_hint_x=1.62, spacing=dp(4))
        sales = BoxLayout(orientation="vertical", size_hint_y=None, height=dp(336))
        sales.add_widget(cell_row([_cell("VENTA DE COMBUSTIBLES", 1, theme.NAVY, bold=True, color=theme.SURFACE, font=13)], height=24))
        sales.add_widget(cell_row([
            _cell("GASOLINA G90", 1, theme.GREEN, bold=True, font=11),
            _cell("PETROLEO B-5", 1, theme.ORANGE_PALE, bold=True, font=11),
        ], height=24))
        sales.add_widget(cell_row([
            _cell("GALONES", 1, theme.CELL, bold=True, color=theme.PURPLE, font=10),
            _cell("PRECIO", 1, theme.CELL, bold=True, color=theme.RED, font=10),
            _cell("TOTAL", 1, theme.CELL, bold=True, color=theme.NAVY, font=10),
            _cell("GALONES", 1, theme.CELL, bold=True, color=theme.PURPLE, font=10),
            _cell("PRECIO", 1, theme.CELL, bold=True, color=theme.RED, font=10),
            _cell("TOTAL", 1, theme.CELL, bold=True, color=theme.NAVY, font=10),
        ], height=22))
        g90 = report.get("ventas", {}).get("g90", [])
        b5 = report.get("ventas", {}).get("b5", [])
        for index in range(9):
            left = g90[index] if index < len(g90) else {}
            right = b5[index] if index < len(b5) else {}
            sales.add_widget(cell_row([
                _cell(quantity(left.get("galones")), 1, theme.CELL, font=10),
                _cell(amount(left.get("precio")), 1, theme.CELL, font=10),
                _cell(amount(left.get("total")), 1, theme.CELL, bold=bool(left), font=10),
                _cell(quantity(right.get("galones")), 1, theme.CELL, font=10),
                _cell(amount(right.get("precio")), 1, theme.CELL, font=10),
                _cell(amount(right.get("total")), 1, theme.CELL, bold=bool(right), font=10),
            ], height=24))
        totals = report.get("totales_ventas", {})
        sales.add_widget(cell_row([
            _cell("SOLES G90", 1, theme.GREEN_PALE, bold=True, halign="left", font=9.5),
            _cell(amount(totals.get("g90")), 2, theme.YELLOW, bold=True, font=12),
            _cell("SOLES B-5", 1, theme.ORANGE_PALE, bold=True, halign="left", font=9.5),
            _cell(amount(totals.get("b5")), 2, theme.YELLOW, bold=True, font=12),
        ], height=24))
        sales.add_widget(cell_row([
            _cell("TOTAL GENERAL COMBUSTIBLES", 4, theme.GRAY, bold=True, font=11),
            _cell(amount(totals.get("general")), 2, theme.YELLOW, bold=True, font=13),
        ], height=25))
        container.add_widget(sales)

        observations = RoundedPanel(
            orientation="vertical",
            background_color=theme.GREEN_PALE,
            border_color=theme.BORDER,
            radius=0,
            padding=(dp(8), dp(3)),
        )
        observations.add_widget(readable_label(
            report.get("observaciones") or "SIN OBSERVACIONES.",
            font_size=11.5,
            color=theme.TEXT,
            valign="top",
        ))
        container.add_widget(observations)
        return container

    def _adjustments_and_kristalina(self, report):
        container = BoxLayout(orientation="vertical", size_hint_x=1, spacing=dp(3))
        adjustments = report.get("ajustes", {})
        adjustment_panel = BoxLayout(orientation="vertical", size_hint_y=None, height=dp(252))
        adjustment_panel.add_widget(cell_row([_cell("AJUSTES Y CIERRE", 1, theme.NAVY, bold=True, color=theme.SURFACE, font=12)], height=24))
        adjustment_panel.add_widget(cell_row([
            _cell("CONCEPTO", 1.08, theme.CELL, bold=True, font=10),
            _cell("SUMA (+)", 1, theme.GREEN_PALE, bold=True, font=10),
        ], height=23))
        adjustment_rows = (
            ("TOTAL SOLES", adjustments.get("total_combustibles")),
            ("PAGOS CLIENTES", adjustments.get("pagos_clientes")),
            ("YAPE / TRANSFERENCIA", adjustments.get("yape_transferencia")),
            ("EFECTIVO ENTREGADO", adjustments.get("efectivo_entregado")),
            ("CLIENTES QUE DEBEN", adjustments.get("clientes_deben")),
            ("LUBRICANTES", adjustments.get("lubricantes")),
        )
        for label, value in adjustment_rows:
            adjustment_panel.add_widget(cell_row([
                _cell(label, 1.08, theme.CELL, halign="left", font=9.5),
                _cell(amount(value), 1, theme.GRAY_PALE, bold=True, font=11),
            ], height=25))
        difference = adjustments.get("diferencia_texto") or "INCOMPLETO"
        difference_color = theme.RED if str(difference).startswith("FALTA") else (theme.GREEN_DARK if str(difference).startswith(("SOBRA", "CUADRA")) else theme.AMBER)
        adjustment_panel.add_widget(cell_row([
            _cell("AJUSTE / DIFERENCIA", 1.08, theme.CELL, bold=True, halign="left", font=9.5),
            _cell(difference, 1, theme.GRAY_PALE, bold=True, color=difference_color, font=11),
        ], height=27))
        adjustment_panel.add_widget(cell_row([
            _cell("TOTAL EN TURNO", 1.08, theme.GRAY, bold=True, font=11),
            _cell(amount(adjustments.get("total_turno")), 1, theme.YELLOW, bold=True, font=13),
        ], height=27))
        container.add_widget(adjustment_panel)

        kristalina = report.get("kristalina", {})
        kristalina_panel = BoxLayout(orientation="vertical")
        kristalina_panel.add_widget(cell_row([_cell("KRISTALINA", 1, theme.GRAY_PALE, bold=True, font=11)], height=24))
        kristalina_panel.add_widget(cell_row([
            _cell("DETALLE", 1.5, theme.CELL, bold=True, font=9.5),
            _cell("PAGO", 0.7, theme.CELL, bold=True, font=9.5),
            _cell("DEBE", 0.7, theme.CELL, bold=True, font=9.5),
        ], height=22))
        movements = kristalina.get("movimientos", [])
        for index in range(4):
            item = movements[index] if index < len(movements) else {}
            kristalina_panel.add_widget(cell_row([
                _cell(item.get("detalle", ""), 1.5, theme.CELL, halign="left", font=9.5),
                _cell(amount(item.get("pago")), 0.7, theme.CELL, font=10),
                _cell(amount(item.get("debe")), 0.7, theme.CELL, font=10),
            ], height=24))
        kristalina_panel.add_widget(cell_row([
            _cell("EFECTIVO ENTREGADO FINAL", 2.2, theme.GRAY, bold=True, font=10),
            _cell(amount(kristalina.get("efectivo_entregado_final")), 0.7, theme.YELLOW, bold=True, font=12),
        ], height=27))
        container.add_widget(kristalina_panel)
        return container


class GallonControlScreen(Screen):
    """Historial exclusivo de la coleccion Firestore ``galonajes``."""

    def __init__(self, repository, **kwargs):
        super().__init__(**kwargs)
        self.repository = repository
        self._updating = False
        self._date_map = {"TODAS": ""}
        root = page_root()
        root.add_widget(app_header("HISTORIAL DE MEDICIONES", self._go_home, self._refresh))
        root.add_widget(self._build_filters())

        content = RoundedPanel(
            orientation="vertical",
            padding=(dp(10), dp(7), dp(10), dp(9)),
            spacing=dp(5),
            background_color=theme.SURFACE,
            border_color=theme.BORDER,
            radius=0,
        )
        self.table_header = self._table_row(("FECHA", "HORA", "TURNO", "GASOLINA G90", "PETROLEO B-5"), header=True)
        content.add_widget(self.table_header)
        scroll = ScrollView(do_scroll_x=False, bar_width=dp(8), scroll_type=["bars", "content"])
        self.rows = GridLayout(cols=1, size_hint_y=None, spacing=0)
        self.rows.bind(minimum_height=self.rows.setter("height"))
        scroll.add_widget(self.rows)
        content.add_widget(scroll)
        root.add_widget(content)
        self.add_widget(root)

    def _build_filters(self):
        bar = RoundedPanel(
            orientation="horizontal",
            size_hint_y=None,
            height=dp(56),
            padding=(dp(10), dp(6)),
            spacing=dp(8),
            background_color=theme.BLUE_PALE,
            border_color=theme.BORDER_SOFT,
            radius=0,
        )
        bar.add_widget(readable_label("FECHA", font_size=13, bold=True, color=theme.NAVY, halign="right", size_hint_x=None, width=dp(52)))
        self.date_spinner = DataSpinner(text="TODAS", size_hint_x=None, width=dp(150))
        self.date_spinner.bind(text=lambda *_args: self.load_rows())
        bar.add_widget(self.date_spinner)
        bar.add_widget(readable_label("TURNO", font_size=13, bold=True, color=theme.NAVY, halign="right", size_hint_x=None, width=dp(58)))
        self.turn_spinner = DataSpinner(text="TODOS", values=("TODOS", "DIA", "NOCHE"), size_hint_x=None, width=dp(130))
        self.turn_spinner.bind(text=lambda *_args: self.load_rows())
        bar.add_widget(self.turn_spinner)
        self.count_label = readable_label("", font_size=14, bold=True, color=theme.NAVY, halign="center")
        bar.add_widget(self.count_label)
        self.gallon_status = readable_label("DATOS DE FIRESTORE", font_size=13, bold=True, color=theme.GREEN_DARK, halign="right")
        bar.add_widget(self.gallon_status)
        return bar

    def on_pre_enter(self, *_args):
        self._populate_dates()

    def _go_home(self):
        self.manager.current = "inicio"

    def _refresh(self):
        self.gallon_status.text = "ACTUALIZANDO..."
        self.gallon_status.color = theme.NAVY
        run_async(self.repository.refresh, lambda _result: self._populate_dates(), self._show_error)

    def _show_error(self, error):
        self.gallon_status.text = str(error)
        self.gallon_status.color = theme.RED

    def _populate_dates(self):
        dates = self.repository.galonaje_dates()
        displayed = [display_date(value) for value in dates]
        self._date_map = {"TODAS": ""}
        self._date_map.update(dict(zip(displayed, dates)))
        self._updating = True
        previous = self.date_spinner.text
        values = ["TODAS"] + displayed
        self.date_spinner.values = values
        self.date_spinner.text = previous if previous in values else "TODAS"
        self._updating = False
        self.gallon_status.text = "HISTORIAL CARGADO CORRECTAMENTE"
        self.gallon_status.color = theme.GREEN_DARK
        self.load_rows()

    def load_rows(self):
        if self._updating:
            return
        date = self._date_map.get(self.date_spinner.text, "")
        turn = self.turn_spinner.text or "TODOS"
        records = self.repository.galonajes(date, turn)
        self.rows.clear_widgets()
        self.count_label.text = f"{len(records)} REGISTROS"
        if not records:
            self.rows.add_widget(self._table_row(("SIN DATOS", "", "", "", ""), empty=True))
            return
        for index, item in enumerate(records):
            self.rows.add_widget(self._table_row((
                display_date(item.get("fecha", "")),
                item.get("hora") or EM_DASH,
                item.get("turno") or EM_DASH,
                quantity(item.get("g90"), 2) or EM_DASH,
                quantity(item.get("b5"), 2) or EM_DASH,
            ), latest=index == 0))

    @staticmethod
    def _table_row(values, header=False, latest=False, empty=False):
        height = 38 if header else 42
        row = BoxLayout(orientation="horizontal", size_hint_y=None, height=dp(height), spacing=0)
        weights = (1.25, 0.8, 1.0, 1.45, 1.45)
        backgrounds = (
            theme.BLUE_PALE,
            theme.BLUE_PALE,
            theme.BLUE_PALE,
            theme.GREEN_PALE,
            theme.ORANGE_SOFT,
        ) if header else (
            theme.GREEN_PALE if latest else theme.CELL,
            theme.GREEN_PALE if latest else theme.CELL,
            theme.GREEN_PALE if latest else theme.GRAY_PALE,
            theme.GREEN_PALE,
            theme.ORANGE_SOFT,
        )
        for value, weight, background in zip(values, weights, backgrounds):
            row.add_widget(SheetCell(
                text=str(value),
                size_hint_x=weight,
                background_color=background,
                color=theme.NAVY if header else theme.TEXT,
                bold=header or latest or weight > 1.3,
                font_size=dp(13 if header else 14),
                halign="center" if not empty else "left",
            ))
        return row


def _cell(text, weight, background, *, bold=False, color=None, font=11.5, halign="center"):
    return {
        "text": str(text if text is not None else ""),
        "weight": weight,
        "background_color": background,
        "bold": bold,
        "color": color or theme.TEXT,
        "font_size": dp(font),
        "halign": halign,
    }


def _fuel_title(text, fuel):
    if fuel == "G90":
        background = theme.GREEN
    else:
        background = theme.ORANGE
    return _cell(text, 1, background, bold=True, color=theme.SURFACE, font=10.5)
