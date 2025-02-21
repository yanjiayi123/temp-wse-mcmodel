package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConcernUsage
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.nio.file.Files
import java.nio.file.Paths

class ConcernTest {
    @Test
    fun concernDefTest(){
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Concern/concernDef.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        val concernUsage = namespace!!.ownedRelationship[0].ownedRelatedElement[0]
        assertTrue(concernUsage is ConcernUsage)
        concernUsage as ConcernUsage
        assertEquals("'system breakdown'", concernUsage.declaredName)
    }
}