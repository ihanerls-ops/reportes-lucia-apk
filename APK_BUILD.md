# Como generar el APK

No se debe reiniciar la PC para estos pasos.

## Estado en esta PC

En Windows, el comando instalado de Buildozer no tiene el target `android`; solo
lista `ios`. Por eso este equipo no puede generar el APK localmente con
`buildozer android debug` tal como esta.

Tambien se verifico que WSL no esta instalado y que Docker/Gradle/JDK no estan
disponibles, asi que la opcion mas limpia sin reinicio es compilar en Linux por
GitHub Actions.

## Opcion recomendada: GitHub Actions

1. Sube esta carpeta completa a un repositorio de GitHub.
2. En GitHub, entra a `Actions`.
3. Abre el workflow `Build Kivy APK`.
4. Pulsa `Run workflow`.
5. Cuando termine, descarga el artefacto `reportes-lucia-debug-apk`.

El APK se genera desde:

```text
APP_REPORTES_MOVIL_ACCESO_AUTOMATICO/APP_REPORTES_MOVIL_CORREGIDO/bin/*.apk
```

## Opcion local futura

Para compilar localmente se necesita Linux, WSL o Docker con el target Android
de Buildozer disponible. Instalar WSL puede pedir reinicio dependiendo de la
configuracion de Windows, asi que no lo ejecute automaticamente.

En un entorno Linux listo:

```bash
cd APP_REPORTES_MOVIL_ACCESO_AUTOMATICO/APP_REPORTES_MOVIL_CORREGIDO
buildozer android debug
```

## Nota importante

El archivo de credenciales de Firebase esta incluido en `buildozer.spec`, por lo
que quedara dentro del APK. Eso funciona para la app, pero es sensible: cualquier
persona que tenga el APK podria extraer ese JSON. Para distribuir fuera de un
uso privado, conviene cambiar a un backend/API intermedio o reglas de acceso mas
limitadas.
