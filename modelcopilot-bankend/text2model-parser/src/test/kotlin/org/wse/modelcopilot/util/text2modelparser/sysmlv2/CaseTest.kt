package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CaseTest {
    @Test
    fun caseDefTest() {
        val parser = TestUtil.getParser("case/caseDef.sysml")

        val caseDefNode = parser!!.caseDefinition()
        assertEquals("test", caseDefNode.definitionDeclaration().identification().text)
    }

    @Test
    fun analysisCaseDefTest() {
        val parser = TestUtil.getParser("case/analysisCaseDef.sysml")
        val analysisCaseDefNode = parser!!.analysisCaseDefinition()
        assertEquals("test", analysisCaseDefNode.definitionDeclaration().identification().text)
    }
}