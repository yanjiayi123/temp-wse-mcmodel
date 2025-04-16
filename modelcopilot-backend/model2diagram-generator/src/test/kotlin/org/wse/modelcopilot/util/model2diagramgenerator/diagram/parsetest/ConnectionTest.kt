package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class ConnectionTest {
    @Test
    fun connectionTest(){
        val testResult = TestUtil.transTest("ConnectionTest.sysml", "ConnectionTest")
        assert(testResult.size == 1) { "Expected 1 diagram, but got ${testResult.size}" }
    }
}