package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PortDefinition
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.StateDefinition
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.nio.file.Files
import java.nio.file.Paths

class PortTest {
    @Test
    fun portDefTest(){
        val resource = javaClass.classLoader.getResource("AST2model/Port/portDef.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        val portDefinition = namespace!!.ownedRelationship[0].ownedRelatedElement[0]
        assertTrue(portDefinition is PortDefinition)
        portDefinition as PortDefinition
        assertEquals("FuelOutPort", portDefinition.declaredName)

    }
    @Test
    fun conjugatingPortTest(){
        val resource = javaClass.classLoader.getResource("AST2model/Port/conjugationPort.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
    }
}