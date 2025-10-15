# 🔢 Arkanoid - Przewodnik Wersjonowania

## Struktura Wersji

Wersja składa się z **4 części**: `Major.Minor.Patch.Build-Suffix`

**Przykład:** `0.0.1.1-alpha`

---

## 📊 Znaczenie Każdej Części

| Część | Co Oznacza | Kiedy Zwiększać |
|-------|------------|-----------------|
| **Major** (0.x.x.x) | Główna wersja | Ogromne zmiany, przepisanie, breaking changes |
| **Minor** (x.0.x.x) | Mniejsza wersja | Nowe funkcje, duże dodatki |
| **Patch** (x.x.1.x) | Poprawka | Bug fixy, małe poprawki |
| **Build** (x.x.x.1) | Numer buildu | Każda kompilacja, testy |

**Suffix:** `alpha`, `beta`, `rc` (release candidate), `none` (produkcja)

---

## 🛠️ Jak Zaktualizować Wersję?

### Edytuj: `gradle/libs.versions.toml`

```toml
# App Version - Semantic Versioning (Major.Minor.Patch.Build)
appVersionMajor = "0"      # ← Zmień tutaj
appVersionMinor = "0"      # ← Zmień tutaj  
appVersionPatch = "1"      # ← Zmień tutaj
appVersionBuild = "1"      # ← Zmień tutaj
appVersionCode = "2"       # ← ZAWSZE zwiększaj o 1!
appVersionSuffix = "alpha" # ← alpha/beta/rc/none
```

**WAŻNE:** `appVersionCode` MUSI być **wyższy** niż poprzednia wersja w Play Store!

---

## 📝 Przykłady Wersji

### Alpha Testing
```toml
appVersionMajor = "0"
appVersionMinor = "0"
appVersionPatch = "1"
appVersionBuild = "1"
appVersionCode = "1"
appVersionSuffix = "alpha"
```
**Wynik:** `0.0.1.1-alpha` (versionCode: 1)

### Alpha Update (Bug Fix)
```toml
appVersionMajor = "0"
appVersionMinor = "0"
appVersionPatch = "1"
appVersionBuild = "2"      # ← Zwiększ build
appVersionCode = "2"       # ← Zwiększ versionCode
appVersionSuffix = "alpha"
```
**Wynik:** `0.0.1.2-alpha` (versionCode: 2)

### Beta Release
```toml
appVersionMajor = "0"
appVersionMinor = "0"
appVersionPatch = "2"      # ← Zwiększ patch
appVersionBuild = "1"      # ← Reset build
appVersionCode = "3"       # ← Zwiększ versionCode
appVersionSuffix = "beta"  # ← Zmień suffix
```
**Wynik:** `0.0.2.1-beta` (versionCode: 3)

### Release Candidate
```toml
appVersionMajor = "0"
appVersionMinor = "1"      # ← Zwiększ minor
appVersionPatch = "0"      # ← Reset patch
appVersionBuild = "1"      # ← Reset build
appVersionCode = "4"       # ← Zwiększ versionCode
appVersionSuffix = "rc"    # ← Release Candidate
```
**Wynik:** `0.1.0.1-rc` (versionCode: 4)

### Produkcja (First Release)
```toml
appVersionMajor = "1"      # ← Major 1 = produkcja!
appVersionMinor = "0"
appVersionPatch = "0"
appVersionBuild = "1"
appVersionCode = "5"       # ← Zwiększ versionCode
appVersionSuffix = "none"  # ← BEZ suffiksu dla produkcji
```
**Wynik:** `1.0.0.1` (versionCode: 5)

### Update Produkcyjny (Bug Fix)
```toml
appVersionMajor = "1"
appVersionMinor = "0"
appVersionPatch = "1"      # ← Patch update
appVersionBuild = "1"
appVersionCode = "6"       # ← Zwiększ versionCode
appVersionSuffix = "none"
```
**Wynik:** `1.0.1.1` (versionCode: 6)

### Nowa Funkcja
```toml
appVersionMajor = "1"
appVersionMinor = "1"      # ← Minor update (nowa funkcja)
appVersionPatch = "0"      # ← Reset
appVersionBuild = "1"
appVersionCode = "7"       # ← Zwiększ versionCode
appVersionSuffix = "none"
```
**Wynik:** `1.1.0.1` (versionCode: 7)

---

## 🚀 Build Po Zmianie Wersji

```powershell
# 1. Edytuj libs.versions.toml (zwiększ odpowiednie wartości)

# 2. Zbuduj nowy release
.\gradlew.bat :app:bundleRelease

# 3. Plik AAB będzie w:
# app/build/outputs/bundle/release/Arkanoid-v0.0.1.1-alpha-release.aab
```

---

## 📋 Aktualna Wersja

```
Version: 0.0.1.1-alpha
Version Code: 2
```

**Skład:**
- Major: 0
- Minor: 0
- Patch: 1
- Build: 1
- Suffix: alpha

---

## 💡 Best Practices

1. **ZAWSZE zwiększaj versionCode** przy każdym uploadzie do Play Store
2. **Alpha/Beta** - używaj podczas testów
3. **none** - używaj dla oficjalnych release'ów
4. **Major = 1** oznacza stabilną, produkcyjną wersję
5. **Build number** - zwiększaj przy każdej kompilacji testowej
6. **Patch** - zwiększaj dla bug fixów
7. **Minor** - zwiększaj dla nowych funkcji
8. **Major** - zwiększaj dla ogromnych zmian

---

## ⚠️ WAŻNE!

**Google Play wymaga:**
- Każdy nowy upload MUSI mieć **wyższy versionCode**
- Nie można przesłać tej samej wersji dwa razy
- Nie można "cofnąć" versionCode (tylko do przodu!)

**Backup keystore:**
- Bez keystore nie możesz zaktualizować aplikacji
- Trzymaj bezpiecznie!

---

## 🎯 Quick Reference

**Bug Fix:**
```
Patch + 1, Build = 1, versionCode + 1
```

**Nowa Funkcja:**
```
Minor + 1, Patch = 0, Build = 1, versionCode + 1
```

**Wielka Aktualizacja:**
```
Major + 1, Minor = 0, Patch = 0, Build = 1, versionCode + 1
```

**Test Build:**
```
Build + 1, versionCode + 1
```

---

## 📂 Pliki Do Edycji

```
gradle/libs.versions.toml  ← TYLKO ten plik edytuj!
```

**NIE edytuj:** `app/build.gradle.kts` (to automatycznie używa wartości z libs.versions.toml)

---

**Przykład:** Wydajesz bug fix?

```toml
# Przed:
appVersionPatch = "1"
appVersionBuild = "1"
appVersionCode = "2"

# Po:
appVersionPatch = "1"
appVersionBuild = "2"      # ← Zwiększ
appVersionCode = "3"       # ← Zwiększ
```

Zbuduj: `.\gradlew.bat :app:bundleRelease`

Nowa wersja: `0.0.1.2-alpha` ✅

