package multi.platform.evolve.shared.app.choosedialog

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.navigation.fragment.findNavController
import multi.platform.core.shared.external.utilities.Persistent
import multi.platform.evolve.shared.R
import multi.platform.evolve.shared.app.BaseDialogFragment
import multi.platform.evolve.shared.databinding.ChooseDialogFragmentBinding
import multi.platform.evolve.shared.external.constant.EvolveConstant
import org.koin.core.component.inject

class ChooseDialogFragment : BaseDialogFragment<ChooseDialogFragmentBinding>(R.layout.choose_dialog_fragment) {
    private val persistent: Persistent by inject()

    override fun isCancelable() = false
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.mbChooseDialogMultiple.setOnClickListener {
            persistent.remove(EvolveConstant.EVOLVING_KEY)
            persistent.putBoolean(EvolveConstant.MULTIPLE_KEY, true)
            setFragmentResult(EvolveConstant.TYPE_KEY, bundleOf(EvolveConstant.TYPE_KEY to true))
            findNavController().navigateUp()
        }
        binding.mbChooseDialogSingle.setOnClickListener {
            persistent.remove(EvolveConstant.MULTIPLE_KEY)
            setFragmentResult(EvolveConstant.TYPE_KEY, bundleOf(EvolveConstant.TYPE_KEY to true))
            findNavController().navigateUp()
        }
    }
}