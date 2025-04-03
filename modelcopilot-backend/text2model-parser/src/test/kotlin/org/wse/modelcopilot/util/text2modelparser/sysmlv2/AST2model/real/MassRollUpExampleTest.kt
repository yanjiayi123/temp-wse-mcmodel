package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model.real

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class MassRollUpExampleTest {
    @Test
    fun massRollUpExampleTest() {
        val results = TestUtil.parseSysmlProject("SysMLv2/AST2model/real/Mass Roll-up Example")
        assertEquals(3, results.size)
        results.forEach {
            assertNotNull(it)
        }
    }
}