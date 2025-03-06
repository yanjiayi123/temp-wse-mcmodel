package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class ExhibitStateUsageTest {
    @Test
    fun exhibitStateUsageTest() {
        val filePath = "exhibitStateUsageTest.svg"
        TestUtil.transTest("ExhibitStateUsage.sysml")
        TestUtil.assert(filePath)
    }
}