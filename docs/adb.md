# Usar Gestos desde el ordenador

Todo lo que se hace tocando también se puede hacer con `adb`: abrir una pantalla concreta, dejar
las pruebas a cero, decir qué dispositivo es, cambiar el idioma, lanzar la autoprueba y leer los
resultados. Sirve para grabar comparaciones y para scripts.

El paquete es `io.github.eliaxs1900.gestos`.

## Pantallas

| Pantalla | Actividad | Se abre desde adb |
|---|---|---|
| Lista de pruebas | `.MainActivity` | Sí |
| Zona libre | `.PlaygroundActivity` | Sí |
| Una prueba | `.TestActivity` | A través de la lista, con `--es prueba <Id>` |
| Ver los dedos | `.FingersActivity` | No (desde la lista) |
| Informe | `.ReportActivity` | No (desde la lista); se lee con `adb shell cat`, ver abajo |

## Extras

| Extra | Valores | Dónde | Qué hace |
|---|---|---|---|
| `--es variante <v>` | `modificado`, `original` u otro texto | Todas | Pone una franja arriba que dice qué dispositivo es. Con `original`, las pruebas de varios dedos avisan de que lo esperado es que no funcionen. |
| `--ez reiniciar true` | | Todas | Deja todas las pruebas pendientes. |
| `--es idioma <i>` | `es`, `en` o `sistema` | Todas | Idioma de la app (se guarda). |
| `--es prueba <Id>` | Un id de [pruebas.md](pruebas.md), p. ej. `PINCH_OUT` | Lista | Abre esa prueba. |
| `--ez autoprueba true` | | Lista y zona libre | Abre la zona libre y la recorre sola con dedos simulados. |

Los extras cuentan al abrir la pantalla. Si la pantalla ya estaba abierta, también cuentan al
volver a lanzarla (`onNewIntent`). Con `-S`, `am start` cierra la app antes de abrirla.

Ejemplos:

```bash
adb shell am start -S -n io.github.eliaxs1900.gestos/.PlaygroundActivity --es variante original --ez reiniciar true
```

```bash
adb shell am start -n io.github.eliaxs1900.gestos/.MainActivity --es prueba ROTATE --es idioma en
```

```bash
adb shell am start -S -n io.github.eliaxs1900.gestos/.PlaygroundActivity --ez autoprueba true --ez reiniciar true
```

## Lo que escribe en logcat

Con la etiqueta `Gestos`. Las palabras del principio de cada línea no cambian con el idioma, para
que los scripts las busquen:

| Línea | Cuándo |
|---|---|
| `HIT <Id>: <texto>` | Se reconoce un gesto. El texto dice lo medido, p. ej. `HIT PINCH_OUT: Pellizcar para ampliar ×1.52` |
| `MARK <Id> <ESTADO>` | Se marca una prueba a mano (`FAILED`, `SKIPPED` o `PENDING`) |
| `NOTE <texto>` | Un aviso: un gesto cancelado, uno que se quedó cerca, el final de la autoprueba |
| `RESET` | Se dejan todas las pruebas pendientes |
| `AUTOPRUEBA ok    <Id> ×<n>` / `AUTOPRUEBA FALTA <Id> ×<n>` | Resultado de cada prueba al acabar la autoprueba |
| `AUTOPRUEBA FIN <superadas>/<total>` | Fin de la autoprueba |
| `REPORT <ruta>` | Se ha guardado el informe |

```bash
adb logcat -s Gestos:I
```

## El informe

Al abrir la pantalla del informe, se guarda en la carpeta de la app (no hace falta ningún
permiso para leerlo con adb):

```bash
adb shell cat /sdcard/Android/data/io.github.eliaxs1900.gestos/files/informe.json
```

También hay una versión en texto, `informe.txt`, en la misma carpeta.

El JSON (formato 1) tiene esta forma; las claves y los ids van siempre en inglés:

```json
{
  "format": 1,
  "app": "Gestos",
  "version": "2.0.0",
  "date": "2026-12-11T20:00:00+01:00",
  "device": {"manufacturer": "Google", "model": "sdk_gphone64_arm64", "android": "17", "sdk": 37,
             "variant": "modificado", "locale": "es-ES"},
  "screen": {"widthPx": 1080, "heightPx": 2400, "densityDpi": 420, "refreshHz": 60},
  "touch": {"touchscreen": true, "multitouch": true, "multitouchDistinct": true,
            "multitouchJazzhand": true, "fakeTouch": false, "maxFingersSeen": 5,
            "samplesPerSecond": 120, "devices": ["virtio_input_multi_touch_1"]},
  "summary": {"total": 17, "passed": 16, "failed": 1, "skipped": 0, "pending": 0,
              "multiFingerPassed": 9},
  "tests": [
    {"id": "TAP", "category": "ONE_FINGER", "fingers": 1, "status": "PASSED", "count": 3,
     "time": 1765479600000, "detail": "Toque"}
  ]
}
```

| Campo | Qué es |
|---|---|
| `device.variant` | Lo que se pasó con `--es variante`, o `null` |
| `touch.multitouch…` | Lo que la pantalla dice admitir (funciones del sistema): 2 dedos, dedos independientes, 5 o más |
| `touch.maxFingersSeen` | El máximo de dedos a la vez que ha visto la app |
| `touch.samplesPerSecond` | Muestras por segundo del último gesto (0 si aún no se ha tocado) |
| `touch.devices` | Los dispositivos de entrada táctil que ve Android |
| `tests[].time` | Cuándo cambió por última vez, en milisegundos desde 1970 (0 si nunca) |
| `tests[].detail` | Lo medido la última vez que se superó |
