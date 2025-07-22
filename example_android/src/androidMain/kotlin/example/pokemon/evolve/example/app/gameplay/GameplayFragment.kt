package example.pokemon.evolve.example.app.gameplay

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import example.pokemon.evolve.example.R
import example.pokemon.evolve.example.app.MainActivity
import example.pokemon.evolve.example.databinding.GameplayFragmentBinding
import kotlinx.coroutines.launch
import multi.platform.evolve.shared.app.BaseFragment
import multi.platform.evolve.shared.deleteRealm
import multi.platform.evolve.shared.external.constant.EvolveConstant

class GameplayFragment: BaseFragment<GameplayFragmentBinding>(R.layout.gameplay_fragment) {

    override fun showActionBar() = false
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.mbNewGame.setOnClickListener {
            start(true)
        }
        val evolving = persistent.getString(EvolveConstant.EVOLVING_KEY, "")
        binding.mbContinue.isVisible = !evolving.isNullOrEmpty()
        binding.mbContinue.setOnClickListener {
            start()
        }
    }

    private fun start(clear: Boolean = false) {
        viewLifecycleOwner.lifecycleScope.launch {
            showFullLoading(true)
            if (clear) {
                persistent.remove(EvolveConstant.ONBOARDING_KEY)
                persistent.remove(EvolveConstant.EVOLVING_KEY)
                deleteRealm()
            }
            showFullLoading(false)

            EvolveConstant.IS_STARTED = true
            findNavController().graph.clear()
            findNavController().setGraph((requireActivity() as MainActivity).navGraph())
        }
    }
}