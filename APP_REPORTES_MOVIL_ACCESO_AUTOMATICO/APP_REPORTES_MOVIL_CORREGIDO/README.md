# Estaciones Lucia - Reportes directo

Aplicacion Kivy horizontal de solo lectura con entrada directa. No solicita
correo, usuario ni contrasena.

La conexion se realiza en segundo plano con el archivo incluido:

`estaciones-lucia-turnos-firebase-adminsdk-fbsvc-efa84eb95b.json`

## Datos consultados

- `turnos`: reporte con la distribucion visual de la plantilla Java.
- `galonajes`: historial procedente de `registros_galonajes.txt`, previamente
  sincronizado a la coleccion Firestore `galonajes`.

La aplicacion consulta Firestore. No lee directamente los TXT.

## Ejecutar

El JSON debe estar en la misma carpeta que `main.py`.

```powershell
py -m pip install -r requirements.txt
py main.py
```

Al abrir:

1. Entra directamente al panel principal.
2. El JSON obtiene internamente el acceso y consulta `turnos` y `galonajes`.
3. Si Firestore no responde y existe una copia anterior, muestra el cache local.
4. `ACTUALIZAR AHORA` vuelve a consultar ambas colecciones.
5. `CERRAR APP` termina el programa.

## Estructura Firestore

- `turnos/{ID_REGISTRO}` con `fecha_operativa_iso`, `turno`, `secciones`,
  `estado_boleteo`, `resultado_boleteo` y `cierre_definitivo`.
- `galonajes/{ID_GALONAJE}` con `fecha_iso`, `hora`, `turno`, `gasolina`,
  `petroleo` y `galones`.

Los cortes del mismo turno se consolidan con el primer horometro inicial, el
ultimo horometro final y la suma de galones e importes.
