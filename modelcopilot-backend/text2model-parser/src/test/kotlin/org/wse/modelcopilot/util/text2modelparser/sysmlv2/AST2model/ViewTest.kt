package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.SatisfyRequirementUsage
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewDefinition
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewpointDefinition
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewpointUsage
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.nio.file.Files
import java.nio.file.Paths

class ViewTest {
    @Test
    fun viewDefTest(){
        val resource = javaClass.classLoader.getResource("AST2model/View/viewDef.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        val viewDefinition = namespace!!.ownedRelationship[0].ownedRelatedElement[0]
        assertTrue(viewDefinition is ViewDefinition)
        viewDefinition as ViewDefinition
        assertEquals("'Part Structure View'",viewDefinition.declaredName)
        assertTrue(viewDefinition.ownedElement[0] is SatisfyRequirementUsage)
    }
    @Test
    fun viewpointTest(){
        val resource = javaClass.classLoader.getResource("AST2model/View/viewPointDef.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        val viewpointUsage = namespace!!.ownedRelationship[0].ownedRelatedElement[0]
        assertTrue(viewpointUsage is ViewpointUsage)
        viewpointUsage as ViewpointUsage
        assertEquals("'system structure perspective'",viewpointUsage.declaredName)
    }
}