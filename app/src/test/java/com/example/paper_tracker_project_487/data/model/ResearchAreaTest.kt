package com.example.paper_tracker_project_487.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

// Runs on the computer (./gradlew test), no emulator needed
class ResearchAreaTest {

    // Every category code that appears in the jsonbin data (tools/papers.json, 83 papers)
    private val datasetCodes = listOf(
        "cond-mat.dis-nn", "cond-mat.mtrl-sci", "cond-mat.stat-mech", "cs.AI", "cs.CE", "cs.CL",
        "cs.CR", "cs.CV", "cs.CY", "cs.DC", "cs.ET", "cs.IR", "cs.LG", "cs.MA", "cs.NE", "cs.NI",
        "cs.PF", "cs.RO", "cs.SD", "cs.SE", "econ.EM", "econ.TH", "eess.SP", "hep-ex", "math-ph",
        "math.DS", "math.PR", "math.ST", "physics.app-ph", "physics.bio-ph", "physics.comp-ph",
        "physics.data-an", "physics.ins-det", "physics.optics", "q-bio.MN", "q-bio.NC", "q-bio.PE",
        "quant-ph", "stat.CO", "stat.ME", "stat.ML"
    )

    @Test
    fun knownCodeMapsToItsArea() {
        assertEquals(ResearchArea.VISION, ResearchArea.fromCode("cs.CV"))
        assertEquals(ResearchGroup.COMPUTER_SCIENCE, ResearchArea.fromCode("cs.CV").group)
        assertEquals(ResearchGroup.BIOLOGY, ResearchArea.fromCode("q-bio.NC").group)
    }

    @Test
    fun unknownCodeIsOther() {
        assertEquals(ResearchArea.OTHER, ResearchArea.fromCode("astro-ph.GA"))
        assertEquals(ResearchArea.OTHER, ResearchArea.fromCode(""))
    }

    @Test
    fun everyDatasetCodeHasAReadableArea() {
        for (code in datasetCodes) {
            assertNotEquals("No research area for $code", ResearchArea.OTHER, ResearchArea.fromCode(code))
        }
    }
}
