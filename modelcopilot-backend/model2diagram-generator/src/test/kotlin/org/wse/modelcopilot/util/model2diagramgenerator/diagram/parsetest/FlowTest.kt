package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class FlowTest {
    @Test
    fun flowTest(){
        TestUtil.transTest("FlowTest.sysml", "FlowTest")
    }
}