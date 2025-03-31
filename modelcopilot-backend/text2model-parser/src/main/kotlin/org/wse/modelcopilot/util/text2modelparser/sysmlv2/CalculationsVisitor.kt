package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.finder.*
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

internal fun SysMLV2Visitor.Companion.visitCalculationDefinition(ctx: CalculationDefinitionContext?): Element? {
    if (ctx == null) return null

    val calculationDefinition = registry.registerCalculationDefinition(ctx)
    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), calculationDefinition)
    visitDefinitionDeclaration(ctx.definitionDeclaration(), calculationDefinition)
    visitCalculationBody(ctx.calculationBody(), calculationDefinition)
    return calculationDefinition
}

internal fun SysMLV2Visitor.Companion.visitCalculationBody(
    ctx: CalculationBodyContext?,
    type: Type
) {
    if (ctx == null) return
    registry.enterNamespace(type)
    visitCalculationBodyPart(ctx.calculationBodyPart(), type)
    registry.exitNamespace(ctx)
}

internal fun SysMLV2Visitor.Companion.visitCalculationBodyPart(ctx: CalculationBodyPartContext?, type: Type) {
    if (ctx == null) return
    ctx.calculationBodyItem().forEach { calculationBodyItemContext ->
        visitCalculationBodyItem(calculationBodyItemContext, type)
    }
    if (ctx.resultExpressionMember() != null)
        visitResultExpressionMember(ctx.resultExpressionMember())?.let {
            ParseUtil.addRelationship(
                type,
                it as Relationship
            )
        }
}

internal fun SysMLV2Visitor.Companion.visitCalculationBodyItem(ctx: CalculationBodyItemContext?, type: Type) {
    if (ctx == null) return
    visitActionBodyItem(ctx.actionBodyItem(), type)
    visitReturnParameterMember(ctx.returnParameterMember())?.let {
        ParseUtil.addRelationship(
            type,
            it as Relationship
        )
    }
}

internal fun SysMLV2Visitor.Companion.visitReturnParameterMember(ctx: ReturnParameterMemberContext?): Element? {
    if (ctx == null) return null
    val returnParameterMember = registry.registerReturnParameterMembership(ctx)
    visitMemberPrefix(ctx.memberPrefix(), returnParameterMember)
    visitUsageElement(ctx.usageElement())?.let { ParseUtil.addRelatedElement(returnParameterMember, it) }
    return returnParameterMember
}

internal fun SysMLV2Visitor.Companion.visitResultExpressionMember(ctx: ResultExpressionMemberContext?): Element? {
    if (ctx == null) return null
    val resultExpressionMembership = registry.registerResultExpressionMembership(ctx)
    visitMemberPrefix(ctx.memberPrefix(), resultExpressionMembership)
    visitOwnedExpression(ctx.ownedExpression())?.let { ParseUtil.addRelatedElement(resultExpressionMembership, it) }
    return resultExpressionMembership
}

internal fun SysMLV2Visitor.Companion.visitCalculationUsage(ctx: CalculationUsageContext?): Element? {
    if (ctx == null) return null
    val calculationUsage = registry.registerCalculationUsage(ctx)
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), calculationUsage)
    visitActionUsageDeclaration(ctx.actionUsageDeclaration(), calculationUsage)
    visitCalculationBody(ctx.calculationBody(), calculationUsage)
    return calculationUsage
}