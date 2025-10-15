package pl.nandware.arkanoid.core.domain.di

import org.koin.dsl.module
import pl.nandware.arkanoid.core.domain.usecase.auth.GetCurrentUserUseCase
import pl.nandware.arkanoid.core.domain.usecase.auth.SignInUseCase
import pl.nandware.arkanoid.core.domain.usecase.auth.SignUpUseCase
import pl.nandware.arkanoid.core.domain.usecase.score.GetTopScoresUseCase
import pl.nandware.arkanoid.core.domain.usecase.score.SaveScoreUseCase

val domainModule =
    module {
        // Auth use cases
        factory { SignInUseCase(get()) }
        factory { SignUpUseCase(get()) }
        factory { GetCurrentUserUseCase(get()) }

        // Score use cases
        factory { SaveScoreUseCase(get()) }
        factory { GetTopScoresUseCase(get()) }
    }
