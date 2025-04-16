package org.wse.modelcopilot.util.model2diagramgenerator.diagram

import org.junit.Assert.assertEquals
import org.junit.Test

class ApiTest {
    @Test
    fun apiTest(){
        val result = TestUtil.apiTest("package.sysml")
        assertEquals(result!!.size, 2)
    }
}