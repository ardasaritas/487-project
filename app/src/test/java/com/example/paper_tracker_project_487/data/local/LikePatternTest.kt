package com.example.paper_tracker_project_487.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class LikePatternTest {

    @Test
    fun word_canBeAnywhereInTheText() {
        assertEquals("%vision%", likePattern("vision"))
    }

    @Test
    fun emptyText_matchesEverything() {
        assertEquals("%%", likePattern(""))
    }

    @Test
    fun specialCharacters_areEscaped() {
        assertEquals("%100!% a!_b !!%", likePattern("100% a_b !"))
    }
}
