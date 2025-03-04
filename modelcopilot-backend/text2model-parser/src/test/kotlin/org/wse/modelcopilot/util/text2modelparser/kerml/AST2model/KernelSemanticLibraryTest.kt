package org.wse.modelcopilot.util.text2modelparser.kerml.AST2model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.kerml.elements.LibraryPackage
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLCodeParser
import java.nio.file.Files
import java.nio.file.Paths

class KernelSemanticLibraryTest {
    @Test
    fun baseTest() {
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/Base.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = KerMLCodeParser()
        val namespace = parser.parse(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("Base", libraryPackage.declaredName)
    }

    @Test
    fun clocksTest() {
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/Clocks.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = KerMLCodeParser()
        val namespace = parser.parse(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("Clocks", libraryPackage.declaredName)
    }

    @Test
    fun controlPerformancesTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/ControlPerformances.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = KerMLCodeParser()
        val namespace = parser.parse(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("ControlPerformances", libraryPackage.declaredName)
    }

//    //TODO 死循环
//    @Test
//    fun featureReferencingPerformancesTest(){
//        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/FeatureReferencingPerformances.kerml")
//        val file = Paths.get(resource!!.toURI())
//        val text = Files.readString(file)
//
//        val parser = KerMLCodeParser()
//        val namespace = parser.parse(text)
//        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
//        assertEquals("FeatureReferencingPerformances", libraryPackage.declaredName)
//    }

    @Test
    fun kerMLTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/KerML.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = KerMLCodeParser()
        val namespace = parser.parse(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("KerML", libraryPackage.declaredName)
    }

//    //TODO 死循环
//    @Test
//    fun linksTest(){
//        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/Links.kerml")
//        val file = Paths.get(resource!!.toURI())
//        val text = Files.readString(file)
//
//        val parser = KerMLCodeParser()
//        val namespace = parser.parse(text)
//        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
//        assertEquals("Links", libraryPackage.declaredName)
//    }

    @Test
    fun metaobjectsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/Metaobjects.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = KerMLCodeParser()
        val namespace = parser.parse(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("Metaobjects", libraryPackage.declaredName)
    }

    @Test
    fun objectsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/Objects.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = KerMLCodeParser()
        val namespace = parser.parse(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("Objects", libraryPackage.declaredName)
    }

    //TODO
    @Test
    fun observationTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/ControlPerformances.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = KerMLCodeParser()
        val namespace = parser.parse(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("ControlPerformances", libraryPackage.declaredName)
    }

    //TODO
    @Test
    fun occurrencesTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/ControlPerformances.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = KerMLCodeParser()
        val namespace = parser.parse(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("ControlPerformances", libraryPackage.declaredName)
    }

    //TODO
    @Test
    fun performancesTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/ControlPerformances.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = KerMLCodeParser()
        val namespace = parser.parse(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("ControlPerformances", libraryPackage.declaredName)
    }

    //TODO
    @Test
    fun spatialFramesTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/ControlPerformances.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = KerMLCodeParser()
        val namespace = parser.parse(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("ControlPerformances", libraryPackage.declaredName)
    }

    //TODO
    @Test
    fun statePerformancesTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/ControlPerformances.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = KerMLCodeParser()
        val namespace = parser.parse(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("ControlPerformances", libraryPackage.declaredName)
    }

    //TODO
    @Test
    fun transfersTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/ControlPerformances.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = KerMLCodeParser()
        val namespace = parser.parse(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("ControlPerformances", libraryPackage.declaredName)
    }

    //TODO
    @Test
    fun transitionPerformancesTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/ControlPerformances.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = KerMLCodeParser()
        val namespace = parser.parse(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("ControlPerformances", libraryPackage.declaredName)
    }

    //TODO
    @Test
    fun triggersTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/ControlPerformances.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = KerMLCodeParser()
        val namespace = parser.parse(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("ControlPerformances", libraryPackage.declaredName)
    }


}