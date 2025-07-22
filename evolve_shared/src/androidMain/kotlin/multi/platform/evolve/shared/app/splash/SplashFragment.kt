package multi.platform.evolve.shared.app.splash

import android.os.Bundle
import android.view.View
import com.bumptech.glide.Glide
import multi.platform.core.shared.external.extensions.loadImage
import multi.platform.evolve.shared.R
import multi.platform.evolve.shared.app.BaseFragment
import multi.platform.evolve.shared.databinding.SplashFragmentBinding

class SplashFragment : BaseFragment<SplashFragmentBinding>(R.layout.splash_fragment) {
    override fun showActionBar() = false
    override fun isFullScreen() = true

    @Suppress("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.ivSplash.loadImage(R.drawable.pokeball)
    }
}