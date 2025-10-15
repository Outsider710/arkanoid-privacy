# 🎮 Arkanoid - Android Game

Modern Arkanoid game written in Kotlin using Clean Architecture and Jetpack Compose.

## 🏗️ Architecture

The project uses **Clean Architecture** with modular structure:

### Core Modules
- **`core:domain`** - Domain models, repository interfaces, use cases
- **`core:data`** - Repository implementations, data sources (Firebase)
- **`core:presentation`** - Base ViewModel, shared UI classes

### Feature Modules
- **`feature:auth`** - User authentication (Firebase Auth)
- **`feature:game`** - Arkanoid game logic (OpenGL ES)
- **`feature:ranking`** - Global leaderboard

## 🛠️ Technologies

- **Kotlin** - Programming language
- **Jetpack Compose** - Modern UI toolkit
- **OpenGL ES** - 3D graphics rendering
- **Firebase** - Authentication and Firestore
- **Kotlin Serialization** - Data serialization
- **Koin** - Dependency Injection
- **Clean Architecture** - Application architecture
- **Gradle Version Catalog** - Dependency management

## 📱 Features

- ✅ **User authentication** (Firebase Auth)
- ✅ **Score persistence** (Firebase Firestore)
- ✅ **Global leaderboard**
- ✅ **Modern UI** (Jetpack Compose)
- ✅ **Clean Architecture** with feature modules
- ✅ **8-bit pixel art style**
- ✅ **Retro sound effects**
- ✅ **Haptic feedback**
- 🚧 **Offline mode**
- 🚧 **Achievements system**

## 🚀 Getting Started

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd Arkanoid
   ```

2. **Configure Firebase**
   - Create a project in [Firebase Console](https://console.firebase.google.com/)
   - Download `google-services.json` and place it in `app/`
   - Enable Authentication (Email/Password)
   - Enable Firestore Database

3. **Open in Android Studio**
   - Android Studio Arctic Fox or newer
   - Kotlin 1.9.10+
   - Android Gradle Plugin 8.1.4+

4. **Build and run**
   ```bash
   ./gradlew assembleDebug
   ```

## 📁 Project Structure

```
app/
├── src/main/kotlin/pl/nandware/arkanoid/app/
│   ├── MainActivity.kt
│   ├── ArkanoidApplication.kt
│   └── ui/theme/
├── google-services.json
└── build.gradle.kts

core/
├── domain/
│   ├── model/          # Domain models
│   ├── repository/     # Repository interfaces
│   ├── usecase/        # Use cases
│   └── di/            # Dependency Injection
├── data/
│   ├── repository/     # Repository implementations
│   └── di/            # DI for data layer
└── presentation/
    ├── BaseViewModel.kt
    └── Result.kt

feature/
├── auth/              # Authentication
├── game/              # Arkanoid game
└── ranking/           # Leaderboard

gradle/
└── libs.versions.toml # Version Catalog
```

## 🔧 Firebase Configuration

### 1. Authentication
```kotlin
// Enable Email/Password in Firebase Console
// Authentication -> Sign-in method -> Email/Password
```

### 2. Firestore
```kotlin
// Create collections:
// - users: user data
// - scores: game scores
```

### 3. Security Rules
```javascript
// Firestore Security Rules
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    match /scores/{scoreId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && 
        request.auth.uid == resource.data.userId;
    }
  }
}
```

## 📦 Publishing to Play Store

Ready to publish your app? We've got you covered!

### Quick Start

1. **Generate Keystore**
   ```bash
   keytool -genkey -v -keystore arkanoid-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias arkanoid_release
   ```

2. **Configure Signing**
   ```bash
   cp keystore.properties.example keystore.properties
   # Edit keystore.properties with your credentials
   ```

3. **Build Release**
   ```bash
   ./gradlew :app:bundleRelease
   ```

### 📚 Documentation

- 📘 **[PUBLISHING_GUIDE.md](PUBLISHING_GUIDE.md)** - Complete step-by-step guide
- 📝 **[RELEASE_CHECKLIST.md](RELEASE_CHECKLIST.md)** - Pre-release checklist
- 🛠️ **[BUILD_COMMANDS.md](BUILD_COMMANDS.md)** - All build commands
- 📄 **[PRIVACY_POLICY.md](PRIVACY_POLICY.md)** - Privacy policy template
- 🎨 **[PLAY_STORE_LISTING.md](PLAY_STORE_LISTING.md)** - Store listing materials

### Output Files

After successful build:
```
app/build/outputs/bundle/release/Arkanoid-v*.aab  # Upload to Play Store
app/build/outputs/apk/release/Arkanoid-v*.apk     # For testing
```

## 🎯 Roadmap

- [x] **OpenGL ES Game** - Full Arkanoid game implementation
- [x] **8-bit Pixel Art** - Retro visual style
- [x] **Sound Effects** - Procedural 8-bit sounds
- [x] **Haptic Feedback** - Vibration system
- [x] **Splash Screen** - Beautiful retro splash screen
- [x] **App Icon** - Adaptive icon for all Android versions
- [x] **Release Configuration** - ProGuard, signing, optimization
- [ ] **Offline Mode** - Play without internet
- [ ] **Achievements** - Achievement system
- [ ] **Multiplayer** - Multiplayer mode
- [ ] **Customization** - Visual customization
- [ ] **Animations** - Smooth UI animations

## 📄 License

MIT License - see [LICENSE](LICENSE) file for details.

## 🤝 Contributing

Pull requests and issue reports are welcome!

---

**Made with ❤️ in Kotlin + Jetpack Compose**
