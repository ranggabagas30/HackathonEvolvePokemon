package multi.platform.evolve.shared.domain.evolve.usecase

import multi.platform.evolve.shared.domain.evolve.EvolveRepository
import multi.platform.evolve.shared.external.constant.EvolveConstant
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class GetPokemonsNetworkUseCase : KoinComponent {
    private val evolveRepository: EvolveRepository by inject()
    suspend operator fun invoke(offset: Int, limit: Int = EvolveConstant.LIST_LIMIT) =
        evolveRepository.getPokemonsNetwork(offset, limit)
}