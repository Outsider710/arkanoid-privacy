# 📱 Przewodnik Konfiguracji Google AdMob - Arkanoid

## 🎯 Co zostało zaimplementowane

System monetyzacji został w pełni zintegrowany z Twoją grą Arkanoid i obejmuje:

### ✅ Zaimplementowane typy reklam:

1. **Banner Ads (Reklamy banerowe)**
   - 📍 Menu główne - na dole ekranu
   - 📍 Ekran rankingu - na dole ekranu
   - 💰 Przychód: Niski, ale stały
   - 😊 Intrusywność: Niska

2. **Interstitial Ads (Reklamy pełnoekranowe)**
   - 📍 Po zakończeniu gry (Game Over)
   - 🔄 Częstotliwość: Co 3 gry
   - 💰 Przychód: Średni
   - 😐 Intrusywność: Średnia

3. **Rewarded Ads (Reklamy z nagrodą)** ⭐
   - 📍 Opcja kontynuacji gry za reklamę
   - 🎁 Nagroda: +1 życie
   - 💰 Przychód: Wysoki (najlepszy eCPM)
   - 😊 Intrusywność: Niska (dobrowolne)

---

## 🚀 Kroki do uruchomienia w produkcji

### Krok 1: Rejestracja w Google AdMob

1. Przejdź na: **https://apps.admob.com/**
2. Zaloguj się kontem Google lub stwórz nowe
3. Kliknij **"Dodaj aplikację"**
4. Wybierz **"Android"**
5. Wprowadź dane aplikacji:
   - **Nazwa aplikacji:** Arkanoid
   - **ID pakietu:** `pl.nandware.arkanoid.app`
   - **Czy aplikacja jest już w sklepie?** Wybierz odpowiednio

6. Zapisz **Application ID** (format: `ca-app-pub-XXXXXXXXXXXXX~YYYYYYYYYY`)

---

### Krok 2: Utworzenie jednostek reklamowych

W panelu AdMob stwórz 4 jednostki reklamowe:

#### 1. Banner Menu (320x50)
- Typ: **Banner**
- Nazwa: `Banner Menu`
- Rozmiar: **320x50 (Standard)**
- Zapisz **Ad Unit ID**

#### 2. Banner Ranking (320x50)
- Typ: **Banner**
- Nazwa: `Banner Ranking`
- Rozmiar: **320x50 (Standard)**
- Zapisz **Ad Unit ID**

#### 3. Interstitial Game Over
- Typ: **Interstitial**
- Nazwa: `Interstitial Game Over`
- Zapisz **Ad Unit ID**

#### 4. Rewarded Continue Game
- Typ: **Rewarded**
- Nazwa: `Rewarded Continue`
- Zapisz **Ad Unit ID**

---

### Krok 3: Aktualizacja kodu z prawdziwymi ID

#### A. Zaktualizuj `AndroidManifest.xml`

Plik: `app/src/main/AndroidManifest.xml`

Zamień tę linię:
```xml
<meta-data
    android:name="com.google.android.gms.ads.APPLICATION_ID"
    android:value="ca-app-pub-3940256099942544~3347511713"/>
```

Na swój Application ID:
```xml
<meta-data
    android:name="com.google.android.gms.ads.APPLICATION_ID"
    android:value="ca-app-pub-XXXXXXXXXXXXX~YYYYYYYYYY"/>
```

#### B. Zaktualizuj `AdManager.kt`

Plik: `core/data/src/main/kotlin/pl/nandware/arkanoid/core/data/ads/AdManager.kt`

W sekcji `companion object` zamień ID testowe na swoje:

```kotlin
companion object {
    // PROD IDs - zamień na swoje z AdMob Console
    private const val BANNER_MENU_ID = "ca-app-pub-XXXXXXXXXXXXX/YYYYYYYYYY"
    private const val BANNER_RANKING_ID = "ca-app-pub-XXXXXXXXXXXXX/ZZZZZZZZZZ"
    private const val INTERSTITIAL_ID = "ca-app-pub-XXXXXXXXXXXXX/AAAAAAAAAA"
    private const val REWARDED_ID = "ca-app-pub-XXXXXXXXXXXXX/BBBBBBBBBB"
    
    private const val INTERSTITIAL_FREQUENCY = 3
}
```

---

### Krok 4: Testowanie na urządzeniu

Podczas testowania **NIGDY nie klikaj swoich własnych reklam!** Możesz dostać bana.

#### Dodanie urządzenia testowego:

1. Uruchom aplikację w trybie DEBUG
2. W Logcat znajdź linię z testem urządzenia:
   ```
   I/Ads: Use RequestConfiguration.Builder().setTestDeviceIds(Arrays.asList("XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"))
   ```

3. Skopiuj ID urządzenia

4. W pliku `app/src/main/kotlin/.../ArkanoidApplication.kt` dodaj swoje ID:
   ```kotlin
   if (BuildConfig.DEBUG) {
       MobileAds.setRequestConfiguration(
           RequestConfiguration.Builder()
               .setTestDeviceIds(listOf(
                   RequestConfiguration.TEST_DEVICE_ID_EMULATOR,
   "B59D2ABEF7BE5D95CAE433800156998B",
                   "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX" // Twoje urządzenie
               ))
               .build()
       )
   }
   ```

---

### Krok 5: Build i publikacja

1. **Budowanie release APK/AAB:**
   ```bash
   ./gradlew bundleRelease
   ```

2. **Lokalizacja pliku:**
   ```
   app/release/release/Arkanoid-vX.X.X.X-alpha-release.aab
   ```

3. **Publikacja w Google Play Console**

4. **Linkowanie AdMob z Google Play:**
   - W AdMob Console przejdź do **"Ustawienia aplikacji"**
   - Połącz z Google Play Console
   - To pozwoli na lepsze targetowanie i wyższe eCPM

---

## 📊 Monitorowanie przychodów

### Panel AdMob:
- **Przychody:** Zobacz dzienne/miesięczne zyski
- **eCPM:** Efektywność reklam
- **Fill Rate:** Procent wyświetlonych reklam
- **Impressions:** Liczba wyświetleń

### Optymalne wartości:
- **Fill Rate:** > 90%
- **eCPM Banner:** $0.20 - $2.00
- **eCPM Interstitial:** $1.00 - $5.00
- **eCPM Rewarded:** $5.00 - $15.00

---

## 💡 Najlepsze praktyki

### ✅ DO:
- Używaj **testowych ID** podczas developmentu
- Dodaj swoje urządzenie jako testowe
- Monitoruj **fill rate** i **eCPM**
- Testuj na prawdziwych urządzeniach
- Zbieraj feedback od użytkowników

### ❌ NIE:
- ❌ NIE klikaj swoich reklam (instant ban!)
- ❌ NIE zachęcaj innych do klikania reklam
- ❌ NIE pokazuj zbyt wielu reklam (irytacja użytkowników)
- ❌ NIE używaj prod ID podczas testów
- ❌ NIE publikuj z testowymi ID

---

## 🔧 Rozwiązywanie problemów

### Reklamy się nie ładują?

1. **Sprawdź połączenie internetowe**
2. **Sprawdź Application ID w Manifeście**
3. **Poczekaj 24h** po utworzeniu konta AdMob
4. **Sprawdź Logcat** pod kątem błędów AdMob
5. **Sprawdź czy aplikacja jest zatwierdzona w AdMob**

### Niskie Fill Rate?

1. **Włącz mediację** (Meta, Unity Ads, AppLovin)
2. **Zwiększ targeting geograficzny**
3. **Sprawdź kategorie reklam**

### Niski eCPM?

1. **Włącz wszystkie formaty reklam**
2. **Optymalizuj położenie reklam**
3. **Eksperymentuj z częstotliwością**
4. **Rozważ mediację**

---

## 📈 Szacunkowe przychody

### Przy 1,000 DAU (Daily Active Users):
- **Dzienny przychód:** $3-8
- **Miesięczny przychód:** $100-250
- **Roczny przychód:** $1,200-3,000

### Przy 10,000 DAU:
- **Dzienny przychód:** $30-80
- **Miesięczny przychód:** $1,000-2,500
- **Roczny przychód:** $12,000-30,000

### Przy 100,000 DAU:
- **Dzienny przychód:** $300-800
- **Miesięczny przychód:** $10,000-25,000
- **Roczny przychód:** $120,000-300,000

*Uwaga: To są szacunki. Rzeczywiste przychody zależą od geografii, jakości użytkowników, eCPM itp.*

---

## 🚦 Checklist przed publikacją

- [ ] Application ID zaktualizowany w AndroidManifest.xml
- [ ] Wszystkie 4 Ad Unit ID zaktualizowane w AdManager.kt
- [ ] Testowanie na prawdziwym urządzeniu (tryb DEBUG)
- [ ] Weryfikacja że reklamy się ładują
- [ ] Weryfikacja że rewarded ad daje życie
- [ ] Weryfikacja że interstitial pokazuje się co 3 gry
- [ ] Testowanie na emulatorze
- [ ] Usunięcie/zaktualizowanie testowych ID urządzeń
- [ ] Build release APK/AAB
- [ ] Publikacja w Google Play
- [ ] Linkowanie AdMob z Google Play Console

---

## 📞 Wsparcie

- **AdMob Help:** https://support.google.com/admob
- **AdMob Community:** https://groups.google.com/g/google-admob-ads-sdk
- **Android Ads SDK:** https://developers.google.com/admob/android/quick-start

---

## 🎉 Gratulacje!

Twoja gra Arkanoid jest teraz gotowa do generowania przychodów z reklam! 💰

Powodzenia i wysokich eCPM! 🚀

---

**Data implementacji:** 2025-10-14  
**Wersja SDK:** AdMob 23.5.0  
**Status:** ✅ KOMPLETNY

