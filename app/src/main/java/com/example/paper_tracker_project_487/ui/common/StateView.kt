package com.example.paper_tracker_project_487.ui.common

import androidx.annotation.StringRes
import androidx.core.view.isVisible
import com.example.paper_tracker_project_487.databinding.ViewStateBinding

// Shows view_state.xml with a message. Without onRetry the Retry button is hidden.
fun ViewStateBinding.showMessage(@StringRes message: Int, onRetry: (() -> Unit)? = null) {
    root.isVisible = true
    tvStateMessage.setText(message)
    btnRetry.isVisible = onRetry != null
    btnRetry.setOnClickListener { onRetry?.invoke() }
}

fun ViewStateBinding.hide() {
    root.isVisible = false
}
