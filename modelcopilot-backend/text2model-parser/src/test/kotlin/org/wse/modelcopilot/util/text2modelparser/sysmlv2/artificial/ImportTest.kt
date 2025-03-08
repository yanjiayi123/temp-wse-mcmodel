package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class ImportTest {
    @Test
    fun importTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/import/import.sysml")

        val root = parser!!.root()
        val elements = root.rootNamespace().packageBodyElement()
        assertEquals(6, elements.size)
        assertEquals("A", elements[0].importRule().membershipImport().importedMembership().qualifiedName().text)
        assertEquals("P1", elements[1].importRule().membershipImport().importedMembership().qualifiedName().qualification().name(0).text)
        assertEquals("A", elements[1].importRule().membershipImport().importedMembership().qualifiedName().name().text)
        assertEquals("P2", elements[2].importRule().namespaceImport().importedNamespace().qualifiedName().text)
        assertEquals("P3", elements[3].importRule().membershipImport().importedMembership().qualifiedName().text)
        assertEquals("P4", elements[4].importRule().namespaceImport().importedNamespace().qualifiedName().qualification().name(0).text)
        assertEquals("A", elements[4].importRule().namespaceImport().importedNamespace().qualifiedName().name().text)
        assertEquals("P5", elements[5].importRule().namespaceImport().importedNamespace().qualifiedName().text)
    }
}