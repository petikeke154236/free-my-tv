# Changelog — TCL 55C645 Fork

All notable customizations on top of upstream [`simbasjungles/free-my-tv`](https://github.com/simbasjungles/free-my-tv) (`v2.1.0`).

---

## [2.1.0-tcl55c645.3] — 2026-12-31

### Added
- **Screensaver switcher (`Képernyőkímélő típusa`):** Toggle directly in *Home Settings* between **Free My TV** (`DreamView`, lighter RAM, uses ambient/own photos) and **TV gyári** (factory Google TV Ambient `com.google.android.apps.tv.dreamx`). `HomeMode` boot-checks respect this preference.
- **Customizable Quick Panel (`Gyorspanel szerkesztése`):** Show/hide and reorder all Quick Panel tiles (*Inputs, Display, Sound, Network, Bluetooth, Settings, Force Close + Cache, Accessibility*) using the native list editor.
- **New Top Buttons (`Felső gombok`):** Added *Gyorspanel* (Quick Panel), *Képmód* (Display/Picture settings), and *Appok bezárása + cache* (Force Close + Cache Trim) to the Top Buttons editor.
- **Force Close + Safe Cache Trim:** Stops 3rd-party user apps via internal ADB (`am force-stop`, protecting launcher, system, TCL TV inputs, and Play Services) and trims app caches (`pm trim-caches 100G`).
- **Remember Last App (`Utolsó app megjegyzése`):** Optional toggle in *Home Settings* (default: On) that keeps the shelf cursor on the last launched app when pressing Home.
- **Documentation:** Added bilingual English/Hungarian README ([README.md](README.md), [README.hu.md](README.hu.md)) and this [CHANGELOG.md](CHANGELOG.md).

---

## [2.1.0-tcl55c645.2] — 2026-12-31

### Changed
- **Rolling 30-photo Ambient Cache (`AmbientBackdrops.java`):** Expanded initial fetch to 16 recent daily 1080p scenic wallpapers (`idx=0&n=8` + `idx=8&n=8`) and keep a rolling cache of up to 30 daily photos (~5 MB max), pruning oldest automatically.
- **Default location:** Configured `config.properties` for **Monor, Pest megye** (`47.3472, 19.4469`), Hungarian (`hu`), `°C`, 24-hour clock, `HUF`, and `show_crypto=false`.

---

## [2.1.0-tcl55c645.1] — 2026-12-31

### Fixed
- **TCL Android 11 Quick Panel Settings button bug (`QuickPanelActivity.java`):** Fixed immediate close on `KEY_SETTINGS_TCL` / `KEYCODE_NOTIFICATION` key release (`ACTION_UP`) right after opening the panel.
- **TCL Android 11 Sound tile:** Uses `com.tcl.settings.SHOW_WINDOW` (`com.tcl.settings.ShowWindowService`, `Type=SoundPreset`) via `startService()` so the TCL sound panel opens properly.
- **TCL Android 11 Bluetooth tile:** Prioritizes `BluetoothConnectionsActivity` / `CONNECT_INPUT` / `AddAccessoryActivity` with `resolveActivity()` checks so it no longer falls back to Accessibility settings.

### Added
- **Toggleable Rotating Ambient Wallpapers (`AmbientBackdrops.java`):** Fetches curated daily 1080p scenic wallpapers (no API key required) and rotates them every 5 minutes on the home screen; toggleable via *Home Settings → Képernyővédő háttérképek*.
- Removed *Accessibility* from the default Quick Panel tiles (clean 2×3 layout by default).
