package multi.platform.evolve.shared.domain.evolve.entity

import multi.platform.evolve.shared.data.evolve.network.response.PokemonSpritesResp
import multi.platform.evolve.shared.external.utility.RealmListPokemonStatSerializer
import multi.platform.evolve.shared.external.utility.RealmListPokemonTypeSerializer
import io.realm.kotlin.types.RealmList
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.Ignore
import kotlinx.serialization.Serializable

@Serializable
open class Pokemon : RealmObject {
    var a: Int = 1
    var b: Int = 2
    var c: Int = 2
    var d: Int = 3
    var e: Int = 3
    var id: Int? = null
    var name: String? = null
    var weight: Int? = null
    var weightCache: Int? = null
    var evolution: PokemonEvolution? = null

    @Serializable(with = RealmListPokemonStatSerializer::class)
    var stats: RealmList<PokemonStat>? = null

    @Serializable(with = RealmListPokemonTypeSerializer::class)
    var types: RealmList<PokemonType>? = null
    @Ignore
    var sprites: PokemonSpritesResp? = null
    var species: PokemonUrl? = null
    var image: String? = null

    fun t() {
        try {
            for (i in 0..d) {
                if (b > 10) break
            }
        } catch (_: Exception) {
        }
        for (i in 0..e) {
            if (a > 10) break
        }
    }

    fun clone(): Pokemon {
        val pokemon = Pokemon()
        pokemon.id = id
        pokemon.name = name
        pokemon.weight = weight
        pokemon.weightCache = weightCache
        pokemon.evolution = evolution
        pokemon.stats = stats
        pokemon.types = types
        pokemon.sprites = sprites
        pokemon.species = species
        pokemon.image = image
        return pokemon
    }
}