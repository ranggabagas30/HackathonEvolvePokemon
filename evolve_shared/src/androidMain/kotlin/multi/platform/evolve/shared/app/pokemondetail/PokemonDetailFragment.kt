package multi.platform.evolve.shared.app.pokemondetail

import android.content.ClipDescription.MIMETYPE_TEXT_PLAIN
import android.content.Context.VIBRATOR_SERVICE
import android.graphics.Rect
import android.media.MediaPlayer
import android.os.*
import android.view.DragEvent
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import androidx.core.content.ContextCompat
import androidx.core.util.component1
import androidx.core.util.component2
import androidx.core.view.isVisible
import androidx.draganddrop.DropHelper
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.bumptech.glide.Glide
import com.google.android.material.chip.Chip
import multi.platform.core.shared.external.extensions.dpToPx
import multi.platform.core.shared.external.extensions.goTo
import multi.platform.core.shared.external.extensions.launchAndCollectIn
import multi.platform.core.shared.external.extensions.loadImage
import multi.platform.core.shared.external.extensions.showToast
import multi.platform.evolve.shared.R
import multi.platform.evolve.shared.app.BaseFragment
import multi.platform.evolve.shared.app.common.PokemonDetailViewModel
import multi.platform.evolve.shared.app.common.PokemonStatAdapter
import multi.platform.evolve.shared.databinding.PokemonDetailFragmentBinding
import multi.platform.evolve.shared.domain.evolve.entity.Berry
import multi.platform.evolve.shared.domain.evolve.entity.Pokemon
import multi.platform.evolve.shared.external.constant.EvolveConstant
import multi.platform.evolve.shared.external.showErrorSnackbar
import multi.platform.evolve.shared.external.showSuccessSnackbar
import multi.platform.evolve.shared.external.utility.GridSpacingItemDecoration
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.util.*
import kotlin.math.roundToInt


class PokemonDetailFragment : BaseFragment<PokemonDetailFragmentBinding>(R.layout.pokemon_detail_fragment) {
    private val vm: PokemonDetailViewModel by viewModel()

    private lateinit var pokemonStatAdapter: PokemonStatAdapter
    private lateinit var berriesAdapter: BerryAdapter

    override fun actionBarTitle() = getString(R.string.pokemon_detail_title)
    override fun showActionBar() = persistent.getBoolean(EvolveConstant.MULTIPLE_KEY, false)
    override fun showBottomNavBar() = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setFragmentResultListener(EvolveConstant.DELETED_KEY) { _, b ->
            if (b.getBoolean(EvolveConstant.DELETED_KEY)) vm.delete()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        arguments?.let {
            vm.name = it.getString("name", "")
        }
        setupObserver()

        pokemonStatAdapter = PokemonStatAdapter(1.0, 40)
        binding.detail.rvPokemonDetailStat.apply {
            isNestedScrollingEnabled = false
            adapter = pokemonStatAdapter
            addItemDecoration(GridSpacingItemDecoration(2, 10, false))
        }

        berriesAdapter = BerryAdapter(1.0, 40)
        binding.detail.rvPokemonDetailBerry.apply {
            isNestedScrollingEnabled = false
            adapter = berriesAdapter
            addItemDecoration(object : ItemDecoration() {
                override fun getItemOffsets(
                    outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State
                ) {
                    val itemPosition = parent.getChildAdapterPosition(view)
                    if (itemPosition == RecyclerView.NO_POSITION) return

                    val itemCount = state.itemCount

                    if (itemPosition == 0) outRect.set(0, 5, 0, 0)
                    else if (itemCount > 0 && itemPosition == itemCount - 1) outRect.set(0, 0, 0, 5)
                    else outRect.set(0, 5, 0, 5)
                }
            })
        }

        DropHelper.configureView(
            requireActivity(),
            binding.detail.ivPokemonDetail,
            arrayOf(MIMETYPE_TEXT_PLAIN),
            DropHelper.Options.Builder()
                .setHighlightColor(ContextCompat.getColor(requireContext(), R.color.grey10))
                .setHighlightCornerRadiusPx(dpToPx(16f)).build()
        ) { _, payload ->
            val item = payload.clip.getItemAt(0)
            val (_, remaining) = payload.partition { it == item }
            val berry = berriesAdapter.items[item.text.toString().toInt()]
            val arrType = mutableListOf<String>()
            for (t in vm.pokemon.value!!.types!!) t.type?.name?.let { tv ->
                arrType.add(tv)
            }
            vm.feed(berry)
            remaining
        }

        private val dragDebouncer = Debouncer(lifecycleScope, 16L) // 60 FPS
        binding.detail.clContainer.setOnDragListener { _, event ->
            when (event.action) {
                DragEvent.ACTION_DRAG_LOCATION -> {
                    dragDebouncer.submit {
                        // Handle drag location updates
                    }
                    true
                }
            }
        }

        binding.detail.ivPokemonDetailBerryUp.setOnClickListener {
            val lm = binding.detail.rvPokemonDetailBerry.layoutManager as LinearLayoutManager
            val position = lm.findFirstCompletelyVisibleItemPosition()
            if (position > 0) lm.scrollToPosition(position - 1)
        }

        binding.detail.ivPokemonDetailBerryDown.setOnClickListener {
            val lm = binding.detail.rvPokemonDetailBerry.layoutManager as LinearLayoutManager
            val position = lm.findLastCompletelyVisibleItemPosition()
            if (position < (berriesAdapter.itemCount - 1)) {
                lm.scrollToPosition(position + 1)
            }
        }

        binding.detail.mbPokemonDetailClose.setOnClickListener {
            goTo(getString(R.string.route_delete_dialog).replace("{name}", vm.name))
        }
        vm.getPokemonDetailLocal()
    }

    private fun setupObserver() {
        binding.lifecycleOwner = this
        binding.vm = vm.also {
            if (it.name.isEmpty()) it.name =
                persistent.getString(EvolveConstant.EVOLVING_KEY, "").toString()
            it.loadingIndicator.launchAndCollectIn(this, Lifecycle.State.STARTED) { l ->
                showFullLoading(l)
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
            it.pokemon.launchAndCollectIn(this, Lifecycle.State.STARTED) { p ->
                notifyPokemonDetail(p)
            }
            it.nextPokemon.launchAndCollectIn(this, Lifecycle.State.STARTED) { p ->
                notifyNextPokemonDetail(p)
            }
            it.onEvolve.launchAndCollectIn(this, Lifecycle.State.STARTED) { n ->
                n?.let {
                    val isMultiple = persistent.getBoolean(EvolveConstant.MULTIPLE_KEY, false)
                    if (!isMultiple) persistent.putString(EvolveConstant.EVOLVING_KEY, n)
                }
                it.onEvolve.value = null
            }
            it.onUpdateParent.launchAndCollectIn(this, Lifecycle.State.STARTED) { n ->
                n?.let {
                    if (!persistent.getBoolean(EvolveConstant.MULTIPLE_KEY, false)) {
                        Handler(Looper.getMainLooper()).postDelayed({
                            activity?.finish()
                            startActivity(requireActivity().intent)
                        }, 1000)
                    } else findNavController().popBackStack()
                }
                it.onUpdateParent.value = null
            }
            it.berries.launchAndCollectIn(this, Lifecycle.State.STARTED) { bs ->
                notifyBerries(bs)
            }
            it.emotion.launchAndCollectIn(this, Lifecycle.State.STARTED) { e ->
                when (e) {
                    "happy" -> {
                        MediaPlayer.create(requireContext(), R.raw.yipee).start()
                        vibrate()
                    }
                    "sad" -> {
                        MediaPlayer.create(requireContext(), R.raw.sad).start()
                        vibrate()
                    }
                    "evolved" -> {
                        MediaPlayer.create(requireContext(), R.raw.evolution).start()
                        vibrate()
                    }
                    "erased" -> {
                        MediaPlayer.create(requireContext(), R.raw.trash).start()
                        vibrate()
                    }
                    else -> return@launchAndCollectIn
                }
                it.emotion.value = null
            }
        }
    }

    @Suppress("Deprecated", "kotlin:S1874")
    private fun vibrate() {
        val vibrator = requireContext().getSystemService(VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= 26) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(
                    150, VibrationEffect.DEFAULT_AMPLITUDE
                )
            )
        } else vibrator.vibrate(150)
    }

    private fun notifyPokemonDetail(pokemon: Pokemon?) {
        pokemon?.let { p ->
            binding.detail.tvPokemonDetailTitle.text =
                p.name?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            p.image?.let { f ->
                binding.detail.ivPokemonDetail.loadImage(f)
            }
            setupTypes(p)
            if (pokemonStatAdapter.items.isEmpty()) {
                p.stats?.takeIf { it.isNotEmpty() }?.let { its ->
                    pokemonStatAdapter.clear()
                    pokemonStatAdapter.addItem {
                        pokemonStatAdapter.items = its
                    }
                }
            }
            p.id?.let { vm.id = it }
            p.types?.let { ts ->
                val arrType = mutableListOf<String>()
                for (t in ts) t.type?.name?.let { arrType.add(it) }
                berriesAdapter.types = arrType
            }
            vm.checkEvolution(p.evolution, p.name.toString())
        }
    }

    private fun notifyNextPokemonDetail(pokemon: Pokemon?) {
        pokemon?.let { p ->
            if (p.weight != null && vm.pokemon.value != null && vm.pokemon.value!!.weight != null && vm.pokemon.value!!.weight!! >= p.weight!!) {
                binding.detail.mbPokemonDetail.apply {
                    isVisible = true
                    text = getString(R.string.pokemon_detail_evolve)
                    setOnClickListener {
                        vm.evolve()
                        isEnabled = false
                        binding.detail.mbPokemonDetailClose.isEnabled = false
                    }
                }
                startShine()
            } else if (berriesAdapter.items.isEmpty()) vm.getBerriesLocal()

            binding.detail.tvPokemonDetailEvolution.text =
                p.name?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            notifyProgress(vm.pokemon.value?.weight)
            binding.detail.clPokemonDetailEvolution.isVisible = true
        }
    }

    @Suppress("SetTextI18n")
    private fun notifyProgress(current: Int?) {
        if (current != null && vm.nextPokemon.value?.weight != null) {
            binding.detail.tvPokemonDetailEvolutionInfo.apply {
                isVisible = true
                text = "($current / ${vm.nextPokemon.value?.weight}) Kg"
            }
            val progress = current.toFloat() / vm.nextPokemon.value?.weight!!.toFloat()
            binding.detail.lpiPokemonDetail.setProgress((progress * 100).roundToInt(), true)
        }
    }

    private fun notifyBerries(berries: MutableList<Berry>?) {
        berries?.takeIf { it.isNotEmpty() }?.let { bs ->
            berriesAdapter.clear()
            berriesAdapter.addItem {
                berriesAdapter.items.addAll(bs)
            }
            binding.detail.rvPokemonDetailBerry.isVisible = true
            binding.detail.ivPokemonDetailBerryUp.isVisible = true
            binding.detail.ivPokemonDetailBerryDown.isVisible = true
        }
    }

    private fun setupTypes(pokemon: Pokemon) {
        pokemon.types?.takeIf { it.isNotEmpty() }?.let { its ->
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
                    text = it.type?.name?.replaceFirstChar {
                        if (it.isLowerCase()) it.titlecase(
                            Locale.getDefault()
                        ) else it.toString()
                    }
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
    }

    @Suppress("kotlin:S1186")
    private fun startShine() {
        val anim = AnimationUtils.loadAnimation(context, R.anim.bottom_top)
        binding.detail.shine.isVisible = true
        binding.detail.shine.startAnimation(anim)
        anim.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(p0: Animation?) {
            }

            override fun onAnimationEnd(p0: Animation?) {
                binding.detail.shine.startAnimation(anim)
            }

            override fun onAnimationRepeat(p0: Animation?) {
            }

        })
    }
}