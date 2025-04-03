package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConstraintUsage
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil

/**
 * Constraint相关文法的visitor
 */


internal fun SysMLV2Visitor.Companion.visitConstraintDefinition(ctx: ConstraintDefinitionContext?): Element? {
    if (ctx == null) return null
    val constraintDefinition = registry.registerConstraintDefinition(ctx)
    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), constraintDefinition)
    visitDefinitionDeclaration(ctx.definitionDeclaration(), constraintDefinition)
    visitCalculationBody(ctx.calculationBody(), constraintDefinition)
    return constraintDefinition
}

internal fun SysMLV2Visitor.Companion.visitConstraintUsage(ctx: ConstraintUsageContext?): Element? {
    if (ctx == null) return null
    val constraintUsage = registry.registerConstraintUsage(ctx)
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), constraintUsage)
    visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), constraintUsage)
    visitCalculationBody(ctx.calculationBody(), constraintUsage)
    return constraintUsage
}

internal fun SysMLV2Visitor.Companion.visitAssertConstraintUsage(ctx: AssertConstraintUsageContext?): Element? {
    if (ctx == null) return null
    val assertConstraintUsage = registry.registerAssertConstraintUsage(ctx)
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), assertConstraintUsage)
    assertConstraintUsage.isNegated = (ctx.isNegated != null)
    if (ctx.ownedReferenceSubsetting() != null) {
        ParseUtil.addRelationship(
            assertConstraintUsage,
            visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
        )
        if (ctx.featureSpecializationPart() != null) visitFeatureSpecializationPart(
            ctx.featureSpecializationPart(),
            assertConstraintUsage
        )
    } else {
        visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), assertConstraintUsage)
    }
    visitCalculationBody(ctx.calculationBody(), assertConstraintUsage)
    return assertConstraintUsage
}

internal fun SysMLV2Visitor.Companion.visitConstraintUsageDeclaration(
    ctx: ConstraintUsageDeclarationContext?,
    constraintUsage: ConstraintUsage
) {
    if (ctx == null) return

    if (ctx.usageDeclaration() != null) visitUsageDeclaration(ctx.usageDeclaration(), constraintUsage)
    if (ctx.valuePart() != null) visitValuePart(ctx.valuePart(), constraintUsage)
}