package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class PartTest {
    @Test
    fun partDefTest() {
        val parser = TestUtil.getParser("part/partDef.sysml")

        val partNode = parser!!.partDefinition()
        assertEquals("testPart", partNode.definition().definitionDeclaration().identification().text)
    }
}