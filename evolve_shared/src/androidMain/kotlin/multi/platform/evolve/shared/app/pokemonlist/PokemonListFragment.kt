package multi.platform.evolve.shared.app.pokemonlist

import android.media.MediaPlayer
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import com.google.android.material.chip.Chip
import multi.platform.core.shared.external.extensions.dpToPx
import multi.platform.core.shared.external.extensions.hideKeyboard
import multi.platform.core.shared.external.extensions.launchAndCollectIn
import multi.platform.core.shared.external.extensions.showToast
import multi.platform.evolve.shared.R
import multi.platform.evolve.shared.app.BaseFragment
import multi.platform.evolve.shared.app.common.PokemonAdapter
import multi.platform.evolve.shared.app.common.PokemonDetailViewModel
import multi.platform.evolve.shared.app.common.PokemonListViewModel
import multi.platform.evolve.shared.app.common.PokemonStatAdapter
import multi.platform.evolve.shared.databinding.PokemonListFragmentBinding
import multi.platform.evolve.shared.domain.evolve.entity.Pokemon
import multi.platform.evolve.shared.domain.evolve.entity.PokemonUrl
import multi.platform.evolve.shared.external.constant.EvolveConstant
import multi.platform.evolve.shared.external.showErrorSnackbar
import multi.platform.evolve.shared.external.showSuccessSnackbar
import multi.platform.evolve.shared.external.utility.GridSpacingItemDecoration
import multi.platform.evolve.shared.external.utility.ZoomImageView
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber
import java.util.*
import kotlin.math.roundToInt

class PokemonListFragment : BaseFragment<PokemonListFragmentBinding>(R.layout.pokemon_list_fragment) {
    private val vm: PokemonListViewModel by viewModel()
    private val vmDetail: PokemonDetailViewModel by viewModel()

    private lateinit var pokemonAdapter: PokemonAdapter
    private lateinit var pokemonStatAdapter: PokemonStatAdapter
    private lateinit var autoComplete: ArrayAdapter<String>
    private var selected: Pair<View, String>? = null
    private var detailView: ZoomImageView? = null
    private var nextPokemonName: String? = null
    private var currentWeight: Int? = null

    override fun showBottomNavBar() = persistent.getBoolean(EvolveConstant.MULTIPLE_KEY, false)
    override fun actionBarTitle() = getString(R.string.pokemon_list_title)
    override fun expandActionBar() = true
    override fun actionBarHeight() = 180

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupHeader()
        setupObserver()

        binding.srlPokemonList.setOnRefreshListener {
            load(0, "pull to refresh")
        }
        pokemonAdapter = PokemonAdapter(1.0, 130, 8, 2).apply {
            skeleton = PokemonUrl().apply { name = "" }
            onSelected = { v, i ->
                selected = Pair(v, i.name.toString())
                vmDetail.name = i.name.toString()
                vmDetail.pokemon.value = null
                if (i.pokemon == null) vmDetail.getPokemonDetailLocal(i.name)
                else vmDetail.pokemon.value = i.pokemon
            }
            fetchData = {
                vm.page++
                load(vm.page, "reach bottom")
            }
        }
        binding.rvPokemon.apply {
            adapter = pokemonAdapter
            addOnScrollListener(pokemonAdapter.Listener(binding.srlPokemonList))
            if (itemDecorationCount > 0) removeItemDecorationAt(0)
            addItemDecoration(GridSpacingItemDecoration(3, 10, false))
        }

        pokemonStatAdapter = PokemonStatAdapter(1.0, 40)
        binding.detail.rvPokemonDetailStat.apply {
            adapter = pokemonStatAdapter
            isNestedScrollingEnabled = false
            if (itemDecorationCount > 0) removeItemDecorationAt(0)
            addItemDecoration(GridSpacingItemDecoration(2, 10, false))
        }
        binding.detail.rvPokemonDetailBerry.layoutParams.width = 1

        load(0, "initial", 100000)
    }

    private fun setupHeader() {
        actionBarCollapsingLayout()?.expandedTitleMarginBottom = dpToPx(125f)
        if (showBottomNavBar()) binding.clPokemonList.setPadding(0, 0, 0, dpToPx(60f))

        actionBarExpandedDescription()?.apply {
            isVisible = true
            text = getString(R.string.pokemon_list_description)
        }
        autoComplete = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line)
        actionBarExpandedAutoComplete()?.apply {
            text.clear()
            vm.search = ""
            clearFocus()
            isVisible = true
            setAdapter(autoComplete)
            setOnItemClickListener { _, _, position, _ ->
                vm.search = autoComplete.getItem(position) ?: ""
                load(0, "on select auto complete")
            }
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    vm.search = text.toString()
                    load(0, "enter search keyboard")
                    return@setOnEditorActionListener true
                }
                false
            }
        }
    }

    private fun setupObserver() {
        binding.lifecycleOwner = viewLifecycleOwner
        binding.vm = vm.also {
            it.loadingIndicator.launchAndCollectIn(this, Lifecycle.State.STARTED) { l ->
                onLoading(l)
            }
            it.successMessage.launchAndCollectIn(this, Lifecycle.State.STARTED) { m ->
                showSuccessSnackbar(m)
                it.successMessage.value = null
            }
            it.errorMessage.launchAndCollectIn(this, Lifecycle.State.STARTED) { m ->
                showErrorSnackbar(m)
                it.errorMessage.value = null
            }
            it.toastMessage.launchAndCollectIn(this, Lifecycle.State.STARTED) { m ->
                showToast(m)
                it.toastMessage.value = null
            }
            it.allPokemons.launchAndCollectIn(this, Lifecycle.State.STARTED) { aps ->
                aps?.let { its ->
                    val temp = mutableListOf<String>()
                    for (item in its) item.name?.takeIf { n -> n.isNotEmpty() }
                        ?.let { n -> temp.add(n) }
                    if (temp.isNotEmpty()) {
                        autoComplete.clear()
                        autoComplete.addAll(temp)
                        load(0, "after get all pokemon")
                    }
                }
                it.allPokemons.value = null
            }
            it.pokemons.launchAndCollectIn(this, Lifecycle.State.STARTED) { ps ->
                notifyAdapter(ps)
                it.pokemons.value = null
            }
            it.pokemon.launchAndCollectIn(this, Lifecycle.State.STARTED) { p ->
                notifyItemAdapter(p)
                it.pokemon.value = null
            }
        }

        binding.vmDetail = vmDetail.also {
            it.successMessage.launchAndCollectIn(this, Lifecycle.State.STARTED) { m ->
                showSuccessSnackbar(m)
                it.successMessage.value = null
            }
            it.errorMessage.launchAndCollectIn(this, Lifecycle.State.STARTED) { m ->
                showErrorSnackbar(m)
                it.errorMessage.value = null
            }
            it.pokemon.launchAndCollectIn(this, Lifecycle.State.STARTED) { p ->
                p?.name?.takeIf { n -> n == selected?.second }?.let {
                    onSelected(selected?.first, p)
                }
                it.pokemon.value = null
            }
            it.nextPokemon.launchAndCollectIn(this, Lifecycle.State.STARTED) { p ->
                notifyNextPokemonDetail(p)
                it.nextPokemon.value = null
            }
            it.onUpdateParent.launchAndCollectIn(this, Lifecycle.State.STARTED) { u ->
                u?.let { p ->
                    if (p.isChosen == true) onChosen(u)
                    else notifyItemAdapter(p)
                }
                it.onUpdateParent.value = null
            }
            it.log.launchAndCollectIn(this, Lifecycle.State.STARTED) { l ->
                Timber.d("vmDetail-log: $l")
                it.log.value = null
            }
        }
    }

    private fun onLoading(isLoading: Boolean?) {
        if (pokemonAdapter.itemsCache.size == 0 && isLoading == true) {
            binding.rvPokemon.post { pokemonAdapter.showSkeletons() }
        }
    }

    private fun load(p: Int, f: String, limit: Int = if (vm.search.isEmpty()) EvolveConstant.LIST_LIMIT else 1) {
        Timber.d("load: $p from $f")
        hideKeyboard()
        vm.page = p
        if (p == 0) binding.rvPokemon.post {
            pokemonAdapter.clear()
        }
        vm.getPokemonsLocal(limit)
    }

    private fun notifyAdapter(pokemons: MutableList<PokemonUrl>?) {
        pokemons?.let { its ->
            binding.rvPokemon.post {
                pokemonAdapter.addItem {
                    pokemonAdapter.items.addAll(its)
                    pokemonAdapter.itemsCache.addAll(its)
                }
                for (it in its) {
                    if (it.pokemon == null || it.pokemon?.image == null) vmDetail.getPokemonDetailLocal(it.name.toString())
                }
                binding.tvEmpty.isVisible = pokemonAdapter.items.size == 0
            }
        }
        binding.srlPokemonList.isRefreshing = false
    }

    private fun notifyItemAdapter(pokemonUrl: PokemonUrl?) {
        Timber.d("notifyItemAdapter: ${pokemonUrl?.order}")
        pokemonUrl?.takeIf { it.order != null && it.order!! < pokemonAdapter.itemCount }?.let { p ->
            Timber.d("notifyItemAdapter-filtered: ${p.order!!}")
            pokemonAdapter.items[p.order!!] = p
            pokemonAdapter.itemsCache[p.order!!] = p
            binding.rvPokemon.post { pokemonAdapter.notifyItemChanged(p.order!!) }
        }
    }

    private fun notifyItemDetail(pokemon: Pokemon?) {
        pokemon?.types?.takeIf { it.isNotEmpty() }?.let { its ->
            binding.detail.cgPokemonDetail.removeAllViews()
            for (it in its) {
                val bg = when (it.type?.name) {
                    "poison", "water", "steel", "ghost", "ice" -> R.color.blueSoft
                    "grass", "bug" -> R.color.greenLight
                    "fire", "fairy" -> R.color.redDark
                    "flying", "ground" -> R.color.mustardLight
                    "electric", "psychic", "dragon" -> R.color.info
                    else -> R.color.grey20
                }
                binding.detail.cgPokemonDetail.addView(Chip(requireContext()).apply {
                    text =
                        it.type?.name?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
                    textAlignment = View.TEXT_ALIGNMENT_CENTER
                    isEnabled = false
                    id = View.generateViewId()
                    chipStrokeWidth = 0f
                    chipMinHeight = dpToPx(16f).toFloat()
                    setEnsureMinTouchTargetSize(false)
                    setChipBackgroundColorResource(bg)
                    setTextAppearanceResource(R.style.Text_Poppins_Body1_Regular)
                    setPadding(0, 0, 0, 0)
                })
            }
        }

        pokemon?.stats?.takeIf { it.isNotEmpty() }?.let { its ->
            pokemonStatAdapter.clear()
            pokemonStatAdapter.addItem {
                pokemonStatAdapter.items = its
            }
        }
    }

    @Suppress("SetTextI18n")
    private fun notifyNextPokemonDetail(pokemon: Pokemon?) {
        pokemon?.takeIf { it.name == nextPokemonName }?.let { p ->
            binding.detail.tvPokemonDetailEvolution.text =
                p.name?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            if (p.weight != null && currentWeight != null) {
                binding.detail.tvPokemonDetailEvolutionInfo.apply {
                    isVisible = true
                    text = "(${currentWeight} / ${p.weight}) Kg"
                }
                val progress = currentWeight!!.toFloat() / p.weight!!.toFloat()
                binding.detail.lpiPokemonDetail.setProgress((progress * 100).roundToInt(), true)
            }
            binding.detail.mbPokemonDetail.isVisible = true
            binding.detail.clPokemonDetailEvolution.isVisible = true
        }
    }

    private fun onSelected(view: View?, item: Pokemon?) {
        item?.let { p ->
            hideKeyboard()
            actionBarLayout()?.setExpanded(false)
            binding.detail.clPokemonDetailEvolution.isVisible = false
            binding.detail.tvPokemonDetailTitle.text =
                p.name?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            binding.detail.mbPokemonDetail.apply {
                isVisible = false
                text = getString(R.string.pokemon_detail_choose)
                setOnClickListener { vmDetail.add(p.name) }
            }
            view?.let { v ->
                detailView = ZoomImageView(
                    p.image.toString(),
                    binding.clPokemonList,
                    binding.detail.root,
                    v,
                    binding.detail.ivPokemonDetail,
                    binding.detail.mbPokemonDetailClose
                ) {
                    vmDetail.id = 0
                    vmDetail.name = ""
                    vmDetail.pokemon.value = null
                    vm.getPokemonsLocal(searchArg = p.name)
                }
                detailView?.show()
            }

            notifyItemDetail(p)
            p.id?.let { vmDetail.id = it }
            currentWeight = p.weight
            nextPokemonName = vmDetail.checkEvolution(p.evolution, p.name.toString())
        }
    }

    private fun onChosen(pokemonUrl: PokemonUrl?) {
        pokemonUrl?.let {
            MediaPlayer.create(requireContext(), R.raw.fantasy).start()
            if (!showBottomNavBar()) {
                persistent.putString(EvolveConstant.EVOLVING_KEY, it.name.toString())
                activity?.finish()
                startActivity(requireActivity().intent)
            } else detailView?.hide()
        }
    }
}