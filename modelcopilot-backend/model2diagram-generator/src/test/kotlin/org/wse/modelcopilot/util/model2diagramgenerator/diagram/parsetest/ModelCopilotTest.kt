package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class ModelCopilotTest {
    @Test
    fun modelCopilotTest() {
        val testResult = TestUtil.transTest("ModelCopilotTest.sysml", "MC")
        assert(testResult.size == 1) { "Expected 1 diagram, but got ${testResult.size}" }
    }
}