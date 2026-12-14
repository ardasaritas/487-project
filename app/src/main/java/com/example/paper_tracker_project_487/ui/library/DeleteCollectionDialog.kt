package com.example.paper_tracker_project_487.ui.library

import android.app.Dialog
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.example.paper_tracker_project_487.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Asks before a collection is deleted
class DeleteCollectionDialog : DialogFragment() {

    private val viewModel: LibraryViewModel by activityViewModels()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val id = requireArguments().getLong(ARG_ID)
        val name = requireArguments().getString(ARG_NAME)

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.delete_collection_title, name))
            .setMessage(R.string.delete_collection_message)
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.deleteCollection(id) }
            .setNegativeButton(R.string.cancel, null)
            .create()
    }

    companion object {
        const val TAG = "DeleteCollectionDialog"
        private const val ARG_ID = "id"
        private const val ARG_NAME = "name"

        fun newInstance(id: Long, name: String) = DeleteCollectionDialog().apply {
            arguments = bundleOf(ARG_ID to id, ARG_NAME to name)
        }
    }
}
