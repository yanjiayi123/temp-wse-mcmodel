package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil


class ViewTest {
    @Test
    fun viewDefTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/view/viewDef.sysml")

        val viewNode = parser!!.viewDefinition()
        assertEquals("abstract",viewNode.occurrenceDefinitionPrefix().text)
        assertEquals("viewTest", viewNode.definitionDeclaration().identification().text)
    }

    @Test
    fun viewUsageTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/view/viewUsage.sysml")

        val viewUsageNode = parser!!.viewUsage()
        assertEquals("", viewUsageNode.occurrenceUsagePrefix().text)
        assertEquals("view", viewUsageNode.viewUsageKeyword().text)
        assertEquals("test:Test" , viewUsageNode.children[2].text)
        assertEquals("{}",viewUsageNode.viewBody().text)
    }

    @Test
    fun viewPointDefTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/view/viewPointDef.sysml")

        val viewPointNode = parser!!.viewpointDefinition()
        assertEquals("viewPointTest", viewPointNode.definitionDeclaration().identification().text)
    }

    @Test
    fun viewPointUsageTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/view/viewPointUsage.sysml")

        val viewPointUsageNode = parser!!.viewpointUsage()
        assertEquals("", viewPointUsageNode.occurrenceUsagePrefix().text)
        assertEquals("viewpoint", viewPointUsageNode.viewpointUsageKeyword().text)
        assertEquals("test:Test" , viewPointUsageNode.constraintUsageDeclaration().text)
        assertEquals("{}",viewPointUsageNode.requirementBody().text)
    }
}