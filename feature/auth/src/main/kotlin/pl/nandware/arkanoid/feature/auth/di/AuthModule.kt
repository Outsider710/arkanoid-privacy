package pl.nandware.arkanoid.feature.auth.di

import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import pl.nandware.arkanoid.feature.auth.ui.AuthViewModel

val authModule =
    module {
        viewModel { AuthViewModel() }
    }
