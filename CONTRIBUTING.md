# Contribuir a Gestos

Gracias por querer ayudar. Hay tres formas, de la más sencilla a la más trabajosa.

## 1. Mandar el informe de un dispositivo

Es lo que más ayuda: saber qué gestos reconoce Android en cada pantalla.

1. Haz las pruebas en tu dispositivo (o en un emulador) y abre el **Informe**.
2. Pulsa **Copiar JSON**.
3. Abre una incidencia con la plantilla «Resultado de un dispositivo» y pega el JSON.

El informe no lleva nada personal: marca y modelo del dispositivo, versión de Android, idioma,
tamaño de pantalla y los resultados.

## 2. Avisar de un fallo o proponer una mejora

Abre una incidencia con su plantilla. Para un fallo, ayuda mucho:

- qué prueba, y qué hiciste exactamente;
- el informe en JSON;
- las líneas de logcat con la etiqueta `Gestos` (`adb logcat -s Gestos:I`).

Para una prueba nueva, cuenta qué gesto es, qué apps lo usan y cuándo debería superarse.

## 3. Cambiar el código

```bash
./gradlew testDebugUnitTest assembleDebug
```

```bash
./gradlew connectedDebugAndroidTest
```

La segunda necesita un emulador o un dispositivo conectado.

Antes de abrir una solicitud de cambios:

- Las pruebas pasan y `javac` no da avisos: los avisos son errores (`-Xlint:all -Werror`).
- La lógica que no necesita Android va en `core`, con su prueba en `app/src/test`.
- Una prueba nueva lleva su guion de dedos simulados en `core/Scripts.java`. Ese guion sirve para
  la demostración, la autoprueba y `InjectedGesturesTest`.
- Los textos van en `res/values/strings.xml` (inglés) y en `res/values-es/strings.xml` (español),
  con los mismos nombres. Los ids de las pruebas, las líneas de logcat y las claves del informe
  no se traducen ni cambian.
- Cada fichero nuevo lleva la cabecera SPDX:
  `// SPDX-License-Identifier: EUPL-1.2` y `// SPDX-FileCopyrightText: <año> <tu nombre>`.
- Apunta el cambio en [CHANGELOG.md](CHANGELOG.md), en «Sin publicar».
- Sin bibliotecas nuevas en la app. Si hace falta una, explica por qué en la solicitud.
- Si te has basado en otro proyecto, cítalo en [docs/referencias.md](docs/referencias.md), con
  su licencia y su commit. No copies código con una licencia incompatible con la EUPL.

El estilo es el del código que ya hay: Java 17, cuatro espacios, líneas de hasta 120 caracteres
y comentarios en español que explican el porqué.

## Licencia de las contribuciones

Al contribuir, aceptas que tu aportación se publique con la licencia del proyecto,
[EUPL v. 1.2](LICENCIA).

## Convivencia

Este proyecto sigue un [código de conducta](CODE_OF_CONDUCT.md).
