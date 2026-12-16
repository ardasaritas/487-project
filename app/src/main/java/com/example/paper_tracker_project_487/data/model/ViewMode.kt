package com.example.paper_tracker_project_487.data.model

// How paper lists are shown: one card per row, or cards in columns (FR-08)
enum class ViewMode {
    LIST,
    GRID;

    // The other mode, for the toolbar toggle
    fun toggled(): ViewMode = if (this == LIST) GRID else LIST

    companion object {
        // Reads a saved name back. Unknown or missing values fall back to the list.
        fun fromName(name: String?): ViewMode = entries.firstOrNull { it.name == name } ?: LIST
    }
}
