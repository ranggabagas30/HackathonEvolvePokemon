package multi.platform.evolve.shared.app.onboarding

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import multi.platform.core.shared.app.common.CoreViewModel

class OnBoardingViewModel : CoreViewModel() {

    val onNext = MutableStateFlow(false)
    val hasChosen = MutableStateFlow(false)

    fun next() {
        onNext.value = true
    }

    fun choose() {
        scope.launch {
            loadingIndicator.value = true
            delay(1000)
            loadingIndicator.value = false
            hasChosen.value = true
        }
    }
}