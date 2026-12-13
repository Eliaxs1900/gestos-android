# Las pruebas

Gestos tiene 17 pruebas en dos categorías. Las de **un dedo** funcionan aunque la pantalla mande
un solo dedo, como el emulador original de Android en el Mac. Las de **varios dedos** solo
funcionan si a Android le llegan varios dedos a la vez. En la app, cada una tiene su pantalla con
cómo se hace, cuándo se supera y una demostración. El identificador (columna «Id») es estable:
es el que sale en logcat, en el informe y en las pruebas automáticas.

## Criterios

| Id | Prueba | Dedos | Se supera cuando | Quién lo reconoce |
|---|---|---|---|---|
| `TAP` | Toque | 1 | Android confirma un toque simple | `GestureDetector.onSingleTapConfirmed` |
| `DOUBLE_TAP` | Doble toque | 1 | Android avisa de un doble toque y el dedo se levanta sin arrastrar | `onDoubleTapEvent` (al levantar) |
| `LONG_PRESS` | Pulsación larga | 1 | Android avisa de una pulsación larga (unos 400 ms sin moverse) | `onLongPress` |
| `DRAG` | Arrastrar | 1 | El dedo se mueve 24 dp o más y se levanta a menos de 600 dp/s | `onScroll` + `GestureClassifier` |
| `FLING` | Deslizar rápido | 1 | El dedo se levanta moviéndose a 600 dp/s o más | `onFling` + `GestureClassifier` |
| `QUICK_SCALE` | Doble toque y arrastrar | 1 | El zoom cambia un 6 % o más con un solo dedo | `ScaleGestureDetector` (quick scale) |
| `DRAG_DROP` | Arrastrar y soltar | 1 | Una ficha se suelta en otra cesta | `ChipsView` |
| `BACK` | Atrás desde el borde | 1 | Android le pasa a la app el gesto de atrás desde un borde (Android 13 o posterior) | `OnBackAnimationCallback` |
| `PINCH_OUT` | Pellizcar para ampliar | 2 | Dos dedos agrandan la foto un 6 % o más | `ScaleGestureDetector` |
| `PINCH_IN` | Pellizcar para reducir | 2 | Dos dedos encogen la foto un 6 % o más | `ScaleGestureDetector` |
| `ROTATE` | Girar con dos dedos | 2 | La recta entre dos dedos gira 12° o más | `RotationTracker` |
| `PAN_2` | Arrastrar con dos dedos | 2 | Dos dedos se mueven juntos 24 dp o más | `GestureClassifier` |
| `TAP_2` | Toque con dos dedos | 2 | Dos dedos tocan y se levantan en menos de 600 ms sin moverse | `GestureClassifier` |
| `TAP_3` | Toque con tres dedos | 3 | Tres dedos o más tocan y se levantan en menos de 600 ms sin moverse | `GestureClassifier` |
| `SWIPE_3` | Deslizar con tres dedos | 3 | Tres dedos o más se mueven juntos 24 dp o más | `GestureClassifier` |
| `DRAG_TWO` | Dos fichas a la vez | 2 | Dos dedos llevan dos fichas a la vez | `ChipsView` |
| `FIVE` | Cinco dedos a la vez | 5 | Hay cinco dedos en la pantalla a la vez, en cualquier pantalla de la app | `Session.fingers` |

«Sin moverse» quiere decir dentro del doble de la tolerancia de toque del sistema
(`ViewConfiguration.getScaledTouchSlop()`). Un gesto que Android cancela (`ACTION_CANCEL`) no
cuenta nunca: la app lo dice y cuenta las cancelaciones.

### Por qué esos números

- **6 % de zoom, 12° de giro y 24 dp de recorrido:** por debajo, un dedo que tiembla o que se
  apoya mal parece un gesto. El umbral de giro es el que usan muchas apps de mapas y fotos para
  no girar sin querer al pellizcar.
- **600 dp/s para deslizar rápido:** más que la velocidad mínima que Android usa para empezar un
  lanzamiento (unos 50 dp/s). Así, un arrastre lento no cuenta como lanzamiento.
- **600 ms para el toque con varios dedos:** da tiempo a que los dedos no bajen ni suban
  exactamente a la vez, sin confundirlo con una pulsación larga.

### Cuando se queda cerca

Si un gesto no llega al umbral pero se acerca, la app dice qué faltó, en vez de no decir nada
(idea de ChromeOS Factory y Checkbox):

| Caso | Aviso |
|---|---|
| Pellizco entre un 2 % y un 6 % | «Pellizco demasiado pequeño: ×1.04 (hace falta un cambio del 6 %)» |
| Giro entre 5° y 12° | «Giro demasiado pequeño: 9° (hacen falta 12°)» |
| Toque con varios dedos, quietos, de más de 600 ms | «Toque con 2 dedos demasiado largo: 850 ms (600 ms como mucho)» |
| «Atrás» con un botón o una tecla | «Atrás con un botón o una tecla: no es el gesto del borde» |

## Estados y marcas

| Estado | Marca | Cómo se llega |
|---|---|---|
| Pendiente | ○ | Al empezar o al reiniciar |
| Superada | ✓ | Al reconocer el gesto. Pasa a superada aunque antes se marcara a mano |
| No funciona | ✗ | Botón «No funciona» o tecla F |
| Omitida | – | Botón «Omitir» o tecla S |

Una prueba marcada a mano vuelve a «pendiente» con el mismo botón (ahora dice «Deshacer»). En la
pantalla de una prueba, también cuentan los demás gestos que se hagan allí. Si la app se abrió
como «emulador original» (`--es variante original`), las pruebas de varios dedos avisan de que lo
esperado es que no funcionen.

## Pruebas automáticas

Las pruebas usan la estructura estándar de Android:

| Carpeta | Dónde corren | Qué comprueban |
|---|---|---|
| `app/src/test` | En el ordenador (JVM), sin Android | `GeometryTest`, `RotationTrackerTest`, `GestureClassifierTest` (cada salida del clasificador), `ResultsTest` (estados, guardar y cargar, líneas que no entiende), `JsonTest`, `ReportTest` (el informe completo y bien formado) y `ScriptsTest` (cada guion de dedos simulados: bien formado, con los dedos que dice y los tiempos que piden los detectores de Android) |
| `app/src/androidTest` | En un emulador o un dispositivo | `InjectedGesturesTest`: las 17 pruebas, una a una, con dedos simulados inyectados en el sistema. `ScreensTest`: que cada pantalla se abre, que los extras de adb funcionan, que el informe se guarda en JSON y que la autoprueba supera todo menos «atrás» |

### Dedos simulados

Cada gesto tiene un **guion**: qué dedos bajan, por dónde se mueven, cuánto se quedan y cuándo
suben, con sus tiempos (`core/Scripts.java`). Lo usan tres partes de la app:

| Quién | Para qué | Cómo entrega los eventos |
|---|---|---|
| La demostración de cada prueba | Enseñar el gesto en pequeño, más despacio | Los dibuja; no toca nada. Con las animaciones quitadas, dibuja el recorrido entero, quieto |
| La autoprueba (zona libre) | Comprobar la app sin tocar la pantalla | Directamente a la vista (`dispatchTouchEvent`) |
| `InjectedGesturesTest` | Comprobar la app como si fuera una pantalla de verdad | Inyectados en el sistema (`UiAutomation.injectInputEvent`), que los pasa por el despachador de entrada de Android |

La idea de un guion con un resultado esperado sale de las pruebas de giro y pellizco de Jetpack
Compose y de las de AOSP `tests/Input`. TouchImageView enseña lo que hay que evitar: una prueba
multitáctil que solo baja dedos y nunca los mueve ni los sube. Aquí cada guion es completo, y
`ScriptsTest` lo comprueba.

«Atrás desde el borde» no está en la autoprueba porque lo reconoce el sistema, no la vista. Sí
está en `InjectedGesturesTest`: el guion empieza en el borde de la pantalla.

### Ejecutarlas

```bash
./gradlew testDebugUnitTest
```

```bash
./gradlew connectedDebugAndroidTest
```

Antes, en el emulador o el teléfono, conviene poner a 0 las tres escalas de animación (Opciones
para desarrolladores, o `adb shell settings put global animator_duration_scale 0` y lo mismo con
`window_animation_scale` y `transition_animation_scale`; en la integración continua lo hace
`disable-animations`). Con la animación en marcha, en un emulador lento la app puede no quedarse
nunca «ociosa», y `ActivityScenario.launch` espera a eso antes de volver: la prueba se queda
parada minutos. Con la escala a 0 la demostración se dibuja quieta y no pasa.

Sin red, con un emulador abierto, también se pueden lanzar a mano con `am instrument` después de
`./gradlew assembleDebug assembleDebugAndroidTest`:

```bash
adb install -r -t app/build/outputs/apk/debug/app-debug.apk
```

```bash
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
```

```bash
adb shell am instrument -w -r io.github.eliaxs1900.gestos.test/androidx.test.runner.AndroidJUnitRunner
```

## Capturas

Las de `docs/capturas/<idioma>/` (y su copia en `fastlane/metadata/android/*/images/phoneScreenshots/`)
salen de un emulador de 1080×2400 a 420 ppp, después de la autoprueba, con la barra de estado en
modo demostración (las 12:00, sin notificaciones):

```bash
adb shell settings put global sysui_demo_allowed 1
adb shell am broadcast -a com.android.systemui.demo -e command enter
adb shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm 1200
adb shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false
adb shell am start -S -n io.github.eliaxs1900.gestos/.PlaygroundActivity --es idioma es --ez reiniciar true --ez autoprueba true
```

Cuando el logcat dice `AUTOPRUEBA FIN 16/17`, cada pantalla se captura con
`adb exec-out screencap -p > docs/capturas/es/3-zona-libre.png` (y lo mismo con la lista, la
prueba de girar —`--es prueba ROTATE`—, el informe y «Ver los dedos»). Al acabar,
`adb shell am broadcast -a com.android.systemui.demo -e command exit`.

## De dónde sale la estructura

| Qué | De dónde |
|---|---|
| Lista por categorías con el estado en cada fila y el resumen arriba | CTS Verifier, Fairphone Checkup |
| Una pantalla por prueba: instrucciones, zona y barra fija «No funciona · Omitir · Siguiente» | CTS Verifier, Checkbox, ChromeOS Factory |
| El criterio escrito, con sus números | Chromium OS touch_firmware_test, OpenHTF, Checkbox |
| Avisos cuando un gesto se queda cerca | ChromeOS Factory, Checkbox |
| Atajos de teclado en cada prueba | ChromeOS Factory |
| «Lo esperado: no funciona» según el dispositivo | Checkbox |
| Pedir confirmación antes de reiniciar | CTS Verifier, Phone Lab |
| Informe para compartir y en JSON | Phone Lab, CTS Verifier |
| Lo que admite la pantalla según las funciones del sistema | CTS Verifier |
| Ver los dedos con sus datos | «Ubicación del puntero» de AOSP, MultiTouch Visualizer |
| Dedos cancelados en gris con una X | libinput debug-gui |
| Guiones con resultado esperado, inyectados en el sistema | Jetpack Compose, AOSP tests/Input |

Cada proyecto, con su commit, su licencia y la fecha en que se consultó, está en
[referencias.md](referencias.md).
