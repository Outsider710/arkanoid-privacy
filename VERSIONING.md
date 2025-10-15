# Arkanoid App Versioning

## Version Format
The app uses versioning format `x.x.x-suffix` where:
- `x.x.x` - version number (major.minor.patch)
- `suffix` - version type (alpha, beta, rc, release)

## Current Version
- **Version**: 0.0.1 (no suffix)
- **Version Code**: 1

## Version Types

### Standard Version (0.0.1)
- Default version without suffix
- Stable version for distribution
- Used for production releases

### Alpha (0.0.1-alpha) - optional
- Early development version
- May contain bugs and incomplete features
- Used for internal testing

### Beta (0.0.1-beta) - optional
- Test version
- Main features are complete
- Used for user testing

### Release Candidate (0.0.1-rc) - optional
- Final version candidate
- All features are complete
- Last tests before release

## Configuration

### File `gradle/libs.versions.toml`
```toml
# App Version
appVersion = "0.0.1"
appVersionCode = "1"
appVersionSuffix = "none"  # "none" = no suffix, or "alpha", "beta", "rc"
appVersionCodeDebug = "1"
appVersionCodeRelease = "1"
```

### File `app/build.gradle.kts`
- **Debug build**: `0.0.1-debug` (versionCode: 1)
- **Release build**: `0.0.1` (versionCode: 1)

## How to Change Version

### 1. Change Main Version
Edit `gradle/libs.versions.toml`:
```toml
appVersion = "0.0.2"  # New version
appVersionCode = "2"  # Increase version code
```

### 2. Add Version Suffix (optional)
```toml
appVersionSuffix = "alpha"  # Add suffix: alpha, beta, rc
# or
appVersionSuffix = "none"  # Remove suffix for standard version
```

### 3. Increase Version Code
```toml
appVersionCode = "3"  # Always increase by 1
```

## Version Examples

| Version | Description | Version Code |
|---------|-------------|--------------|
| 0.0.1 | Standard version | 1 |
| 0.0.1-alpha | Alpha version | 2 |
| 0.0.1-beta | Beta version | 3 |
| 0.0.1-rc | Release candidate | 4 |
| 0.0.2 | New standard version | 5 |
| 1.0.0 | First stable version | 10 |

## Building

### Debug Build
```bash
./gradlew assembleDebug
# Output: 0.0.1-debug
```

### Release Build
```bash
./gradlew assembleRelease
# Output: 0.0.1
```

## Notes
- Always increase `versionCode` with each new version
- `versionCode` must be unique for each version in Google Play Store
- Debug and Release can have different `versionCode` but should be consistent
