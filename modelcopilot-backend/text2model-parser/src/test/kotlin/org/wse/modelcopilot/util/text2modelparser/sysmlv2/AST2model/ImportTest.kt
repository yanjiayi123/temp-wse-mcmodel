package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureTyping
import org.wse.modelcopilot.metamodel.generated.kerml.elements.MembershipImport
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.Scope
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2File
import java.nio.file.Files
import java.nio.file.Paths

class ImportTest {
    @Test
    fun importMembershipTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Import/importMembership.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        val membershipImport = namespace!!.ownedRelationship[1].ownedRelatedElement[0].ownedRelationship[0] as MembershipImport
        assertEquals("a", membershipImport.importedMembership.ownedRelatedElement[0].declaredName)
    }

    @Test
    fun importMembershipFromOtherFileTest() {
        val primaryFile = SysMLV2File("import p::A;part a : A;", "")
        val otherFiles = mutableListOf<SysMLV2File>()
        otherFiles.add(SysMLV2File("package p{part def A;}", ""))
        val parser = SysMLV2CodeParser()
        val rootNamespace = parser.loadProject(primaryFile, otherFiles)
        val featureTyping = rootNamespace!!.ownedRelationship[1].ownedRelatedElement[0].ownedRelationship[0] as FeatureTyping
        assertEquals("A", featureTyping.type.declaredName)
    }

    @Test
    fun importNamespaceFromOtherFileTest() {
        val primaryFile = SysMLV2File("import p::*;part a : A;", "")
        val otherFiles = mutableListOf<SysMLV2File>()
        otherFiles.add(SysMLV2File("package p{part def A;}", ""))
        val parser = SysMLV2CodeParser()
        val rootNamespace = parser.loadProject(primaryFile, otherFiles)
        val featureTyping = rootNamespace!!.ownedRelationship[1].ownedRelatedElement[0].ownedRelationship[0] as FeatureTyping
        assertEquals("A", featureTyping.type.declaredName)
    }

    @Test
    fun circularImportTest() {
        val primaryFile = SysMLV2File("package a{import b::*;}", "")
        val otherFiles = mutableListOf<SysMLV2File>()
        otherFiles.add(SysMLV2File("package b{import a::*;}", ""))
        val parser = SysMLV2CodeParser()
        assertThrows(ModelConstraintViolationException::class.java) {
            parser.loadProject(primaryFile, otherFiles)
        }
    }

    @Test
    fun importLibraryTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Import/importLibrary.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val scope = Scope()
        ParseUtil.parseLibrary(scope)
        val parser = SysMLV2CodeParser()
        parser.parse(text, scope)
    }

/*    @Test
    fun readLibraryIndexJsonFileTest() {
        val parser = SysMLV2CodeParser()
        val map = parser.buildLibraryFileMap()
        assertEquals(92, map.size)
    }*/

/*    @Test
    fun parseLibraryTest() {
        val scope = Scope()
        val parser = SysMLV2CodeParser()
        parser.parseLibrary(scope)
    }*/
}