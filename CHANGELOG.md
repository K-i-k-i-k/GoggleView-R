# Changelog

All notable changes to **GoggleView-R** are documented here, from the earliest build available for comparison (v0.1.1) to the latest (v0.1.8).
Format loosely follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

> **How this was compiled**
> The builds contain no release notes, so every entry was reconstructed by comparing consecutive APKs (interface pages, strings, permissions, icons and components). Wording is descriptive rather than official.
> Dates are build dates taken from the APK files.
> Builds before v0.1.1 were not available for comparison, so v0.1.1 is listed as the baseline.
> Changes in areas that are excluded from this repository are not listed.

## [0.1.8] - 2026-12-09 (build 37)

### Changed
- Internal maintenance build: an internal signature check (`SigGuard`) was added and the version strings were updated.
- No changes to the scanner, map or WebRTC pages.

## [0.1.7] - 2026-12-08 (build 36)

### Added
- Map Overlay: a **Cancel saved map?** dialog. **DISCARD** now only cancels the saved state: it goes back to **SAVE MAP**, and the position, flight path and clip stay on the device until you exit the app, so you can press **SAVE MAP** again.
- Map Overlay: a blinking **DOUBLE TAP** hint on the map (hidden in full screen).
- Map Overlay: light-blue press highlight on the map buttons (Center, Track, phone position, Back, Save, Discard, Replay and the transparency control).
- Link with GoggleView: the RTMP session now also sends camera information and GPS data.

### Changed
- The "Waiting for Video Feed..." message is no longer shown on the scanner screen in WebRTC mode.

## [0.1.6] - 2026-11-22 (build 35)

### Changed
- The hidden gestures now need 5 taps instead of 10: switching between RTMP and WebRTC mode, and revealing the Port button.
- **Rescan** and **Port** are dimmed and disabled while the scanner is off.

## [0.1.5] - 2026-11-21 (build 34)

### Added
- **WebRTC Scanner** mode on the same screen, with its own on/off switch, address, bitrate and statistics.
- Custom scan port: a hidden **Port** button with a 4-digit entry (**Set** / **Cancel**). The scan log now says when no RTMP server was found on the selected port.
- A **Source** value in the LIVE LINK statistics.
- "Waiting for Video Feed..." message on the scanner screen.

### Changed
- New launcher icon: flat grey background with the orange radar and goggles.
- New styling for the **Rescan** and **Port** buttons.

## [0.1.4] - 2026-11-20 (build 33)

### Added
- Automatic bitrate adjustment for the outgoing stream (`auto bitrate adjust`).
- The update checker gained an automatic mode.

## [0.1.3] - 2026-11-20 (build 32)

### Added
- Battery optimization prompt ("To keep the live video running smoothly, allow GoggleViewR to ignore battery optimization") with **OPEN SETTINGS** and **NOT NOW**, and the matching permission.
- Double-tap handling in the app for switching the full-screen map and the feed.
- The map page now reports the position of its box to the app, so touches line up with the map.

### Changed
- The app now handles more configuration changes itself instead of restarting.
- The on-page back button of the full-screen map was removed from the map page.
- New launcher icon (grey and orange gradient with an orange radar) and an updated logo on the About page.

## [0.1.2] - 2026-11-20 (build 31)

### Added
- **OPEN** button in the Map Overlay row to open the full-screen map.
- Map diagnostics in the session log (full-screen map on/off, taps and map errors).

### Fixed
- The full-screen map closing as soon as it was touched. Configuration changes are now ignored while the full-screen map is open, the full-screen box is forced to full size, and Back now reacts on click instead of on press.

### Changed
- Slightly more space above the Map Overlay row.

## [0.1.1] - 2026-11-20 (build 30)

Baseline build used for comparison (file name `GoggleViewR_v0.1.1b`).

- Portrait-only **RTMP Scanner** front screen with a radar that looks for an RTMP server on port 4321 and locks onto it.
- Automatic publishing of the playing video feed to the locked server, with an **Auto** or fixed Mbps bitrate.
- Map Overlay with the live feed kept in place while the rest of the screen scrolls.
- **LIVE LINK**, **LIVE VIDEO** and **CAMERA SETTINGS** statistics, an **About** page with **Check updates**, and a session log.
- Launcher icon: orange background with a yellow radar and goggles.
