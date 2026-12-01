<div align="center">
  <img src="./assets/elkingtech_logo.jpg" alt="ElKing Tech Solutions Logo" width="480" />

  # [ElKing Tech] ElKing StackRecents — iOS Stacked Recents

  **Rey absoluto del sistema de tu equipo.**

  [![Version](https://img.shields.io/badge/Version-v1.0.4-00E5FF?style=for-the-badge)](https://github.com/Elkin151123/ElKingTech-StackRecents-TempRoot/releases)
  [![Framework](https://img.shields.io/badge/LSPosed%20%2F%20Vector-API%2093%2B-D4AF37?style=for-the-badge)](#)
  [![Risk](https://img.shields.io/badge/Riesgo-Cero%20Bootloop-00E676?style=for-the-badge)](#)
  [![Telegram](https://img.shields.io/badge/Telegram-ElKingTechSolutions-26A5E4?style=for-the-badge&logo=telegram)](https://t.me/ElKingTechSolutions)

  *Desarrollado por **Elkin Wilson Alejandro Dominguez (ELKIN)** — Santa Elena, Ecuador*

  [🇪🇸 Español](#-español) • [🇬🇧 English](#-english)
</div>

---

## 🇪🇸 Español

**ElKing StackRecents** es un módulo **LSPosed / Xposed** desarrollado por **ElKing Tech Solutions** para Android 12–16 que transforma el menú de **apps recientes (multitarea)** en una pila de tarjetas superpuestas estilo **iOS**, con transiciones suaves sin distorsión y detección automática del Launcher.

### Novedades v1.0.4
* **Soporte oficial para `com.transsion.launcher3` (Infinix XOS / Android 16) + cierre estable:** Añade `com.transsion.launcher3` al inicio de `xposedscope` y blinda el *ClassLoader* ante cargas secundarias de overlays en el Launcher (eliminando el NPE de versiones previas).
* **Cascada real de 3+ tarjetas estilo iOS (80% por defecto):** Calibración fina con sesgo frontal (`18dp`) y paso lateral limpio para ver 3 apps apiladas al instante sin tapar la tarjeta activa ni distorsionar el scroll.
* **Transición suave al abrir app + Restablecer predeterminados:** Mide la proporción real en pantalla (`fillRatio`), desactiva el apilado al expandir a pantalla completa e incluye el botón **"Restablecer predeterminados"** conservando tu idioma.
* **Detección automática de tu Launcher:** Muestra el paquete real de tu Launcher predeterminado, botón rápido para copiarlo y acceso directo a **Info del Launcher**.

### Guía de Instalación
1. Asegúrate de tener activos **ReZygisk** (o `ZygiskNext`) + **LSPosed / Vector**.
2. Si tenías una versión anterior instalada, desinstálala primero para que Vector relea `xposedscope` y luego instala **`ElKingStackRecents_v1.0.4.apk`** desde [**Releases**](https://github.com/Elkin151123/ElKingTech-StackRecents-TempRoot/releases).
3. Abre **LSPosed / Vector** → **Módulos** → activa **`ElKing StackRecents`**. En el *Scope*, abre el menú `⋮` → activa **Mostrar apps del sistema** si tu Launcher no aparece y márcalo.
4. Abre **ElKing StackRecents** → toca **Info del Launcher** → **Forzar detención** (no necesitas reiniciar).
5. Ajusta tus presets (**iOS Clásico**, **Compacto**, **Suave**) y disfruta de Recientes fluidos estilo iOS.

---

## 🇬🇧 English

**ElKing StackRecents** is an **LSPosed / Xposed** module by **ElKing Tech Solutions** for Android 12–16 that turns your **recent apps switcher** into a smooth **iOS-style overlapping card stack**, with distortion-free transitions and automatic Launcher detection.

### What's New in v1.0.4
* **Native support for `com.transsion.launcher3` (Infinix XOS / Android 16) + closure safety:** Places `com.transsion.launcher3` first in `xposedscope` and protects hooked `ClassLoader` references against secondary overlay loads inside the Launcher process.
* **True 3+ Card iOS Cascade (80% default):** Tuned with `18dp` foreground framing and clean right-side clearance so 3+ apps stack cleanly without blocking the centered card or snapping back during scroll.
* **"Smooth app-launch transition" + Reset to Defaults:** Tracks true rendered `fillRatio` for seamless fullscreen launch animations and includes a 1-tap **Reset to Defaults** button that keeps your selected language.
* **Auto Launcher Detection + Expanded `xposedscope`:** Shows your active Home Launcher package in-app with 1-tap **Copy package** and **Launcher App Info** buttons.

### Installation Guide
1. Ensure **ReZygisk** (or `ZygiskNext`) + **LSPosed / Vector** are active.
2. Uninstall any older version first so Vector refreshes `xposedscope`, then install **`ElKingStackRecents_v1.0.4.apk`** from [**Releases**](https://github.com/Elkin151123/ElKingTech-StackRecents-TempRoot/releases).
3. Open **LSPosed / Vector** → **Modules** → enable **`ElKing StackRecents`**, toggle **Show system apps** (`⋮` menu) in Scope if needed, and check your Launcher.
4. Open **ElKing StackRecents** → tap **Launcher App Info** → **Force stop** (no reboot required).
5. Pick a preset (**iOS Classic**, **Compact**, **Soft**) and enjoy!

---

## Canal Oficial / Official Channel
* **Telegram:** [t.me/ElKingTechSolutions](https://t.me/ElKingTechSolutions)
