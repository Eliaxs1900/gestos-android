# Gestos

**Prueba de gestos táctiles y multitáctiles para Android.** Una lista de 17 pruebas, de un toque
a cinco dedos a la vez. Cada una explica cómo se hace y cuándo se supera, y lo enseña con dedos
simulados. Al final hay un informe para compartir o comparar dos dispositivos.

[English](README.en.md) · [Pruebas y criterios](docs/pruebas.md) · [Uso desde adb](docs/adb.md) ·
[Arquitectura](docs/arquitectura.md) · [Referencias](docs/referencias.md) · [Cambios](CHANGELOG.md)

La app nació para enseñar lo que le falta al emulador de Android en el Mac. Al emulador original
solo le llega un dedo, como un ratón, así que no se puede pellizcar, girar ni tocar con dos dedos.
Con Gestos abierta en dos emuladores a la vez, uno con multitáctil y otro sin él, la diferencia
se ve de un vistazo. Sirve igual en un móvil o una tableta: dice qué gestos reconoce Android en
esa pantalla y cuántos dedos llegan a la vez.

## Qué tiene

| Pantalla | Para qué |
|---|---|
| **Lista de pruebas** | Las 17 pruebas por categorías (un dedo, varios dedos), cada una con su estado: ✓ superada, ✗ no funciona, – omitida, ○ pendiente. Arriba, el resumen, una barra de colores y lo que dice admitir la pantalla táctil. |
| **Una prueba** | Cómo se hace, cuándo se supera (el criterio, con sus números) y una demostración animada (quieta, con el recorrido dibujado, si se han quitado las animaciones del sistema). Debajo, la zona donde se hace. Se supera sola al reconocer el gesto. La barra de abajo tiene «No funciona», «Omitir» y «Siguiente», y también se maneja con el teclado (Intro, F y S). |
| **Zona libre** | Todas las pruebas en una sola pantalla, para grabar dos dispositivos lado a lado. Con `--ez autoprueba true` se recorre sola. |
| **Ver los dedos** | Toda la pantalla para tocar, con los datos de cada dedo (número, posición, velocidad, presión, tamaño y tipo), el máximo de dedos a la vez y las muestras por segundo, como «Ubicación del puntero» en las opciones de desarrollador. |
| **Informe** | El dispositivo, la pantalla, el tacto y cada prueba con su hora y lo medido. Se comparte como texto, se copia en JSON y se guarda en la carpeta de la app para leerlo con adb. |

Otros detalles:

- Cuando un gesto se queda cerca, la app dice qué faltó: un pellizco demasiado pequeño, un giro
  de menos de 12° o un toque con varios dedos demasiado largo.
- Un gesto que Android cancela no cuenta, y se dice.
- Los resultados se guardan al cerrar la app.
- Está en español y en inglés, y el idioma se cambia desde la propia app.
- No pide ningún permiso ni usa la red, y no lleva bibliotecas: es Java y el SDK de Android.

## Capturas

En el emulador de Android Studio, después de la autoprueba (16 de 17: «atrás desde el borde» se
hace con el dedo).

| Lista de pruebas | Una prueba | Zona libre | Informe |
|---|---|---|---|
| <img src="docs/capturas/es/1-lista.png" width="200" alt="Lista de pruebas con 16 de 17 superadas"> | <img src="docs/capturas/es/2-prueba.png" width="200" alt="La prueba «Girar con dos dedos», superada"> | <img src="docs/capturas/es/3-zona-libre.png" width="200" alt="Zona libre con todas las pruebas a la vez"> | <img src="docs/capturas/es/4-informe.png" width="200" alt="Informe del dispositivo y de cada prueba"> |

Cómo se rehacen: [docs/pruebas.md](docs/pruebas.md#capturas).

## Las pruebas

| Con un dedo | | Con varios dedos | |
|---|---|---|---|
| Toque | Tocar y levantar | Pellizcar para ampliar | Separar dos dedos |
| Doble toque | Dos toques seguidos | Pellizcar para reducir | Juntar dos dedos |
| Pulsación larga | Tocar y mantener | Girar con dos dedos | Desde 12° |
| Arrastrar | Mover la foto despacio | Arrastrar con dos dedos | Como mover un mapa |
| Deslizar rápido | Desde 600 dp/s | Toque con dos dedos | Dos a la vez, sin moverlos |
| Doble toque y arrastrar | Zoom con un dedo | Toque con tres dedos | Tres o más a la vez |
| Arrastrar y soltar | Una ficha a una cesta | Deslizar con tres dedos | Tres o más juntos |
| Atrás desde el borde | El gesto del sistema | Dos fichas a la vez | Una ficha con cada dedo |
| | | Cinco dedos a la vez | En cualquier parte |

El criterio exacto de cada una, y de dónde sale, está en [docs/pruebas.md](docs/pruebas.md).

## Instalar

Gestos necesita Android 11 o posterior. Por ahora se compila desde el código:

```bash
git clone https://github.com/Eliaxs1900/gestos-android
```

```bash
cd gestos-android && ./gradlew assembleDebug
```

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Hace falta JDK 17 o posterior y el SDK de Android con la plataforma 37. Gradle y el plugin de
Android los descarga el propio `gradlew`. Si ya están en la caché, también compila sin red
(`--offline`).

La versión para publicar (`assembleRelease`) sale sin firmar, como la necesita F-Droid. Para
firmarla aquí, se dan la clave y sus contraseñas en variables de entorno: `GESTOS_KEYSTORE`,
`GESTOS_KEYSTORE_PASSWORD`, `GESTOS_KEY_ALIAS` y `GESTOS_KEY_PASSWORD`.

## Usarla desde el ordenador

Todas las pantallas aceptan extras de `adb shell am start`. Por ejemplo, para abrir la zona libre
a cero con la franja de «emulador modificado»:

```bash
adb shell am start -n io.github.eliaxs1900.gestos/.PlaygroundActivity --es variante modificado --ez reiniciar true
```

La app escribe cada gesto reconocido en logcat (etiqueta `Gestos`), y el informe se lee sin tocar
la pantalla:

```bash
adb shell cat /sdcard/Android/data/io.github.eliaxs1900.gestos/files/informe.json
```

Todos los extras, las líneas de logcat y el formato del informe están en [docs/adb.md](docs/adb.md).

## Pruebas automáticas

| Dónde | Qué | Cómo |
|---|---|---|
| En el ordenador (JVM) | La lógica sin Android: el clasificador de gestos, el giro, los resultados, el informe en JSON y los guiones de dedos simulados | `./gradlew testDebugUnitTest` |
| En un emulador o dispositivo | Cada una de las 17 pruebas, con dedos simulados inyectados en el sistema; que cada pantalla se abre; que el informe se guarda; y la autoprueba | `./gradlew connectedDebugAndroidTest` |

Los guiones de dedos simulados son los mismos en la demostración de cada prueba, en la autoprueba
y en las pruebas del dispositivo. Más detalle en [docs/pruebas.md](docs/pruebas.md#pruebas-automáticas).

## Cómo está hecha

La lógica que no depende de Android (`core`) está separada de las pantallas. Así se prueba en el
ordenador. Para reconocer los gestos, la app usa los mismos detectores que las demás apps
(`GestureDetector` y `ScaleGestureDetector`) y añade lo que ellos no traen: el giro y los toques
y deslizamientos con varios dedos. Está explicado en [docs/arquitectura.md](docs/arquitectura.md).

La estructura de las pruebas (la lista con el estado en cada fila, una pantalla por prueba con
su criterio y la barra fija, y el informe) sale de estudiar 35 proyectos libres parecidos. Entre
ellos están CTS Verifier de Android, Fairphone Checkup, ChromeOS Factory, Checkbox de Canonical,
«Ubicación del puntero» de AOSP, libinput y las demos de gestos de Jetpack Compose. De cada uno
se cuenta qué se tomó en [docs/referencias.md](docs/referencias.md). Ninguno lleva código copiado:
todo el código de Gestos es propio.

## Contribuir

Se agradecen los informes de otros dispositivos. En [CONTRIBUTING.md](CONTRIBUTING.md) se explica
cómo mandarlos y cómo proponer cambios. Para los fallos de seguridad, ver [SECURITY.md](SECURITY.md).

## Licencias

- **El código y la documentación:** EUPL v. 1.2. Copyright © 2026 Elías Martín
  ([Eliaxs1900](https://github.com/Eliaxs1900)). El texto oficial está en [LICENCIA](LICENCIA) y,
  en inglés, en [LICENSE](LICENSE).
- **Las bibliotecas de las pruebas** (JUnit y AndroidX Test) solo se usan para probar y no van
  en la app.

El detalle está en [docs/licencias.md](docs/licencias.md).
