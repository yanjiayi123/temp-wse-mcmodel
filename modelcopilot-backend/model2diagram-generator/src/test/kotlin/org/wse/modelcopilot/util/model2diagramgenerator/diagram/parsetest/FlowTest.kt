package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class FlowTest {
    @Test
    fun flowTest(){
        val testResult = TestUtil.transTest("FlowTest.sysml", "FlowTest")
        assert(testResult.size == 1) { "Expected 1 diagram, but got ${testResult.size}" }
    }
}