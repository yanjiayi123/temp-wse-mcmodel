package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class RedefinitionTest {
    @Test
    fun redefinitionTest() {
        val testResult = TestUtil.transTest("Redefinition.sysml", "redefinitionTest")
        assert(testResult.size == 1) { "Expected 1 diagram, but got ${testResult.size}" }
    }
}