package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.nio.file.Files
import java.nio.file.Paths
import org.junit.jupiter.api.Assertions.assertEquals

class CaseTest {
    @Test
    fun caseDefinitionTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Case/caseDefinition.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        val caseDefinition = namespace!!.ownedRelationship[0].ownedRelatedElement[0]
        assertEquals("FaultRecovery", caseDefinition.declaredName)
    }
}