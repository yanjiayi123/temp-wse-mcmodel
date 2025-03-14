package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model.real

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class StateSpaceRepresentationExamplesTest {
    @Test
    fun stateSpaceRepresentationExamplesTest() {
        val results = TestUtil.parseSysmlProject("SysMLv2/AST2model/real/State Space Representation Examples")
        assertEquals(2, results.size)
        results.forEach {
            assertNotNull(it)
        }
    }
}