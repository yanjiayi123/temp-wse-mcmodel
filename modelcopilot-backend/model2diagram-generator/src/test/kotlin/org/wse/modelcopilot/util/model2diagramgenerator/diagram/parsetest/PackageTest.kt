package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class PackageTest {
    @Test
    fun packageTest() {
        val filePathA = "packageTesta.svg"
        val filePathB = "packageTestb.svg"
        TestUtil.transTest("package.sysml", "packageTest")
        TestUtil.verifyFileExists(filePathA)
        TestUtil.verifyFileExists(filePathB)
    }
}