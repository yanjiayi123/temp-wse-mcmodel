package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class StateDefTest {
    @Test
    fun stateDefTest() {
        val filePath = "stateDefTest.svg"
        TestUtil.transTest("StateDefTest.sysml", "stateDefTest")
        TestUtil.verifyFileExists(filePath)
    }
}