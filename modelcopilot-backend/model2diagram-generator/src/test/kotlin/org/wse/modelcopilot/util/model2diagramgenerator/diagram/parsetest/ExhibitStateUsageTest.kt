package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class ExhibitStateUsageTest {
    @Test
    fun exhibitStateUsageTest() {
        val filePath = "exhibitStateUsageTest.svg"
        TestUtil.transTest("/State/exhibitStateUsage.sysml", "exhibitStateUsageTest")
        TestUtil.verifyFileExists(filePath)
    }
}