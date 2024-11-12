package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.EnumeratedValueContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.EnumerationUsageMemberContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.UsageContext

class ConnectionTest {
    @Test
    fun connectionDefTest() {
        val parser = TestUtil.getParser("connection/connectionDef.txt")

        val connectionDefNode = parser!!.connectionDefinition()
        assertEquals("myConnection{}", connectionDefNode.definition().text)
    }

    @Test
    fun connectionUsageTest() {
        val parser = TestUtil.getParser("connection/connectionUsage.txt")

        val connectionUsageNode = parser!!.connectionUsage()
        assertEquals("{}", connectionUsageNode.usageBody().text)
    }
}