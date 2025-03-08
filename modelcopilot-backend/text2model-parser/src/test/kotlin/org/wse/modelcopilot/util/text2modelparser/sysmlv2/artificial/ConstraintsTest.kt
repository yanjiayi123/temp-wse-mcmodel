package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil


class ConstraintsTest {


    @Test
    fun constraintsDefTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/constraints/constraintsDef.sysml")
        val constraintsDefNode = parser!!.constraintDefinition()

        assertEquals("constraint", constraintsDefNode.constraintDefKeyword().constraintKeyword().text)
        assertEquals("MassConstraint", constraintsDefNode.definitionDeclaration().text)
        assert(constraintsDefNode.calculationBody().calculationBodyPart().childCount == 3)
        assert(constraintsDefNode.calculationBody().calculationBodyPart().children[2] is ResultExpressionMemberContext)
    }

    @Test
    fun constraintsUsageTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/constraints/constraintsUsage.sysml")
        val constraintsUsageNode = parser!!.constraintUsage()

        assertEquals("constraint", constraintsUsageNode.constraintUsageKeyword().text)
        assertEquals("MassConstraint",
            constraintsUsageNode.constraintUsageDeclaration().usageDeclaration().featureDeclaration()
                .featureSpecializationPart().featureSpecialization(0).typings().typedBy().featureTyping().text
        )
        assert(constraintsUsageNode.calculationBody().calculationBodyPart().childCount == 2)
    }

    @Test
    fun assertConstraintsTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/constraints/assertConstraintsUsage.sysml")
        val assertConstraintsUsageNode = parser!!.assertConstraintUsage();

        assertEquals("assert",assertConstraintsUsageNode.ASSERT().text)
        assertEquals("constraint", assertConstraintsUsageNode.constraintUsageKeyword().text)
        assertEquals("massConstraint:MassConstraint",assertConstraintsUsageNode.constraintUsageDeclaration().text)
        assert(assertConstraintsUsageNode.calculationBody().calculationBodyPart().childCount == 2)
    }
}