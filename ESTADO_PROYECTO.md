# ESTADO_PROYECTO — ElKing StackRecents

> **Actualizado:** 2026-12-20  
> **Carpeta raíz:** `C:\Users\elkin\Documents\ElKingTech-StackRecents-TempRoot`  
> **Paquete:** `com.elkingtech.stackrecents` · **Repo GitHub:** `Elkin151123/ElKingTech-StackRecents-TempRoot`  
> **Skills compartidas:** `liquid-glass-maestro` (v3.2.1), `compatibilidad_andorid` (API 33–36) *(opcional: `motion-maestro`)*

---

## 1. Objetivo actual y versión activa
Módulo LSPosed/Xposed (Temp-Root Safe, sin requerir permiso `su`) que transforma la pantalla de Recientes del Launcher en una pila 3D fluida estilo iOS, con app de configuración bajo **Liquid Glass v3.2.1** (5 modos oficiales, fondo ambiental AMOLED y física táctil *squish*).

* **Versión activa local:** `1.1.0-beta.4` (`versionCode=113`) — **Validado físicamente en Android 16 (API 36) + Launcher `17.3.0.505` (`targetSdk=37`)** · **Android 13–15 (API 33–35) solo por análisis estático (`/compatibilidad_andorid`), sin prueba física** · `android:supportsRtl="false"` temporal; sin publicar aún en GitHub ni Telegram.
* **Último release público en GitHub:** `v1.1.0-beta.2` (pre-release, **172 descargas** al 2026-12-18; `beta.1`: **187 descargas**).

---

## 2. Arquitectura y rutas principales para leer primero
Toolchain **Java 11 puro** compilado con `build_apk.ps1` (`javac --release 11`, `aapt2`, `d8 --min-api 33`, `zipalign`, `apksigner`; **sin Gradle ni Kotlin**).

* **Entrada y UI:**
  * `app/AndroidManifest.xml`, `build_apk.ps1`
  * `app/src/com/elkingtech/stackrecents/StackPrefs.java`
  * `app/src/com/elkingtech/stackrecents/i18n/UiStrings.java` (8 idiomas indexados por `String[]`: `es`, `en`, `id`, `pt-BR`, `ru`, `zh-CN`, `hi`, `ar` + `Sistema / Auto`, 84 claves verificadas y aisladores BiDi LTR en `ar`)
  * `app/src/com/elkingtech/stackrecents/StackPrefs.java` (`KEY_LANG_CODE = "lang_code"` aditiva + `KEY_LANG_ES` sincronizada, detección dual `id`/`in` y variante `zh-CN`)
  * `app/src/com/elkingtech/stackrecents/MainActivity.java` (UI de 4 pestañas, píldoras Liquid Glass arrastrables en dock y presets, `LiquidGlassSwitch`, thumbs gota en `SeekBar`, diálogo selector de idioma con 8 endónimos, `android:supportsRtl="false"` temporal en manifiesto)
  * `app/src/com/elkingtech/stackrecents/StackPreviewView.java` (`LAYOUT_DIRECTION_LTR`, `FontMetrics` para `hi`/`ar`/`ru`, elipsis con `TextUtils.ellipsize`, pausa automática al ocultar `Pila`, 0 GC en `onDraw`)
  * `app/src/com/elkingtech/stackrecents/RomDetector.java`, `app/src/com/elkingtech/stackrecents/UpdateChecker.java`
* **Motor Liquid Glass v3.2.1:**
  * `app/src/com/elkingtech/stackrecents/glass/LiquidGlassUiEngine.java`
  * `app/src/com/elkingtech/stackrecents/glass/GravitySpecularController.java`
  * `app/src/com/elkingtech/stackrecents/glass/ThermalGlassGovernor.java`
* **Hook Launcher:**
  * `app/src/com/elkingtech/stackrecents/hook/StackRecentsHook.java`

---

## 3. Compatibilidad obligatoria (Android 13 a 16 / API 33 a 36)
> **Restricción crítica de pruebas:** el desarrollador **solo prueba físicamente en Android 16**. Los cambios en hooks del Launcher y shaders deben mantenerse seguros para **Android 13, 14 y 15 (API 33–35)**.

* **Scope dinámico:** en LSPosed/Vector el usuario debe activar *"Mostrar apps del sistema"* y marcar el Launcher detectado en pantalla (ej. `com.transsion.XOSLauncher`, `HiOSLauncher`).
* **AGSL:** `SURFACE_OPTICAL_AGSL` protegido con `safePow(x, e)`, `effN -> 2.0`, `pow(5.0)` diagonal `30°`/`210°`, `hash12` corregido a `float3(p.x, p.y, p.x)` para SkSL API 33, respaldo `SURFACE_LITE_API33_AGSL` y fallback 2D cacheado por tamaño/estilo.
* **Auditoría ejecutada:** `audit_android_compat.py` devuelve **`WARNINGS: 0 | INFOS: 0`** (`AUDIT_EXIT=0`, 16 archivos). **API 33 a 35 sin prueba física.**

---

## 4. Decisiones cerradas y enfoques ya descartados
* **Sin permiso `su`:** no se solicita root en la app de ajustes; se guía al usuario a usar *"Info del Launcher" → Forzar detención*.
* **Autoría limpia y reglas permanentes:** mantener botón `RESTABLECER PREDETERMINADOS` (preservando `lang_es` y restaurando `KEY_UI_GLASS_STYLE` a `STYLE_ELKING_TECH`), `UpdateChecker`, `Reportar Bug`, Telegram, PayPal y mini-banner inferior.
* **Contraste en modo `FROSTED`:** `MainActivity` y `StackPreviewView` adaptan colores de texto a tinta oscura legible sobre vidrio claro.

---

## 5. Errores abiertos o tareas pendientes con prioridad
1. **[P1 — Issue GitHub `#2` abierto]** `Stack Recents not working on XOS 13 (Android 13) - com.transsion.XOSLauncher` (`@useplol109-tech`, 1 comentario).
2. **[P1 — Issue GitHub `#3` abierto]** `BUG IN HIOS LAUNCHER` (`@ahabluys282-code`, 1 comentario).
3. **[P2 — Issue GitHub `#4` abierto]** `make a tut` (`@malikmop796-oss`, 2 comentarios) — guía corta/tutorial de activación en Vector/LSPosed.
4. **[P2 — Diagnóstico automático]** Aún no integra `ElKingDiagLogger` / `DiagnosticReportExporter` como `BlurUI` y `WA LiquidGlass` (pendiente si se decide portar).
5. **[P2 — Validación física]** Probar `ElKingStackRecents_v1.1.0-beta.3.apk` antes de publicar Pre-Release en GitHub/Telegram.
6. **[P3 — Issue GitHub `#1` abierto]** Issue vacío (`@arsyilnovriadi01-ui`) — revisar cierre.

---

## 6. Última compilación confirmada y puntos a revisar en Android 13 a 15
* **Matriz de validación real:**
  * **Android 16 (API 36) — Infinix X6891 (`com.transsion.launcher3 16.3.x`, `sameLeftLayout=false`):** validado físicamente (UI 4 pestañas, 8 idiomas + `AUTO`, Liquid Glass interactivo, `Frosted`, `0` crashes).
  * **Launcher `com.transsion.launcher3 v17.3.0.505` (`targetSdk=37`) sobre base Android 16 — TECNO LI7 / X6886 (`sameLeftLayout=true`):** validado físicamente (hook `nativeTx` 1:1 al deslizar, `fanFactor` por `ov`, ocultamiento de cabecera trasera `icon_text`/`small_window`/`task_icon`, `ThermalGlassGovernor` en `Severo • 0.25x`, flechas `>`/`<`, `0` crashes). *(Nota: no se ha probado un SO Android 17 completo aún, solo el Launcher `17.3.0.505 / targetSdk 37`).*
  * **Android 13–15 (API 33–35):** **sin prueba física**; blindado únicamente por análisis estático con `compatibilidad_andorid` (`audit_android_compat.py` = **`WARNINGS: 0 | INFOS: 0`**).
* **APK confirmado:** `ElKingStackRecents_v1.1.0-beta.4.apk` (`86,809` bytes, `2026-12-20 11:44`, sin sobrescribir `beta.3`).
* **Verificaciones:** `BUILD_EXIT=0`, `apksigner verify --verbose` (`Verifies`, v3 `true`, 1 firmante), `audit_android_compat.py` (`WARNINGS: 0 | INFOS: 0` en 17 archivos), `validate_i18n.py` (`K_COUNT=84`, `I18N_ERRORS=0`, `0` desajustes `%s`, `0` errores BiDi `\u2066`/`\u2069`, `0` términos faltantes del glosario).
* **Ajustes finales de `beta.4`:** `LEFT`/`RIGHT` con `marginEnd` en `pvHeader`, `lHead` y `addInfoRow` para `ar`; flechas `→`/`←` reemplazadas por `>`/`<` en `UiStrings.java`; soporte aislado `sameLeftLayout` con `nativeTx` 1:1 en `StackRecentsHook.java`; `android:supportsRtl="false"` **temporal** en `AndroidManifest.xml` hasta validar vistas `Canvas` en RTL.
* **Nota:** `UpdateChecker.java` intacto (solo contiene URLs/headers técnicos, `"HTTP " + code` y nombre de excepción).
* **Puntos a revisar específicamente en Android 13–15 (API 33–35):**
  * Firmas y nombres de clases/campos del `RecentsView` en `com.transsion.XOSLauncher` (XOS 13/14/15) y `HiOSLauncher` (reportes `#2` y `#3`).
  * Comportamiento RTL en la curva, dock flotante e indicadores deslizantes.
  * Compilación y aspecto de `SURFACE_OPTICAL_AGSL` / `SURFACE_LITE_API33_AGSL` en GPUs Mali/Adreno de Android 13–15.
  * `WindowInsets` Edge-to-Edge en Android 15/16 y escalado de fuente hasta 200%.
