# Artemis 2026

[![Release](https://img.shields.io/github/v/release/leonidas10009/Artemis-2026?label=release)](https://github.com/leonidas10009/Artemis-2026/releases)
[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-blue.svg)](LICENSE.txt)
[![Platform](https://img.shields.io/badge/platform-Android%20%7C%20Android%20TV-green)](https://github.com/leonidas10009/Artemis-2026/releases)
[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-support-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/leonidas10009)

Cliente Android de streaming para **Apollo/Sunshine**, basado en **Artemis (Moonlight Noir)** y **Moonlight**.

> **Versión:** `1.0.9` (versionCode `10`)
> **Paquete release:** `com.leonidas10009.artemis2026`  
> **Paquete debug:** `com.leonidas10009.artemis2026.debug`  
> **Base:** Artemis `20.2.7` + Moonlight `v12.2` (`b48494c`)  
> **Repositorio:** <https://github.com/leonidas10009/Artemis-2026>  
> **Releases:** <https://github.com/leonidas10009/Artemis-2026/releases>  
> **Memoria técnica:** [`MEMORIA_ARTEMIS.md`](MEMORIA_ARTEMIS.md)

**Este es un fork no oficial.** No está afiliado a ClassicOldSong, Moonlight Stream ni LizardByte.

## Apoyar el proyecto

Si Artemis 2026 te resulta útil, puedes [invitarme a un café](https://buymeacoffee.com/leonidas10009). Tu apoyo ayuda a mantener el desarrollo y las releases.

**Documentación:** [Apollo 2026 docs](https://leonidas10009.github.io/apollo-2026-docs/) · [Guía de Android (móvil/tablet)](https://leonidas10009.github.io/apollo-2026-docs/es/artemis-2026-android/)

**Edición TV:** [Artemis TV](https://github.com/leonidas10009/artemis_android_tv) es la compilación para Android TV, con interfaz D-pad y el arreglo de pantalla negra HEVC en Amlogic. [Guía de Artemis TV](https://leonidas10009.github.io/apollo-2026-docs/es/android-tv/) · [Guía del arreglo](https://leonidas10009.github.io/apollo-2026-docs/es/moonlight-amlogic-pantalla-negra/).

## Origen y atribución

- **Moonlight original:** <https://github.com/moonlight-stream/moonlight-android>
- **Artemis / Moonlight Noir:** <https://github.com/ClassicOldSong/moonlight-android>
- **Apollo 2026 (host de este fork):** <https://github.com/leonidas10009/Apollo_2026>
- **Apollo original:** <https://github.com/ClassicOldSong/Apollo>
- **Este fork:** <https://github.com/leonidas10009/Artemis-2026>
- **Licencia:** GPL-3.0. Consulta [`LICENSE.txt`](LICENSE.txt).

## Descargas e instalación

Los APKs se publican en [GitHub Releases](https://github.com/leonidas10009/Artemis-2026/releases) y están firmados con la clave de release del proyecto.

La compilación **por defecto** es la app completa con 3D, como las builds anteriores.
Además se genera una variante **lite opcional** con `-Plite`.

- **App completa (por defecto):** `Artemis-1.0.9-<abi>.apk` (solo ARM) y
  `Artemis-1.0.9-universal.apk`. El universal es el **recomendado** si dudas de
  la ABI.
- **Lite opcional:** `Artemis-1.0.9-lite-<abi>.apk` y
  `Artemis-1.0.9-lite-universal.apk`.

Cada compilación genera **APKs por ABI ARM + universal ARM** en la misma pasada:

| APK completo (3D) | Uso recomendado |
|---|---|
| `Artemis-1.0.9-universal.apk` | **ARM completa**: arm64-v8a + armeabi-v7a (recomendado) |
| `Artemis-1.0.9-arm64-v8a.apk` | Móviles/tablets/TV ARM de 64 bits |
| `Artemis-1.0.9-armeabi-v7a.apk` | Móviles/tablets/TV ARM de 32 bits |

| APK lite (`-Plite`) | Uso recomendado |
|---|---|
| `Artemis-1.0.9-lite-universal.apk` | ARM completa sin 3D (recomendado) |
| `Artemis-1.0.9-lite-arm64-v8a.apk` | ARM de 64 bits sin 3D |
| `Artemis-1.0.9-lite-armeabi-v7a.apk` | ARM de 32 bits sin 3D |

> **Compatibilidad ARM:** `arm64-v8a` **no instala** en un móvil ARM de 32 bits.
> Usa `armeabi-v7a` o el **universal** si no sabes qué ABI tiene el dispositivo.
> El universal incluye **solo arm64-v8a y armeabi-v7a**.
>
> **Sin x86/x86_64:** Artemis 2026 se publica únicamente para Android ARM
> (móviles, tablets y TV). No se generan APKs para emuladores x86 ni Chromebooks.

### SHA-256

| APK completo | SHA-256 |
|---|---|
| `Artemis-1.0.9-arm64-v8a.apk` | `F5AEC7F5FE3D5958018069F2310340A0C9D681180BB11469F77AEC281E4410E4` |
| `Artemis-1.0.9-armeabi-v7a.apk` | `B06CD2CEC9F1C4D80E8D530000C0B8F914DFAB98528FD3C1C58806C241684B5F` |
| `Artemis-1.0.9-universal.apk` | `AD0C777011A55FC5A2CD8CEBD976EDED6998F1669C214A7A9422E08DCE6C670B` |

| APK lite | SHA-256 |
|---|---|
| `Artemis-1.0.9-lite-arm64-v8a.apk` | `837E276DAA9035E1BF97E5D3AC345F9AC669C8CAB82E42584AE35CA24A960939` |
| `Artemis-1.0.9-lite-armeabi-v7a.apk` | `E0A7064865320A7661D300E7E43C48665D22B855129B9A6B0A619AE038F4B2D1` |
| `Artemis-1.0.9-lite-universal.apk` | `CFA546D7FC0B271033ECBA0F0128E20BABF43973786DD44473C089992BD9939D` |

`Release/SHA256SUMS-1.0.9.txt` contiene los APKs completos y lite de esta release.
Los APKs de depuración viven en `Debug/`, fuera de `Release`, y no se publican.

El script `tools/verify_release.py` comprueba que los APKs de `Release` son
ARM-only y regenera `Release/SHA256SUMS.txt`.

### Android TV

El APK incluye la actividad **LEANBACK_LAUNCHER**, banner de TV y no exige pantalla táctil. Funciona en Android TV/Google TV con mando o gamepad; usa `arm64-v8a`, `armeabi-v7a` o el **universal ARM** según el dispositivo.

En cajas Amlogic (Xiaomi Mi Box, Onn 4K, Chromecast con Google TV), si HEVC muestra pantalla negra o unos 1 fps, usa **Artemis TV** o el modo H.264. Guía: [pantalla negra HEVC en Amlogic](https://leonidas10009.github.io/apollo-2026-docs/es/moonlight-amlogic-pantalla-negra/).

### Instalación

1. Descarga el APK correspondiente a la arquitectura del dispositivo.
2. Permite la instalación desde fuentes desconocidas para el navegador o gestor de archivos.
3. Instala y abre **Artemis**.
4. Añade o descubre tu PC con Apollo/Sunshine y empareja el cliente.

> El `applicationId` es distinto del Artemis oficial, así que puede convivir con él. No comparte datos ni emparejamientos con la app oficial.


### Play Protect

Si Android muestra **“Aplicación bloqueada para proteger tu dispositivo”** con el texto
“Esta aplicación puede solicitar acceso a datos sensibles”, el aviso lo genera Play
Protect y no la firma del APK.

Google bloquea las apps instaladas desde Internet (navegador, mensajería o gestor de
archivos) que declaran alguno de estos permisos: `READ_SMS`, `RECEIVE_SMS`, acceso a
notificaciones o **accesibilidad**. Artemis no usa SMS ni notificaciones. El detonante
era el servicio de accesibilidad `KeyboardAccessibilityService`, que se conservaba desde
el fork original aunque el código no lo activa.

- **1.0.2** elimina por completo el servicio de accesibilidad y su configuración.
  El APK final ya no declara `ACCESSIBILITY` ni permisos sensibles.
- **1.0.1** solo eliminó los permisos heredados de LiteRT y `CAPTURE_KEYBOARD`; el
  servicio de accesibilidad seguía presente y Play Protect podía seguir bloqueando.
- **1.0.4** restaura `CAPTURE_KEYBOARD`, que es un permiso **normal** y no forma
  parte de la lista de permisos sensibles de Play Protect. Se usa únicamente para
  la captura nativa de teclado de Android 16.1+ y el código lo comprueba antes de
  invocarlo. El servicio de accesibilidad sigue eliminado.
- Si Play Protect todavía muestra el aviso con el APK 1.0.9, puede deberse a la caché
  de reputación del paquete anterior: desinstala la versión bloqueada, reinicia el
  dispositivo e instala el **universal** (o `Artemis-1.0.9-armeabi-v7a.apk` si el
móvil es ARM de 32 bits). Como último
  recurso, desactiva temporalmente **Play Store → perfil → Play Protect → ajustes →
  Escanear apps con Play Protect**, instala y vuelve a activarlo.
- En Samsung, revisa también **Auto Blocker**; en Android 16, **Protección avanzada**.
- Alternativa: instalar por ADB con `verifier_verify_adb_installs=0` y restaurarlo después.
- Si el APK 1.0.9 sigue bloqueado pese a estar limpio, se puede presentar una
  apelación siguiendo la
  [guía oficial de Play Protect](https://developers.google.com/android/play-protect/warning-dev-guidance).

El teclado físico no depende de accesibilidad: Artemis usa `KeyEvent` y la API
`SemWindowManager` de Samsung. La captura nativa de Android 16.1+ usa
`CAPTURE_KEYBOARD` (permiso normal, no incluido en la lista de Play Protect) y
comprueba el permiso antes de llamar a la API para no romper el inicio del stream.


## Idiomas

La app se publica únicamente con traducciones **completas**:

| Idioma | Código |
|---|---|
| Inglés (base) | `en` |
| Español | `es` |
| Ruso | `ru` |
| Chino simplificado | `zh-CN` |
| Chino tradicional | `zh-TW` |

Las traducciones parciales (francés, alemán, italiano, etc.) permanecen en el
código para futuras revisiones, pero **no se empaquetan** hasta alcanzar el 100 %.
Si el dispositivo usa uno de esos idiomas, Android cae a inglés en toda la
interfaz, sin mezclar idiomas.

Verificación:

```powershell
python tools/check_translations.py
```

El script comprueba claves faltantes, placeholders, el selector de idioma y
`locales_config.xml`; CI lo ejecuta en cada push/PR.

## Novedades de la versión 1.0.9

- Las carátulas se recargan al volver de una sesión y al reconectar el host.
- Las tarjetas en caché siguen visibles mientras el host está desconectado.
- Se cancelan las cargas descartadas y se protege la caché ante descargas incompletas.
- La lista de aplicaciones se actualiza por ID en una sola operación.
- Versión 1.0.9 (versionCode 10).

## Novedades de la versión 1.0.8

- **Anuncio del mando al conectar el stream:** el cliente envía la llegada de
  todos los mandos conectados en `connectionStarted()` y al reconectar, en
  lugar de esperar al primer botón/joystick. RetroBat / EmulationStation y
  otros frontends detectan el mando virtual desde el arranque.
- **Driver USB:** los mandos detectados por el driver USB se anuncian en
  `deviceAdded()`, sin esperar a su primer input.
- **Regresión:** APKs completas y lite regeneradas y firmadas.
- Versión `1.0.8` (versionCode `9`).

## Novedades de la versión 1.0.7

- **Hojas de acciones en tablet:** corregido el fallo de 1.0.6 que dejaba la hoja
  con altura cero. El contenido va en un `NestedScrollView`, se expande tras
  `show()` y el ancho se aplica a la hoja completa (560 dp), no solo al contenido.
  Así desaparecen las bandas laterales de 40 dp y el panel queda alineado.
- **Selector de PCs y apps:** ambos usan el mismo borde ámbar de 3 dp al
  seleccionar una tarjeta; visible también en modo táctil. Se limpia al cerrar la
  hoja y al reciclar vistas.
- **Listas largas:** las hojas de acciones se pueden desplazar.
- **Menú en juego:** opciones construidas antes de mostrar el diálogo y
  ejecutadas por índice, sin depender de etiquetas traducidas.
- **Modo de ratón:** el modo activo aparece marcado con `✓`.
- **D-pad/TV:** las filas de las hojas son enfocables.
- **Regresión:** **77 pruebas, 0 fallos**; lint **0 errores**.
- Versión `1.0.7` (versionCode `8`).

## Novedades de la versión 1.0.6

- **Menús de acciones en tablet:** corregido el despliegue de las hojas de
  acciones de PC y apps. Material las envuelve en un `CoordinatorLayout`, así que
  ahora se configuran con ancho y gravedad `BOTTOM|CENTER_HORIZONTAL` correctos
  antes de mostrarlas.
- **Selección de apps:** las tarjetas usan el mismo indicador que la edición TV:
  relleno ámbar translúcido, borde de 3 dp y esquinas redondeadas. Al tocar o
  mantener pulsada una app, la tarjeta queda resaltada mientras se abre el menú.
- **Regresión:** nueva prueba de bottom sheet en tablet. Total **76 pruebas, 0 fallos**.
- Versión `1.0.6` (versionCode `7`).

## Novedades de la versión 1.0.5

- **Apoyar el proyecto:** nueva entrada **Apoyar** en el menú de PCs y en
  Ajustes › Varios, con enlace a Buy Me a Coffee. En móvil y tablet se abre en el
  navegador; en Android TV se usa el WebView interno, siempre sobre HTTPS.
- **Sin permisos nuevos:** el enlace usa `ACTION_VIEW`/WebView y no añade ningún
  permiso al manifiesto.
- **Traducciones:** los textos nuevos están completos en inglés, español, ruso,
  chino simplificado y chino tradicional (720 claves, 100 %).
- **Regresión:** cuatro pruebas nuevas cubren la preferencia, el menú, la apertura
  en navegador y el fallback de Android TV; total **75 pruebas, 0 fallos**.
- Versión `1.0.5` (versionCode `6`).

## Novedades de la versión 1.0.4

- **Empaquetado completo + lite opcional:** por defecto se compila la app completa
  con 3D, las dos ABI ARM y el universal ARM; `Artemis-1.0.4-universal.apk` es el
  universal completo. `-Plite` genera la variante sin 3D
  (`Artemis-1.0.4-lite-*`).
- **Release ARM-only:** se eliminan x86/x86_64 de la compilación y de la
  exportación. El universal completo pasa de ~102,4 MB a ~50,6 MB; el universal
  lite, de ~13,5 MB a ~9,7 MB.
- **Corrección de mandos:** los ejes y gatillos ya no se fusionan con OR bit a bit.
  Se elimina el “drift fantasma” cuando un mando está partido en varios dispositivos
  Android o cuando el controlador en pantalla está activo. Los gatillos se comparan
  como valores sin signo (0–255).
- **Teclado Android 16.1+:** restaurado `CAPTURE_KEYBOARD` (permiso normal) y añadida
  una comprobación defensiva antes de usar la captura nativa.
- **Seguridad:** la clave privada del cliente, el certificado y el UID se guardan en
  almacenamiento sin backup, con migración automática desde instalaciones anteriores.
  La clave, el UID antiguo y la base de hosts quedan excluidos de Auto Backup y de la
  transferencia entre dispositivos.
- **Proveedor de pósters:** validación estricta de UUID, app ID y ruta canónica.
- **Preferencias:** valores corruptos de render/mouse/FPS ya no pueden tumbar el
  arranque ni el inicio del stream; se usan valores por defecto seguros.
- **Release:** la exportación solo se ejecuta tras un ensamblado correcto y se niega a
  publicar un APK sin firmar. `shrinkResources` activo, debug sin minificar y GWP-ASan
  desactivado en release.
- **CI y hardening:** workflow de GitHub Actions para lint, tests y builds full/lite;
  checksum SHA-256 del wrapper de Gradle; FileProvider limitado a cache y
  external-cache; WebView de ayuda restringido a HTTPS.
- **Idiomas:** español, ruso, chino simplificado y chino tradicional al 100 %
  (717 claves). Solo se empaquetan idiomas completos; el resto cae a inglés.
  Añadido `tools/check_translations.py` y verificación en CI. Los textos
  hardcodeados de la interfaz pasan a recursos y las teclas del teclado virtual
  se marcan como no traducibles.
- **Tests:** 71 pruebas, 0 fallos, incluyendo regresión de fusión de ejes, migración de
  identidad, backup, proveedor y parseo de preferencias.
- Versión `1.0.4` (versionCode `5`).

## Novedades de la versión 1.0.3

- **Tarjetas de apps:** portada completa sin recorte, con fondo oscurecido de la
  misma imagen para rellenar el espacio sobrante, igual que la Web UI de Apollo.
- **Textos Apollo:** la ayuda de emparejamiento y la búsqueda de PCs ahora nombran
  Apollo en lugar de Sunshine. La exportación de lanzadores también usa etiquetas
  genéricas de Apollo.
- **1.0.2:** eliminado el servicio de accesibilidad que disparaba el bloqueo de Play
  Protect. El APK ya no declara `ACCESSIBILITY` ni permisos sensibles.
- **1.0.1:** eliminados `CAPTURE_KEYBOARD` y los permisos heredados de LiteRT
  (`READ_PHONE_STATE`, almacenamiento externo).
- Teclado físico mediante `KeyEvent` y Samsung `SemWindowManager`. La captura nativa
  de Android 16.1+ requiere `CAPTURE_KEYBOARD`, omitido para minimizar permisos.
- Base actualizada a Artemis `20.2.7` + Moonlight `v12.2`.
- Interfaz Apollo 2026: tokens, toolbar, tarjetas, búsqueda, estados vacíos y skeletons de carga.
- Hoja de acciones para apps: iniciar/reanudar, cerrar, ocultar/mostrar, detalles, acceso directo y exportar `.art`.
- Gestión remota de energía desde la página del PC: apagar, reiniciar y cancelar apagado.
  - Requiere Apollo `1.0.1` o posterior y el permiso `server_cmd` en el cliente.
- Diseño responsive para móvil y tablet, sin variantes excluyentes:
  - móvil: tarjetas de 176 dp;
  - tablet: tarjetas de 220 dp, hojas centradas y ajustes con ancho máximo.
- Icono Artemis 2026 con fondo original y foreground adaptativo.
- APKs firmados y nueva identidad de paquete.

Consulta [`CHANGELOG.md`](CHANGELOG.md) para el detalle.

## Requisitos

- Android 5.0+ (API 21).
- OpenGL ES 3.0.
- `arm64-v8a` o `armeabi-v7a`; si dudas, usa el APK universal ARM.
- No hay soporte publicado para x86/x86_64.
- Host Apollo/Sunshine accesible por red.
- **Apollo 2026** recomendado para pantalla virtual, portapapeles y comandos de energía:
  <https://github.com/leonidas10009/Apollo_2026>.

## Vídeo a pantalla completa: Fit, Fill y Stretch

La opción está en **Ajustes (⚙) → Vídeo → Modo de escala de vídeo**
(`Video Scale Mode`). La categoría **Vídeo** aparece plegada y muestra solo las
tres primeras opciones hasta que la expandes; el modo de escala está más abajo.

| Modo | Qué hace | Barras | Deformación | Pierde contenido |
|---|---|---|---|---|
| **Ajustar (Fit)** | Respeta la proporción del stream | Sí | No | No |
| **Rellenar (Fill)** | Escala respetando proporción y recorta el sobrante | No | No | Sí, los bordes |
| **Estirar (Stretch)** | Escala X e Y por separado hasta llenar | No | **Sí** | No |

### Pantalla completa sin barras y sin deformación

No se puede conseguir con un stretch no uniforme. Hay dos caminos correctos:

1. **Rellenar (Fill) en el cliente.** Es el “crop” local: llena la pantalla sin
   deformar, pero recorta los bordes. No requiere cambios en el servidor.
2. **Viewport + display virtual con la misma proporción.** El cliente pide una
   resolución con la proporción del móvil (por ejemplo `2400x1080`) y Apollo
   crea un display virtual con ese mismo modo. Así el juego/escritorio se
   renderiza directamente en esa proporción: sin barras, sin recorte y sin
   deformación. Requiere activar **Use virtual display** en Artemis, que
   SudoVDA pueda crear el modo y que el juego/emulador soporte esa proporción.

El servidor Apollo codifica al viewport solicitado, pero **preserva la
proporción de la captura y añade barras negras** si el monitor no coincide. Por
eso un `Stretch` del cliente también estira esas barras. Si el host sigue en un
monitor 16:9, usa **Fill** o configura el display virtual 20:9.

### Si no aparece la opción

- Expande la categoría **Vídeo**; por defecto solo muestra tres filas.
- En versiones anteriores a esta traducción, el título puede aparecer en inglés
  como **Video Scale Mode**.
- La opción es global, no está en el menú dentro de la partida.
- El antiguo ajuste **Ajustar vídeo a pantalla completa** se migra
  automáticamente a **Estirar (Stretch)**.

### Implementación

- `app/src/main/res/xml/preferences.xml`: preferencia `list_video_scale_mode`.
- `PreferenceConfiguration.java`: enum `ScaleMode` y migración del ajuste antiguo.
- `Game.java`: aplica el modo y permite layout bajo el notch en `Stretch`.
- `StreamContainer.java`: mide el surface y aplica `Fit`/`Fill`.

## Compilación

Requisitos:

- JDK 17+
- Android SDK Platform 37
- Android NDK `29.0.14206865`
- Gradle wrapper `9.7.1`

El núcleo `moonlight-common-c` está vendorizado; **no** hace falta ejecutar `git submodule update`.

```powershell
cd Artemis\moonlight-android-moonlight-noir

# App completa con 3D (por defecto): ABI ARM + universal ARM
.\gradlew.bat :app:assembleNonRoot_gameRelease --no-daemon

# Variante lite opcional (sin 3D): ABI ARM + universal ARM
.\gradlew.bat :app:assembleNonRoot_gameRelease -Plite --no-daemon
```

Salidas en `app/build/outputs/apk/nonRoot_game/release/`: APKs
`arm64-v8a`, `armeabi-v7a` y `app-nonRoot_game-universal-release.apk`.
La tarea copia las variantes ARM versionadas a `../Release/` y los APKs de
depuración a `../Debug/`. `Release` no contiene alias duplicados ni APKs debug.
No se generan APKs x86/x86_64. La app completa incluye MiDaS/OpenCV/LiteRT;
la lite no, y deshabilita el render 3D con un aviso.

> Tras cambiar la configuración de ABI, ejecuta `.\gradlew.bat :app:clean`
> una vez. La tarea de exportación rechaza cualquier APK que aún contenga
> librerías x86/x86_64 de una compilación anterior.

CI: `.github/workflows/android.yml` ejecuta lint, tests, builds full/lite y la
verificación ARM-only de los APKs en cada push/PR a `main`.

### Checklist de release

1. Actualizar `versionName`/`versionCode` en `app/build.gradle` y la documentación.
2. Ejecutar `:app:lintNonRoot_gameRelease` y `:app:testNonRoot_gameDebugUnitTest`.
3. Compilar la app completa y, si se publica, la lite. Cada compilación genera
   **las dos ABI ARM y el universal ARM**:
   ```powershell
   .\gradlew.bat :app:clean
   .\gradlew.bat :app:assembleNonRoot_gameRelease
   .\gradlew.bat :app:clean
   .\gradlew.bat :app:assembleNonRoot_gameRelease -Plite
   ```
   Salidas en `Release\`: `Artemis-1.0.9-arm64-v8a.apk`,
   `Artemis-1.0.9-armeabi-v7a.apk`, `Artemis-1.0.9-universal.apk`;
   para la lite, `Artemis-1.0.9-lite-*`. Los debug van a `Debug\`.
   No se generan x86/x86_64 ni alias duplicados.
4. Verificar firma, versión y ABIs:
   ```powershell
   apksigner verify --print-certs Release\Artemis-1.0.9-universal.apk
   apksigner verify --print-certs Release\Artemis-1.0.9-lite-universal.apk
   aapt2 dump badging Release\Artemis-1.0.9-universal.apk
   python tools\verify_release.py
   ```
   `verify_release.py` falla si aparece cualquier ABI distinta de
   `arm64-v8a`/`armeabi-v7a` y escribe `Release\SHA256SUMS.txt`.
5. Actualizar `README.md`, `CHANGELOG.md`, `MEMORIA_ARTEMIS.md` y
   `Release\LEEME_APK.txt` con los hashes de `SHA256SUMS.txt`.
6. Publicar los APKs de `Release` y los hashes en GitHub Releases; no subir
   `Debug`, keystore ni `keystore.properties`. Los APKs x86/x86_64 antiguos
   viven en `obsoleto-x86\` (raíz de `artemis_V2026`) y no se publican.

### Firma de release

La firma se lee de `keystore.properties` en la raíz del repo. Ese archivo y la keystore **no se versionan**.

```properties
storeFile=E:/ruta/segura/artemis-release.jks
storePassword=...
keyAlias=artemis
keyPassword=...
```

Si el archivo existe, Gradle firma automáticamente el release. Para verificar:

```powershell
apksigner verify --print-certs app\build\outputs\apk\nonRoot_game\release\app-nonRoot_game-arm64-v8a-release.apk
```

**Importante:** guarda la keystore y su contraseña en un lugar seguro. Sin ellas no se podrán publicar actualizaciones compatibles.

## Tests

```powershell
.\gradlew.bat :app:testNonRoot_gameDebugUnitTest --no-daemon
```

Estado actual: **77 tests, 0 fallos** y lint **0 errores** (341 warnings).
La suite cubre perfiles, fusión de ejes, preferencias, proveedor de pósters,
navegación, arranque y la hoja de acciones en tablet. También se validó en
emuladores de móvil y tablet y con build de release firmado.

## Seguridad

- Los comandos de energía usan `server_cmd` de Apollo y requieren un cliente emparejado con ese permiso.
- No concedas `server_cmd` a clientes no confiables.
- No expongas Apollo a Internet sin HTTPS/VPN.
- El APK de release está firmado; no publiques builds locales sin firmar.

## Características heredadas de Artemis

1. Botones virtuales personalizados con importación/exportación.
2. Resoluciones y bitrates personalizados.
3. Varios modos de ratón: normal, multitáctil, trackpad, desactivado y cursor local.
4. Skins de gamepad virtual y joystick libre.
5. Modo monitor externo.
6. Soporte de D-pad de Joy-Con.
7. Información de rendimiento simplificada.
8. Menú de juego con botón Atrás.
9. Comandos de acceso directo personalizados.
10. Cambio rápido de teclado en pantalla.
11. Modo retrato.
12. Visualización en la parte superior para plegables.
13. Ajuste de sensibilidad del trackpad virtual.
14. Vibración del dispositivo como alternativa a la del mando.
15. Página de depuración de mandos.
16. Soporte de trackpad táctil y desplazamiento.
17. Modo trackpad natural.
18. Distribuciones de teclado no QWERTY.
19. Tecla Meta rápida con el botón Atrás.
20. Corrección del bloqueo de FPS en algunos dispositivos.
21. Modos de escala de vídeo: ajustar, rellenar y estirar.
22. Pan/zoom de la vista.
23. Rotación de pantalla en juego.
24. Salida directa de la app.
25. Soporte de scroll en Samsung DeX.
26. Clic/scroll/click derecho correctos en tablets con cursor local.
27. Pantalla virtual con Apollo.
28. Comandos de servidor con Apollo.
29. Sincronización de portapapeles con Apollo.
30. SBS 3D para pantallas externas.

## Créditos

- **Moonlight original:** Cameron Gutman, Diego Waxemberg, Aaron Neyer, Andrew Hennessy y colaboradores de Moonlight Stream.
- **Artemis / Moonlight Noir:** ClassicOldSong y colaboradores.
- **Apollo:** ClassicOldSong y colaboradores.
- **Este fork Artemis 2026:** leonidas10009.

Moonlight nació como proyecto de estudiantes de [Case Western](http://case.edu) en [MHacks](http://mhacks.org).
