# Cambios

Formato: [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/). Versiones:
[versionado semántico](https://semver.org/lang/es/).

## Sin publicar

## 2.0.0 — 2026-12-13

Primera versión libre. La app se rehace desde cero, con la estructura de las baterías de pruebas
libres más usadas (ver [docs/referencias.md](docs/referencias.md)).

### Añadido

- **Lista de pruebas** por categorías, con el estado de cada una (✓ ✗ – ○), el resumen, una barra
  de colores y lo que la pantalla táctil dice admitir.
- **Una pantalla por prueba:** cómo se hace, cuándo se supera (el criterio, con sus números), una
  demostración con dedos simulados y la barra «No funciona · Omitir · Siguiente». También con el
  teclado: Intro, F y S.
- **Ver los dedos:** los datos de cada dedo, el máximo a la vez y las muestras por segundo.
- **Informe:** dispositivo, pantalla, tacto y cada prueba. Se comparte como texto, se copia en
  JSON y se guarda en la carpeta de la app (`informe.json` e `informe.txt`).
- «Cinco dedos a la vez» cuenta en cualquier pantalla de la app, también en «Ver los dedos».
- Avisos cuando un gesto se queda cerca: pellizco pequeño, giro de menos de 12°, toque con varios
  dedos demasiado largo.
- Con `--es variante original`, las pruebas de varios dedos avisan de que lo esperado es que no
  funcionen.
- Pedir confirmación antes de reiniciar.
- Idioma de la app (español o inglés) elegible desde la propia app y desde los ajustes de
  Android 13 o posterior.
- Pruebas automáticas: 33 en el ordenador y 23 en el dispositivo, con los mismos guiones de dedos
  simulados que la demostración y la autoprueba.
- Con «Quitar animaciones» (Accesibilidad) o la escala de animación a 0, la demostración no se
  mueve: dibuja de una vez el recorrido de cada dedo.
- Icono adaptable, con capa monocroma.
- Documentación, licencia EUPL v. 1.2 y ficheros para contribuir.

### Cambiado

- El paquete pasa a ser `io.github.eliaxs1900.gestos`.
- La pantalla con todas las pruebas a la vez es ahora la **zona libre**
  (`.PlaygroundActivity`). La autoprueba está allí.
- Los resultados se guardan al cerrar la app.
- El visor de dedos es propio y dibuja también los dedos cancelados y los puntos que Android
  agrupa en un evento.

## 1.0 — 2026-12

Versión interna, sin publicar: una sola pantalla con todos los gestos, para comparar el
emulador de Android con multitáctil y el original.
