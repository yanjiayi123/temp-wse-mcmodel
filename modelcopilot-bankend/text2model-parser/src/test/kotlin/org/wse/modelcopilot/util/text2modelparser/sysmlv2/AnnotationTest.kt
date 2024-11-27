package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AnnotationTest {
    @Test
    fun languageTest() {
        val parser = TestUtil.getParser("annotation/language.sysml")

        val textualRepresentationNode = parser!!.textualRepresentation()
        assertEquals("language", textualRepresentationNode.LANGUAGE().text)
        assertEquals("\"alf\"", textualRepresentationNode.language.text)
    }

    @Test
    fun docTest() {
        val parser = TestUtil.getParser("annotation/doc.sysml")

        val docNode = parser!!.documentation()
        assertEquals("doc", docNode.DOC().text)
        assertEquals("/* Documentation Comment */", docNode.body.text)
    }

    @Test
    fun commentTest() {
        val parser = TestUtil.getParser("annotation/comment.sysml")

        val root = parser!!.root()
        assertEquals(2, root.rootNamespace().packageBodyElement().size)
        assertEquals("/* Comment in Part Def */",
            root.rootNamespace().packageBodyElement(0).packageMember().definitionElement()
                .annotatingElement().comment().body.text)
        assertEquals("/* Comment about Package */",
            root.rootNamespace().packageBodyElement(1).packageMember().definitionElement()
                .annotatingElement().comment().body.text)
    }
}