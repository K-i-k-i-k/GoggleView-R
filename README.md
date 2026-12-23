<div align="center">

# GoggleView-R

**The companion app for [GoggleView](https://github.com/K-i-k-i-k/GoggleView). It finds GoggleView on your network, links up with it and sends your goggles' live video across.**

![Version](https://img.shields.io/badge/version-0.1.15-blue)
![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-green)
![Platform](https://img.shields.io/badge/platform-iOS%2015.8.8%2B-red)
![License](https://img.shields.io/badge/license-CC%20BY%204.0-lightgrey)

<img width="510" height="285" img src="images/Screenshot_20261209-143223.png" />

</div>

> [!IMPORTANT]
> **GoggleView-R is an independent, unofficial project. It is not a DJI product.**
> It is not made, endorsed, sponsored, certified or supported by SZ DJI Technology Co., Ltd. or any of its affiliates. See the [Disclaimer](#disclaimer).

---

## Table of contents

- [Overview](#overview)
- [Features](#features)
- [Linking with GoggleView](#linking-with-goggleview)
- [How it works](#how-it-works)
- [Compatibility](#compatibility)
- [Permissions](#permissions)
- [Repository layout](#repository-layout)
- [Changelog](#changelog)
- [Support the project](#support-the-project)
- [Disclaimer](#disclaimer)
- [License](#license)

## Overview

GoggleView-R is an Android/iPhone app that works together with [GoggleView](https://github.com/K-i-k-i-k/GoggleView), the lightweight live-video viewer for DJI Goggles on the DJI RC2. The two apps are designed to be linked: GoggleView-R scans your local network for GoggleView, locks onto it, and publishes the video feed it is playing to GoggleView over RTMP. No manual address entry is needed.

The front screen is an **RTMP Scanner** with a radar animation. Once a server is found, the live feed replaces the radar and the statistics sit right underneath it.

## Features

| Feature | What it does |
|---|---|
| **RTMP Scanner** | Scans the local network for an RTMP server on port 4321 and locks onto the first one it finds, shown with a radar animation. |
| **Automatic publishing** | While the scanner is on and a video feed is playing, the app publishes the feed to the locked server on its own. |
| **Custom port** | A hidden Port button lets you scan a different 4-digit port instead of 4321. |
| **Bitrate control** | **Auto** sends the video untouched. A value from 0.1 to 20 Mbps re-encodes the video with the device's hardware encoder before it is sent. |
| **Auto bitrate adjust** | Adjusts the outgoing bitrate automatically to suit the link. |
| **WebRTC mode (Hidden feature)** | Switches the same screen to WebRTC, shows the address to open from any device on the same Wi-Fi and reports WebRTC statistics. |
| **Statistics** | Three boxes under the feed: **LIVE LINK** (bitrate, FPS, link, source), **LIVE VIDEO** and **CAMERA SETTINGS**. |
| **Map Overlay** | Shows a map with a track on the scrolling screen, opens full screen, and keeps the saved position in sync with GoggleView. |
| **Battery optimization prompt** | Asks to be excluded from battery optimization so streaming is not interrupted in the background. |
| **RAM cleaner** | Frees memory by stopping background apps before streaming. |
| **Updates and log** | **Check updates** in About, and a session log for troubleshooting. |

## Linking with GoggleView

1. Install [GoggleView](https://github.com/K-i-k-i-k/GoggleView) on the DJI RC2. Version 0.3.2 or newer is recommended for full syncing of Stats, RTMP Server and Map Overlay.
2. In GoggleView, turn on **RTMP Server**. It listens on port 4321.
3. Connect both devices to the same network.
4. Open GoggleView-R and turn on the **RTMP Scanner**. When the radar finds GoggleView it locks on (**Target locked**).
5. Play a video feed in GoggleView-R. It is published to GoggleView automatically.

Use **Rescan** to look for another server. 
## How it works

### RTMP Scanner
With the scanner on, the app probes the local network for an RTMP server on port 4321. The first server found is locked in and its address is shown. The radar line turns solid orange when a target is locked. **Rescan** starts the search again; both Rescan and Port are dimmed while the scanner is off.

### Publishing and bitrate
Once a server is locked and a feed is playing, the app publishes the feed to it. In **Auto** mode the video is passed through untouched. Enter a number in Mbps and press **Apply** to re-encode the video to that bitrate before sending, using the hardware encoder of your device. Press **Auto** to go back to pass-through.

### WebRTC mode (Hidden feature)
Tap the scanner title or the **RTMP server** text five times while the scanner is off to switch between RTMP and WebRTC mode. In WebRTC mode the panel shows the address to open from another device on the same Wi-Fi, and the bitrate and status of the WebRTC stream.

### Statistics
- **LIVE LINK**: bitrate, frames per second, link state and source.
- **LIVE VIDEO**: details of the video being played.
- **CAMERA SETTINGS**: camera information reported for the feed.

### Map Overlay
Turn on **Map Overlay** to place a map above the scrolling content, so it scrolls with the page while the live feed stays in place. **OPEN** shows it full screen; double-tap toggles full screen. The map has Center, Track, phone position, Replay, plus **SAVE MAP**. Pressing **DISCARD** only cancels the saved state: the position, path and clip stay on the device until you exit the app, so you can press **SAVE MAP** again. The map uses OpenStreetMap data and starts from a small offline placeholder.

### About, log and updates
The **About** page shows the version and **Check updates**. The **Log** button is hidden until the version line is tapped ten times.

## Compatibility

- **ANDROID VERSION**

| Item | Details |
|---|---|
| Android | 8.0 (API 26) or newer |
| CPU | arm64-v8a and armeabi-v7a |
| Package | `mod.goggleviewr` |
| Main (companion) app | [GoggleView](https://github.com/K-i-k-i-k/GoggleView) v0.3.2 or newer recommended |
| USB | USB host and accessory support |
| Goggles support | DJI Goggles 2, Goggles 3, Goggles N3, Goggles Integra |

- **IPHONE VERSION**

| Item | Details |
|---|---|
| iOS | 15.8.8 or newer |
| CPU | arm64 |
| Package | `mod.goggleviewr.ios` |
| Main (companion) app | [GoggleView](https://github.com/K-i-k-i-k/GoggleView) v0.3.2 or newer recommended |
| USB | MFi External Accessory |
| Goggles support | DJI Goggles 2, Goggles 3, Goggles N3, Goggles Integra |


Product names are used only to describe compatibility. Actual results depend on your devices, firmware and network.

## Permissions

| Permission | Why it is needed |
|---|---|
| Internet, network state and Wi-Fi state | Scanning for GoggleView, RTMP and WebRTC streaming, update checks and map tiles |
| Fine and coarse location | Showing your position on the map |
| Wake lock | Keeping the device awake while streaming |
| Ignore battery optimizations | Preventing the system from pausing the stream |
| Request install packages | Installing updates from inside the app |
| Query all packages and kill background processes | RAM cleaner |

## Repository layout

```
app/src/main/assets/   scanner, map, WebRTC, RTMP and Wi-Fi pages, viewer page, offline map placeholder
app/src/main/res/      popup background, launcher icon, USB accessory filter, data extraction rules
CHANGELOG.md           version history from v0.1.1
LICENSE                CC BY 4.0 legal code
```

This repository contains the app's resources and documentation. Compiled APKs are not committed.

## Changelog

See [CHANGELOG.md](CHANGELOG.md) for the history from v0.1.1 to v0.1.8.

## Support the project

GoggleView-R is free and developed in spare time. If it is useful to you and you would like to support its development, you can do so here:

<img width="180" height="180" alt="kikik_sociabuzz_qr_with_logo" src="https://github.com/user-attachments/assets/05601499-fc23-4abd-be2f-06cdc3d8b5b3" />

**[sociabuzz.com/msf_kikik/tribe](https://sociabuzz.com/msf_kikik/tribe)**

Support is entirely optional and does not unlock any features. Thank you!

## Disclaimer

- **Not a DJI product.** GoggleView-R is an independent project. It is not a DJI product and is not made, authorized, endorsed, sponsored or supported by SZ DJI Technology Co., Ltd. or its affiliates.
- **Trademarks.** DJI, DJI Goggles, DJI RC and related names and logos are trademarks of their respective owners. They are used here only to identify compatible hardware.
- **Use at your own risk.** The software is provided "as is", without warranty of any kind. The authors are not liable for any damage, data loss, loss of equipment or injury arising from its use.
- **Not a safety tool.** GoggleView-R is a convenience app. Video can be delayed, freeze or drop, and the map can be inaccurate or unavailable. Do not rely on it for flight safety, navigation or decision-making. Always keep visual line of sight and use the official DJI app and equipment for flight-critical information.
- **Warranty.** Using third-party software with your equipment may affect your warranty or support eligibility. Check the manufacturer's terms.
- **Laws and privacy.** You are responsible for following local drone, aviation, recording and privacy laws, including when you stream, save or share video and location data.

## License

Licensed under the [Creative Commons Attribution 4.0 International](https://creativecommons.org/licenses/by/4.0/) license (CC BY 4.0). See [LICENSE](LICENSE). You may share and adapt this material, including commercially, as long as you give appropriate credit, link to the license and indicate if changes were made.
