package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.LiteralExpressionContext
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class ExpressionTest {

    @Test
    fun literalExpressionTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/expression/literalExpression.txt")

        val list = parser!!.interfaceBody().interfaceBodyItem()
        val literalList = ArrayList<LiteralExpressionContext>()
        for (packageMember in list) {
            literalList.add(packageMember.interfaceOccurrenceUsageMember()
                .interfaceOccurrenceUsageElement()
                .behaviorUsageElement()
                .assertConstraintUsage()
                .featureSpecializationPart()
                .multiplicityPart()
                .ownedMultiplicity()
                .multiplicityRange()
                .multiplicityExpressionMember()[0]
                .literalExpression())
        }

        var literalExpression = literalList[0]
        assertNotNull(literalExpression.literalBoolean())
        assertNotNull(literalExpression.literalBoolean().booleanValue().TRUE())

        literalExpression = literalList[1]
        assertNotNull(literalExpression.literalBoolean())
        assertNotNull(literalExpression.literalBoolean().booleanValue().FALSE())

        literalExpression = literalList[2]
        assertNotNull(literalExpression.literalString())
        assertEquals("\"thisIsString\"", literalExpression.literalString().STRING_VALUE().text)

        literalExpression = literalList[3]
        assertNotNull(literalExpression.literalInteger())
        assertEquals("0101", literalExpression.literalInteger().DECIMAL_VALUE().text)

        literalExpression = literalList[4]
        assertNotNull(literalExpression.literalReal())
        var real = literalExpression.literalReal().realValue()
        assertEquals(2, real.DECIMAL_VALUE().size)
        assertEquals("1", real.DECIMAL_VALUE()[0].text)
        assertNotNull(real.DOT())
        assertEquals("1", real.DECIMAL_VALUE()[1].text)

        literalExpression = literalList[5]
        assertNotNull(literalExpression.literalReal())
        real = literalExpression.literalReal().realValue()
        assertEquals(1, real.DECIMAL_VALUE().size)
        assertEquals("1", real.DECIMAL_VALUE()[0].text)
        assertNotNull(real.DOT())
        assertEquals("2E+03", real.EXP_VALUE().text)

        literalExpression = literalList[6]
        real = literalExpression.literalReal().realValue()
        assertEquals("3e-10", real.EXP_VALUE().text)
    }

    @Test
    fun featureReferenceExpressionTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/expression/featureReferenceExpression.txt")

        val featureReference = parser!!.featureReferenceExpression()
        val featureReferenceMember = featureReference.featureReferenceMember()
        assertEquals("b", featureReferenceMember.qualifiedName().text)
    }
}