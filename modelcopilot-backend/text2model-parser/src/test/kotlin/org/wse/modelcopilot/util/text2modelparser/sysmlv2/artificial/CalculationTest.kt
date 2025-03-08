package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class CalculationTest {
    @Test
    fun calcDefTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/calculation/calcDef.sysml")

        val calcDefNode = parser!!.calculationDefinition()
        assertEquals("calc", calcDefNode.calculationDefKeyword().calculationKeyword().text)
        assert(calcDefNode.calculationBody().calculationBodyPart().childCount == 4)
        assert(calcDefNode.calculationBody().calculationBodyPart().children[0] is CalculationBodyItemContext)
    }

    @Test
    fun calcUsageTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/calculation/calcUsage.sysml")

        val calcUsageNode = parser!!.calculationUsage()
        assertEquals("calc", calcUsageNode.calculationUsageKeyword().calculationKeyword().text)
        assertEquals(
            "acc",
            calcUsageNode.actionUsageDeclaration().usageDeclaration().featureDeclaration().identification().text
        )
        assertEquals(
            "Acceleration",
            calcUsageNode.actionUsageDeclaration().usageDeclaration().featureDeclaration().featureSpecializationPart()
                .featureSpecialization(0).typings().typedBy().featureTyping().text
        )
        assert(calcUsageNode.calculationBody().calculationBodyPart().childCount == 4)
        assert(calcUsageNode.calculationBody().calculationBodyPart().children[0] is CalculationBodyItemContext)
    }
}