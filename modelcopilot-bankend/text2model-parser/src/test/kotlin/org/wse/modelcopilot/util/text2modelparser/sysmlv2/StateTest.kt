package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class StateTest {
    @Test
    fun stateDefTest(){
        val parser = TestUtil.getParser("state/stateDef.sysml")

        val root = parser!!.rootNamespace()
        val stateDefNode = root.packageBodyElement(0).packageMember().definitionElement().stateDefinition()
        assertEquals("testState", stateDefNode.definitionDeclaration().identification().text)

    }

}