"""Punto de entrada de Estaciones Lucia - Reportes Android."""

from __future__ import annotations

import os
from pathlib import Path


BASE_DIR = Path(__file__).resolve().parent
os.environ.setdefault("KIVY_HOME", str(BASE_DIR / ".kivy"))

from kivy.config import Config


WINDOW_WIDTH = int(os.environ.get("APP_WIDTH", "915"))
WINDOW_HEIGHT = int(os.environ.get("APP_HEIGHT", "412"))
if WINDOW_HEIGHT > WINDOW_WIDTH:
    WINDOW_WIDTH, WINDOW_HEIGHT = WINDOW_HEIGHT, WINDOW_WIDTH

Config.set("graphics", "width", str(WINDOW_WIDTH))
Config.set("graphics", "height", str(WINDOW_HEIGHT))
Config.set("graphics", "resizable", "1")
Config.set("graphics", "minimum_width", "640")
Config.set("graphics", "minimum_height", "320")
Config.set("kivy", "exit_on_escape", "1")

from kivy.app import App
from kivy.clock import Clock
from kivy.core.window import Window
from kivy.utils import platform
from kivy.uix.screenmanager import NoTransition, ScreenManager

from app import theme
from app.repository import FirestoreRepository
from app.screens import GallonControlScreen, HomeScreen, ReportScreen


class ReportesMovilApp(App):
    title = "Estaciones Lucia - Reportes"

    def build(self):
        Window.clearcolor = theme.BACKGROUND
        Window.bind(on_resize=self._keep_landscape)
        self._force_android_landscape()

        self.repository = FirestoreRepository(
            BASE_DIR
            / "estaciones-lucia-turnos-firebase-adminsdk-fbsvc-efa84eb95b.json",
            Path(self.user_data_dir),
        )
        manager = ScreenManager(transition=NoTransition())
        manager.add_widget(HomeScreen(self.repository, name="inicio"))
        manager.add_widget(ReportScreen(self.repository, name="turnos"))
        manager.add_widget(GallonControlScreen(self.repository, name="galonajes"))
        manager.current = "inicio"
        return manager

    def on_start(self):
        requested = os.environ.get("APP_START_SCREEN", "").strip()
        if requested in self.root.screen_names:
            self.root.current = requested

    @staticmethod
    def _force_android_landscape():
        if platform != "android":
            return
        try:
            from jnius import autoclass

            activity = autoclass("org.kivy.android.PythonActivity").mActivity
            activity.setRequestedOrientation(0)
        except (ImportError, AttributeError):
            pass

    @staticmethod
    def _keep_landscape(_window, width, height):
        if platform == "android" or height <= width:
            return
        Clock.schedule_once(lambda *_args: setattr(Window, "size", (height, width)), 0)


if __name__ == "__main__":
    ReportesMovilApp().run()
