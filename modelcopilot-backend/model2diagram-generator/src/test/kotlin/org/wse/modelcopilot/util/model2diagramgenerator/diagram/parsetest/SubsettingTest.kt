package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class SubsettingTest {
    @Test
    fun subsettingTest() {
        val testResult = TestUtil.transTest("Subsetting.sysml", "subsettingTest")
        assert(testResult.size == 1) { "Expected 1 diagram, but got ${testResult.size}" }
    }
}