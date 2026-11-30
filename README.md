<div align="center">
  <img src="./assets/elkingtech_logo.jpg" alt="ElKing Tech Solutions Logo" width="480" />

  # [ElKing Tech] ElKing StackRecents — iOS Stacked Recents

  **Rey absoluto del sistema de tu equipo.**

  [![Version](https://img.shields.io/badge/Version-v1.0.2-00E5FF?style=for-the-badge)](https://github.com/Elkin151123/ElKingTech-StackRecents-TempRoot/releases)
  [![Framework](https://img.shields.io/badge/LSPosed%20%2F%20Vector-API%2093%2B-D4AF37?style=for-the-badge)](#)
  [![Risk](https://img.shields.io/badge/Riesgo-Cero%20Bootloop-00E676?style=for-the-badge)](#)
  [![Telegram](https://img.shields.io/badge/Telegram-ElKingTechSolutions-26A5E4?style=for-the-badge&logo=telegram)](https://t.me/ElKingTechSolutions)

  *Desarrollado por **Elkin Wilson Alejandro Dominguez (ELKIN)** — Santa Elena, Ecuador*

  [🇪🇸 Español](#-español) • [🇬🇧 English](#-english)
</div>

---

## 🇪🇸 Español

**ElKing StackRecents** es un módulo **LSPosed / Xposed** desarrollado por **ElKing Tech Solutions** para Android 12–16 que transforma el menú de **apps recientes (multitarea)** en una pila de tarjetas superpuestas estilo **iOS**, con transiciones suaves sin distorsión y detección automática del Launcher.

### Novedades v1.0.2
* **Transición geométrica 100% compatible con XOSLauncher/HiLauncher:** Detecta el zoom real de `RecentsView` (`getScaleX()`) con *smoothstep* en lugar de campos internos dependientes de ROM, evitando que deje de aplicarse en TranssionOS.
* **Sin distorsión ni rebote al deslizar:** Hooks combinados en `dispatchDraw`, `updateCurveProperties`, `updatePageOffsets`, `computeScroll`, `onLayout` y `onScrollChanged` con caché de clases `TaskView`.
* **Botón "Restablecer predeterminados":** Restaura todos los parámetros de fábrica en un toque conservando tu idioma.
* **Detección automática de tu Launcher:** Muestra el paquete real de tu Launcher predeterminado, botón rápido para copiar el paquete y acceso directo a **Info del Launcher** para forzar detención en 1 toque.
* **Scope ampliado (`xposedscope`):** Incluye XOSLauncher (`XOSLauncher` / `xoslauncher`), HiLauncher, Itel, Launcher3, Pixel, One UI, HyperOS/MIUI, ColorOS/Oplus, Nothing, Motorola y Lawnchair.

### Guía de Instalación
1. Asegúrate de tener activos **ReZygisk** (o `ZygiskNext`) + **LSPosed / Vector**.
2. Si tenías una versión anterior instalada, desinstálala primero para que Vector relea `xposedscope` y luego instala **`ElKingStackRecents_v1.0.2.apk`** desde [**Releases**](https://github.com/Elkin151123/ElKingTech-StackRecents-TempRoot/releases).
3. Abre **LSPosed / Vector** → **Módulos** → activa **`ElKing StackRecents`**. En el *Scope*, abre el menú `⋮` → activa **Mostrar apps del sistema** si tu Launcher no aparece y márcalo.
4. Abre **ElKing StackRecents** → toca **Info del Launcher** → **Forzar detención** (no necesitas reiniciar).
5. Ajusta tus presets (**iOS Clásico**, **Compacto**, **Suave**) y disfruta de Recientes fluidos estilo iOS.

---

## 🇬🇧 English

**ElKing StackRecents** is an **LSPosed / Xposed** module by **ElKing Tech Solutions** for Android 12–16 that turns your **recent apps switcher** into a smooth **iOS-style overlapping card stack**, with distortion-free transitions and automatic Launcher detection.

### What's New in v1.0.2
* **100% TranssionOS-safe geometric transition:** Tracks `RecentsView.getScaleX()` with smoothstep blending instead of fragile ROM-specific fields, ensuring stacking stays active on XOSLauncher/HiLauncher.
* **Zero distortion or scroll snap-back:** Combined `dispatchDraw`, `updateCurveProperties`, `updatePageOffsets`, `computeScroll`, `onLayout`, and `onScrollChanged` hooks with cached `TaskView` class detection.
* **Reset to Defaults button:** Restores factory settings in one tap while keeping your selected language.
* **Auto Launcher Detection:** Shows your active Home Launcher package right inside the app, with 1-tap **Copy package** and **Launcher App Info** buttons to force-stop immediately.
* **Expanded `xposedscope`:** Covers XOSLauncher, HiLauncher, Itel, Launcher3, Pixel, One UI, MIUI/HyperOS, ColorOS/Oplus, Nothing, Motorola, and Lawnchair.

### Installation Guide
1. Ensure **ReZygisk** (or `ZygiskNext`) + **LSPosed / Vector** are active.
2. Uninstall any older version first so Vector refreshes `xposedscope`, then install **`ElKingStackRecents_v1.0.2.apk`** from [**Releases**](https://github.com/Elkin151123/ElKingTech-StackRecents-TempRoot/releases).
3. Open **LSPosed / Vector** → **Modules** → enable **`ElKing StackRecents`**, toggle **Show system apps** (`⋮` menu) in Scope if needed, and check your Launcher.
4. Open **ElKing StackRecents** → tap **Launcher App Info** → **Force stop** (no reboot required).
5. Pick a preset (**iOS Classic**, **Compact**, **Soft**) and enjoy!

---

## Canal Oficial / Official Channel
* **Telegram:** [t.me/ElKingTechSolutions](https://t.me/ElKingTechSolutions)
