package multi.platform.evolve.shared

import multi.platform.core.shared.external.CoreConfig
import multi.platform.evolve.shared.app.common.PokemonDetailViewModel
import multi.platform.evolve.shared.app.common.PokemonListViewModel
import multi.platform.evolve.shared.app.onboarding.OnBoardingViewModel
import multi.platform.evolve.shared.data.evolve.EvolveRepositoryImpl
import multi.platform.evolve.shared.domain.evolve.EvolveRepository
import multi.platform.evolve.shared.domain.evolve.usecase.*
import multi.platform.evolve.shared.external.CoreConfigImpl
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

actual fun evolveModule() = module {
    singleOf(::provideEvolveDb)

    single<CoreConfig> { CoreConfigImpl() }
    single<EvolveRepository> { EvolveRepositoryImpl(get()) }

    singleOf(::GetPokemonsNetworkUseCase)
    singleOf(::GetPokemonsLocalUseCase)
    singleOf(::SetPokemonsLocalUseCase)
    singleOf(::SetPokemonLocalUseCase)

    singleOf(::GetPokemonDetailNetworkUseCase)
    singleOf(::GetPokemonDetailLocalUseCase)
    singleOf(::SetPokemonDetailLocalUseCase)

    singleOf(::GetBerriesNetworkUseCase)
    singleOf(::GetBerriesLocalUseCase)
    singleOf(::FeedPokemonUseCase)

    viewModel { OnBoardingViewModel() }
    viewModel { PokemonListViewModel() }
    viewModel { PokemonDetailViewModel() }
}