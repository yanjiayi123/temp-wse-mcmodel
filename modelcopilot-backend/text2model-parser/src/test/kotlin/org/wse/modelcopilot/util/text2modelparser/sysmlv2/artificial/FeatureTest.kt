package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class FeatureTest {
    @Test
    fun definedByTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/feature/definedBy.sysml")

        val partDefNode = parser!!.partDefinition()
        assertEquals("TestPart", partDefNode.definition().definitionDeclaration().identification().text)
        val partUsageNode = parser.partUsage()
        val featureDeclNode = partUsageNode.usage().usageDeclaration().featureDeclaration()
        assertEquals("testPart", featureDeclNode.identification().text)
        assertEquals("TestPart", featureDeclNode.featureSpecializationPart().featureSpecialization(0)
            .typings().typedBy().featureTyping().text)
    }

    @Test
    fun subclassificationTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/feature/subclassification.sysml")

        val partDefNode = parser!!.partDefinition()
        assertEquals("PartS", partDefNode.definition().definitionDeclaration().identification().text)
        assertEquals("Part", partDefNode.definition().definitionDeclaration().subclassificationPart()
            .ownedSubclassification(0).text)
    }

    @Test
    fun subsettingTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/feature/subsetting.sysml")

        val root = parser!!.root()
        assertEquals(2, root.rootNamespace().packageBodyElement().size)
        val partUsageNode1 = root.rootNamespace().packageBodyElement()[0].packageMember().usageElement()
            .occurrenceUsageElement().structureUsageElement().partUsage()
        assertEquals("part1S", partUsageNode1.usage().usageDeclaration().featureDeclaration()
            .identification().text)
        assertEquals("part1", partUsageNode1.usage().usageDeclaration().featureDeclaration()
            .featureSpecializationPart().featureSpecialization(0).subsettings().subsets().ownedSubsetting()
            .qualifiedName().text)

        val partUsageNode2 = root.rootNamespace().packageBodyElement()[1].packageMember().usageElement()
            .occurrenceUsageElement().structureUsageElement().partUsage()
        assertEquals("part2S", partUsageNode2.usage().usageDeclaration().featureDeclaration()
            .identification().text)
        assertEquals("part1", partUsageNode2.usage().usageDeclaration().featureDeclaration()
            .featureSpecializationPart().featureSpecialization(0).subsettings().subsets().ownedSubsetting()
            .qualifiedName().text)
    }

    @Test
    fun redefinitionTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/feature/redefinition.sysml")

        val root = parser!!.root()
        assertEquals(2, root.rootNamespace().packageBodyElement().size)
        val partUsageNode1 = root.rootNamespace().packageBodyElement()[0].packageMember().usageElement()
            .occurrenceUsageElement().structureUsageElement().partUsage()
        assertEquals("part2R", partUsageNode1.usage().usageDeclaration().featureDeclaration()
            .identification().text)
        assertEquals("part2", partUsageNode1.usage().usageDeclaration().featureDeclaration()
            .featureSpecializationPart().featureSpecialization()[1].redefinitions().redefines().ownedRedefinition().text)
    }

    @Test
    fun featureChainTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/feature/featureChain.sysml")

        val itemUsageNode = parser!!.itemUsage()
        assertEquals("uncles", itemUsageNode.usage().usageDeclaration().featureDeclaration()
            .identification().text)
        val featureChainNode = itemUsageNode.usage().usageDeclaration().featureDeclaration().featureSpecializationPart()
            .featureSpecialization(0).subsettings().subsets().ownedSubsetting().ownedFeatureChain().featureChain()
        assertEquals(2, featureChainNode.ownedFeatureChaining().size)
        assertEquals("parents", featureChainNode.ownedFeatureChaining()[0].qualifiedName().text)
        assertEquals("siblings", featureChainNode.ownedFeatureChaining()[1].qualifiedName().text)
    }

    @Test
    fun multipleFeatureTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/feature/multipleFeature.sysml")

        val root = parser!!.root()
        assertEquals(2, root.rootNamespace().packageBodyElement().size)
        val itemUsageNode = root.rootNamespace().packageBodyElement(0).packageMember().usageElement()
            .occurrenceUsageElement().structureUsageElement().itemUsage()
        val featureNode = itemUsageNode.usage().usageDeclaration().featureDeclaration().featureSpecializationPart()
        assertEquals(3, featureNode.featureSpecialization().size)
        assertEquals("A", featureNode.featureSpecialization(0).typings().typedBy().featureTyping().text)
        assertEquals("B", featureNode.featureSpecialization(0).typings().featureTyping(0).text)
        assertEquals("f", featureNode.featureSpecialization(1).subsettings().subsets()
            .ownedSubsetting().text)
        assertEquals("g", featureNode.featureSpecialization(2).redefinitions().redefines()
            .ownedRedefinition().text)
    }

    @Test
    fun featureValueTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/feature/featureValue.sysml")
        val usageNode = parser!!.attributeUsage()
        assertEquals("cargoMass", usageNode.usage().usageDeclaration().text)
        assertEquals("0[kg]", usageNode.usage().usageCompletion().valuePart().featureValue().ownedExpression().text)
    }
}