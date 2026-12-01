<div align="center">
  <img src="./assets/elkingtech_logo.jpg" alt="ElKing Tech Solutions Logo" width="480" />

  # [ElKing Tech] ElKing StackRecents v1.1.0-beta.1 — iOS Stacked Recents

  **Rey absoluto del sistema de tu equipo.**

  [![Version](https://img.shields.io/badge/Version-v1.1.0--beta.1-00E5FF?style=for-the-badge)](https://github.com/Elkin151123/ElKingTech-StackRecents-TempRoot/releases/tag/v1.1.0-beta.1)
  [![Status](https://img.shields.io/badge/Status-Public%20Beta-D4AF37?style=for-the-badge)](https://github.com/Elkin151123/ElKingTech-StackRecents-TempRoot/releases/tag/v1.1.0-beta.1)
  [![Framework](https://img.shields.io/badge/LSPosed%20%2F%20Vector-API%2093%2B-D4AF37?style=for-the-badge)](#)
  [![Risk](https://img.shields.io/badge/Riesgo-Cero%20Bootloop-00E676?style=for-the-badge)](#)
  [![Report Bug](https://img.shields.io/badge/Report-Bug%20%2F%20Feedback-FF5252?style=for-the-badge)](https://github.com/Elkin151123/ElKingTech-StackRecents-TempRoot/issues/new?template=bug_report.yml)
  [![Telegram](https://img.shields.io/badge/Telegram-ElKingTechSolutions-26A5E4?style=for-the-badge&logo=telegram)](https://t.me/ElKingTechSolutions)

  *Desarrollado por **Elkin Wilson Alejandro Dominguez (ELKIN)** — Santa Elena, Ecuador*

  [🇪🇸 Español](#-español) • [🇬🇧 English](#-english)
</div>

<p align="center">
  <img src="./assets/preview_stackrecents_v110_beta.png" alt="ElKing StackRecents v1.1.0 Beta Preview" width="100%" />
</p>

---

## 🇪🇸 Español

**ElKing StackRecents v1.1.0-beta.1** es un módulo **LSPosed / Xposed** desarrollado por **ElKing Tech Solutions** para Android 12–16 que transforma el menú de **apps recientes (multitarea)** en una pila de tarjetas superpuestas estilo **iOS**, con transiciones suaves sin distorsión y detección automática del Launcher.

> [!NOTE]
> Esta versión se lanza como **Beta Pública** para probar la compatibilidad con más Launchers y reportar detalles menores. Si encuentras algún error o tu Launcher necesita ajuste, usa el botón **"Reportar Bug"** dentro de la app o abre el [**Formulario de Bug en GitHub**](https://github.com/Elkin151123/ElKingTech-StackRecents-TempRoot/issues/new?template=bug_report.yml).

### Novedades v1.1.0-beta.1
* **Detector de actualizaciones vía GitHub Releases + Botón "Reportar Bug":** Verifica automáticamente nuevas versiones estables o Beta al abrir la app (con banner de descarga directa), botón manual **"Buscar actualizaciones"** y enlace directo para reportar bugs por Launcher/ROM.
* **Soporte oficial para `com.transsion.launcher3` (Infinix XOS / Android 16) + cierre estable:** Añade `com.transsion.launcher3` al inicio de `xposedscope` y blinda el *ClassLoader* ante cargas secundarias de overlays en el Launcher.
* **Cascada real de 3+ tarjetas estilo iOS (80% por defecto):** Calibración fina con sesgo frontal (`18dp`) y paso lateral limpio para ver 3 apps apiladas al instante sin tapar la tarjeta activa ni distorsionar el scroll.
* **Transición suave al abrir app + Restablecer predeterminados:** Mide la proporción real en pantalla (`fillRatio`), desactiva el apilado al expandir a pantalla completa e incluye el botón obligatorio **"Restablecer predeterminados"** conservando tu idioma.
* **Detección automática de tu Launcher:** Muestra el paquete real de tu Launcher predeterminado, botón rápido para copiarlo y acceso directo a **Info del Launcher**.

### Guía de Instalación
1. Asegúrate de tener activos **ReZygisk** (o `ZygiskNext`) + **LSPosed / Vector**.
2. Si tenías una versión anterior instalada, desinstálala primero para que Vector relea `xposedscope` y luego instala **`ElKingStackRecents_v1.1.0-beta.1.apk`** desde el [**Release v1.1.0-beta.1**](https://github.com/Elkin151123/ElKingTech-StackRecents-TempRoot/releases/tag/v1.1.0-beta.1).
3. Abre **LSPosed / Vector** → **Módulos** → activa **`ElKing StackRecents`**. En el *Scope*, abre el menú `⋮` → activa **Mostrar apps del sistema** si tu Launcher no aparece y márcalo.
4. Abre **ElKing StackRecents** → toca **Info del Launcher** → **Forzar detención** (no necesitas reiniciar).
5. Ajusta tus presets (**iOS Clásico**, **Compacto**, **Suave**) y repórtanos cualquier detalle mediante **Reportar Bug**.

---

## 🇬🇧 English

**ElKing StackRecents v1.1.0-beta.1** is an **LSPosed / Xposed** module by **ElKing Tech Solutions** for Android 12–16 that turns your **recent apps switcher** into a smooth **iOS-style overlapping card stack**, with distortion-free transitions and automatic Launcher detection.

> [!NOTE]
> Published as a **Public Beta** for wider Launcher testing & minor bug polishing. Use the in-app **Report Bug** button or the [**GitHub Bug Report Form**](https://github.com/Elkin151123/ElKingTech-StackRecents-TempRoot/issues/new?template=bug_report.yml) to share your Launcher package and feedback.

### What's New in v1.1.0-beta.1
* **Built-in GitHub Update Checker + Bug Report Form:** Automatically checks GitHub Releases for new stable and Beta builds on launch with an in-app update banner, manual **Check Updates** button, and 1-tap **Report Bug** shortcut.
* **Native support for `com.transsion.launcher3` (Infinix XOS / Android 16) + closure safety:** Places `com.transsion.launcher3` first in `xposedscope` and protects hooked `ClassLoader` references against secondary overlay loads inside the Launcher process.
* **True 3+ Card iOS Cascade (80% default):** Tuned with `18dp` foreground framing and clean right-side clearance so 3+ apps stack cleanly without blocking the centered card or snapping back during scroll.
* **"Smooth app-launch transition" + Reset to Defaults:** Tracks true rendered `fillRatio` for seamless fullscreen launch animations and includes a 1-tap **Reset to Defaults** button that keeps your selected language.
* **Auto Launcher Detection + Expanded `xposedscope`:** Shows your active Home Launcher package in-app with 1-tap **Copy package** and **Launcher App Info** buttons.

### Installation Guide
1. Ensure **ReZygisk** (or `ZygiskNext`) + **LSPosed / Vector** are active.
2. Uninstall any older version first so Vector refreshes `xposedscope`, then install **`ElKingStackRecents_v1.1.0-beta.1.apk`** from [**Release v1.1.0-beta.1**](https://github.com/Elkin151123/ElKingTech-StackRecents-TempRoot/releases/tag/v1.1.0-beta.1).
3. Open **LSPosed / Vector** → **Modules** → enable **`ElKing StackRecents`**, toggle **Show system apps** (`⋮` menu) in Scope if needed, and check your Launcher.
4. Open **ElKing StackRecents** → tap **Launcher App Info** → **Force stop** (no reboot required).
5. Pick a preset (**iOS Classic**, **Compact**, **Soft**) and send feedback anytime via **Report Bug**!

---

## Canal Oficial / Official Channel
* **Telegram:** [t.me/ElKingTechSolutions](https://t.me/ElKingTechSolutions)
