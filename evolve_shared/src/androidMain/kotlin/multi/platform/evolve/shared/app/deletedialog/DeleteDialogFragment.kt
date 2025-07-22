package multi.platform.evolve.shared.app.deletedialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.navigation.fragment.findNavController
import multi.platform.core.shared.app.common.CoreDialogFragment
import multi.platform.core.shared.external.utilities.Persistent
import multi.platform.evolve.shared.R
import multi.platform.evolve.shared.app.BaseDialogFragment
import multi.platform.evolve.shared.databinding.DeleteDialogFragmentBinding
import multi.platform.evolve.shared.external.constant.EvolveConstant
import org.koin.core.component.inject

class DeleteDialogFragment : BaseDialogFragment<DeleteDialogFragmentBinding>(R.layout.delete_dialog_fragment) {
    private val persistent: Persistent by inject()

    override fun isCancelable() = false
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.mbDeleteDialog.setOnClickListener {
            EvolveConstant.IS_STARTED = false
            persistent.remove(EvolveConstant.EVOLVING_KEY)
            setFragmentResult(EvolveConstant.DELETED_KEY, bundleOf(EvolveConstant.DELETED_KEY to true))
            findNavController().navigateUp()
        }
        binding.mbDeleteDialogCancel.setOnClickListener {
            findNavController().navigateUp()
        }
    }
}