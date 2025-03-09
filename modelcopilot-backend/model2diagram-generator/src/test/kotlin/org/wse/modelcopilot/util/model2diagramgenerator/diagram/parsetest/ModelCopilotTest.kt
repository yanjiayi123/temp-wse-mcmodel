package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class ModelCopilotTest {
    @Test
    fun modelCopilotTest() {
        val filePath = "modelCopilotTest.svg"
        TestUtil.transTest("ModelCopilotTest.sysml", "modelCopilotTest")
    }
}