# 🚀 Quick Start - Publikacja na Play Store (5 kroków!)

## TL;DR - Szybka Ścieżka

Dla tych, którzy chcą po prostu szybko opublikować aplikację:

```bash
# 1. Wygeneruj keystore (tylko raz!)
keytool -genkey -v -keystore arkanoid-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias arkanoid_release

# 2. Skonfiguruj keystore.properties
cp keystore.properties.example keystore.properties
# Edytuj plik i wpisz swoje hasła

# 3. Zbuduj release
./gradlew clean :app:bundleRelease

# 4. Znajdź plik AAB
# app/build/outputs/bundle/release/Arkanoid-v0.0.1-aplha-release.aab

# 5. Przejdź do Google Play Console i prześlij!
```

**Gotowe!** 🎉

---

## Krok po Kroku (dla początkujących)

### 📝 Krok 1: Przygotuj Keystore (10 minut)

**Co to jest keystore?**
To plik, który podpisuje Twoją aplikację. Bez niego nie możesz publikować ani aktualizować aplikacji w Play Store.

**Jak to zrobić:**

1. Otwórz terminal/command prompt w głównym folderze projektu

2. Wykonaj komendę:
   ```bash
   keytool -genkey -v -keystore arkanoid-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias arkanoid_release
   ```

3. Odpowiedz na pytania:
   ```
   Enter keystore password: [Wpisz hasło] (ZAPAMIĘTAJ!)
   Re-enter new password: [Powtórz hasło]
   
   What is your first and last name? [Twoje imię i nazwisko]
   What is the name of your organizational unit? [Np. "Development"]
   What is the name of your organization? [Nazwa firmy/projektu]
   What is the name of your City or Locality? [Miasto]
   What is the name of your State or Province? [Województwo/Stan]
   What is the two-letter country code for this unit? [PL]
   
   Is CN=..., correct? [yes]
   
   Enter key password for <arkanoid_release>: [Hasło dla klucza - może być takie samo]
   ```

4. **WAŻNE:** Zapisz hasła w bezpiecznym miejscu! (password manager, notatnik, etc.)

5. **BACKUP:** Skopiuj plik `arkanoid-release-key.jks` na zewnętrzny dysk lub cloud!

### 🔧 Krok 2: Konfiguracja (2 minuty)

1. Skopiuj przykładowy plik konfiguracji:
   ```bash
   cp keystore.properties.example keystore.properties
   ```

2. Otwórz `keystore.properties` w edytorze tekstu

3. Wypełnij swoimi danymi:
   ```properties
   storePassword=TWOJE_STORE_PASSWORD_Z_KROKU_1
   keyPassword=TWOJE_KEY_PASSWORD_Z_KROKU_1
   keyAlias=arkanoid_release
   storeFile=../arkanoid-release-key.jks
   ```

4. Zapisz plik

**Gotowe!** ✅ Signing skonfigurowany.

### 🏗️ Krok 3: Zbuduj Release (5 minut)

1. Otwórz terminal w folderze projektu

2. Wykonaj clean build:
   ```bash
   # Windows
   gradlew.bat clean
   gradlew.bat :app:bundleRelease

   # Linux/Mac
   ./gradlew clean
   ./gradlew :app:bundleRelease
   ```

3. Czekaj... (2-5 minut)

4. Zobacz komunikat sukcesu:
   ```
   BUILD SUCCESSFUL in 3m 45s
   ```

5. Znajdź wygenerowany plik:
   ```
   app/build/outputs/bundle/release/Arkanoid-v0.0.1-aplha-release.aab
   ```

**Gotowe!** ✅ Masz plik AAB do przesłania.

### 🧪 Krok 4: Przetestuj (Opcjonalnie, 10 minut)

Przed publikacją warto przetestować:

1. Zbuduj APK do testów:
   ```bash
   ./gradlew :app:assembleRelease
   ```

2. Zainstaluj na telefonie:
   ```bash
   adb install app/build/outputs/apk/release/*.apk
   ```

3. Przetestuj grę:
   - [ ] Uruchamia się?
   - [ ] Logowanie działa?
   - [ ] Gra jest płynna?
   - [ ] Dźwięki działają?
   - [ ] Wszystko OK?

**Gotowe!** ✅ Aplikacja przetestowana.

### 🏪 Krok 5: Google Play Console (30 minut)

#### A. Załóż Konto Dewelopera

1. Idź na https://play.google.com/console
2. Zaloguj się kontem Google
3. Zapłać **$25 USD** (jednorazowa opłata, na zawsze)
4. Wypełnij dane dewelopera

#### B. Utwórz Aplikację

1. Kliknij **"Utwórz aplikację"**
2. Wypełnij:
   - Nazwa: **Arkanoid**
   - Język: **Polski** (lub English)
   - Typ: **Gra**
   - Bezpłatna/Płatna: **Bezpłatna**

3. Zaakceptuj warunki
4. Kliknij **"Utwórz aplikację"**

#### C. Uzupełnij Wymagane Sekcje

Google Play Console pokaże Ci listę rzeczy do wypełnienia. Oto co potrzebujesz:

**1. Opis w sklepie (Store listing):**

- **Krótki opis** (skopiuj z [PLAY_STORE_LISTING.md](PLAY_STORE_LISTING.md)):
  ```
  Klasyczna gra Arkanoid! Odbij piłkę, zbijaj klocki i zdobywaj punkty!
  ```

- **Pełny opis** (skopiuj z [PLAY_STORE_LISTING.md](PLAY_STORE_LISTING.md))

- **Ikona aplikacji** (512x512px):
  - Znajdziesz w: `app/src/main/res/mipmap-xxxhdpi/ic_launcher.png` (lub wygeneruj z vector drawable)

- **Feature graphic** (1024x500px):
  - Musisz stworzyć w Canva/Figma/Photoshop
  - Zobacz przykład w [PLAY_STORE_LISTING.md](PLAY_STORE_LISTING.md)

- **Screenshoty** (minimum 2):
  - Uruchom grę na emulatorze/telefonie
  - Zrób screenshoty (menu, gameplay, rankingi)
  - Zapisz jako PNG

- **Kategoria**: Gry → Arcade
- **Email kontaktowy**: Twój email

**2. Polityka prywatności:**

- Opublikuj [PRIVACY_POLICY.md](PRIVACY_POLICY.md) online:
  - GitHub Pages (darmowe)
  - Własna strona
  - Google Sites (darmowe)
  
- Skopiuj URL i wklej w Play Console

**3. Content rating (Ocena treści):**

- Wypełnij kwestionariusz
- Odpowiedzi dla Arkanoid:
  - Przemoc: Nie
  - Treści seksualne: Nie
  - Wulgaryzmy: Nie
  - Używki: Nie
  - Kupowanie: Nie
  
- Otrzymasz rating: **PEGI 3** / **Everyone**

**4. Pricing & distribution (Ceny i dystrybucja):**

- Bezpłatna: **Tak**
- Kraje: **Wszystkie** (lub wybrane)
- Zgody: Zaakceptuj wszystkie wymagane

**5. Data safety (Bezpieczeństwo danych):**

- Jakie dane zbierasz:
  - ✅ Email (autentykacja)
  - ✅ Wyniki w grze
  - ✅ Nazwa użytkownika

- Jak używasz:
  - Do logowania
  - Do zapisywania postępów
  - Do rankingów

- Czy dzielisz się z third-party:
  - Tak - Firebase (Google)

#### D. Prześlij AAB

1. W menu: **Release → Production**
2. Kliknij **"Create new release"**
3. Prześlij plik AAB (z Kroku 3)
4. Dodaj release notes:
   ```
   Wersja 0.0.1-alpha (1)
   • Pierwsza wersja gry
   • Klasyczna rozgrywka Arkanoid
   • System rankingów online
   • Wsparcie dla 12 języków
   • Retro grafika i dźwięki
   ```

5. Kliknij **"Save"**
6. Kliknij **"Review release"**

#### E. Publikuj!

1. Sprawdź czy wszystkie sekcje są wypełnione (zielone checkmarki)
2. Kliknij **"Start rollout to Production"**
3. Potwierdź

**Gotowe!** 🎉 Aplikacja wysłana do review!

---

## ⏰ Co dalej?

### Czekanie na Review

- ⏱️ **Czas review**: 1-7 dni (zazwyczaj 24-48 godzin)
- 📧 Otrzymasz email od Google z wynikiem
- ✅ Jeśli zatwierdzą - aplikacja pojawi się w Play Store!
- ❌ Jeśli odrzucą - popraw błędy i wyślij ponownie

### Po Publikacji

1. **Monitoruj:**
   - Firebase Crashlytics (crashe)
   - Firebase Analytics (użytkownicy)
   - Play Console (oceny, recenzje)

2. **Odpowiadaj:**
   - Na recenzje użytkowników
   - Na pytania supportowe

3. **Planuj Updates:**
   - Naprawiaj bugi
   - Dodawaj nowe funkcje
   - Zwiększaj versionCode z każdym update

---

## 🆘 Najczęstsze Problemy

### "BUILD FAILED - Keystore not found"
```bash
# Sprawdź czy keystore istnieje
ls arkanoid-release-key.jks

# Sprawdź ścieżkę w keystore.properties
cat keystore.properties
```

### "Invalid keystore format"
- Użyj JDK 8-17 (nie nowszy!)
- Wygeneruj keystore ponownie

### "Google Play - Missing required assets"
- Dodaj minimum 2 screenshoty
- Dodaj feature graphic 1024x500px
- Dodaj politykę prywatności URL

### "App not compatible with any devices"
- Sprawdź minSdk w gradle (powinno być 26)
- Sprawdź targetSdk (powinno być 36)

---

## 📚 Więcej Informacji

- **Szczegółowy przewodnik:** [PUBLISHING_GUIDE.md](PUBLISHING_GUIDE.md)
- **Checklist:** [RELEASE_CHECKLIST.md](RELEASE_CHECKLIST.md)
- **Komendy build:** [BUILD_COMMANDS.md](BUILD_COMMANDS.md)
- **Materiały marketingowe:** [PLAY_STORE_LISTING.md](PLAY_STORE_LISTING.md)

---

## ✅ Mini Checklist

Przed publikacją sprawdź:

- [ ] Keystore wygenerowany i zbackupowany
- [ ] keystore.properties skonfigurowany
- [ ] Release AAB zbudowany pomyślnie
- [ ] Aplikacja przetestowana na telefonie
- [ ] Minimum 2 screenshoty gotowe
- [ ] Feature graphic 1024x500px gotowy
- [ ] Polityka prywatności opublikowana online
- [ ] Konto Google Play Developer założone ($25)
- [ ] Wszystkie sekcje w Play Console wypełnione

---

## 🎉 Gratulacje!

Jeśli dotarłeś tutaj - jesteś gotowy do publikacji!

**Powodzenia!** 🚀🎮

**Questions? Issues?**
Sprawdź pozostałe dokumenty lub napisz do nas!

