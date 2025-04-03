package org.wse.modelcopilot.util.text2modelparser.kerml.AST2model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.kerml.elements.LibraryPackage
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import java.nio.file.Files
import java.nio.file.Paths

class KernelFunctionLibraryTest {
    @Test
    fun baseFunctionsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Function Library/BaseFunctions.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseKerml(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("BaseFunctions",libraryPackage.declaredName)
    }

    @Test
    fun booleanFunctionsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Function Library/BooleanFunctions.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseKerml(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("BooleanFunctions",libraryPackage.declaredName)
    }

    @Test
    fun collectionFunctionsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Function Library/CollectionFunctions.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseKerml(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("CollectionFunctions",libraryPackage.declaredName)
    }

    @Test
    fun complexFunctionsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Function Library/ComplexFunctions.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseKerml(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("ComplexFunctions",libraryPackage.declaredName)
    }

    @Test
    fun controlFunctionsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Function Library/ControlFunctions.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseKerml(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("ControlFunctions",libraryPackage.declaredName)
    }

    @Test
    fun dataFunctionsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Function Library/DataFunctions.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseKerml(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("DataFunctions",libraryPackage.declaredName)
    }

    @Test
    fun integerFunctionsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Function Library/IntegerFunctions.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseKerml(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("IntegerFunctions",libraryPackage.declaredName)
    }

    @Test
    fun naturalFunctionsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Function Library/NaturalFunctions.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseKerml(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("NaturalFunctions",libraryPackage.declaredName)
    }

    @Test
    fun numericalFunctionsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Function Library/NumericalFunctions.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseKerml(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("NumericalFunctions",libraryPackage.declaredName)
    }

    @Test
    fun occurrenceFunctionsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Function Library/OccurrenceFunctions.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseKerml(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("OccurrenceFunctions",libraryPackage.declaredName)
    }

    @Test
    fun rationalFunctionsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Function Library/RationalFunctions.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseKerml(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("RationalFunctions",libraryPackage.declaredName)
    }

    @Test
    fun scalarFunctions(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Function Library/ScalarFunctions.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseKerml(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("ScalarFunctions",libraryPackage.declaredName)
    }

    @Test
    fun sequenceFunctionsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Function Library/SequenceFunctions.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseKerml(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("SequenceFunctions",libraryPackage.declaredName)
    }

    @Test
    fun stringFunctionsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Function Library/StringFunctions.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseKerml(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("StringFunctions",libraryPackage.declaredName)
    }

    @Test
    fun trigFunctionsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Function Library/TrigFunctions.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseKerml(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("TrigFunctions",libraryPackage.declaredName)
    }

    @Test
    fun vectorFunctionsTest(){
        val resource = javaClass.classLoader.getResource("KerML/AST2model/Kernel Function Library/VectorFunctions.kerml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseKerml(text)
        val libraryPackage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as LibraryPackage
        assertEquals("VectorFunctions",libraryPackage.declaredName)
    }
}