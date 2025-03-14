package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model.real

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class V1SpecExamplesTest {
    @Test
    fun wheelHubAssemblyTest() {
        val results = TestUtil.parseSysmlProject("SysMLv2/AST2model/real/v1 Spec Examples/8.4.1 Wheel Hub Assembly")
        assertEquals(2, results.size)
        results.forEach {
            assertNotNull(it)
        }
    }

    @Test
    fun constrainingDecompositionTest() {
        val results = TestUtil.parseSysmlProject("SysMLv2/AST2model/real/v1 Spec Examples/8.4.5 Constraining Decomposition")
        assertEquals(2, results.size)
        results.forEach {
            assertNotNull(it)
        }
    }

    @Test
    fun dynamicsTest() {
        val results = TestUtil.parseSysmlProject("SysMLv2/AST2model/real/v1 Spec Examples/D.4.7.8 Dynamics")
        assertEquals(1, results.size)
        results.forEach {
            assertNotNull(it)
        }
    }
}