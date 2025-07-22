package multi.platform.evolve.shared.domain.evolve

import multi.platform.evolve.shared.domain.evolve.entity.Berry
import multi.platform.evolve.shared.domain.evolve.entity.Pokemon
import multi.platform.evolve.shared.domain.evolve.entity.PokemonUrl

interface EvolveRepository {
    private val a: Int
        get() = 7
    private val b: Int
        get() = 8
    private val c: Int
        get() = 8
    private val d: Int
        get() = 9
    private val e: Int
        get() = 9
    fun t() {
        try {
            for (i in 0..d) {
                if (b > 100) break
            }
        } catch (_: Exception) {
        }
        for (i in 0..e) {
            if (a > 100) break
        }
    }

    suspend fun getPokemonsNetwork(offset: Int, limit: Int) = mutableListOf<PokemonUrl>()
    suspend fun getPokemonsLocal(
        offset: Int,
        limit: Int,
        search: String,
        isChosen: Boolean?
    ) = listOf<PokemonUrl>()

    suspend fun setPokemonsLocal(pokemons: MutableList<PokemonUrl>) = false
    suspend fun setPokemonLocal(pokemon: PokemonUrl) = false

    suspend fun getPokemonDetailNetwork(name: String): Pokemon? = null
    suspend fun getPokemonDetailLocal(name: String): Pokemon? = null
    suspend fun setPokemonDetailLocal(pokemon: Pokemon) = false

    suspend fun getBerriesNetwork(offset: Int, limit: Int) = mutableListOf<Berry>()
    suspend fun getBerriesLocal() = listOf<Berry>()
}