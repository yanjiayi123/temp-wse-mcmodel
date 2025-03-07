package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.InterfaceDefinition
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.InterfaceUsage
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.nio.file.Files
import java.nio.file.Paths

class InterfaceTest {
    @Test
    fun interfaceDefTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Interface/interfaceDef.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        val interfaceDefinition = namespace!!.ownedRelationship[2].ownedRelatedElement[0] as InterfaceDefinition
        val interfaceUsage = namespace.ownedRelationship[3].ownedRelatedElement[0] as InterfaceUsage
        assertEquals("FuelingInterface", interfaceDefinition.declaredName)
        assertEquals("fuelLine", interfaceUsage.declaredName)
    }
}