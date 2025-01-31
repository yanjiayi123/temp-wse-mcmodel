package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.MembershipImport
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.nio.file.Files
import java.nio.file.Paths

class ImportTest {
    @Test
    fun importMembershipTest() {
        val resource = javaClass.classLoader.getResource("AST2model/Import/importMembership.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        val membershipImport = namespace!!.ownedRelationship[1].ownedRelatedElement[0].ownedRelationship[0] as MembershipImport
        assertEquals("a", membershipImport.importedMembership.declaredName)
    }
}