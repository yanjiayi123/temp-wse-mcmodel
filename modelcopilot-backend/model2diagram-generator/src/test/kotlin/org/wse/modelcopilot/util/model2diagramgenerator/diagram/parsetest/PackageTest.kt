package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class PackageTest {
    @Test
    fun packageTest() {
        val filePath = "packageTest.svg"
        TestUtil.transTest("package.sysml")
        TestUtil.assert(filePath)
    }
}