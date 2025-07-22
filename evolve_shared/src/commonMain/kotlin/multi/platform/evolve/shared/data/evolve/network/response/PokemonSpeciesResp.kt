package multi.platform.evolve.shared.data.evolve.network.response

import multi.platform.evolve.shared.domain.evolve.entity.PokemonUrl
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PokemonSpeciesResp(
    @SerialName("evolution_chain")
    var evolutionChain: PokemonUrl? = null,
    var name: String? = null,
)