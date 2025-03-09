package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class SubsettingTest {
    @Test
    fun subsettingTest() {
        TestUtil.transTest("Subsetting.sysml", "subsettingTest")
    }
}