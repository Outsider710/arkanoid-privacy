# 🚀 Arkanoid - Przewodnik Publikacji na Google Play Store

## 📋 Spis Treści
1. [Przygotowanie Keystore](#1-przygotowanie-keystore)
2. [Generowanie Release Build](#2-generowanie-release-build)
3. [Materiały Graficzne](#3-materiały-graficzne)
4. [Konfiguracja Google Play Console](#4-konfiguracja-google-play-console)
5. [Publikacja](#5-publikacja)

---

## 1. Przygotowanie Keystore

### Generowanie Keystore

Otwórz terminal w głównym katalogu projektu i wykonaj:

```bash
keytool -genkey -v -keystore arkanoid-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias arkanoid_release
```

**Ważne:**
- Zapamiętaj hasła (store password i key password)
- Przechowuj plik `.jks` w bezpiecznym miejscu
- **NIGDY** nie commituj tego pliku do repozytorium!

### Konfiguracja keystore.properties

Skopiuj `keystore.properties.example` do `keystore.properties`:

```bash
cp keystore.properties.example keystore.properties
```

Wypełnij własnymi danymi:

```properties
storePassword=TWOJE_STORE_PASSWORD
keyPassword=TWOJE_KEY_PASSWORD
keyAlias=arkanoid_release
storeFile=../arkanoid-release-key.jks
```

---

## 2. Generowanie Release Build

### Android App Bundle (AAB) - Zalecane

```bash
# Opcja 1: Gradle wrapper
./gradlew :app:bundleRelease

# Opcja 2: Gradle (Windows)
gradlew.bat :app:bundleRelease
```

Wygenerowany plik znajdziesz w:
```
app/build/outputs/bundle/release/Arkanoid-v0.0.1-aplha-release.aab
```

### APK (alternatywa)

```bash
./gradlew :app:assembleRelease
```

Plik APK w:
```
app/build/outputs/apk/release/Arkanoid-v0.0.1-aplha-release.apk
```

### Testowanie Release Build

Przed publikacją przetestuj:

```bash
# Install APK
adb install app/build/outputs/apk/release/*.apk

# Sprawdź logi
adb logcat | grep Arkanoid
```

---

## 3. Materiały Graficzne

### Wymagania Google Play Store

#### 🎨 **Ikona aplikacji**
- ✅ Już przygotowana: `app/src/main/res/mipmap-*/ic_launcher`
- Format: PNG
- Rozmiary: 512x512px (high-res)

#### 📸 **Screenshoty** (WYMAGANE - minimum 2)
Rozmiary:
- **Telefon**: 320px ≤ szerokość ≤ 3840px
- **7-calowy tablet**: 600px ≤ szerokość ≤ 7680px  
- **10-calowy tablet**: 800px ≤ szerokość ≤ 7680px

Proporcje: 16:9 lub 9:16

**Jak zrobić screenshoty:**
1. Uruchom grę na emulatorze/urządzeniu
2. Zrób screenshoty różnych ekranów:
   - Ekran główny menu
   - Rozgrywka
   - Ranking
   - Ustawienia
3. Zapisz jako PNG
4. Opcjonalnie: Dodaj ramki urządzenia używając narzędzi jak [Screener](https://www.screener.io/)

#### 🎬 **Feature Graphic** (WYMAGANE)
- Rozmiar: **1024 x 500px**
- Format: PNG lub JPEG
- Maksymalny rozmiar: 1MB
- Treść: Logo gry + tytuł + grafika z gry

#### 🎥 **Wideo promocyjne** (OPCJONALNE)
- Dodaj link do YouTube
- 30-120 sekund gameplay

---

## 4. Konfiguracja Google Play Console

### Rejestracja Konta Dewelopera

1. Przejdź do: https://play.google.com/console
2. Zapłać jednorazową opłatę: **$25 USD**
3. Wypełnij dane dewelopera

### Tworzenie Nowej Aplikacji

1. **Console → Wszystkie aplikacje → Utwórz aplikację**
2. Wypełnij:
   - Nazwa aplikacji: **Arkanoid**
   - Język domyślny: **Polski** (lub English)
   - Typ aplikacji: **Gra**
   - Bezpłatna/Płatna: **Bezpłatna**

### Uzupełnienie Formularza

#### 📝 **Opis Skrócony** (80 znaków)
```
Klasyczna gra Arkanoid! Odbij piłkę, zbijaj klocki i zdobywaj punkty!
```

#### 📝 **Opis Pełny** (4000 znaków)
```
🎮 ARKANOID - RETRO ARCADE GAME

Zanurz się w klasycznej rozgrywce arcade! Arkanoid to kultowa gra łamigłówkowa, która powraca w nowoczesnej odsłonie na Android.

🕹️ ROZGRYWKA
• Odbijaj piłkę paletką
• Zbijaj kolorowe klocki
• Zdobywaj punkty i ustanawiaj rekordy
• Rywalizuj z graczami na całym świecie

✨ FUNKCJE
• Retro grafika w stylu 8-bit
• Płynna rozgrywka 60 FPS
• System rankingów online
• Wiele poziomów trudności
• Intuicyjne sterowanie
• Efekty dźwiękowe i muzyka
• Wibracje haptyczne

🎯 WYZWANIA
• Rosnąca trudność
• Różne układy klocków
• System punktacji
• Rekordowe czasy

🌍 FUNKCJE SPOŁECZNOŚCIOWE
• Globalne rankingi
• System logowania
• Zapisywanie postępów w chmurze
• Wielojęzyczne wsparcie

📱 OPTYMALIZACJA
• Działa płynnie na wszystkich urządzeniach
• Mały rozmiar aplikacji
• Niskie zużycie baterii
• Wsparcie dla wszystkich rozmiarów ekranów

Czy uda Ci się zostać mistrzem Arkanoid? Pobierz teraz i przekonaj się sam!

🔒 PRYWATNOŚĆ
Twoje dane są bezpieczne. Szczegóły w naszej Polityce Prywatności.
```

#### 🏷️ **Kategoria i Tagi**
- Kategoria: **Gry → Zręcznościowe** lub **Gry → Arcade**
- Tagi: `arcade`, `retro`, `brick breaker`, `classic`, `casual`

#### 📧 **Dane Kontaktowe**
- Email: twoj-email@example.com
- Strona WWW: (opcjonalnie)

#### 🔞 **Ocena Treści**
Wypełnij kwestionariusz - Arkanoid to gra **PEGI 3** (dla wszystkich):
- Brak przemocy
- Brak treści dla dorosłych
- Bezpieczna dla dzieci

#### 📄 **Polityka Prywatności**
**WYMAGANE!** Zobacz: `PRIVACY_POLICY.md`

Musisz opublikować politykę prywatności online (np. GitHub Pages, własna strona) i podać URL.

---

## 5. Publikacja

### Przesyłanie AAB/APK

1. **Google Play Console → Twoja aplikacja → Wersje**
2. **Produkcja → Utwórz nową wersję**
3. Prześlij plik **AAB** (preferowane) lub APK
4. Dodaj **Informacje o wersji** (Release notes):

```
Wersja 0.0.1-alpha (1)
• Pierwsza wersja gry
• Podstawowa rozgrywka Arkanoid
• System rankingów online
• Wsparcie dla wielu języków
• Efekty dźwiękowe i muzyka
```

### Przegląd przed Publikacją

Sprawdź:
- ✅ Wszystkie screenshoty dodane
- ✅ Feature graphic dodany
- ✅ Opisy wypełnione
- ✅ Polityka prywatności dodana
- ✅ Ocena treści uzupełniona
- ✅ Dane kontaktowe poprawne
- ✅ AAB/APK przesłany

### Publikacja!

1. Kliknij **Przejrzyj wersję**
2. Sprawdź wszystkie informacje
3. Kliknij **Rozpocznij publikację do produkcji**

### Czas Weryfikacji

- ⏱️ **Przegląd Google**: 1-7 dni (zazwyczaj 24-48h)
- 📧 Otrzymasz email z potwierdzeniem lub prośbą o poprawki
- 🎉 Po zatwierdzeniu - gra dostępna w Play Store!

---

## 🎯 Checklist Przed Publikacją

- [ ] Keystore wygenerowany i bezpiecznie przechowany
- [ ] `keystore.properties` skonfigurowany (NIE commitowany!)
- [ ] Release AAB zbudowany i przetestowany
- [ ] Minimum 2 screenshoty przygotowane
- [ ] Feature graphic 1024x500px gotowy
- [ ] Ikona high-res 512x512px gotowa
- [ ] Opis krótki i pełny napisany
- [ ] Polityka prywatności opublikowana online
- [ ] Ocena treści wypełniona
- [ ] Dane kontaktowe podane
- [ ] Kategoria i tagi wybrane
- [ ] Release notes napisane
- [ ] Konto Google Play Developer utworzone ($25 USD)

---

## 🆘 Rozwiązywanie Problemów

### "Unable to find valid certification path"
- Sprawdź czy keystore.properties ma właściwą ścieżkę do .jks
- Zweryfikuj hasła

### "Resource shrinking failed"
- Sprawdź ProGuard rules
- Dodaj `-dontwarn` dla problemowych bibliotek

### "Unoptimized APK"
- Google wymaga AAB zamiast APK dla nowych aplikacji
- Użyj `bundleRelease` zamiast `assembleRelease`

### "Google Play Console - Missing files"
- Dodaj wszystkie wymagane screenshoty
- Dodaj feature graphic
- Uzupełnij politykę prywatności

---

## 📚 Przydatne Linki

- [Google Play Console](https://play.google.com/console)
- [Android Developer Documentation](https://developer.android.com/studio/publish)
- [App Signing by Google Play](https://support.google.com/googleplay/android-developer/answer/9842756)
- [Play Console Help Center](https://support.google.com/googleplay/android-developer)

---

**Powodzenia z publikacją! 🚀🎮**

