package org.wse.modelcopilot.util.text2modelparser.kerml.AST2model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.kerml.elements.LibraryPackage
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLCodeParser
import java.nio.file.Files
import java.nio.file.Paths

class KernelDataTypeLibraryTest {
    @Test
    fun scalarValuesTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Data Type Library/ScalarValues.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = KerMLCodeParser()
        val namespace = parser.parse(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("ScalarValues", libraryPackage.declaredName)
    }

    @Test
    fun collectionsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Data Type Library/Collections.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = KerMLCodeParser()
        val namespace = parser.parse(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("Collections", libraryPackage.declaredName)
    }

//    @Test
//    fun vectorValuesTest(){
//        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Data Type Library/VectorValues.kerml")
//        val file = Paths.get(resource!!.toURI())
//        val text = Files.readString(file)
//
//        val parser = KerMLCodeParser()
//        val namespace = parser.parse(text)
//        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
//        assertEquals("VectorValues", libraryPackage.declaredName)
//    }


}