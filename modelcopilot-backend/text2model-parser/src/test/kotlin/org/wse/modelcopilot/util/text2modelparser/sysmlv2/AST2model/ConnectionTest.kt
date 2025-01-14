package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.jetbrains.kotlin.protobuf.Message
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.nio.file.Files
import java.nio.file.Paths
import java.sql.Connection

class ConnectionTest {
    @Test
    fun bindingTest() {
        val resource = javaClass.classLoader.getResource("AST2model/Connection/binding.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        val bindingConnectorAsUsage = namespace!!.ownedRelationship[0].relatedElement[0] as BindingConnectorAsUsage
        assertEquals("bindingTest", bindingConnectorAsUsage.declaredName)
    }

    @Test
    fun successionTest() {
        val resource = javaClass.classLoader.getResource("AST2model/Connection/succession.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        val successionAsUsage = namespace!!.ownedRelationship[0].relatedElement[0] as SuccessionAsUsage
        assertEquals("successionTest", successionAsUsage.declaredName)
    }

    @Test
    fun connectionDefTest() {
        val resource = javaClass.classLoader.getResource("AST2model/Connection/connectionDef.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        val connectionDefinition = namespace!!.ownedRelationship[0].relatedElement[0] as ConnectionDefinition
        assertEquals("myConnection", connectionDefinition.declaredName)
    }

    @Test
    fun connectionUsageTest() {
        val resource = javaClass.classLoader.getResource("AST2model/Connection/connectionUsage.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        val connectionUsage = namespace!!.ownedRelationship[0].relatedElement[0] as ConnectionUsage
        assertEquals("testConnection", connectionUsage.declaredName)
    }

    @Test
    fun messageTest() {
        val resource = javaClass.classLoader.getResource("AST2model/Connection/message.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        val message = namespace!!.ownedRelationship[0].relatedElement[0] as FlowConnectionUsage
        assertEquals("testMessage", message.declaredName)
    }
}