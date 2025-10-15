package pl.nandware.arkanoid.core.data.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import pl.nandware.arkanoid.core.data.repository.AuthRepositoryImpl
import pl.nandware.arkanoid.core.data.repository.ScoreRepositoryImpl
import pl.nandware.arkanoid.core.data.repository.ProfileRepositoryImpl
import pl.nandware.arkanoid.core.data.session.SessionManager
import pl.nandware.arkanoid.core.data.haptic.HapticManager
import pl.nandware.arkanoid.core.data.audio.AudioManager
import pl.nandware.arkanoid.core.data.ads.AdManager
import pl.nandware.arkanoid.core.domain.repository.AuthRepository
import pl.nandware.arkanoid.core.domain.repository.ScoreRepository
import pl.nandware.arkanoid.core.domain.repository.ProfileRepository

val dataModule =
    module {
        // Firebase instances
        single { FirebaseAuth.getInstance() }
        single { FirebaseFirestore.getInstance() }

        // Session Manager
        single { SessionManager(androidContext()) }
        
        // Haptic Manager
        single { HapticManager(androidContext()) }
        
        // Audio Manager
        single { AudioManager(androidContext()) }
        
        // Ad Manager
        single { AdManager(androidContext()) }

        // Repository implementations
        single<ProfileRepository> { ProfileRepositoryImpl(get()) }
        single<AuthRepository> { AuthRepositoryImpl(get(), get(), get()) }
        single<ScoreRepository> { ScoreRepositoryImpl(get(), get(), get()) }
    }
