package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConstraintDefinition
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.nio.file.Files
import java.nio.file.Paths

class ConstraintTest {
    @Test
    fun constraintDefTest(){
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Constraint/constraintDef.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        val constraintDefinition = namespace!!.ownedRelationship[0].ownedRelatedElement[0]
        assertTrue(constraintDefinition is ConstraintDefinition)
        constraintDefinition as ConstraintDefinition
        assertEquals("MassAnalysis",constraintDefinition.declaredName)
    }
}