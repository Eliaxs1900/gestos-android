# Cómo está hecha

Gestos es una app de Android en Java, sin bibliotecas: solo el SDK. Tiene dos capas:

| Capa | Paquete | Qué hay | Se prueba |
|---|---|---|---|
| Núcleo | `io.github.eliaxs1900.gestos.core` | La lógica que no necesita Android: la lista de pruebas, el clasificador de gestos, el giro, los resultados, los guiones de dedos simulados y el informe en JSON | En el ordenador (`app/src/test`) |
| App | `io.github.eliaxs1900.gestos` | Las pantallas, las vistas que dibujan y reciben los toques, los detectores de Android y lo que se guarda | En un emulador o dispositivo (`app/src/androidTest`) |

El núcleo no importa nada de `android.*`. Así sus pruebas corren en la JVM en un segundo, y el
mismo código sirve para la app, la demostración, la autoprueba y las pruebas automáticas.

## Núcleo

| Clase | Qué hace |
|---|---|
| `Gesture` | Las 17 pruebas: id estable, categoría, dedos y dónde se hacen (la foto, las fichas o el borde) |
| `GestureClassifier` | Decide, al levantar el último dedo, si fue un arrastre, un lanzamiento, un toque o un deslizamiento con varios dedos, con sus umbrales |
| `RotationTracker` | Mide el giro de la recta entre los dos primeros dedos y cuándo empieza a contar (12°) |
| `Geometry` | Ángulos, distancias y direcciones |
| `Results` | El estado de cada prueba (pendiente, superada, no funciona, omitida), cuántas veces, cuándo y lo medido. Se guarda como texto línea a línea |
| `Script`, `ScriptBuilder`, `Route`, `Scripts` | Los guiones de dedos simulados: qué dedos bajan, por dónde van y cuándo suben |
| `Report`, `Json` | El informe en JSON |

## App

| Clase | Qué hace |
|---|---|
| `BaseActivity` | Lo común a las pantallas: el idioma, los extras de adb y repintarse cuando cambian los resultados |
| `MainActivity` | La lista de pruebas |
| `TestActivity` | Una prueba: ficha, demostración, zona y barra de abajo |
| `PlaygroundActivity` | La zona libre, con todas las pruebas a la vista |
| `FingersActivity` | Ver los dedos a pantalla completa |
| `ReportActivity` | El informe: texto, JSON, compartir y guardar |
| `Session` | El estado de la app (resultados, último gesto, dedos a la vez, muestras por segundo). Avisa a la pantalla abierta y escribe en logcat |
| `FingerView` | Dibuja cada dedo con su rastro, los puntos agrupados por Android, los dedos cancelados y la franja de datos. Cuenta los dedos |
| `GestureAreaView`, `PhotoCard`, `GestureTracker` | La zona con la foto: los detectores de Android (`GestureDetector`, `ScaleGestureDetector`) más el giro y el clasificador del núcleo |
| `ChipsView` | Las fichas y las cestas para arrastrar y soltar, con uno o varios dedos |
| `BackWatcher` | Recibe «atrás» del sistema (Android 13 o posterior) para que la app no se cierre, y en Android 14 o posterior ve el avance y el borde |
| `DemoView` | La demostración: reproduce el guion en pequeño |
| `ScriptPlayer`, `SelfTest` | Convierten un guion en eventos de Android y lo entregan a una vista: la autoprueba |
| `ChecklistView`, `ProgressStripView` | La lista en dos columnas de la zona libre y la barra de colores de la lista |
| `Lang`, `Texts`, `Ui` | Idioma de la app, textos de cada prueba y piezas comunes de las pantallas |

## Un gesto, de principio a fin

1. Android entrega los toques a la vista donde se hace la prueba (`onTouchEvent`).
2. `FingerView` dibuja cada dedo y le dice a `Session` cuántos dedos hay. Con cinco a la vez,
   `FIVE` queda superada.
3. En la zona de la foto, `GestureTracker` pasa el evento a los detectores de Android, al giro y
   a lo que mide el clasificador. La foto se mueve, se amplía o gira.
4. Al reconocer un gesto, `Session.hit` lo apunta en `Results`, lo escribe en logcat y avisa a
   la pantalla abierta, que se repinta.
5. Al levantar el último dedo, el clasificador decide si fue un arrastre, un lanzamiento o un
   gesto de varios dedos. Si se quedó cerca de un umbral, `Session.note` lo dice.

## Decisiones

- **Los detectores de Android, no unos propios.** Lo que se prueba es lo que verán las apps. El
  giro y los gestos de varios dedos no los trae Android, y se miden aparte con umbrales escritos
  en [pruebas.md](pruebas.md).
- **Una actividad por pantalla y una vista propia por zona.** Sin fragmentos ni bibliotecas: la
  app es pequeña y así cualquiera la lee de arriba abajo.
- **Sin permisos.** El informe se guarda en la carpeta de la app y se comparte con el menú del
  sistema.
- **Las pantallas no se vuelven a crear al girar** (`configChanges`), para no perder un gesto a
  medias.
- **Tema claro fijo**, para que las capturas y los vídeos de dos dispositivos se vean iguales.
- **Ids en inglés y textos traducidos.** Los ids (`PINCH_OUT`), el formato de logcat y las claves
  del informe no cambian con el idioma.

## Compilar

| Pieza | Versión |
|---|---|
| Gradle | 9.8.1 (wrapper con su suma oficial) |
| Plugin de Android | 9.4.1 |
| SDK | compila con la 37, funciona desde la 30 (Android 11) |
| Java | 17 |

Todos los avisos de `javac` son errores (`-Xlint:all -Werror`). La única excepción es el aviso
sobre las clases ya compiladas de AndroidX Test. Las versiones están en
`gradle/libs.versions.toml`.
