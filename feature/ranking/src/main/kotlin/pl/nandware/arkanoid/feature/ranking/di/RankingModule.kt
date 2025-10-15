package pl.nandware.arkanoid.feature.ranking.di

import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import pl.nandware.arkanoid.feature.ranking.ui.RankingViewModel

val rankingModule =
    module {
        viewModel { RankingViewModel() }
    }
