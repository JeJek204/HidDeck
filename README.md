# HidDeck

**HidDeck** is a modern, serverless **Bluetooth HID Keyboard, Mouse, Air Mouse & S Pen Remote** for Android — built with **Jetpack Compose**, **Pure AMOLED (`#000000`)**, **One UI** geometry, and live **System Monet (Material You)** dynamic theming.

No companion server software required — works out of the box with **Windows, Linux (Wayland/X11/Niri/Hyprland), macOS, Android TV, and iPadOS**.

<p align="center">
  <img src="store-assets/screen_linux.png" width="23%" alt="Linux / Niri Layout" />
  <img src="store-assets/screen_mouse.png" width="23%" alt="Mouse & Touchpad" />
  <img src="store-assets/screen_tv.png" width="23%" alt="Android TV Remote" />
  <img src="store-assets/screen_media.png" width="23%" alt="Media Controls" />
</p>

---

## Features

- **Serverless Bluetooth HID** — native `BluetoothHidDevice` composite descriptor (6KRO Keyboard + 5-button Mouse with vertical & horizontal scroll + 16-bit Consumer Control for Media & Android TV).
- **Precision Touchpad + Integrated Edge Scroll** — 1-finger tap (LMB), 2-finger tap (RMB), 3-finger tap (MMB), 2-finger scroll, double-tap & drag, plus a dedicated right-edge scroll capsule.
- **Full Samsung S Pen Support** — contactless Air Hover cursor tracking, tip-down LMB draw/drag mode, and barrel button right-click.
- **Gyroscope Air Mouse** — smooth deadzone-filtered motion pointing right from the top bar.
- **Visual Drag-and-Drop Layout Editor** — customize grid dimensions, drag & resize widgets, bind any keyboard shortcut, Consumer/TV code, mouse button, or multi-step **Macros**, and export/import layouts via JSON.
- **Built-in Presets** — Mouse, Android TV, Media, Linux (Niri) / PC, and Compact F-Keys+.
- **Live EN / RU Soft Keyboard** — instant character-by-character typing or batch paste/send with sticky `Ctrl`/`Alt`/`Shift`/`Super` modifiers.
- **Quick Settings Tile & Monochrome Monet Icon** — launch and reconnect straight from your notification shade.
- **6 Languages** — English, Russian, Spanish, Portuguese, Italian, German.

---

## Download

Grab the latest signed APK (~2.5 MB) from the **[Releases](https://github.com/JeJek204/HidDeck/releases/latest)** page.

Requires **Android 9+ (API 28+)** with Bluetooth HID Device support.

---

## Build from Source

```bash
git clone https://github.com/JeJek204/HidDeck.git
cd HidDeck
./gradlew assembleDebug
```

---

## Support Development

HidDeck is **100% free and ad-free**. If you enjoy it, consider buying me a coffee!

- ☕ **Ko-fi:** [ko-fi.com/jejek204](https://ko-fi.com/jejek204)

---

## License

MIT License — see [LICENSE](LICENSE).
