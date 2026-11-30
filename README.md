<div align="center">
  <img src="./assets/elkingtech_logo.jpg" alt="ElKing Tech Solutions Logo" width="480" />

  # [ElKing Tech] ElKing StackRecents — iOS Stacked Recents

  **Rey absoluto del sistema de tu equipo.**

  [![Version](https://img.shields.io/badge/Version-v1.0.0-00E5FF?style=for-the-badge)](https://github.com/Elkin151123/ElKingTech-StackRecents-TempRoot/releases)
  [![Framework](https://img.shields.io/badge/LSPosed%20%2F%20Vector-API%2093%2B-D4AF37?style=for-the-badge)](#)
  [![Risk](https://img.shields.io/badge/Riesgo-Cero%20Bootloop-00E676?style=for-the-badge)](#)
  [![Telegram](https://img.shields.io/badge/Telegram-ElKingTechSolutions-26A5E4?style=for-the-badge&logo=telegram)](https://t.me/ElKingTechSolutions)

  *Desarrollado por **Elkin Wilson Alejandro Dominguez (ELKIN)** — Santa Elena, Ecuador*

  [🇪🇸 Español](#-español) • [🇬🇧 English](#-english)
</div>

---

## 🇪🇸 Español

**ElKing StackRecents** es un módulo **LSPosed / Xposed** desarrollado por **ElKing Tech Solutions** para Android 12–16 que transforma el menú de **apps recientes (multitarea)** en una pila de tarjetas superpuestas estilo **iOS**, con vista previa interactiva en vivo y presets ajustables.

### ¿Por qué es 0% Bootloop y perfecto para Root Temporal?
* **Scope exclusivo del Launcher:** Solo se inyecta en el Launcher (`RecentsView`). **No** toca `Sistema Android` (`android`) ni `System UI` (`com.android.systemui`), por lo que es imposible que cause *bootloop* o pantalla negra.
* **Sin permiso `su` en KernelSU:** Lee las configuraciones mediante `XSharedPreferences` (`MODE_WORLD_READABLE`) directo desde LSPosed / Vector.
* **No necesitas reiniciar tras cambiar ajustes:** Basta forzar el cierre del Launcher (o abrir Recientes de nuevo tras unos segundos) para ver los cambios en vivo.
* **Vista previa en tiempo real + 3 Presets:** **iOS Clásico** (`42% / 8% / 74% / 14%`), **Compacto** (`54% / 10% / 68% / 18%`) y **Suave** (`28% / 5% / 82% / 8%`), además de deslizadores para superposición, escala, escala mínima trasera y atenuación.

### Launchers compatibles (`xposedscope` preconfigurado)
* **TranssionOS:** `com.transsion.XOSLauncher` (Infinix XOS) y `com.transsion.hilauncher` (Tecno HiOS)
* **AOSP / Pixel:** `com.android.launcher3`, `com.google.android.apps.nexuslauncher`
* **Otros Launchers basados en Quickstep:** `com.sec.android.app.launcher`, `com.miui.home`

### Guía de Instalación
1. Asegúrate de tener activos **ReZygisk** (o `ZygiskNext`) + **LSPosed / Vector**.
2. Descarga e instala **`ElKingStackRecents_v1.0.0.apk`** desde [**Releases**](https://github.com/Elkin151123/ElKingTech-StackRecents-TempRoot/releases).
3. Abre **LSPosed / Vector** → **Módulos** → activa **`ElKing StackRecents`** y verifica que tu Launcher esté marcado en el *Scope*.
4. Ve a **Ajustes → Aplicaciones → tu Launcher** y pulsa **Forzar detención** (no necesitas reiniciar ni hacer Soft Reboot si LSPosed ya estaba activo).
5. Abre la app **ElKing StackRecents** para ajustar el apilado a tu gusto y probar con el gestor de recientes.

---

## 🇬🇧 English

**ElKing StackRecents** is an **LSPosed / Xposed** module by **ElKing Tech Solutions** for Android 12–16 that turns your **recent apps switcher** into an **iOS-style overlapping card stack**, complete with a live in-app preview and quick presets.

### Why is it 0% Bootloop & Temp-Root Friendly?
* **Launcher-only Scope:** Hooks only your Launcher's `RecentsView` — never `Android System` or `System UI`. Zero bootloop or black-screen risk.
* **No `su` permission needed:** Uses LSPosed / Vector `XSharedPreferences` (`MODE_WORLD_READABLE`) directly.
* **No reboot needed for tweaks:** Simply force-stop your Launcher once after enabling the module.
* **Live Preview + 3 Presets:** **iOS Classic** (`42% / 8% / 74% / 14%`), **Compact** (`54% / 10% / 68% / 18%`), and **Soft** (`28% / 5% / 82% / 8%`), plus fine sliders for overlap, scale step, minimum back scale, and fade step.

### Supported Launchers (`xposedscope`)
* **TranssionOS:** `com.transsion.XOSLauncher` (Infinix XOS) & `com.transsion.hilauncher` (Tecno HiOS)
* **AOSP / Pixel:** `com.android.launcher3`, `com.google.android.apps.nexuslauncher`
* **Other Quickstep Launchers:** `com.sec.android.app.launcher`, `com.miui.home`

### Installation Guide
1. Ensure **ReZygisk** (or `ZygiskNext`) + **LSPosed / Vector** are active.
2. Download and install **`ElKingStackRecents_v1.0.0.apk`** from [**Releases**](https://github.com/Elkin151123/ElKingTech-StackRecents-TempRoot/releases).
3. Open **LSPosed / Vector** → **Modules** → enable **`ElKing StackRecents`** and confirm your Launcher is checked in Scope.
4. Go to **Settings → Apps → your Launcher** and tap **Force stop** (no reboot required if LSPosed is already loaded).
5. Open **ElKing StackRecents** to fine-tune the stack curve and enjoy!

---

## Canal Oficial / Official Channel
* **Telegram:** [t.me/ElKingTechSolutions](https://t.me/ElKingTechSolutions)
