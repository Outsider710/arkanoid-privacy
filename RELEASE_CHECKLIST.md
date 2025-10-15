# ✅ Arkanoid - Release Checklist

## Pre-Release (Przed Publikacją)

### 🔑 Keystore & Signing

- [ ] Wygenerowano keystore (`arkanoid-release-key.jks`)
- [ ] Keystore bezpiecznie zbackupowany (zewnętrzny dysk, cloud, etc.)
- [ ] Hasła zapisane w bezpiecznym miejscu (password manager)
- [ ] Plik `keystore.properties` utworzony i skonfigurowany
- [ ] Plik `keystore.properties` dodany do `.gitignore`
- [ ] Plik `.jks` dodany do `.gitignore`

### 📝 Kod i Konfiguracja

- [ ] Wersja aplikacji zaktualizowana w `libs.versions.toml`:
  - [ ] `appVersion` (np. "1.0.0")
  - [ ] `appVersionCode` (inkrementuj z każdym release)
  - [ ] `appVersionSuffix` (zmień z "alpha" na "none" dla produkcji)
- [ ] ProGuard rules przetestowane
- [ ] Build release działa: `./gradlew :app:bundleRelease`
- [ ] Wszystkie linter errors naprawione
- [ ] Testy jednostkowe przechodzą (jeśli są)
- [ ] Brak `TODO` ani `FIXME` w produkcyjnym kodzie

### 🧪 Testing

- [ ] Aplikacja przetestowana na różnych urządzeniach:
  - [ ] Telefon Android 8 (API 26)
  - [ ] Telefon Android 12+ (API 31+)
  - [ ] Telefon Android 14 (API 34)
  - [ ] Tablet (opcjonalnie)
- [ ] Różne rozdzielczości ekranów przetestowane
- [ ] Release APK zainstalowany i przetestowany:
  - [ ] Gra się uruchamia
  - [ ] Logowanie działa
  - [ ] Rozgrywka płynna
  - [ ] Rankingi działają
  - [ ] Dźwięk działa
  - [ ] Wibracje działają
  - [ ] Zapisywanie postępu
  - [ ] Wszystkie ekrany dostępne
- [ ] Testowanie bez internetu (offline mode)
- [ ] Crash testing - brak nieobsłużonych wyjątków
- [ ] Memory leaks sprawdzone
- [ ] Battery usage rozsądny

### 🎨 Grafika i Media

- [ ] Ikona aplikacji 512x512px gotowa (high-res)
- [ ] Adaptive icon działa na Android 8+
- [ ] Splash screen wygląda dobrze
- [ ] Feature graphic 1024x500px utworzony
- [ ] Screenshoty przygotowane (minimum 2, zalecane 4-8):
  - [ ] Menu główne
  - [ ] Gameplay
  - [ ] Rankingi
  - [ ] Ustawienia
  - [ ] (opcjonalnie) Game Over screen
- [ ] Wszystkie grafiki w wysokiej jakości (PNG)
- [ ] Wideo promocyjne (opcjonalne)

### 📄 Dokumentacja i Teksty

- [ ] Opis krótki (80 znaków) napisany
- [ ] Opis pełny (maks. 4000 znaków) napisany
- [ ] Teksty przetłumaczone na obsługiwane języki:
  - [ ] Polski
  - [ ] English
  - [ ] (inne języki)
- [ ] Polityka prywatności napisana
- [ ] Polityka prywatności opublikowana online (URL gotowy)
- [ ] Email kontaktowy aktywny
- [ ] Release notes napisane dla wersji
- [ ] README.md zaktualizowany (jeśli publiczne repo)

### 🔒 Privacy & Legal

- [ ] Polityka prywatności zgodna z RODO
- [ ] Firebase Privacy Policy sprawdzona
- [ ] Brak zbierania danych dzieci bez zgody rodziców
- [ ] Permissions w AndroidManifest zminimalizowane do niezbędnych
- [ ] Content rating wypełniony (PEGI 3 / Everyone)
- [ ] Żadne ukryte płatności czy subskrypcje
- [ ] Brak wprowadzających w błąd informacji

### 🔥 Firebase Configuration

- [ ] Firebase project skonfigurowany
- [ ] `google-services.json` w projekcie
- [ ] Firebase Authentication włączone
- [ ] Firestore Database skonfigurowany
- [ ] Firestore Rules bezpieczne (nie pozwalają na niezautoryzowany dostęp)
- [ ] Firebase Analytics włączone
- [ ] Firebase Crashlytics włączone
- [ ] SHA-1 fingerprint release keystore dodany do Firebase:
  ```bash
  keytool -list -v -keystore arkanoid-release-key.jks -alias arkanoid_release
  ```

### 📦 Build

- [ ] Clean build wykonany: `./gradlew clean`
- [ ] Release AAB zbudowany: `./gradlew :app:bundleRelease`
- [ ] Podpis zweryfikowany:
  ```bash
  jarsigner -verify -verbose app/build/outputs/bundle/release/*.aab
  ```
- [ ] Rozmiar AAB/APK rozsądny (< 50 MB)
- [ ] ProGuard/R8 minification działa
- [ ] Żadnych błędów w build output

---

## Play Store Setup

### 🏪 Google Play Console

- [ ] Konto Google Play Developer założone ($25 USD paid)
- [ ] Nowa aplikacja utworzona w Console
- [ ] Package name: `pl.nandware.arkanoid.app`
- [ ] Tytuł aplikacji: "Arkanoid"
- [ ] Język domyślny ustawiony

### 📱 Store Listing

- [ ] Tytuł aplikacji (max 50 znaków)
- [ ] Krótki opis (max 80 znaków)
- [ ] Pełny opis (max 4000 znaków)
- [ ] Feature graphic (1024x500px) przesłany
- [ ] Ikona aplikacji (512x512px) przesłana
- [ ] Screenshoty przesłane (minimum 2)
- [ ] Kategoria wybrana: Gry → Arcade
- [ ] Tagi dodane
- [ ] Email kontaktowy podany
- [ ] Polityka prywatności URL podany
- [ ] Wideo (opcjonalne) dodane

### ⚖️ Content Rating

- [ ] Kwestionariusz Content Rating wypełniony
- [ ] Rating: PEGI 3 / Everyone potwierdzony
- [ ] Certyfikat otrzymany

### 🌍 Pricing & Distribution

- [ ] Pricing: Bezpłatna
- [ ] Kraje dystrybucji wybrane (wszystkie lub wybrane)
- [ ] Brak ograniczeń wiekowych (oprócz standardowego ratingu)
- [ ] Zgodność z lokalnymi przepisami potwierdzona

### 🎯 App Content

- [ ] Ads: Nie (jeśli brak reklam)
- [ ] In-app purchases: Nie (jeśli brak)
- [ ] Target audience: Everyone
- [ ] App access: Nie wymaga specjalnego dostępu
- [ ] Data safety section wypełniony:
  - [ ] Jakie dane są zbierane
  - [ ] Jak są używane
  - [ ] Czy są udostępniane third-party

### 🔐 App Signing

- [ ] Play App Signing włączony (zalecane)
- [ ] Upload certificate dodany (jeśli nie używasz Play App Signing)

---

## Release Submission

### 📤 Upload

- [ ] AAB file przesłany do Production track
- [ ] Release notes dodane (What's new)
- [ ] Wersja i version code poprawne
- [ ] Rollout percentage ustawiony (100% lub staged rollout)

### 🔍 Review

- [ ] Wszystkie wymagane sekcje wypełnione (green checkmarks)
- [ ] Przegląd przed wysłaniem wykonany
- [ ] "Send for review" / "Start rollout to Production" kliknięte

### ⏰ Waiting Period

- [ ] Email potwierdzający submission otrzymany
- [ ] Czekamy na review (1-7 dni, zazwyczaj 24-48h)
- [ ] Gotowość na możliwe pytania/poprawki od Google

---

## Post-Release

### 📊 Monitoring

- [ ] Firebase Analytics monitorowany
- [ ] Firebase Crashlytics sprawdzany
- [ ] Oceny i recenzje w Play Store czytane
- [ ] Support emails odpowiadane
- [ ] User feedback zbierany

### 🐛 Bug Fixes

- [ ] Proces hotfix przygotowany (jeśli potrzebny)
- [ ] Version code zwiększony dla następnej wersji
- [ ] Bug tracking system setup (GitHub Issues, Jira, etc.)

### 📈 Marketing

- [ ] Post na social media o wydaniu
- [ ] Informacja na stronie WWW
- [ ] Newsletter (jeśli masz listę)
- [ ] Press release (dla większych projektów)

### 🔄 Updates

- [ ] Roadmap dla przyszłych update'ów
- [ ] User feedback uwzględniony w planach
- [ ] Regular updates zaplanowane

---

## 🚨 Emergency Contacts

**Google Play Console:**
https://play.google.com/console

**Firebase Console:**
https://console.firebase.google.com

**Support Contact:**
[your-email@example.com]

**Keystore Backup Location:**
[Gdzie jest backup keystore]

---

## 📝 Version History Template

```
Version 1.0.0 (1) - 2025-10-14
- Initial release
- Classic Arkanoid gameplay
- Online leaderboards
- 12 language support
- Cloud save
```

---

## ✅ Final Pre-Submit Checklist

Przed kliknięciem "Start rollout to Production":

1. [ ] Wszystkie powyższe checklisty wypełnione
2. [ ] Release build przetestowany na prawdziwych urządzeniach
3. [ ] Keystore bezpiecznie zbackupowany
4. [ ] Firebase poprawnie skonfigurowany
5. [ ] Polityka prywatności dostępna online
6. [ ] Wszystkie grafiki wysokiej jakości
7. [ ] Opisy aplikacji bez błędów
8. [ ] Content rating poprawny
9. [ ] No critical bugs known
10. [ ] Team powiadomiony o publikacji

---

## 🎉 Success!

Gratulacje! Twoja aplikacja jest teraz w review.

**Co dalej?**
- Czekaj na email od Google (1-7 dni)
- Monitoruj Firebase Crashlytics
- Przygotuj się na user feedback
- Planuj pierwszy update

**Powodzenia!** 🚀🎮

---

## 📞 Help & Resources

- [Google Play Console Help](https://support.google.com/googleplay/android-developer)
- [Android Publishing Guide](https://developer.android.com/studio/publish)
- [Firebase Documentation](https://firebase.google.com/docs)
- [Material Design Guidelines](https://material.io/design)
- [Android Best Practices](https://developer.android.com/distribute/best-practices)

