package com.example.paper_tracker_project_487.data.remote.dto

import com.google.gson.annotations.SerializedName

// One paper exactly as it looks in the JSON. Gson fills these fields by their @SerializedName.
// Every field is nullable: Gson does not check Kotlin's null safety, so a missing key
// would otherwise put a null into a non-null field and crash later.
data class PaperDto(
    @SerializedName("id") val id: String?,
    @SerializedName("title") val title: String?,
    @SerializedName("authors") val authors: List<String>?,
    @SerializedName("abstract") val abstract: String?,
    @SerializedName("published") val published: String?,        // "2026-12-10"
    @SerializedName("primaryCategory") val primaryCategory: String?,
    @SerializedName("categories") val categories: List<String>?,
    @SerializedName("pdfUrl") val pdfUrl: String?,
    @SerializedName("absUrl") val absUrl: String?
)
