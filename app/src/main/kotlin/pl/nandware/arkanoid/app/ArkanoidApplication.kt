package pl.nandware.arkanoid.app

import android.app.Application
import android.provider.Settings
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.firebase.FirebaseApp
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import pl.nandware.arkanoid.core.data.di.dataModule
import pl.nandware.arkanoid.core.domain.di.domainModule
import pl.nandware.arkanoid.feature.auth.di.authModule
import pl.nandware.arkanoid.feature.ranking.di.rankingModule
import pl.nandware.arkanoid.core.data.audio.AudioManager
import timber.log.Timber
import java.security.MessageDigest
import java.util.Locale

class ArkanoidApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        if (pl.nandware.arkanoid.app.BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        // Inicjalizacja Firebase
        FirebaseApp.initializeApp(this)
        
        // Inicjalizacja Google AdMob
        initializeAdMob()

        startKoin {
            androidContext(this@ArkanoidApplication)
            modules(
                dataModule,
                domainModule,
                authModule,
                rankingModule,
            )
        }
        
        // Inicjalizuj AudioManager
        try {
            val audioManager: AudioManager = org.koin.core.context.GlobalContext.get().get()
            audioManager.initialize()
            Timber.d("AudioManager initialized in Application")
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize AudioManager in Application")
        }
    }
    
    /**
     * Inicjalizuje Google AdMob SDK.
     * W trybie DEBUG ustawia urządzenie testowe aby uniknąć banów za klikanie własnych reklam.
     */
    private fun initializeAdMob() {
        MobileAds.initialize(this) { initializationStatus ->
            Timber.d("✅ AdMob initialized: ${initializationStatus.adapterStatusMap}")
        }
        
        // Konfiguracja testowych urządzeń dla trybu DEBUG
        if (BuildConfig.DEBUG) {
            // Wygeneruj i wyświetl Device ID dla tego urządzenia
            val deviceId = getAdMobDeviceId()
            Timber.w("📱 ====================================")
            Timber.w("📱 TWOJE ADMOB TEST DEVICE ID:")
            Timber.w("📱 $deviceId")
            Timber.w("📱 ====================================")
            Timber.w("📱 Skopiuj to ID i dodaj do kodu poniżej!")
            
            // Lista testowych urządzeń
            val testDevices = mutableListOf<String>()
            
            // ⭐ DODAJ SWOJE DEVICE ID TUTAJ:
            // Znajdź swoje ID powyżej w Logcat (szukaj "TWOJE ADMOB TEST DEVICE ID")
            // Odkomentuj linię poniżej i wklej swoje ID:
            
            // testDevices.add("33BE2250B43518CCDA7DE426D04EE231") // Mój telefon Samsung
            // testDevices.add("A1B2C3D4E5F6G7H8I9J0K1L2M3N4O5P6") // Mój tablet
            
            if (testDevices.isNotEmpty()) {
                MobileAds.setRequestConfiguration(
                    RequestConfiguration.Builder()
                        .setTestDeviceIds(testDevices)
                        .build()
                )
                Timber.d("🧪 AdMob test mode enabled with ${testDevices.size} test device(s)")
            } else {
                Timber.w("⚠️ No test devices configured. Add your device ID above!")
            }
        }
    }
    
    /**
     * Generuje Device ID dla AdMob na podstawie Android ID.
     * To jest to samo ID które AdMob pokazuje w logach.
     */
    private fun getAdMobDeviceId(): String {
        val androidId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
        return md5(androidId).uppercase(Locale.getDefault())
    }
    
    /**
     * Oblicza MD5 hash z danego stringa.
     */
    private fun md5(input: String): String {
        val md = MessageDigest.getInstance("MD5")
        val digest = md.digest(input.toByteArray())
        return digest.joinToString("") { "%02X".format(it) }
    }
}
