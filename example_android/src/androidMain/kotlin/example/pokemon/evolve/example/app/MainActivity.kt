package example.pokemon.evolve.example.app

import example.pokemon.evolve.example.R
import multi.platform.core.shared.external.utilities.Persistent
import multi.platform.evolve.shared.app.BaseActivity
import multi.platform.evolve.shared.external.constant.EvolveConstant
import org.koin.core.component.inject
import multi.platform.evolve.shared.R as eR

class MainActivity : BaseActivity() {
    private val persistent: Persistent by inject()

    override fun appVersion() = getString(R.string.app_version)
    override fun navGraph(): Int {
        val evolving = persistent.getString(EvolveConstant.EVOLVING_KEY, "")
        val onBoarding = persistent.getBoolean(EvolveConstant.ONBOARDING_KEY, false)
        return when {
            !EvolveConstant.IS_STARTED -> R.navigation.example_nav_graph
            !onBoarding -> eR.navigation.onboarding_nav_graph
            !evolving.isNullOrEmpty() && EvolveConstant.IS_STARTED -> eR.navigation.detail_nav_graph
            else -> eR.navigation.evolve_nav_graph
        }
    }

    override fun topLevelDestinations(): Set<Int> {
        val list = HashSet<Int>()
        list.add(eR.id.exploreFragment)
        list.add(eR.id.collectionsFragment)
        return list
    }
}