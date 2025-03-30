package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class ConnectionTest {
    @Test
    fun connectionTest(){
        TestUtil.transTest("ConnectionTest.sysml", "ConnectionTest")
    }
}