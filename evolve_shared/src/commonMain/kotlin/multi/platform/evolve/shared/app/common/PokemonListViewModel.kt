package multi.platform.evolve.shared.app.common

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import multi.platform.core.shared.app.common.CoreViewModel
import multi.platform.evolve.shared.domain.evolve.entity.PokemonUrl
import multi.platform.evolve.shared.domain.evolve.usecase.GetPokemonsLocalUseCase
import multi.platform.evolve.shared.domain.evolve.usecase.GetPokemonsNetworkUseCase
import multi.platform.evolve.shared.domain.evolve.usecase.SetPokemonsLocalUseCase
import multi.platform.evolve.shared.external.constant.EvolveConstant
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class PokemonListViewModel : KoinComponent, CoreViewModel() {
    private val getPokemonsNetworkUseCase: GetPokemonsNetworkUseCase by inject()
    private val getPokemonsLocalUseCase: GetPokemonsLocalUseCase by inject()
    private val setPokemonsLocalUseCase: SetPokemonsLocalUseCase by inject()

    var page = 0
    var search = ""
    var isChosen: Boolean? = null
    var allPokemons = MutableStateFlow<MutableList<PokemonUrl>?>(null)
    var pokemons = MutableStateFlow<MutableList<PokemonUrl>?>(null)
    var pokemon = MutableStateFlow<PokemonUrl?>(null)

    fun getPokemonsLocal(limit: Int = EvolveConstant.LIST_LIMIT, searchArg: String? = null) {
        scope.launch {
            loadingIndicator.value = true
            try {
                val pokemonsLocal = getPokemonsLocalUseCase(
                    if (searchArg != null) 0 else limit * page,
                    limit,
                    searchArg ?: search,
                    isChosen
                )

                if (searchArg != null) {
                    if (pokemonsLocal.isNotEmpty()) pokemon.value = pokemonsLocal[0]
                    else pokemon.value = null
                } else {
                    if (limit > EvolveConstant.LIST_LIMIT) {
                        if (pokemonsLocal.isEmpty()) {
                            getPokemonsNetwork()
                            return@launch
                        }
                        allPokemons.value = pokemonsLocal.toMutableList()
                    } else pokemons.value = pokemonsLocal.toMutableList()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            loadingIndicator.value = false
        }
    }

    private fun getPokemonsNetwork() {
        scope.launch {
            try {
                val response = getPokemonsNetworkUseCase(0, 100000)
                if (setPokemonsLocalUseCase(response)) {
                    scope.launch { allPokemons.value = response }
                } else errorMessage.value = "Failed save pokemons."
            } catch (e: Exception) {
                e.printStackTrace()
                scope.launch { pokemons.value = mutableListOf() }
                page = 0
            }
        }
    }
}