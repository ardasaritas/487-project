package com.example.paper_tracker_project_487.ui.common

import android.app.Dialog
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.data.local.entity.CollectionWithPapers
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// A check box for every collection. A paper can be in several of them.
class AddToCollectionDialog : DialogFragment() {

    private val viewModel: PaperActionsViewModel by activityViewModels()

    private lateinit var checked: BooleanArray

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val args = requireArguments()
        val arxivId = checkNotNull(args.getString(ARG_PAPER))
        val ids = checkNotNull(args.getLongArray(ARG_IDS))
        val names = checkNotNull(args.getStringArray(ARG_NAMES))
        // After a rotation, keep the boxes the user had already changed
        checked = savedInstanceState?.getBooleanArray(ARG_CHECKED)
            ?: checkNotNull(args.getBooleanArray(ARG_CHECKED)).copyOf()

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.add_to_collection)
            .setMultiChoiceItems(arrayOf<CharSequence>(*names), checked) { _, which, isChecked ->
                checked[which] = isChecked
            }
            .setPositiveButton(R.string.save) { _, _ ->
                viewModel.saveCollections(arxivId, ids, checked)
            }
            .setNegativeButton(R.string.cancel, null)
            .create()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBooleanArray(ARG_CHECKED, checked)
    }

    companion object {
        const val TAG = "AddToCollectionDialog"
        private const val ARG_PAPER = "paper"
        private const val ARG_IDS = "ids"
        private const val ARG_NAMES = "names"
        private const val ARG_CHECKED = "checked"

        fun newInstance(arxivId: String, collections: List<CollectionWithPapers>) =
            AddToCollectionDialog().apply {
                arguments = bundleOf(
                    ARG_PAPER to arxivId,
                    ARG_IDS to collections.map { it.collection.id }.toLongArray(),
                    ARG_NAMES to collections.map { it.collection.name }.toTypedArray(),
                    ARG_CHECKED to collections.map { item ->
                        item.papers.any { it.arxivId == arxivId }
                    }.toBooleanArray()
                )
            }
    }
}
