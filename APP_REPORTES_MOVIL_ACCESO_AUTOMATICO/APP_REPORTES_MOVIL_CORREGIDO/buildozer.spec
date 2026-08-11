[app]

title = Estaciones Lucia Reportes
package.name = reporteslucia
package.domain = com.estacioneslucia

source.dir = .
source.include_exts = py,png,jpg,jpeg,kv,atlas,json
source.include_patterns = estaciones-lucia-turnos-firebase-adminsdk-fbsvc-efa84eb95b.json
source.exclude_dirs = .git,.kivy,.buildozer,bin,__pycache__,tests

version = 1.0.0

requirements = python3==3.10.13,hostpython3==3.10.13,kivy==2.3.1,requests,certifi,google-auth,cryptography,pyasn1,pyasn1-modules

orientation = landscape
fullscreen = 1

android.permissions = INTERNET
android.api = 31
android.minapi = 24
android.ndk = 25b
android.ndk_api = 24
android.archs = arm64-v8a
android.accept_sdk_license = True
android.private_storage = True
# Configura python-for-android para omitir módulos problemáticos
android.features = 
p4a.bootstrap = sdl2
p4a.skip_update = False

# Agrega esto para omitir el módulo grp
android.excluded_modules = grp,spwd
p4a.bootstrap = sdl2

[buildozer]

log_level = 2
warn_on_root = 1
