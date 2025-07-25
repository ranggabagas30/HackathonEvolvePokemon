package multi.platform.evolve.shared.app.common

import multi.platform.evolve.shared.domain.evolve.entity.Berry
import multi.platform.evolve.shared.domain.evolve.entity.Pokemon
import multi.platform.evolve.shared.domain.evolve.entity.PokemonEvolution
import multi.platform.evolve.shared.domain.evolve.entity.PokemonUrl
import multi.platform.evolve.shared.domain.evolve.usecase.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import multi.platform.core.shared.app.common.CoreViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class PokemonDetailViewModel : KoinComponent, CoreViewModel() {
    private val getPokemonsLocalUseCase: GetPokemonsLocalUseCase by inject()
    private val setPokemonLocalUseCase: SetPokemonLocalUseCase by inject()

    private val getPokemonDetailNetworkUseCase: GetPokemonDetailNetworkUseCase by inject()
    private val getPokemonDetailLocalUseCase: GetPokemonDetailLocalUseCase by inject()
    private val setPokemonDetailLocalUseCase: SetPokemonDetailLocalUseCase by inject()

    private val getBerriesNetworkUseCase: GetBerriesNetworkUseCase by inject()
    private val getBerriesLocalUseCase: GetBerriesLocalUseCase by inject()
    private val feedPokemonUseCase: FeedPokemonUseCase by inject()

    var id = 0
    var name = ""
    var lastEatenBerry: Berry? = null
    var pokemon = MutableStateFlow<Pokemon?>(null)
    var nextPokemon = MutableStateFlow<Pokemon?>(null)
    var berries = MutableStateFlow<List<Berry>?>(null)
    var onUpdateParent = MutableStateFlow<PokemonUrl?>(null)
    var onEvolve = MutableStateFlow<String?>(null)
    var log = MutableStateFlow<String?>(null)
    var emotion = MutableStateFlow<String?>(null)

    fun getPokemonDetailLocal(nameArg: String? = null) {
        viewModelScope.launch {
            loadingIndicator.value = true
            val pokemonLocal = getPokemonDetailLocalUseCase(nameArg ?: name)
            pokemonLocal?.let {
                if (name.isEmpty() || name == it.name) pokemon.value = it
                else nextPokemon.value = it
                loadingIndicator.value = false
            } ?: run {
                getPokemonDetailNetwork(nameArg)
                loadingIndicator.value = false
            }
        }
    }

    fun getPokemonDetailNetwork(nameArg: String? = null) {
        viewModelScope.launch {
            loadingIndicator.value = true
            try {
                val response = getPokemonDetailNetworkUseCase(nameArg ?: name)
                response?.let {
                    updateParent(it.name, pokemonArg = it)
                    if (name.isEmpty() || name == it.name) pokemon.value = it
                    else nextPokemon.value = it
                }
            } catch (e: Exception) {
                e.printStackTrace()
                pokemon.value = null
            } finally {
                loadingIndicator.value = false
            }
        }
    }

    fun getBerriesLocal() {
        viewModelScope.launch {
            loadingIndicator.value = true
            val berriessLocal = getBerriesLocalUseCase()
            berriessLocal.takeIf { it.isNotEmpty() }?.let {
                berries.value = it
            } ?: run {
                getBerriesNetwork()
            }
            loadingIndicator.value = false
        }
    }

    private fun getBerriesNetwork() {
        viewModelScope.launch {
            loadingIndicator.value = true
            toastMessage.value = "Downloading berry data..."
            try {
                val response = getBerriesNetworkUseCase(0, 100000)
                berries.value = response
            } catch (e: Exception) {
                e.printStackTrace()
                berries.value = listOf()
            } finally {
                loadingIndicator.value = false
            }
        }
    }

    fun feed(givenBerry: Berry) {
        viewModelScope.launch {
            loadingIndicator.value = true
            try {
                val newWeight =
                    feedPokemonUseCase(pokemon.value, nextPokemon.value, lastEatenBerry, givenBerry)
                val beforeWeight = pokemon.value?.weight
                pokemon.value?.let {
                    val temp = it.clone().apply { weight = newWeight }
                    if (setPokemonDetailLocalUseCase(temp)) {
                        pokemon.value = temp

                        lastEatenBerry = givenBerry
                        val firmnessName = lastEatenBerry?.firmnessName?.replace("-", " ")
                        if (newWeight > beforeWeight ?: newWeight) {
                            successMessage.value =
                                "Yummy! I Like this $firmnessName berry! (+${givenBerry.weight})"
                            emotion.value = "happy"
                        } else {
                            errorMessage.value =
                                "Ugh, I already eat $firmnessName berry! (-${givenBerry.weight ?: 0 * 2})"
                            emotion.value = "sad"
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage.value = e.message
                emotion.value = "sad"
            } finally {
                loadingIndicator.value = true
            }
        }
    }

    fun add(nameArg: String? = null) {
        updateParent(nameArg, true)
    }

    fun evolve() {
        viewModelScope.launch {
            loadingIndicator.value = true
            try {
                pokemon.value?.let {
                    setPokemonDetailLocalUseCase(it.clone().apply { weight = it.weightCache })
                    lastEatenBerry = null
                    updateParent(isChosenArg = false, evolve = true)
                    updateParent(nextPokemon.value?.name, isChosenArg = true)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage.value = e.message
            } finally {
                loadingIndicator.value = false
            }
        }
    }

    fun delete() {
        viewModelScope.launch {
            loadingIndicator.value = true
            try {
                pokemon.value?.let {
                    setPokemonDetailLocalUseCase(it.clone().apply { weight = it.weightCache })
                    updateParent(isChosenArg = false)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage.value = e.message
            } finally {
                loadingIndicator.value = false
            }
        }
    }

    private fun updateParent(
        nameArg: String? = null,
        isChosenArg: Boolean? = null,
        evolve: Boolean? = null,
        pokemonArg: Pokemon? = null
    ) {
        viewModelScope.launch {
            loadingIndicator.value = true
            try {
                var pokemonUrl = getPokemonsLocalUseCase(0, 1, nameArg ?: name).firstOrNull()
                pokemonUrl?.let { it ->
                    pokemonUrl = it.clone().apply { isChosen = isChosenArg }
                    if (pokemonArg != null) pokemonUrl?.pokemon = pokemonArg
                    if (setPokemonLocalUseCase(pokemonUrl )) {
                        notifySucceedUpdate(isChosenArg, evolve, pokemonUrl ?: PokemonUrl())
                    } else {
                        errorMessage.value = "Failed to save pokemon!"
                    }
                } ?: run {
                    errorMessage.value =
                        "Cannot update parent of ${nameArg ?: name}, parent not found!"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage.value = e.message
            } finally {
                loadingIndicator.value = false
            }
        }
    }

    private fun notifySucceedUpdate(
        isChosenArg: Boolean? = null,
        evolve: Boolean? = null,
        pokemonUrl: PokemonUrl
    ) {
        if (evolve == true) {
            successMessage.value =
                "Pokemon has been evolved to ${nextPokemon.value?.name}"
            onEvolve.value = nextPokemon.value?.name
            emotion.value = "evolved"
        } else if (isChosenArg != null) {
            successMessage.value =
                "Pokemon has been ${if (isChosenArg == true) "saved to" else "deleted from"} collections."
            onUpdateParent.value = pokemonUrl
            if (isChosenArg == false) emotion.value = "erased"
        } else onUpdateParent.value = pokemonUrl
    }

    fun checkEvolution(pokemonEvolution: PokemonEvolution?, name: String): String? {
        var nameNextPokemon: String? = null
        pokemonEvolution?.evolvesTo?.takeIf { it.isNotEmpty() }?.get(0)?.let { e ->
            e.species?.let { s ->
                val split = s.url?.split("/")
                if (name != s.name && id > 0 && split[split.size - 2].toInt() > id) {
                    nameNextPokemon = s.name
                    getPokemonDetailLocal(s.name)
                } else nameNextPokemon = checkEvolution(e, name)
            }
        }
        return nameNextPokemon
    }
}