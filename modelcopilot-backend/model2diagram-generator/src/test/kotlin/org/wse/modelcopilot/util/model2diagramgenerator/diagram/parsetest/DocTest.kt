package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class DocTest {
    @Test
    fun docTest(){
        TestUtil.transTest("doc.sysml", "docTest")
    }
}