package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Comment
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Documentation
import org.wse.modelcopilot.metamodel.generated.kerml.elements.TextualRepresentation
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import java.nio.file.Files
import java.nio.file.Paths

class AnnotationTest {
    @Test
    fun commentTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Annotation/comment.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val comment = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as Comment
        assertEquals("/* Comment about something */", comment.body)
    }

    @Test
    fun documentationTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Annotation/documentation.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val doc = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as Documentation
        assertEquals("/* Documentation Comment */", doc.body)
    }

    @Test
    fun languageTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Annotation/language.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val textualRepresentation = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as TextualRepresentation
        assertEquals("\"alf\"", textualRepresentation.language)
    }
}