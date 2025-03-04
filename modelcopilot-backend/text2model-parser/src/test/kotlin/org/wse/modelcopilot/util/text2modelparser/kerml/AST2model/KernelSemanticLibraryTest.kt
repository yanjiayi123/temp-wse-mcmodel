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

//    @Test
//    fun controlPerformancesTest(){
//        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Semantic Library/ControlPerformances.kerml")
//        val file = Paths.get(resource!!.toURI())
//        val text = Files.readString(file)
//
//        val parser = KerMLCodeParser()
//        val namespace = parser.parse(text)
//        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
//        assertEquals("ControlPerformances", libraryPackage.declaredName)
//    }

}