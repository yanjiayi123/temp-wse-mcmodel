package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class RedefinitionTest {
    @Test
    fun redefinitionTest() {
        TestUtil.transTest("Redefinition.sysml", "redefinitionTest")
    }
}