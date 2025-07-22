package multi.platform.evolve.shared.domain.evolve.usecase

import multi.platform.evolve.shared.domain.evolve.EvolveRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class GetPokemonsLocalUseCase : KoinComponent {
    private val evolveRepository: EvolveRepository by inject()
    suspend operator fun invoke(
        offset: Int,
        limit: Int,
        search: String,
        isChoosen: Boolean? = null
    ) =
        evolveRepository.getPokemonsLocal(offset, limit, search, isChoosen)
}