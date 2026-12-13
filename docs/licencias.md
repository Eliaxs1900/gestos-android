# Licencias

## Gestos

Todo el código, los textos, el icono y la documentación de este repositorio son obra de Elías
Martín ([Eliaxs1900](https://github.com/Eliaxs1900)). Se publican con la **Licencia Pública de la
Unión Europea (EUPL) v. 1.2**.

| Fichero | Qué es |
|---|---|
| [LICENCIA](../LICENCIA) | El texto oficial en español |
| [LICENSE](../LICENSE) | El texto oficial en inglés, idéntico al de [SPDX](https://spdx.org/licenses/EUPL-1.2.html) |

Cada fichero de código lleva una cabecera con su licencia y su autor, en el formato de
[SPDX](https://spdx.dev/learn/handling-license-info/):

```java
// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
```

### Qué permite la EUPL, en pocas palabras

Este resumen no sustituye al texto oficial:

- Usar, estudiar, copiar, cambiar y redistribuir la app, también con fines comerciales.
- Quien distribuya la app, cambiada o no, tiene que dar también el código fuente con la misma
  licencia o con una de las compatibles que enumera su anexo (por ejemplo, GPL v. 3, LGPL, MPL
  v. 2 o EPL).
- Ofrecer la app como servicio por red también cuenta como distribuirla.
- Tiene la misma validez en todas las lenguas oficiales de la Unión Europea.

## Lo que no es de Gestos

| Qué | Licencia | Dónde se usa |
|---|---|---|
| [JUnit 4](https://junit.org/junit4/) | EPL 1.0 | Solo en las pruebas en el ordenador; no va en la app |
| [AndroidX Test](https://developer.android.com/training/testing) (core, runner, ext.junit) y las bibliotecas que arrastra | Apache 2.0 | Solo en las pruebas en el dispositivo; van en el APK de pruebas, no en el de la app |
| [Gradle](https://gradle.org/) (wrapper) | Apache 2.0 | Para compilar; `gradle/wrapper/gradle-wrapper.jar` con su suma oficial |
| Emojis de las fichas (🍎 🍊 🍐 🍇) | — | Son caracteres de texto: los dibuja la fuente del dispositivo; la app no lleva imágenes de ellos |

La app que se instala solo lleva código de Gestos.

## Ideas de otros proyectos

Gestos se diseñó estudiando 35 proyectos libres. De ellos se tomaron ideas, no código: la lista
completa, con la licencia y el commit de cada uno, está en [referencias.md](referencias.md).

La versión 1 de Gestos, que no está en este repositorio, usaba para dibujar los dedos una clase
de la muestra BasicMultitouch de Google (Apache 2.0). Esta versión la sustituye por una propia
(`FingerView`).
