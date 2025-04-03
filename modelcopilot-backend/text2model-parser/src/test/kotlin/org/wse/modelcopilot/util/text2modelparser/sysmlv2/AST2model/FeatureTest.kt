package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import java.nio.file.Files
import java.nio.file.Paths

class FeatureTest {
    @Test
    fun defineByTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Feature/typedBy.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val partDef = namespace!!.ownedRelationship[0].ownedRelatedElement[0]
        val partUsage = namespace.ownedRelationship[1].ownedRelatedElement[0]
        val feature = partUsage.ownedRelationship[0] as FeatureTyping
        assertEquals(partDef, feature.type)
    }

    @Test
    fun defineByErrorTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Feature/typedByError.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        assertThrows(Exception::class.java) {
            parser.parseSysml(text)
        }
    }

    @Test
    fun subsetTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Feature/subset.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val partA = namespace!!.ownedRelationship[0].ownedRelatedElement[0]
        val partB = namespace.ownedRelationship[1].ownedRelatedElement[0]
        val subset = partB.ownedRelationship[0] as Subsetting
        assertEquals(subset.subsettedFeature, partA)
    }

    @Test
    fun subsetErrorTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Feature/subsetError.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        assertThrows(Exception::class.java) {
            parser.parseSysml(text)
        }
    }

    @Test
    fun redefinitionTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Feature/redefinition.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val partA = namespace!!.ownedRelationship[0].ownedRelatedElement[0]
        val partB = namespace.ownedRelationship[1].ownedRelatedElement[0]
        val redefinition = partB.ownedRelationship[0] as Redefinition
        assertEquals(redefinition.redefinedFeature, partA)
    }

    @Test
    fun redefinitionErrorTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Feature/redefinitionError.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        assertThrows(Exception::class.java) {
            parser.parseSysml(text)
        }
    }

    @Test
    fun multiplicityRangeTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Feature/multiplicityRange.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val partA = namespace!!.ownedRelationship[0].ownedRelatedElement[0]
        val partB = namespace.ownedRelationship[1].ownedRelatedElement[0]
        val multiplicityRange = partB.ownedRelationship[1].ownedRelatedElement[0] as MultiplicityRange
        assertEquals(0, (multiplicityRange.upperBound as LiteralInteger).value)
        assertTrue(multiplicityRange.lowerBound is LiteralInfinity)
    }

    @Test
    fun featureChainTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Feature/featureChain.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val usage = namespace!!.ownedRelationship[0].ownedRelatedElement[0]
        assertEquals("uncles", usage.declaredName)
        val feature = usage.ownedRelationship[0].ownedRelatedElement[0] as Feature
        assertEquals(2, feature.ownedRelationship.size)
        assertEquals("parents", (feature.ownedRelationship[0] as FeatureChaining).chainingFeature.declaredName)
        assertEquals("siblings", (feature.ownedRelationship[1] as FeatureChaining).chainingFeature.declaredName)
        val subsetting = usage.ownedRelationship[0] as Subsetting
        assertEquals("siblings", subsetting.subsettedFeature.featureTarget!!.declaredName)
    }

    @Test
    fun featureChainErrorTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Feature/featureChainError.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        assertThrows(Exception::class.java) {
            parser.parseSysml(text)
        }
    }
}