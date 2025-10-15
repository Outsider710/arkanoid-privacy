# Arkanoid Game - ProGuard Rules for Release Build

# Preserve line numbers for debugging
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep crash reporting information
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes Exceptions

##################################
# Firebase & Google Play Services
##################################
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Firebase Crashlytics
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keep public class * extends java.lang.Exception

##################################
# Kotlin & Coroutines
##################################
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# Kotlin Serialization
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class pl.nandware.arkanoid.**$$serializer { *; }
-keepclassmembers class pl.nandware.arkanoid.** {
    *** Companion;
}
-keepclasseswithmembers class pl.nandware.arkanoid.** {
    kotlinx.serialization.KSerializer serializer(...);
}

##################################
# Jetpack Compose
##################################
-dontwarn androidx.compose.**
-keep class androidx.compose.** { *; }
-keepclassmembers class androidx.compose.** { *; }

##################################
# Koin DI
##################################
-keep class org.koin.** { *; }
-keep class org.koin.core.** { *; }
-keep class org.koin.dsl.** { *; }

##################################
# OpenGL & Game Engine
##################################
-keep class javax.microedition.khronos.** { *; }
-keep class android.opengl.** { *; }
-dontwarn javax.microedition.khronos.**

# Keep OpenGL renderer classes
-keep class pl.nandware.arkanoid.feature.game.opengl.** { *; }

##################################
# Domain Models & Data Classes
##################################
-keep class pl.nandware.arkanoid.core.domain.model.** { *; }
-keepclassmembers class pl.nandware.arkanoid.core.domain.model.** { *; }

##################################
# Timber Logging
##################################
-dontwarn org.jetbrains.annotations.**
-keep class timber.log.** { *; }
