package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class SimplePartTest {
    @Test
    fun simplePartTest(){
        val filePath = "simplePartTestModelCopilot.svg"
        TestUtil.transTest("SimplePartTest.sysml", "simplePartTest")
        TestUtil.verifyFileExists(filePath)
    }
}