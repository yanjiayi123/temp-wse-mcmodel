package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class ReferenceTest {
    @Test
    fun referenceTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/reference/reference.sysml")

        val refNode = parser!!.referenceUsage()
        assertEquals("readonly", refNode.refPrefix().text)
        assertEquals("ref", refNode.referenceUsageKeyword().text)
        assertEquals("trailerCoupler:TrailerCoupler", refNode.usage().usageDeclaration().text)
        assertEquals("=trailerHitch.trailerCoupler", refNode.usage().usageCompletion().valuePart().text)
    }
}