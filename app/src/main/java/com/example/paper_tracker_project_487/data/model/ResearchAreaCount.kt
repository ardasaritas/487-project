package com.example.paper_tracker_project_487.data.model

// One chip on Discover: a research area, the arXiv codes that belong to it and how many papers it has.
// "Other" can hold several unknown codes, which is why codes is a list.
data class ResearchAreaCount(
    val area: ResearchArea,
    val codes: List<String>,
    val paperCount: Int
)
