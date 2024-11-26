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
}