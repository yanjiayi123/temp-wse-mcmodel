package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class ConcernsTest {
    @Test
    fun concernsDefTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/concerns/concernsDef.sysml")

        val concernsDefNode = parser!!.concernDefinition()
        assertEquals("concern", concernsDefNode.concernDefKeyword().CONCERN().text)
        assert(concernsDefNode.requirementBody().requirementBodyItem().size == 2)
    }

    @Test
    fun concernsUsageTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/concerns/concernsUsage.sysml")
        val concernsUsageNode = parser!!.concernUsage()

        assertEquals("concern", concernsUsageNode.concernUsageKeyword().text)
        assertEquals("vs:VehicleSafety", concernsUsageNode.constraintUsageDeclaration().text)
    }
}