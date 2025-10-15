# 🛠️ Arkanoid - Komendy Build

## Szybki Start

### 1. Generowanie Keystore (tylko raz)

```bash
keytool -genkey -v -keystore arkanoid-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias arkanoid_release
```

Odpowiedz na pytania i zapamiętaj hasła!

### 2. Konfiguracja keystore.properties

```bash
# Skopiuj przykładowy plik
cp keystore.properties.example keystore.properties

# Edytuj i wypełnij swoimi danymi
nano keystore.properties  # lub inny edytor
```

---

## 🚀 Build Commands

### Build Release AAB (Zalecane dla Play Store)

```bash
# Windows
gradlew.bat :app:bundleRelease

# Linux/Mac
./gradlew :app:bundleRelease
```

**Output:**
```
app/build/outputs/bundle/release/Arkanoid-v0.0.1-aplha-release.aab
```

### Build Release APK

```bash
# Windows
gradlew.bat :app:assembleRelease

# Linux/Mac
./gradlew :app:assembleRelease
```

**Output:**
```
app/build/outputs/apk/release/Arkanoid-v0.0.1-aplha-release.apk
```

### Build Debug APK (do testowania)

```bash
# Windows
gradlew.bat :app:assembleDebug

# Linux/Mac
./gradlew :app:assembleDebug
```

---

## 🧹 Clean Build

Jeśli masz problemy, wyczyść projekt:

```bash
# Windows
gradlew.bat clean
gradlew.bat :app:bundleRelease

# Linux/Mac
./gradlew clean
./gradlew :app:bundleRelease
```

---

## 📦 Instalacja APK na urządzeniu

```bash
# Sprawdź czy urządzenie jest podłączone
adb devices

# Zainstaluj APK
adb install app/build/outputs/apk/release/Arkanoid-v0.0.1-aplha-release.apk

# Lub z wymuszeniem reinstalacji
adb install -r app/build/outputs/apk/release/Arkanoid-v0.0.1-aplha-release.apk
```

---

## 🔍 Weryfikacja Podpisu

Sprawdź czy APK/AAB jest poprawnie podpisany:

```bash
# Dla APK
jarsigner -verify -verbose -certs app/build/outputs/apk/release/Arkanoid-v0.0.1-aplha-release.apk

# Dla AAB
jarsigner -verify -verbose -certs app/build/outputs/bundle/release/Arkanoid-v0.0.1-aplha-release.aab
```

Powinieneś zobaczyć: `jar verified.`

---

## 📊 Analiza Rozmiaru APK

```bash
# Windows
gradlew.bat :app:analyzeReleaseBundle

# Linux/Mac
./gradlew :app:analyzeReleaseBundle
```

Otwiera raport w przeglądarce pokazując rozmiar komponentów.

---

## 🐛 Debug Commands

### Logi aplikacji

```bash
# Wszystkie logi
adb logcat

# Tylko Arkanoid
adb logcat | grep Arkanoid

# Logi Crashlytics/Firebase
adb logcat | grep -E "Firebase|Crashlytics"
```

### Sprawdzenie wersji zainstalowanej aplikacji

```bash
adb shell dumpsys package pl.nandware.arkanoid.app | grep versionName
```

### Odinstalowanie aplikacji

```bash
adb uninstall pl.nandware.arkanoid.app
```

---

## 🎯 Build Variants

```bash
# Lista wszystkich wariantów
gradlew.bat tasks --all

# Build konkretnego wariantu
gradlew.bat :app:assembleDebug
gradlew.bat :app:assembleRelease
gradlew.bat :app:bundleDebug
gradlew.bat :app:bundleRelease
```

---

## 📝 Update Version

Edytuj `gradle/libs.versions.toml`:

```toml
[versions]
appVersion = "0.0.2"              # Nowa wersja
appVersionCode = "2"              # Zwiększ o 1
appVersionSuffix = "beta"         # alpha/beta/rc/none
```

Następnie przebuduj:

```bash
gradlew.bat clean :app:bundleRelease
```

---

## ⚡ Szybkie Commandy

### Full Release Build Pipeline

```bash
# 1. Clean
gradlew.bat clean

# 2. Build
gradlew.bat :app:bundleRelease

# 3. Verify
jarsigner -verify app/build/outputs/bundle/release/*.aab

# 4. Success!
echo "Ready for Play Store upload!"
```

### Quick Test Build

```bash
gradlew.bat :app:assembleDebug && adb install -r app/build/outputs/apk/debug/*.apk
```

---

## 🔧 Troubleshooting

### "BUILD FAILED" - Keystore issues

```bash
# Sprawdź czy keystore.properties istnieje
ls keystore.properties

# Sprawdź czy ścieżka do .jks jest poprawna
ls arkanoid-release-key.jks

# Upewnij się że hasła są poprawne w keystore.properties
```

### "Out of memory" podczas build

```bash
# Zwiększ pamięć Gradle
# Edytuj gradle.properties i dodaj:
org.gradle.jvmargs=-Xmx4096m -XX:MaxMetaspaceSize=512m
```

### ProGuard/R8 errors

```bash
# Disable minification temporary dla testów
# W app/build.gradle.kts:
release {
    isMinifyEnabled = false  // Zmień na false
    isShrinkResources = false  // Zmień na false
    ...
}
```

---

## 📂 Ważne Ścieżki

```
Keystore:
  arkanoid-release-key.jks

Config:
  keystore.properties
  app/proguard-rules.pro
  gradle/libs.versions.toml

Output (Release):
  app/build/outputs/bundle/release/*.aab
  app/build/outputs/apk/release/*.apk

Output (Debug):
  app/build/outputs/apk/debug/*.apk
```

---

## 🎓 Tips & Best Practices

1. **Zawsze testuj release build** przed publikacją
2. **Zwiększaj versionCode** z każdą nową wersją
3. **Backupuj keystore** - bez niego nie zaktualizujesz aplikacji!
4. **Sprawdź ProGuard** - czy wszystko działa po minification
5. **Testuj na prawdziwych urządzeniach** - nie tylko emulatorze

---

## 📱 Testing Checklist

Po zbudowaniu release APK przetestuj:

- [ ] Aplikacja się instaluje
- [ ] Uruchamia się bez crashy
- [ ] Logowanie działa
- [ ] Rozgrywka działa płynnie
- [ ] Rankingi się ładują
- [ ] Dźwięki działają
- [ ] Wibracje działają
- [ ] Zapisywanie postępu działa
- [ ] Wszystkie ekrany działają
- [ ] Orientacja ekranu działa

---

**Gotowy do publikacji? Zobacz PUBLISHING_GUIDE.md! 🚀**

