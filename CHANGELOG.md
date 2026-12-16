# Changelog

> **Alcance:** Artemis 2026 es la edición para **móvil y tablet**. Las entradas
> históricas pueden mencionar Android TV; la edición TV es un proyecto separado.

## Artemis 2026 1.0.9 - 2026-12-16

- Recarga las imágenes de las tarjetas al volver de una sesión y al recuperar
  la conexión con el host. Las tarjetas almacenadas siguen disponibles sin conexión.
- Corrige la cancelación de cargas de imágenes y protege la caché frente a
  descargas interrumpidas.
- Agrupa las actualizaciones de la cuadrícula por ID y libera los ejecutores
  al cerrar la vista.
- Añade tres pruebas de regresión de caché. Suite nonRoot: 80 pruebas sin fallos
  con y sin 3D.
- Version `1.0.9` (versionCode `10`).
## Artemis 2026 1.0.8 - 2026-12-08

- **Anuncio del mando al conectar el stream:** el cliente envía ahora la
  llegada de todos los mandos conectados en `connectionStarted()` y al
  reconectar, en lugar de esperar al primer botón/joystick. RetroBat /
  EmulationStation y otros frontends detectan el mando virtual desde el
  arranque.
- Los mandos del driver USB se anuncian en `deviceAdded()`.
- Version `1.0.8` (versionCode `9`).

## Artemis 2026 1.0.7 - 2026-12-02

- **Tablet action sheets, deployment fixed again:** 1.0.6 changed the internal
  `design_bottom_sheet` layout params before the first measure, leaving the sheet
  at zero height. The header, status and actions never appeared. The sheet now
  keeps Material's params during the first measure, expands after `show()` and
  is wrapped in a scrollable container.
- **Tablet side alignment:** Material's 640 dp sheet and the 560 dp content were
  drawing two nested panels with 40 dp bands at each side. The sheet itself is
  now capped to 560 dp after `show()`; background, shadow and content share the
  same edges. Phone layout is unchanged.
- **PC and app selectors unified:** the PC grid now has the same selection
  indicator as the app grid; both use a 3 dp amber `MaterialCardView` stroke,
  which is also visible in touch mode (where `listSelector` alone is not drawn).
  The highlight is cleared on dismissal and when cards are recycled.
- **Long action lists:** both action sheets are scrollable, so all actions remain
  reachable on short/landscape screens and with large font sizes.
- **In-game menu:** options are built before the dialog is shown and executed by
  index instead of comparing translated labels. No more empty first frame or
  duplicate-label misrouting.
- **Mouse mode selector:** the active mode is marked with a check mark.
- **D-pad/mando:** action rows are focusable on tablets.
- Added the tablet side-alignment regression check. Test suite: **77 tests,
  0 failures**. Lint: **0 errors**.
- Version `1.0.7` (versionCode `8`).

## Artemis 2026 1.0.6 - 2026-12-02

- **Tablet action sheets:** fixed the bottom sheets not deploying correctly on
  tablets. The sheet is wrapped in a `CoordinatorLayout`, so the code was setting
  its width but never its gravity; it is now configured after `setContentView()`
  and before `show()`, with the correct bottom/center gravity.
- **App selection indicator:** added the TV-style focused/selected outline from
  the TV build (`tv_grid_selector`) to the normal and small app grids. Tapping or
  long-pressing a card keeps it highlighted while the action sheet is open.
- Added a tablet bottom-sheet regression test. Test suite: **76 tests, 0 failures**.
- Version `1.0.6` (versionCode `7`).

## Artemis 2026 1.0.5 - 2026-12-02

Support-release update on top of 1.0.4.

- Added a **Support** entry to the PC list overflow menu and to
  **Settings › Misc**, linking to Buy Me a Coffee. It opens the default browser
  on phones/tablets and the internal HTTPS WebView on Android TV.
- The integration adds no manifest permissions; the URL is opened with
  `ACTION_VIEW`/the existing `HelpActivity` fallback.
- Added the project support link to `README.md` and `.github/FUNDING.yml`.
- Completed the new strings for every shipped locale: English, Spanish, Russian,
  Simplified Chinese and Traditional Chinese (720 keys, 100 %).
- Added four regression tests for the support preference, the menu item, the
  browser intent and the Android TV fallback. Test suite: **75 tests, 0 failures**.
- Version `1.0.5` (versionCode `6`).

## Artemis 2026 1.0.4 - 2026-11-30

Maintenance release focused on correctness, security and build reliability.

- Packaging: the default build remains the **full 3D app**, now generating both
  **ARM ABIs** (`arm64-v8a`, `armeabi-v7a`) plus the ARM-only **universal** APK
  in one pass. `Artemis-1.0.4-universal.apk` is the universal full build. An
  optional `-Plite` build drops MiDaS, OpenCV and LiteRT and names the APKs
  `Artemis-...-lite-*`; the 3D preference is disabled with an explanatory
  summary there.
- **ARM-only release:** x86/x86_64 are no longer built, packaged or published.
  The universal APK now contains only arm64-v8a + armeabi-v7a and drops from
  ~102.4 MB to ~50.6 MB (lite: ~13.5 MB to ~9.7 MB). The export task fails if
  any APK still contains non-ARM native libraries, and
  `tools/verify_release.py` validates the whole `Release` folder and writes
  `SHA256SUMS.txt`.
- **Release layout:** `Release` contains only the six publishable ARM APKs and
  the release documents, without duplicate aliases. Debug APKs are exported to
  `Debug` (outside `Release`) and are not published. Historical x86/x86_64 APKs
  live in `obsoleto-x86`.
- Added GitHub Actions CI (lint, unit tests and full/lite APK builds) and removed
  the stale AppVeyor configuration.
- Hardened the FileProvider paths and restricted the in-app documentation WebView
  to HTTPS.
- Added Gradle distribution SHA-256 verification.
- Completed the Spanish, Russian, Simplified Chinese and Traditional Chinese
  translations (717 keys, 100%). Only fully translated locales are packaged;
  partial translations remain in the source tree but are filtered out of the APK
  so Android falls back cleanly to English instead of mixing languages.
- Added `tools/check_translations.py` (missing keys, placeholders, language
  selector and `locales_config.xml`) and wired it into CI.
- Moved hardcoded UI strings to resources and marked virtual-keyboard keycaps as
  intentionally non-translatable.
- Fixed multi-controller axis fusion: analog axes and triggers are no longer
  combined with bitwise OR. This corrects phantom stick drift when a controller
  is split across Android input devices or when the on-screen controller is
  active. Trigger values are compared as unsigned 0..255 values.
- Restored the normal `CAPTURE_KEYBOARD` permission and added a defensive
  permission check/SecurityException guard for Android 16.1+ native keyboard
  capture. `lint` now reports 0 errors.
- Moved the client private key, certificate and UID to no-backup storage with a
  transparent migration for existing installations. The private key, legacy
  files and pairing database are excluded from Auto Backup and device transfer.
- Hardened `PosterContentProvider`: canonical `/boxart/{uuid}/{appId}` matching,
  UUID/app-id validation and canonical-path containment.
- Malformed render mode, mouse mode and FPS preferences now fall back safely
  instead of crashing at startup or stream start.
- Removed unnecessary reflection around `forceTightThresholds`.
- Reduced the Prevent Packet Loss keepalive from 50 packets/s (20 ms) to one
  packet every 5 seconds.
- Release export now runs only after a successful assemble and refuses to
  publish an unsigned APK.
- Enabled resource shrinking, disabled minification for debug builds and
  disabled GWP-ASan in release builds.
- Added regression tests for axis fusion, identity migration, backup-safe
  storage, provider validation and preference parsing.
  Test suite: **71 tests, 0 failures**.
- Documented the **Fit**, **Fill** and **Stretch** video scale modes and added
  the Spanish labels for **Video Scale Mode**, **Fit**, **Fill** and **Stretch**.
- Version `1.0.4` (versionCode `5`).

## Artemis 2026 1.0.3 - 2026-11-21

UI update for application cards and Apollo branding.

- Application cards now use a full-poster `fitCenter` foreground with a
  darkened, center-cropped copy behind it, matching the Apollo Web UI cards
  without cropping square or landscape artwork.
- Pairing and host-discovery help strings now refer to **Apollo** instead of
  Sunshine across the localized string resources. Launcher export labels are
  now generic or refer to Apollo.
- Version `1.0.3` (versionCode `4`); release APKs signed for `arm64-v8a`,
  `armeabi-v7a`, `x86_64` and universal.

## Artemis 2026 1.0.2 - 2026-11-21

Corrección definitiva del bloqueo de Play Protect.

- Eliminado el servicio de accesibilidad `KeyboardAccessibilityService` y su
  configuración `res/xml/keyboard_accessibility_service.xml`. Play Protect bloquea
  las apps instaladas desde Internet que declaran `ACCESSIBILITY`, aunque el servicio
  sea opcional y la app nunca lo active.
- Eliminadas las cadenas `keyboard_service_label` y `accessibility_description_text`
  de los idiomas que las tenían.
- El teclado físico sigue funcionando mediante `KeyEvent` y la API
  `SemWindowManager` de Samsung. La captura nativa de Android 16.1+ requiere
  `CAPTURE_KEYBOARD` (nivel normal, no incluido en la lista de Play Protect); se
  omite en 1.0.2 para minimizar permisos y puede restaurarse si hace falta.
- El APK final ya no contiene servicios de accesibilidad ni permisos sensibles.
  Solo conserva permisos habituales: red, notificaciones, vibración, wake lock,
  estado de Wi-Fi y EPG de TV.
- Versión `1.0.2` (versionCode `3`).
- APKs firmados para `arm64-v8a`, `armeabi-v7a`, `x86_64` y universal.

## Artemis 2026 1.0.1 - 2026-11-21

Corrección de instalación y Play Protect.

- Eliminado el permiso `CAPTURE_KEYBOARD`, que el Artemis original no declara. El
  código sí lo usa para la captura nativa de Android 16.1, pero se retiró para
  minimizar permisos; no está en la lista de Play Protect.
- Eliminados los permisos heredados de `org.tensorflow.lite.gpu.api`:
  `READ_PHONE_STATE`, `READ_EXTERNAL_STORAGE` y `WRITE_EXTERNAL_STORAGE`.
- Se conservó el servicio de accesibilidad para captura de teclado, igual que Artemis
  original. Esta decisión fue insuficiente: el servicio seguía disparando el bloqueo
  de Play Protect y se retiró en 1.0.2.
- APKs arm64, armv7, x86_64 y universal firmados.
- Verificado en Android 13 y 16 x86_64: instalación y arranque correctos.

## Artemis 2026 1.0.0 - 2026-11-20

Primera release pública del fork Artemis 2026, basada en Artemis 20.2.7 y Moonlight v12.2.

### Identidad y publicación

- Nuevo `applicationId`: `com.leonidas10009.artemis2026`.
- Etiqueta unificada **Artemis** para debug y release.
- APKs de release firmados; keystore y contraseña fuera del repositorio.
- APKs publicados para `arm64-v8a`, `armeabi-v7a` y `x86_64`.
- Soporte Android TV mediante `LEANBACK_LAUNCHER` y banner de TV.

### Interfaz

- Tokens y estilo Apollo 2026.
- Toolbar, búsqueda, tarjetas de PCs/apps, estados vacíos y skeletons de carga.
- Hoja de acciones para apps (UI-05).
- Diseño responsive móvil/tablet con recursos `sw600dp` (UI-22).
- Perfiles como tarjetas con estado activo y cuadrícula en tablet.
- Icono Artemis 2026 con fondo original y foreground adaptativo al 78%.

### Funciones

- Energía remota desde la página del PC: apagar, reiniciar y cancelar apagado.
  - Requiere Apollo 1.0.1 o posterior y permiso `server_cmd`.
- Acciones de app: iniciar/reanudar, cerrar, cerrar e iniciar, ocultar/mostrar,
  detalles, acceso directo y exportación `.art`.

### Base y correcciones

- Base Artemis 20.2.7 + Moonlight v12.2.
- Núcleo `moonlight-common-c` fusionado y vendorizado.
- Toolchain: AGP 9.4.0, Gradle 9.7.1, compileSdk 37, targetSdk 36,
  NDK 29.0.14206865 y Java 17.
- Corrección del resumen español de deadzone.
- Exportación automática de APK a `Release/`.

### Limitaciones conocidas

- La tarea de tests unitarios está pendiente de estabilizar en Windows/Gradle
  (fallo del worker: `ClassNotFoundException: Files`).
- Falta prueba en tablet/TV físico y la prueba end-to-end de energía.
- El APK release no se publica en Google Play; solo GitHub Releases.
