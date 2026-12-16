package com.example.paper_tracker_project_487.data.remote.dto

import com.google.gson.annotations.SerializedName

// The whole JSON file: { "updatedAt": "...", "papers": [ ... ] }
// Like Parent.kt in the WEEK13 example: an object that holds a list of objects.
data class PapersResponse(
    @SerializedName("updatedAt") val updatedAt: String?,
    @SerializedName("papers") val papers: List<PaperDto>?
)
