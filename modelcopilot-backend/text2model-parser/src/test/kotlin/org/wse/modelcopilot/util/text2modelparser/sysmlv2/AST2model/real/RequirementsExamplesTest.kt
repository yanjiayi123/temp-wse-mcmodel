package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model.real

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class RequirementsExamplesTest {
    @Test
    fun requirementsExamplesTest() {
        val results = TestUtil.parseSysmlProject("SysMLv2/AST2model/real/Requirements Examples")
        assertEquals(3, results.size)
        results.forEach {
            assertNotNull(it)
        }
    }
}