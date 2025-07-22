package multi.platform.evolve.shared.data.evolve.network.response

import multi.platform.evolve.shared.domain.evolve.entity.PokemonEvolution
import kotlinx.serialization.Serializable

@Serializable
data class PokemonEvolutionResp(
    var chain: PokemonEvolution? = null,
)