package multi.platform.evolve.shared.data.evolve.network.response

import multi.platform.evolve.shared.domain.evolve.entity.PokemonUrl
import kotlinx.serialization.Serializable

@Serializable
data class PokemonListResp(
    var results: MutableList<PokemonUrl>? = null
)