package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class ExhibitStateUsageTest {
    @Test
    fun exhibitStateUsageTest() {
        val testResult = TestUtil.transTest("/State/exhibitStateUsage.sysml", "exhibitStateUsageTest")
        assert(testResult.size == 1) { "Expected 1 diagram, but got ${testResult.size}" }
    }
}