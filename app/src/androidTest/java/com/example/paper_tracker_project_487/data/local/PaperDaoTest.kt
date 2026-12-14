package com.example.paper_tracker_project_487.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.paper_tracker_project_487.data.local.entity.PaperMetadata
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PaperDaoTest {

    private lateinit var database: AppDatabase

    private val paper = PaperMetadata(
        arxivId = "1", title = "Old title", authors = listOf("A", "B"), abstract = "",
        publishedDate = 0, primaryCategory = "cs.LG", categories = listOf("cs.LG"),
        pdfUrl = "", absUrl = ""
    )

    // An in-memory database is thrown away after each test
    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun upsertAll_updatesMetadata_andKeepsUserFields() {
        runBlocking {
            val dao = database.paperDao()
            dao.upsertAll(listOf(paper))
            dao.setBookmarked("1", true, 100L)
            dao.setRead("1", true)
            dao.setLocalPath("1", "/files/1.pdf")

            dao.upsertAll(listOf(paper.copy(title = "New title")))

            val saved = checkNotNull(dao.getById("1").first())
            assertEquals("New title", saved.title)
            assertEquals(listOf("A", "B"), saved.authors)
            assertEquals(true, saved.isBookmarked)
            assertEquals(100L, saved.bookmarkedAt)
            assertEquals(true, saved.isRead)
            assertEquals("/files/1.pdf", saved.localPdfPath)
        }
    }
}
