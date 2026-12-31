# Free My TV — TCL 55C645 (Android 11 Google TV) Fork 🇭🇺

> **English:** See [README.md](README.md) · **Változásnapló / Changelog:** [CHANGELOG.md](CHANGELOG.md)  
> **Eredeti upstream repo:** [simbasjungles/free-my-tv](https://github.com/simbasjungles/free-my-tv) (MIT licenc)

Ez a [Free My TV](https://github.com/simbasjungles/free-my-tv) személyre szabott, **TCL 55C645 (Android 11 / BeyondTV4 Google TV)** készülékre optimalizált forkja. Célja, hogy az eredeti projekt összes előnyét megtartva kijavítsa a TCL Android 11-specifikus hibákat és hozzáadjon néhány praktikus kényelmi funkciót — úgy, hogy az eredeti repó későbbi frissítései egyetlen paranccsal (`git rebase`) átvehetők maradjanak.

---

## Mi került bele pluszban az eredeti verzióhoz képest?

### 1. TCL Android 11 Gyorspanel (Quick Panel) javítások és testreszabás
- **Beállítások (fogaskerék) gomb felengedés-bug javítva:** az eredeti v2.1.0-ban TCL Android 11-en a gomb felengedése (`ACTION_UP`) azonnal bezárta a panelt. Most csak egy újabb gombnyomásra (vagy Vissza gombra) záródik be.
- **Hang csempe javítva:** a szabvány Android TV hangbeállítás helyett közvetlenül a TCL saját hangpaneljét (`com.tcl.settings.ShowWindowService`, `Type=SoundPreset`) nyitja meg.
- **Bluetooth csempe javítva:** a TCL/Android 11 Távirányítók és tartozékok képernyőt keresi meg először (`resolveActivity` ellenőrzéssel), így nem ugrik tévesen a Kisegítő lehetőségekre.
- **Testreszabható Gyorspanel (`Kezdőlap-beállítások → Gyorspanel szerkesztése`):** minden csempe (Bemenetek, Megjelenítés, Hang, Hálózat, Bluetooth, Beállítások, Appok bezárása + cache, Kisegítő lehetőségek) szabadon **elrejthető, hozzáadható és átrendezhető**.

### 2. Bővített Felső gombok (`Beállítások → Felső gombok`)
Az eredeti gombok mellé 3 új, szabadon elrejthető és átrendezhető felső gomb került:
- **Gyorspanel** — közvetlenül megnyitja a Quick Panelt.
- **Képmód** — egy kattintással megnyitja a megjelenítési / képmód menüt.
- **Appok bezárása + cache** — biztonságosan leállítja a háttérben futó felhasználói alkalmazásokat (`am force-stop`, a rendszer / TCL / Play Szolgáltatások érintetlenül hagyásával) és üríti a gyorsítótárakat (`pm trim-caches 100G`).

### 3. Váltakozó képernyővédő-stílusú háttérképek (`AmbientBackdrops`)
- API-kulcs nélkül, automatikusan letölt **16 különböző, napi kurált 1080p tájképet** (és naponta frissül, legfeljebb **30 képes gördülő cache**-ben, ~5 MB tárhellyel).
- A kezdőképernyőn **5 percenként automatikusan váltogatja** őket (saját fotók feltöltése esetén a saját fotók élveznek elsőbbséget).
- **Kikapcsolható:** `Kezdőlap-beállítások → Képernyővédő háttérképek` (`Be` / `Ki`).

### 4. Képernyőkímélő váltás (`Free My TV` ⇄ `TV gyári`)
- A `Kezdőlap-beállítások → Képernyőkímélő típusa` sorban bármikor válthatsz a **Free My TV** (beépített DreamView üvegórával és az ambient/saját fotókkal, kevesebb RAM) és a **TV gyári** (Google TV Ambient `dreamx`) képernyőkímélő között.

### 5. Utolsó alkalmazás megjegyzése
- `Kezdőlap-beállítások → Utolsó app megjegyzése` (`Be` / `Ki`): ha be van kapcsolva, bármelyik appból a **Home** gombot megnyomva a kurzor a legutóbb elindított alkalmazáson marad (nem ugrik vissza az első ikonra).

### 6. Magyar lokalizáció és TCL 55C645 alapbeállítások
- Teljes magyar felület (`hu`), alapértelmezett `Monor` (Pest megye) koordináták, `°C`, 24 órás óra, `HUF`, kripto widget gyárilag kikapcsolva (`show_crypto=false`) a 2 GB RAM kíméléséért.

---

## Telepítés és frissítés

### Fordítás helyben (Android Studio nélkül)
Szükséges: **JDK 17+**, **Android SDK build-tools 34 + platform android-34**, **Git Bash** (Windows) vagy Linux/macOS shell.
```bash
./build.sh
adb connect <TV_IP>:5555
adb install -r FreeMyTV.apk
adb shell appops set io.freemytv APP_AUTO_START allow
```

### Frissítés az eredeti repóból (adatvesztés nélkül)
Mivel a saját módosítások tiszta commitokban ülnek az upstream `main` tetején, és a helyi `freemytv.keystore` változatlan marad:
```bash
git fetch origin main
git rebase origin/main
./build.sh
adb install -r FreeMyTV.apk
```
*(Windowsra a mellékelt `update_custom_freemytv.ps1` ezt egyetlen paranccsal elvégzi, a TV-n lévő összes beállítás megtartásával.)*

---

## Licenc
Az eredeti projekt ([simbasjungles/free-my-tv](https://github.com/simbasjungles/free-my-tv)) **MIT licenc** alatt áll; ez a fork megtartja az eredeti MIT licencet ([LICENSE](LICENSE)).
