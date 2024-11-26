package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserParser

class ReferenceTest {
    @Test
    fun referenceTest() {
        val parser = TestUtil.getParser("reference/reference.sysml")

        val refNode = parser!!.referenceUsage()
        assertEquals("readonly", refNode.refPrefix().text)
        assertEquals("ref", refNode.referenceUsageKeyword().text)
        assertEquals("trailerCoupler:TrailerCoupler", refNode.usage().usageDeclaration().text)
        assertEquals("=trailerHitch.trailerCoupler", refNode.usage().usageCompletion().valuePart().text)
    }
}