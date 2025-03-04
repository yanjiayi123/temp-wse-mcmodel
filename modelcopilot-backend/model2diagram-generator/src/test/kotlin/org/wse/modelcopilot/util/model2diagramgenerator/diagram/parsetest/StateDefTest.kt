package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil
import org.junit.jupiter.api.Assertions.assertEquals

class StateDefTest {
    @Test
    fun stateDefTest() {
        val filePath = "stateDefTest.svg"
        val packageDiagram = TestUtil.transTest("StateDefTest.sysml", filePath)
        TestUtil.assert(filePath)
        if (packageDiagram != null) {
            packageDiagram.getInnerDiagram()?.elements?.let { assertEquals(it.size, 3) }
        }
    }
}