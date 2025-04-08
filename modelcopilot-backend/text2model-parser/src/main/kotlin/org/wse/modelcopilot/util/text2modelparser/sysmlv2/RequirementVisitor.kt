package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil

/**
 * requirement相关文法的visitor
 */


internal fun SysMLV2Visitor.Companion.visitRequirementDefinition(ctx: RequirementDefinitionContext?): Element? {
    if (ctx == null) return null
    val requirementDefinition: RequirementDefinition = registry.registerRequirementDefinition(ctx)

    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), requirementDefinition)
    visitDefinitionDeclaration(ctx.definitionDeclaration(), requirementDefinition)
    visitRequirementBody(ctx.requirementBody(), requirementDefinition)

    return requirementDefinition
}

internal fun SysMLV2Visitor.Companion.visitRequirementBody(
    ctx: RequirementBodyContext?,
    type: Type
) {
    if (ctx == null) return
    registry.enterNamespace(type)
    ctx.requirementBodyItem().forEach { requirementBodyItemContext ->
        visitRequirementBodyItem(requirementBodyItemContext, type)
    }
    registry.exitNamespace(ctx)
}

internal fun SysMLV2Visitor.Companion.visitRequirementBodyItem(
    ctx: RequirementBodyItemContext?,
    type: Type
) {
    if (ctx == null) return

    when {
        ctx.subjectMember() != null -> ParseUtil.addRelationship(
            type,
            visitSubjectMember(ctx.subjectMember()) as Relationship
        )

        ctx.requirementConstraintMember() != null ->
            ParseUtil.addRelationship(
                type,
                visitRequirementConstraintMember(ctx.requirementConstraintMember()) as Relationship
            )

        ctx.framedConcernMember() != null -> ParseUtil.addRelationship(
            type,
            visitFramedConcernMember(ctx.framedConcernMember()) as Relationship
        )

        ctx.requirementVerificationMember() != null ->
            ParseUtil.addRelationship(
                type,
                visitRequirementVerificationMember(ctx.requirementVerificationMember()) as Relationship
            )

        ctx.actorMember() != null -> ParseUtil.addRelationship(
            type,
            visitActorMember(ctx.actorMember()) as Relationship
        )

        ctx.stakeholderMember() != null -> ParseUtil.addRelationship(
            type,
            visitStakeholderMember(ctx.stakeholderMember()) as Relationship
        )

        else -> {
            visitDefinitionBodyItem(ctx.definitionBodyItem(), type)
        }
    }
}

internal fun SysMLV2Visitor.Companion.visitSubjectMember(ctx: SubjectMemberContext?): Element? {
    if (ctx == null) return null

    val subjectMemberShip: SubjectMembership = registry.registerSubjectMembership(ctx)
    visitMemberPrefix(ctx.memberPrefix(), subjectMemberShip)
    ParseUtil.addRelatedElement(subjectMemberShip, visitSubjectUsage(ctx.subjectUsage()) as Element)

    return subjectMemberShip
}

internal fun SysMLV2Visitor.Companion.visitSubjectUsage(ctx: SubjectUsageContext?): Element? {
    if (ctx == null) return null

    val referenceUsage: ReferenceUsage = registry.registerReferenceUsage(ctx)
    ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
        visitUsageExtensionKeyword(usageExtensionKeywordContext, referenceUsage)
    }
    visitUsage(ctx.usage(), referenceUsage)

    return referenceUsage
}

internal fun SysMLV2Visitor.Companion.visitRequirementConstraintMember(ctx: RequirementConstraintMemberContext?): Element? {
    if (ctx == null) return null

    val requirementConstraintMembership: RequirementConstraintMembership =
        registry.registerRequirementConstraintMembership(ctx)
    visitMemberPrefix(ctx.memberPrefix(), requirementConstraintMembership)
    when {
        ctx.ASSUME() != null -> requirementConstraintMembership.kind = RequirementConstraintKind.ASSUMPTION
        ctx.REQUIRE() != null -> requirementConstraintMembership.kind = RequirementConstraintKind.REQUIREMENT
    }
    requirementConstraintMembership.ownedRelatedElement.add(
        visitRequirementConstraintUsage(ctx.requirementConstraintUsage()) as Element
    )

    return requirementConstraintMembership
}

internal fun SysMLV2Visitor.Companion.visitRequirementConstraintUsage(ctx: RequirementConstraintUsageContext?): Element? {
    if (ctx == null) return null

    val constraintUsage: ConstraintUsage = registry.registerConstraintUsage(ctx)
    if (ctx.ownedReferenceSubsetting() != null) {
        ParseUtil.addRelationship(
            constraintUsage,
            visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
        )
        visitFeatureSpecializationPart(ctx.featureSpecializationPart(), constraintUsage)
        visitRequirementBody(ctx.requirementBody(), constraintUsage)
    } else {
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
            visitUsageExtensionKeyword(usageExtensionKeywordContext, constraintUsage)
        }
        visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), constraintUsage)
        visitCalculationBody(ctx.calculationBody(), constraintUsage)
    }

    return constraintUsage
}

internal fun SysMLV2Visitor.Companion.visitFramedConcernMember(ctx: FramedConcernMemberContext?): Element? {
    if (ctx == null) return null

    val framedConcernMembership: FramedConcernMembership =
        registry.registerFramedConcernMembership(ctx)
    visitMemberPrefix(ctx.memberPrefix(), framedConcernMembership)
    framedConcernMembership.kind = RequirementConstraintKind.REQUIREMENT
    ParseUtil.addRelatedElement(
        framedConcernMembership,
        visitFramedConcernUsage(ctx.framedConcernUsage()) as Element
    )

    return framedConcernMembership
}

internal fun SysMLV2Visitor.Companion.visitFramedConcernUsage(ctx: FramedConcernUsageContext?): Element? {
    if (ctx == null) return null

    val concernUsage: ConcernUsage = registry.registerConcernUsage(ctx)
    if (ctx.ownedReferenceSubsetting() != null) {
        ParseUtil.addRelationship(
            concernUsage,
            visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
        )
        // xtext spec diff
        visitFeatureSpecializationPart(ctx.featureSpecializationPart(), concernUsage)
        visitCalculationBody(ctx.calculationBody(), concernUsage)
    } else {
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
            visitUsageExtensionKeyword(usageExtensionKeywordContext, concernUsage)
        }
        visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), concernUsage)
        visitCalculationBody(ctx.calculationBody(), concernUsage)
    }

    return concernUsage
}

internal fun SysMLV2Visitor.Companion.visitActorMember(ctx: ActorMemberContext?): Element? {
    if (ctx == null) return null

    val actorMembership: ActorMembership = registry.registerActorMembership(ctx)
    visitMemberPrefix(ctx.memberPrefix(), actorMembership)
    ParseUtil.addRelatedElement(actorMembership, visitActorUsage(ctx.actorUsage()) as Element)

    return actorMembership
}

internal fun SysMLV2Visitor.Companion.visitActorUsage(ctx: ActorUsageContext?): Element? {
    if (ctx == null) return null

    val partUsage: PartUsage = registry.registerPartUsage(ctx)
    ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
        visitUsageExtensionKeyword(usageExtensionKeywordContext, partUsage)
    }
    visitUsage(ctx.usage(), partUsage)

    return partUsage
}

internal fun SysMLV2Visitor.Companion.visitStakeholderMember(ctx: StakeholderMemberContext?): Element? {
    if (ctx == null) return null

    val stakeholderMembership: StakeholderMembership = registry.registerStakeholderMembership(ctx)
    visitMemberPrefix(ctx.memberPrefix(), stakeholderMembership)
    ParseUtil.addRelatedElement(stakeholderMembership, visitStakeholderUsage(ctx.stakeholderUsage()) as Element)

    return stakeholderMembership
}

internal fun SysMLV2Visitor.Companion.visitStakeholderUsage(ctx: StakeholderUsageContext?): Element? {
    if (ctx == null) return null

    val partUsage: PartUsage = registry.registerPartUsage(ctx)
    ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
        visitUsageExtensionKeyword(usageExtensionKeywordContext, partUsage)
    }
    visitUsage(ctx.usage(), partUsage)

    return partUsage
}

internal fun SysMLV2Visitor.Companion.visitRequirementUsage(ctx: RequirementUsageContext?): Element? {
    if (ctx == null) return null

    val requirementUsage: RequirementUsage = registry.registerRequirementUsage(ctx)
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), requirementUsage)
    visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), requirementUsage)
    visitRequirementBody(ctx.requirementBody(), requirementUsage)

    return requirementUsage
}

internal fun SysMLV2Visitor.Companion.visitSatisfyRequirementUsage(ctx: SatisfyRequirementUsageContext?): Element? {
    if (ctx == null) return null

    val satisfyRequirementUsage: SatisfyRequirementUsage = registry.registerSatisfyRequirementUsage(ctx)
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), satisfyRequirementUsage)
    satisfyRequirementUsage.isNegated = (ctx.isNegated != null)
    if (ctx.ownedReferenceSubsetting() != null) {
        ParseUtil.addRelationship(
            satisfyRequirementUsage,
            visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
        )
        visitFeatureSpecializationPart(ctx.featureSpecializationPart(), satisfyRequirementUsage)
    } else {
        visitUsageDeclaration(ctx.usageDeclaration(), satisfyRequirementUsage)
    }
    visitValuePart(ctx.valuePart(), satisfyRequirementUsage)
    if (ctx.satisfactionSubjectMember() != null) {
        ParseUtil.addRelationship(
            satisfyRequirementUsage,
            visitSatisfactionSubjectMember(ctx.satisfactionSubjectMember()) as Relationship
        )
    }
    visitRequirementBody(ctx.requirementBody(), satisfyRequirementUsage)

    return satisfyRequirementUsage
}

internal fun SysMLV2Visitor.Companion.visitSatisfactionSubjectMember(ctx: SatisfactionSubjectMemberContext?): Element? {
    if (ctx == null) return null

    val subjectMembership: SubjectMembership = registry.registerSubjectMembership(ctx)
    ParseUtil.addRelatedElement(
        subjectMembership,
        visitSatisfactionParameter(ctx.satisfactionParameter()) as Element
    )

    return subjectMembership
}

internal fun SysMLV2Visitor.Companion.visitSatisfactionParameter(ctx: SatisfactionParameterContext?): Element? {
    if (ctx == null) return null

    val referenceUsage: ReferenceUsage = registry.registerReferenceUsage(ctx)
    ParseUtil.addRelationship(
        referenceUsage,
        visitSatisfactionFeatureValue(ctx.satisfactionFeatureValue()) as Relationship
    )

    return referenceUsage
}

internal fun SysMLV2Visitor.Companion.visitSatisfactionFeatureValue(ctx: SatisfactionFeatureValueContext?): Element? {
    if (ctx == null) return null

    val featureValue: FeatureValue = registry.registerFeatureValue(ctx)
    ParseUtil.addRelatedElement(
        featureValue,
        visitSatisfactionReferenceExpression(ctx.satisfactionReferenceExpression()) as Element
    )

    return featureValue
}

internal fun SysMLV2Visitor.Companion.visitSatisfactionReferenceExpression(ctx: SatisfactionReferenceExpressionContext?): Element? {
    if (ctx == null) return null

    val featureReferenceExpression: FeatureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
    ParseUtil.addRelationship(
        featureReferenceExpression,
        visitFeatureChainMember(ctx.featureChainMember()) as Relationship
    )

    return featureReferenceExpression
}

internal fun SysMLV2Visitor.Companion.visitConcernDefinition(ctx: ConcernDefinitionContext?): Element? {
    if (ctx == null) return null
    val concernDefinition = registry.registerConcernDefinition(ctx)
    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), concernDefinition)
    visitDefinitionDeclaration(ctx.definitionDeclaration(), concernDefinition)
    visitRequirementBody(ctx.requirementBody(), concernDefinition)
    return concernDefinition
}

internal fun SysMLV2Visitor.Companion.visitConcernUsage(ctx: ConcernUsageContext?): Element? {
    if (ctx == null) return null
    val concernUsage = registry.registerConcernUsage(ctx)
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), concernUsage)
    visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), concernUsage)
    visitRequirementBody(ctx.requirementBody(), concernUsage)
    return concernUsage
}