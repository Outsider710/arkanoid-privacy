# 🚀 AdMob Quick Start - Arkanoid

## ✅ Co zostało zaimplementowane?

System reklam jest **w pełni gotowy do użycia**! Zawiera:

1. ✅ **Banner reklamowy** na ekranie menu
2. ✅ **Banner reklamowy** na ekranie rankingu  
3. ✅ **Interstitial ad** po Game Over (co 3 gry)
4. ✅ **Rewarded ad** - kontynuuj grę za reklamę (+1 życie)

---

## 📋 3 kroki do uruchomienia

### 1️⃣ Zarejestruj się w AdMob
👉 https://apps.admob.com/

### 2️⃣ Stwórz 4 jednostki reklamowe:
- Banner Menu (320x50)
- Banner Ranking (320x50)
- Interstitial Game Over
- Rewarded Continue

### 3️⃣ Zaktualizuj 2 pliki z prawdziwymi ID:

**Plik 1:** `app/src/main/AndroidManifest.xml`
```xml
<meta-data
    android:name="com.google.android.gms.ads.APPLICATION_ID"
    android:value="TWOJ_APPLICATION_ID"/>
```

**Plik 2:** `core/data/src/main/kotlin/.../ads/AdManager.kt`
```kotlin
companion object {
    private const val BANNER_MENU_ID = "TWOJE_AD_UNIT_ID"
    private const val BANNER_RANKING_ID = "TWOJE_AD_UNIT_ID"
    private const val INTERSTITIAL_ID = "TWOJE_AD_UNIT_ID"
    private const val REWARDED_ID = "TWOJE_AD_UNIT_ID"
}
```

---

## 🧪 Testowanie

Aplikacja używa **testowych ID** domyślnie, więc możesz już teraz:

1. Zbudować aplikację: `./gradlew assembleDebug`
2. Zainstalować na urządzeniu
3. Zobaczyć działające reklamy testowe

⚠️ **WAŻNE:** Nie klikaj swoich własnych reklam w produkcji!

---

## 💰 Szacunkowe przychody

| DAU | Miesięcznie | Rocznie |
|-----|-------------|---------|
| 1,000 | $100-250 | $1,200-3,000 |
| 10,000 | $1,000-2,500 | $12,000-30,000 |
| 100,000 | $10,000-25,000 | $120,000-300,000 |

---

## 📖 Pełna dokumentacja

Zobacz **ADMOB_SETUP_GUIDE.md** dla szczegółowych instrukcji.

---

## 🎮 Gdzie są reklamy w grze?

### Menu główne
```
┌─────────────────────┐
│   ARKANOID          │
│                     │
│  [START GAME]       │
│  [RANKING]          │
│                     │
│ ▼▼▼ BANNER ▼▼▼     │ ← Banner reklamowy
└─────────────────────┘
```

### Ekran rankingu
```
┌─────────────────────┐
│  [← BACK]           │
│                     │
│  TOP 10 PLAYERS     │
│  1. Player1 - 5000  │
│  2. Player2 - 4500  │
│  ...                │
│                     │
│ ▼▼▼ BANNER ▼▼▼     │ ← Banner reklamowy
└─────────────────────┘
```

### Game Over
```
┌─────────────────────┐
│    GAME OVER!       │
│                     │
│   Score: 1234       │
│   Level: 5          │
│                     │
│ [📺 CONTINUE +1❤️]  │ ← Rewarded Ad
│ [BACK TO MENU]      │ ← Interstitial
└─────────────────────┘
```

---

## ✨ Funkcje systemu reklam

- ✅ **Automatyczne ładowanie** reklam w tle
- ✅ **Kontrola częstotliwości** (interstitial co 3 gry)
- ✅ **Callback handling** - gracka obsługa błędów
- ✅ **Testowe ID** domyślnie włączone
- ✅ **Logging** przez Timber dla debugowania
- ✅ **Koin DI integration** - łatwe wstrzykiwanie
- ✅ **Lifecycle aware** - nie crashuje przy rotacji

---

## 🛠️ Architektura

```
AdManager (Singleton w Koin)
    │
    ├── Banner Ads ────────► GameScreen, RankingScreen
    ├── Interstitial Ads ──► GamePlayScreen (Game Over)
    └── Rewarded Ads ──────► GamePlayScreen (Continue)
```

---

## 🎯 Status implementacji

| Funkcja | Status |
|---------|--------|
| SDK Integration | ✅ |
| AdManager | ✅ |
| Banner Menu | ✅ |
| Banner Ranking | ✅ |
| Interstitial | ✅ |
| Rewarded | ✅ |
| Koin DI | ✅ |
| Error Handling | ✅ |
| Logging | ✅ |
| Documentation | ✅ |

**🎉 GOTOWE DO PRODUKCJI!**

---

Powodzenia z monetyzacją! 💰🚀

