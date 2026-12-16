package com.example.paper_tracker_project_487.data.local.entity

// Result of the GROUP BY query in PaperDao: not a table, just the two selected columns.
// The property names must match the column names in the SELECT.
data class CategoryCount(
    val primaryCategory: String,
    val paperCount: Int
)
