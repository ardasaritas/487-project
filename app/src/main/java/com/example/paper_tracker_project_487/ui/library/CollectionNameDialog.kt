package com.example.paper_tracker_project_487.ui.library

import android.app.Dialog
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.databinding.DialogCollectionNameBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Asks for a collection name, both for a new collection and for renaming one.
// A DialogFragment comes back by itself after a rotation.
class CollectionNameDialog : DialogFragment() {

    private val viewModel: LibraryViewModel by activityViewModels()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val binding = DialogCollectionNameBinding.inflate(layoutInflater)
        val id = requireArguments().getLong(ARG_ID)
        val isNew = id == NEW_ID

        // After a rotation the text field restores what was typed, replacing this
        binding.nameInput.setText(requireArguments().getString(ARG_NAME))
        // Put the cursor after the old name, so typing adds to the end
        binding.nameInput.setSelection(binding.nameInput.length())

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (isNew) R.string.new_collection else R.string.rename_collection)
            .setView(binding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = binding.nameInput.text.toString().trim()
                if (name.isNotEmpty()) {
                    if (isNew) viewModel.createCollection(name)
                    else viewModel.renameCollection(id, name)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .create()
    }

    companion object {
        const val TAG = "CollectionNameDialog"
        private const val ARG_ID = "id"
        private const val ARG_NAME = "name"
        private const val NEW_ID = 0L   // Room ids start at 1

        fun newInstance(id: Long = NEW_ID, name: String = "") = CollectionNameDialog().apply {
            arguments = bundleOf(ARG_ID to id, ARG_NAME to name)
        }
    }
}
