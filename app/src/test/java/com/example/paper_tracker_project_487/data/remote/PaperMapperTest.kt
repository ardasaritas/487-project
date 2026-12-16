package com.example.paper_tracker_project_487.data.remote

import com.example.paper_tracker_project_487.data.remote.dto.PaperDto
import com.example.paper_tracker_project_487.data.remote.dto.PapersResponse
import com.example.paper_tracker_project_487.data.remote.dto.toMetadata
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Runs on the computer (./gradlew test), no emulator needed
class PaperMapperTest {

    private val json = """
        { "updatedAt": "2026-12-16T10:00:00Z",
          "papers": [
            { "id": "2412.01234", "title": "A paper", "authors": ["A. Author"],
              "abstract": "Text", "published": "2026-12-10", "primaryCategory": "cs.LG",
              "categories": ["cs.LG", "stat.ML"],
              "pdfUrl": "https://arxiv.org/pdf/2412.01234",
              "absUrl": "https://arxiv.org/abs/2412.01234" },
            { "id": "2412.09999", "title": "No date or links", "categories": ["cs.CV"] },
            { "title": "No id" }
          ] }
    """.trimIndent()

    @Test
    fun gsonParsesTheJsonAndMapperSkipsBrokenPapers() {
        // The same converter Retrofit uses
        val response = Gson().fromJson(json, PapersResponse::class.java)
        val papers = response.papers.orEmpty().mapNotNull { it.toMetadata() }

        assertEquals(2, papers.size)
        val first = papers[0]
        assertEquals("2412.01234", first.arxivId)
        assertEquals(listOf("cs.LG", "stat.ML"), first.categories)
        assertEquals(1796860800000L, first.publishedDate)   // 2026-12-10 00:00 UTC
    }

    @Test
    fun missingFieldsGetDefaults() {
        val paper = PaperDto("2412.09999", "Title", null, null, null, null, listOf("cs.CV"), null, null)
            .toMetadata()

        assertEquals("cs.CV", paper?.primaryCategory)
        assertEquals("https://arxiv.org/pdf/2412.09999", paper?.pdfUrl)
        assertEquals(0L, paper?.publishedDate)
        assertEquals(emptyList<String>(), paper?.authors)
    }

    @Test
    fun paperWithoutIdIsSkipped() {
        assertNull(PaperDto(null, "Title", null, null, null, null, null, null, null).toMetadata())
    }
}
