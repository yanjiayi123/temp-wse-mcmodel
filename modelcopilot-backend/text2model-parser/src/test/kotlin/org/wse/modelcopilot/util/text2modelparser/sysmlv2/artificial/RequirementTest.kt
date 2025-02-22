package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.RequirementDefinitionContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.SatisfyRequirementUsageContext
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class RequirementTest {
    @Test
    fun subjectMemberTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/requirement/subjectMember.txt")

        val subjectMember = parser!!.subjectMember()
        assertEquals("private", subjectMember.memberPrefix().text)
        val subjectUsage = subjectMember.subjectUsage()
        assertEquals("subjectTest;", subjectUsage.usage().text)
    }

    @Test
    fun requirementConstraintMemberTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/requirement/requirementConstraintMember.txt")
        val defList = getRequirement(parser!!)
        val requirementBody = defList[0].requirementBody()
        val itemList = requirementBody.requirementBodyItem()
        var reqConstraintMember = itemList[0].requirementConstraintMember()
        assertEquals("private", reqConstraintMember.memberPrefix().text)
        assertNotNull(reqConstraintMember.ASSUME())
        var reqConUsage = reqConstraintMember.requirementConstraintUsage()
        assertEquals("a.b", reqConUsage.ownedReferenceSubsetting().text)
        assertEquals("::>c", reqConUsage.featureSpecializationPart().text)
        assertEquals(";", reqConUsage.requirementBody().text)

        reqConstraintMember = itemList[1].requirementConstraintMember()
        assertNotNull(reqConstraintMember.REQUIRE())
        reqConUsage = reqConstraintMember.requirementConstraintUsage()
        assertNotNull(reqConUsage.constraintUsageKeyword())
        assertEquals("requireList", reqConUsage.constraintUsageDeclaration().text)
        assertEquals(";", reqConUsage.calculationBody().text)
    }

    @Test
    fun framedConcernMemberTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/requirement/framedConcernMember.txt")
        val defList = getRequirement(parser!!)
        val requirementBody = defList[0].requirementBody()
        val itemList = requirementBody.requirementBodyItem()
        var framedConcernMembe = itemList[0].framedConcernMember()
        assertEquals("private", framedConcernMembe.memberPrefix().text)
        var framedConcernUsage = framedConcernMembe.framedConcernUsage()
        assertEquals("a.b", framedConcernUsage.ownedReferenceSubsetting().text)
        assertEquals("::>c", framedConcernUsage.featureSpecializationPart().text)
        assertEquals(";", framedConcernUsage.calculationBody().text)

        framedConcernMembe = itemList[1].framedConcernMember()
        framedConcernUsage = framedConcernMembe.framedConcernUsage()
        assertNotNull(framedConcernUsage.concernUsageKeyword())
        assertEquals("frameTest", framedConcernUsage.constraintUsageDeclaration().text)
        assertEquals(";", framedConcernUsage.calculationBody().text)
    }

    @Test
    fun actorMemberTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/requirement/actorMember.txt")

        val actorMember = parser!!.actorMember()
        assertEquals("private", actorMember.memberPrefix().text)
        val actorUsage = actorMember.actorUsage()
        assertEquals("actorUsage;", actorUsage.usage().text)
    }

    @Test
    fun stakeholderMemberTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/requirement/stakeholderMember.txt")

        val stakeholder = parser!!.stakeholderMember()
        assertEquals("private", stakeholder.memberPrefix().text)
        val usage = stakeholder.stakeholderUsage()
        assertEquals("test;", usage.usage().text)
    }

    @Test
    fun requirementDefTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/requirement/requirementDef.txt")

        val definitionList = getRequirement(parser!!)
        var definition = definitionList[0]
        assertEquals("abstract", definition.occurrenceDefinitionPrefix().text)
        assertEquals("test0", definition.definitionDeclaration().text)
        var requirementBody = definition.requirementBody()
        assertNotNull(requirementBody.SEMI())

        definition = definitionList[1]
        requirementBody = definition.requirementBody();
        assertNotNull(requirementBody.LBRACE())
        assertNotNull(requirementBody.RBRACE())
        assertEquals(5, requirementBody.requirementBodyItem().size)
        assertEquals("subjectsubjectTest;", requirementBody.requirementBodyItem()[0].text)
        assertEquals("requirerequireList;", requirementBody.requirementBodyItem()[1].text)
        assertEquals("frameframeTest;", requirementBody.requirementBodyItem()[2].text)
        assertEquals("actoractorUsage;", requirementBody.requirementBodyItem()[3].text)
        assertEquals("stakeholdertest;", requirementBody.requirementBodyItem()[4].text)
    }

    @Test
    fun requirementUsageTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/requirement/requirementUsage.txt")

        val requirementUsage = parser!!.requirementUsage()
        assertEquals("abstract", requirementUsage.occurrenceUsagePrefix().text)
        assertEquals("test", requirementUsage.constraintUsageDeclaration().text)
        assertEquals(";", requirementUsage.requirementBody().text)
    }

    @Test
    fun satisfyReqUsageTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/requirement/satisfyReqUsage.txt")

        val list = parser!!.interfaceBody().interfaceBodyItem()
        val usageList = ArrayList<SatisfyRequirementUsageContext>()
        for (packageMember in list) {
            usageList.add(packageMember.interfaceOccurrenceUsageMember()
                .interfaceOccurrenceUsageElement()
                .behaviorUsageElement()
                .satisfyRequirementUsage())
        }
        assertEquals(2, usageList.size)
        var satisfy = usageList[0]
        assertEquals("abstract", satisfy.occurrenceUsagePrefix().text)
        assertEquals("a.b", satisfy.ownedReferenceSubsetting().text)
        assertEquals("::>c", satisfy.featureSpecializationPart().text)
        assertNotNull(satisfy.BY())
        assertEquals("e", satisfy.satisfactionSubjectMember().text)
        assertEquals(";", satisfy.requirementBody().text)

        satisfy = usageList[1]
        assertNotNull(satisfy.requirementUsageKeyword())
        assertEquals("test", satisfy.usageDeclaration().text)
        assertEquals(";", satisfy.requirementBody().text)
    }

    private fun getRequirement(parser: SysmlParserParser) :
        List<RequirementDefinitionContext> {
        val ret = ArrayList<RequirementDefinitionContext>()
        val packageMemberList = parser.packageBody().packageMember()
        for (packageMemberNode in packageMemberList) {
            ret.add(packageMemberNode
                .definitionElement()
                .requirementDefinition())
        }
        return ret
    }
}