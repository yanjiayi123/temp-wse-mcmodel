package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class ModelCopilotTest {
    @Test
    fun modelCopilotTest() {
        TestUtil.transTest("ModelCopilotTest.sysml", "MC")
    }
}