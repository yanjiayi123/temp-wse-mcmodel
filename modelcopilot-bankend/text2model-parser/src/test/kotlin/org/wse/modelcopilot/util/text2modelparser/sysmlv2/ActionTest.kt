package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ActionTest {
    @Test
    fun actionDefTest(){
        val parser = TestUtil.getParser("action/actionDef.sysml")

        val root = parser!!.rootNamespace()
        val actionDefNode = root.packageBodyElement(0).packageMember().definitionElement().actionDefinition()
        assertEquals("testAction", actionDefNode.definitionDeclaration().identification().text)
    }
}