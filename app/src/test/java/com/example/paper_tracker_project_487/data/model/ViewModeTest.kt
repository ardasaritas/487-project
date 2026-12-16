package com.example.paper_tracker_project_487.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ViewModeTest {

    @Test
    fun toggled_switchesBetweenListAndGrid() {
        assertEquals(ViewMode.GRID, ViewMode.LIST.toggled())
        assertEquals(ViewMode.LIST, ViewMode.GRID.toggled())
    }

    @Test
    fun fromName_readsSavedValues() {
        assertEquals(ViewMode.LIST, ViewMode.fromName("LIST"))
        assertEquals(ViewMode.GRID, ViewMode.fromName("GRID"))
    }

    @Test
    fun fromName_fallsBackToListForMissingOrUnknownValues() {
        // First start: nothing saved yet
        assertEquals(ViewMode.LIST, ViewMode.fromName(null))
        // An old or broken value must not crash the app
        assertEquals(ViewMode.LIST, ViewMode.fromName("STAGGERED"))
    }
}
