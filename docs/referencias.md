# Referencias

La estructura de Gestos, sus pruebas y sus criterios salen de estudiar 35 proyectos libres parecidos. Se leyó su código y su documentación en el commit que se indica, el 11 de diciembre de 2026. **Ningún proyecto aporta código a Gestos:** de cada uno se tomó una idea, que se cuenta abajo, y se escribió de nuevo. Los que tienen una licencia que no es compatible con copiar código (GPL) solo se usaron como ideas.

Las copias de los ficheros leídos se guardan aparte, fuera de este repositorio, con la suma SHA-256 de cada uno.

| Grupo | Qué son |
|---|---|
| A | Probadores y visores de toques (14) |
| B | Ejemplos y bibliotecas de gestos (13) |
| C | Baterías de pruebas (8) |

## A. Probadores y visores de toques

| Proyecto | Licencia | Commit (fecha) | Qué se tomó |
|---|---|---|---|
| [AOSP PointerLocationView (Ubicación del puntero)](https://android.googlesource.com/platform/frameworks/base/+/1cdfff555f4a21f71ccc978290e2e212e2f8b168/core/java/com/android/internal/widget/PointerLocationView.java) | Apache-2.0 | `1cdfff555f4a` (2025-03-27) | La franja de datos de cada dedo, las cruces y los puntos que Android agrupa en un evento, en «Ver los dedos». |
| [AOSP Development: actividad PointerLocation](https://android.googlesource.com/platform/development/+/88f7870b2c652922dc2afb01c076737e8bc50130/apps/Development) | Apache-2.0 | `88f7870b2c65` (2025-03-27) | Ver los dedos como pantalla propia, a pantalla completa. |
| [AOSP TouchLatency](https://android.googlesource.com/platform/frameworks/base/+/1cdfff555f4a21f71ccc978290e2e212e2f8b168/tests/TouchLatency) | Apache-2.0 | `1cdfff555f4a` (2025-03-27) | Medir el ritmo de las muestras (por segundo y por evento), no solo dibujarlas. |
| [AOSP tests/Input (UinputRecordingIntegrationTests)](https://android.googlesource.com/platform/frameworks/base/+/1cdfff555f4a21f71ccc978290e2e212e2f8b168/tests/Input) | Apache-2.0 | `1cdfff555f4a` (2025-03-27) | Inyectar gestos con sus tiempos en el sistema y comprobar el resultado con un tope de espera: `InjectedGesturesTest`. |
| [AOSP MotionPrediction y MultiDeviceInput](https://android.googlesource.com/platform/frameworks/base/+/1cdfff555f4a21f71ccc978290e2e212e2f8b168/tests/MotionPrediction) | Apache-2.0 | `1cdfff555f4a` (2025-03-27) | Distinguir el tipo de herramienta (dedo, lápiz, ratón) y listar los dispositivos táctiles en el informe. |
| [WALT (Android)](https://github.com/google/walt/tree/9f39d398b7fc54c970b9772f1320299e909f576d) | Apache-2.0 | `9f39d398b7fc` (2025-11-07) | Lo que no se puede medir sin hardware: la latencia. Gestos mide solo el ritmo de muestras. |
| [Fairphone Checkup (FP2-Checkup)](https://github.com/WeAreFairphone/FP2-Checkup/tree/760077c6cd693d3b0ab4191750ac42424c019033) | Apache-2.0 | `760077c6cd69` (2025-10-22) | La lista de pruebas con su resultado y una pantalla por prueba, en una app de Android. |
| [BasicMultitouch (muestra de Android)](https://github.com/googlearchive/android-BasicMultitouch/tree/a4f99c12681c9aafb2d1ee50f964cd023424a0e5) | Apache-2.0 | `a4f99c12681c` (2019-09-10) | Un color fijo por dedo. La versión 1 de Gestos usaba su código; esta no. |
| [WBBMTT](https://github.com/naqtn/WBBMTT/tree/2d4d30e573f32e725a1ffa7c4ee041c9f68445b3) | MIT | `2d4d30e573f3` (2018-02-02) | Contar los dedos a la vez y guardar el máximo. |
| [react-native-pointer-location](https://github.com/maitrungduc1410/react-native-pointer-location/tree/d89f6ba94b3461972036eedf69d93a2915ada3ba) | MIT | `d89f6ba94b34` (2026-06-09) | Los datos de los dedos encima de la zona donde se toca. |
| [qt-touchscreen-test](https://github.com/Witekio/qt-touchscreen-test/tree/a788e184a1670c020102edc3d47a9e0f43ddec63) | GPL-3.0 | `a788e184a167` (2019-06-04) | La cuadrícula de fondo, para ver la precisión. Solo la idea: es GPL y no se usa su código. |
| [libinput (debug-gui, record/replay, litest)](https://gitlab.freedesktop.org/libinput/libinput/-/tree/601077a334f629cd93500848404f5f1b315f9385) | MIT | `601077a334f6` (2026-12-11) | Los dedos cancelados en gris con una X, y los gestos grabados que se reproducen en las pruebas. |
| [Chromium OS touch_firmware_test](https://chromium.googlesource.com/chromiumos/platform/touch_firmware_test/+/82215f40ffd2f04f7566e2b5bef3871cbd25cd04) | LicenseRef-ChromiumOS-BSD-style | `82215f40ffd2` (2024-05-07) | El criterio escrito de cada prueba, con sus números, y decir cuánto faltó. |
| [show_touches (Flutter)](https://github.com/AmosHuKe/show_touches/tree/139c62a06c6dfef52b3f4f1385f96495c601ee97) | MIT | `139c62a06c6d` (2026-11-30) | El rastro de los dedos que se levantan, y pruebas con varios punteros. |

## B. Ejemplos y bibliotecas de gestos

| Proyecto | Licencia | Commit (fecha) | Qué se tomó |
|---|---|---|---|
| [BasicGestureDetect (Google, archivado)](https://github.com/googlearchive/android-BasicGestureDetect/tree/0e60d5db84e0cd3d507c20fe7a28af53fa5d1923) | Apache-2.0 | `0e60d5db84e0` (2019-09-10) | Apuntar cada gesto reconocido con el tipo de herramienta. |
| [DragAndDropAcrossApps (Google, archivado)](https://github.com/googlearchive/android-DragAndDropAcrossApps/tree/b32c2d0e4d85aebc0f7fe0223a91b34d35410bdf) | Apache-2.0 | `b32c2d0e4d85` (2019-09-18) | Resaltar la cesta cuando una ficha está encima de ella. |
| [Platform Samples: Drag and Drop + catalogo](https://github.com/android/platform-samples/tree/2a01001118c8ac66363bb4d38cf5b4155b2e3d24) | Apache-2.0 | `2a01001118c8` (2026-11-18) | Una ficha fija por prueba (id, nombre, descripción y grupo) y el catálogo por grupos. |
| [ApiDemos (AOSP)](https://android.googlesource.com/platform/development/+/88f7870b2c652922dc2afb01c076737e8bc50130/samples/ApiDemos) | Apache-2.0 | `88f7870b2c65` (2025-03-27) | «Splitting Touches» (cada dedo lleva su ficha: «Dos fichas a la vez»), «Touch Paint» (presión y tamaño del contacto) y «Touch Rotate». |
| [GestureBuilder (AOSP)](https://android.googlesource.com/platform/development/+/88f7870b2c652922dc2afb01c076737e8bc50130/apps/GestureBuilder) | Apache-2.0 | `88f7870b2c65` (2025-03-27) | Guardar trazos para volver a dibujarlos. No se usó como modelo: son gestos dibujados, no los del sistema. |
| [InteractiveChart (AOSP, training)](https://android.googlesource.com/platform/development/+/88f7870b2c652922dc2afb01c076737e8bc50130/samples/training/InteractiveChart) | Apache-2.0 | `88f7870b2c65` (2025-03-27) | Una sola vista con `GestureDetector` y `ScaleGestureDetector` a la vez, como la zona de la foto. |
| [Jetpack Compose: demos de gestos (ui-demos y foundation-demos)](https://github.com/androidx/androidx/tree/44f809546f81d5fdfd3ca5235f85d13f9a922b06) | Apache-2.0 | `44f809546f81` (2026-12-11) | Los guiones de dedos con un resultado esperado (un giro de −90°, un pellizco), el catálogo por categorías y avisar de la cancelación. |
| [PhotoView](https://github.com/Baseflow/PhotoView/tree/565505d5cb84f5977771b5d2ccb7726338e77224) | Apache-2.0 | `565505d5cb84` (2021-01-20) | Doble toque para volver al tamaño inicial. |
| [Subsampling Scale Image View](https://github.com/davemorrissey/subsampling-scale-image-view/tree/173e421fdbfa971fe8db2d943c1bd758ce679d24) | Apache-2.0 | `173e421fdbfa` (2020-12-30) | El zoom con un dedo («doble toque y arrastrar») y la guía paso a paso con «siguiente». |
| [Android Gesture Detectors Framework](https://github.com/Almeros/android-gesture-detectors/tree/e2e854b281f5556adf7ffb90a39a189eff051451) | BSD-2-Clause | `e2e854b281f5` (2020-07-08) | Medir el giro entre los dos primeros dedos y no sumar el paso en que cambia el número de dedos: `RotationTracker`. |
| [Android Gesture Detectors Example](https://github.com/Almeros/android-gesture-detectors-example/tree/befb211318842d048f3fdef8381b05edac07b085) | BSD-2-Clause | `befb21131884` (2017-12-12) | La pantalla de ejemplo con la imagen que se mueve, gira y amplía a la vez. |
| [Android MultiTouch Controller (MTController, MTPhotoSortr, MTVisualizer)](https://github.com/lukehutch/android-multitouch-controller/tree/38a6a0dce972930071e41cd9cecb28270e85d874) | MIT | `38a6a0dce972` (2017-02-14) | El visor de dedos con un color y un rótulo por número de dedo. |
| [TouchImageView](https://github.com/MikeOrtiz/TouchImageView/tree/aa2d790fe9da256809255438503f9dba1d1e8135) | MIT | `aa2d790fe9da` (2026-11-10) | Lo que hay que evitar: su prueba multitáctil solo baja dedos. Aquí cada guion baja, mueve y sube los dedos, y `ScriptsTest` lo comprueba. |

## C. Baterías de pruebas

| Proyecto | Licencia | Commit (fecha) | Qué se tomó |
|---|---|---|---|
| [CTS Verifier (AOSP)](https://android.googlesource.com/platform/cts/+/fd677cece0bb6dbfb0d4e662ad7af28180706830/apps/CtsVerifier) | Apache-2.0 | `fd677cece0bb` (2026-11-17) | La lista con el estado en cada fila, una pantalla por prueba con «No funciona / Omitir / Siguiente», confirmar antes de reiniciar, el informe y lo que la pantalla dice admitir. |
| [ChromeOS Factory Software (Goofy)](https://chromium.googlesource.com/chromiumos/platform/factory/+/3bbac55486ca62096ef20913092774683c266833) | BSD-3-Clause | `3bbac55486ca` (2026-12-02) | Atajos de teclado en cada prueba, y avisar cuando un gesto se queda cerca. |
| [Checkbox (Canonical)](https://github.com/canonical/checkbox/tree/fa09d8264de356c663a45a2e7dc7a9331ae7d1cf) | GPL-3.0 | `fa09d8264de3` (2026-12-10) | El criterio escrito de cada prueba y «lo esperado: no funciona» según el dispositivo. Solo ideas: es GPL. |
| [OpenHTF (Google)](https://github.com/google/openhtf/tree/155bf4ac40b5546b8a01250a0f38b953eb5246fd) | Apache-2.0 | `155bf4ac40b5` (2026-12-08) | Cada prueba con lo medido y su umbral escrito, y el informe con lo medido en cada una. |
| [hwtest (postmarketOS)](https://gitlab.com/MartijnBraam/hwtest/-/tree/c81cd208128a5625b210772ae9948e60132d3b2d) | MIT | `c81cd208128a` (2023-12-01) | El resultado de cada componente en texto, fácil de copiar. |
| [PinePhone factorytest](https://gitlab.com/MartijnBraam/factorytest/-/tree/f3a28af841be989aa586f1d49d61a51ae671c7e7) | MIT | `f3a28af841be` (2021-01-12) | Pruebas a pantalla completa con el resultado grande y claro. |
| [Phone Lab](https://github.com/lokilancer/Phone-Lab/tree/f631dc31daff53a8facdea931e9522a7f32c1848) | MIT | `f631dc31daff` (2026-11-26) | El informe para compartir y en JSON. |
| [Test Your Android](https://github.com/himphen/TestYourAndroid/tree/04ef2abc1f971e4bd6b655fbabbaeceae27f25c5) | Apache-2.0 | `04ef2abc1f97` (2024-11-13) | Contraejemplo: herramientas sueltas, sin resultado ni informe. Gestos guarda un resultado por prueba. |

## Cómo citar

Cada fila da el proyecto, su licencia y el commit que se leyó. Cada enlace lleva al código en ese commit, el mismo que se leyó.
