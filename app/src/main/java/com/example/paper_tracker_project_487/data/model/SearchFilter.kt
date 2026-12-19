package com.example.paper_tracker_project_487.data.model

// Everything the user chose to narrow the Discover list. The default values mean "show all".
data class SearchFilter(
    val text: String = "",
    val area: ResearchArea? = null,
    val dates: DateRange? = null
)
