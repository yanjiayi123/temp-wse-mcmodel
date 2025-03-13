package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureTyping
import org.wse.modelcopilot.metamodel.generated.kerml.elements.MembershipImport
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.Scope
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2File
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil
import java.nio.file.Files
import java.nio.file.Paths

class ImportTest {
    @Test
    fun importMembershipTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Import/importMembership.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val membershipImport = namespace!!.ownedRelationship[1].ownedRelatedElement[0].ownedRelationship[0] as MembershipImport
        assertEquals("a", membershipImport.importedMembership.ownedRelatedElement[0].declaredName)
    }

    @Test
    fun qualifiedNameImportTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Import/qualifiedNameImport.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        assertNotNull(namespace)
    }

    @Test
    fun importMembershipFromOtherFileTest() {
        val primaryFile = SysMLV2File("import p::A;part a : A;", "")
        val otherFiles = mutableListOf<SysMLV2File>()
        otherFiles.add(SysMLV2File("package p{part def A;}", ""))
        val parser = ModelCodeParser()
        val rootNamespace = parser.resolveSingleFile(primaryFile, otherFiles)
        val featureTyping = rootNamespace!!.ownedRelationship[1].ownedRelatedElement[0].ownedRelationship[0] as FeatureTyping
        assertEquals("A", featureTyping.type.declaredName)
    }

    @Test
    fun importNamespaceFromOtherFileTest() {
        val primaryFile = SysMLV2File("import p::*;part a : A;", "")
        val otherFiles = mutableListOf<SysMLV2File>()
        otherFiles.add(SysMLV2File("package p{part def A;}", ""))
        val parser = ModelCodeParser()
        val rootNamespace = parser.resolveSingleFile(primaryFile, otherFiles)
        val featureTyping = rootNamespace!!.ownedRelationship[1].ownedRelatedElement[0].ownedRelationship[0] as FeatureTyping
        assertEquals("A", featureTyping.type.declaredName)
    }

    @Test
    fun importLibraryTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Import/importLibrary.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val scope = Scope()
        ParseUtil.parseLibrary(scope)
        val parser = ModelCodeParser()
        parser.parseSysml(text, scope)
    }

    @Test
    fun cameraTest() {
        val text = Files.readString(Paths.get(javaClass.classLoader.getResource("SysMLv2/AST2model/Import/Camera/Camera.sysml")!!.toURI()))
        val primaryFile = SysMLV2File(text, "Camera.sysml")
        val text2 = Files.readString(Paths.get(javaClass.classLoader.getResource("SysMLv2/AST2model/Import/Camera/PictureTaking.sysml")!!.toURI()))
        val otherFiles = mutableListOf<SysMLV2File>()
        otherFiles.add(SysMLV2File(text2, "PictureTaking.sysml"))

        val scope = Scope()
        ParseUtil.parseLibrary(scope)
        val parser = ModelCodeParser()
        parser.resolveSingleFile(primaryFile, otherFiles, scope)
    }

    @Test
    fun circularImportTest() {
        val namespace = TestUtil.parseSysmlFile("SysMLv2/AST2model/Import/CircularImport.sysml")
        assertNotNull(namespace)
    }

/*    @Test
    fun readLibraryIndexJsonFileTest() {
        val parser = SysMLV2CodeParser()
        val map = parser.buildLibraryFileMap()
        assertEquals(92, map.size)
    }*/

    @Test
    fun parseLibraryTest() {
        val scope = Scope()
        val parser = ModelCodeParser()
        ParseUtil.parseLibrary(scope)
    }
}