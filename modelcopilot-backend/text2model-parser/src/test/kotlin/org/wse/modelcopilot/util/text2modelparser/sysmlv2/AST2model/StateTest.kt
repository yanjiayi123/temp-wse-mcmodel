package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.StateDefinition
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.nio.file.Files
import java.nio.file.Paths

class StateTest {
    @Test
    fun stateDefTest(){
        val resource = javaClass.classLoader.getResource("AST2model/State/stateDef.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        assertEquals(2, namespace!!.ownedRelationship.size)
        val stateDefinition = namespace.ownedRelationship[0].relatedElement[0]
        assertTrue(stateDefinition is StateDefinition)
        stateDefinition as StateDefinition
        assertEquals("Exercising", stateDefinition.declaredName)
        assertEquals(true, stateDefinition.isParallel)
    }
}