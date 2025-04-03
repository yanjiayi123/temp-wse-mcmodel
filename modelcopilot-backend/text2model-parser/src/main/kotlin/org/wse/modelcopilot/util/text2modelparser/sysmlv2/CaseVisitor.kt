package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Type
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RequirementConstraintKind
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

/**
 * Case相关文法的visitor
 */


internal fun SysMLV2Visitor.Companion.visitCaseDefinition(ctx: CaseDefinitionContext?): Element? {
    if (ctx == null) return null
    val caseDefinition = registry.registerCaseDefinition(ctx)

    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), caseDefinition)
    visitDefinitionDeclaration(ctx.definitionDeclaration(), caseDefinition)
    visitCaseBody(ctx.caseBody(), caseDefinition)

    return caseDefinition
}

internal fun SysMLV2Visitor.Companion.visitCaseBody(ctx: CaseBodyContext?, type: Type) {
    if (ctx == null) return
    registry.enterNamespace(type)
    ctx.caseBodyItem()?.forEach { caseBodyItemCtx ->
        visitCaseBodyItem(caseBodyItemCtx, type)
    }
    if (ctx.resultExpressionMember() != null) {
        ParseUtil.addRelationship(type, visitResultExpressionMember(ctx.resultExpressionMember()) as Relationship)
    }
    registry.exitNamespace(ctx)
}

internal fun SysMLV2Visitor.Companion.visitCaseBodyItem(ctx: CaseBodyItemContext?, type: Type) {
    if (ctx == null) return
    when {
        ctx.calculationBodyItem() != null -> visitCalculationBodyItem(ctx.calculationBodyItem(), type)
        ctx.subjectMember() != null -> ParseUtil.addRelationship(
            type,
            visitSubjectMember(ctx.subjectMember()) as Relationship
        )

        ctx.actorMember() != null -> ParseUtil.addRelationship(
            type,
            visitActorMember(ctx.actorMember()) as Relationship
        )

        ctx.objectiveMember() != null -> ParseUtil.addRelationship(
            type,
            visitObjectiveMember(ctx.objectiveMember()) as Relationship
        )

        else -> throw ParsingException("CaseBodyItem", ctx, registry.file.name)
    }
}

internal fun SysMLV2Visitor.Companion.visitObjectiveMember(ctx: ObjectiveMemberContext?): Element? {
    if (ctx == null) return null
    val objectiveMembership = registry.registerObjectiveMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), objectiveMembership)
    ParseUtil.addRelatedElement(
        objectiveMembership,
        visitObjectiveRequirementUsage(ctx.objectiveRequirementUsage())!!
    )

    return objectiveMembership
}

internal fun SysMLV2Visitor.Companion.visitObjectiveRequirementUsage(ctx: ObjectiveRequirementUsageContext?): Element? {
    if (ctx == null) return null
    val objectiveRequirementUsage = registry.registerRequirementUsage(ctx)

    ctx.usageExtensionKeyword().forEach { usageExtensionKeywordCtx ->
        visitUsageExtensionKeyword(usageExtensionKeywordCtx, objectiveRequirementUsage)
    }
    visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), objectiveRequirementUsage)
    visitRequirementBody(ctx.requirementBody(), objectiveRequirementUsage)

    return objectiveRequirementUsage
}

internal fun SysMLV2Visitor.Companion.visitCaseUsage(ctx: CaseUsageContext?): Element? {
    if (ctx == null) return null
    val caseUsage = registry.registerCaseUsage(ctx)
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), caseUsage)
    visitActionUsageDeclaration(ctx.actionUsageDeclaration(), caseUsage)
    visitCaseBody(ctx.caseBody(), caseUsage)
    return caseUsage
}

internal fun SysMLV2Visitor.Companion.visitAnalysisCaseDefinition(ctx: AnalysisCaseDefinitionContext?): Element? {
    if (ctx == null) return null
    val analysisCaseDefinition = registry.registerAnalysisCaseDefinition(ctx)
    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), analysisCaseDefinition)
    visitDefinitionDeclaration(ctx.definitionDeclaration(), analysisCaseDefinition)
    visitCaseBody(ctx.caseBody(), analysisCaseDefinition)
    return analysisCaseDefinition
}

internal fun SysMLV2Visitor.Companion.visitAnalysisCaseUsage(ctx: AnalysisCaseUsageContext?): Element? {
    if (ctx == null) return null
    val analysisCaseUsage = registry.registerAnalysisCaseUsage(ctx)
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), analysisCaseUsage)
    visitActionUsageDeclaration(ctx.actionUsageDeclaration(), analysisCaseUsage)
    visitCaseBody(ctx.caseBody(), analysisCaseUsage)
    return analysisCaseUsage
}

internal fun SysMLV2Visitor.Companion.visitVerificationCaseDefinition(ctx: VerificationCaseDefinitionContext?): Element? {
    if (ctx == null) return null
    val verificationCaseDefinition = registry.registerVerificationCaseDefinition(ctx)
    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), verificationCaseDefinition)
    visitDefinitionDeclaration(ctx.definitionDeclaration(), verificationCaseDefinition)
    visitCaseBody(ctx.caseBody(), verificationCaseDefinition)
    return verificationCaseDefinition
}

internal fun SysMLV2Visitor.Companion.visitVerificationCaseUsage(ctx: VerificationCaseUsageContext?): Element? {
    if (ctx == null) return null
    val verificationCaseUsage = registry.registerVerificationCaseUsage(ctx)
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), verificationCaseUsage)
    visitActionUsageDeclaration(ctx.actionUsageDeclaration(), verificationCaseUsage)
    visitCaseBody(ctx.caseBody(), verificationCaseUsage)
    return verificationCaseUsage
}

internal fun SysMLV2Visitor.Companion.visitRequirementVerificationMember(ctx: RequirementVerificationMemberContext?): Element? {
    if (ctx == null) return null
    val requirementVerificationMemberShip = registry.registerRequirementVerificationMembership(ctx)
    visitMemberPrefix(ctx.memberPrefix(), requirementVerificationMemberShip)
    requirementVerificationMemberShip.kind = RequirementConstraintKind.REQUIREMENT //TODO need check
    visitRequirementVerificationUsage(ctx.requirementVerificationUsage())?.let {
        requirementVerificationMemberShip.ownedRelatedElement.add(
            it
        )
    }
    return requirementVerificationMemberShip
}

internal fun SysMLV2Visitor.Companion.visitRequirementVerificationUsage(ctx: RequirementVerificationUsageContext?): Element? {
    if (ctx == null) return null
    val requirementUsage = registry.registerRequirementUsage(ctx)
    ctx.ownedReferenceSubsetting()?.let {
        ParseUtil.addRelationship(
            requirementUsage,
            visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
        )
    }
    ctx.featureSpecialization()?.forEach { featureSpecializationContext ->
        visitFeatureSpecialization(featureSpecializationContext, requirementUsage)
    }
    ctx.usageExtensionKeyword()?.forEach { usageExtensionKeywordContext ->
        visitUsageExtensionKeyword(usageExtensionKeywordContext, requirementUsage)
    }
    ctx.constraintUsageDeclaration()?.let {
        visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), requirementUsage)
    }
    visitRequirementBody(ctx.requirementBody(), requirementUsage)
    return requirementUsage
}

internal fun SysMLV2Visitor.Companion.visitUseCaseDefinition(ctx: UseCaseDefinitionContext?): Element? {
    if (ctx == null) return null
    val useCaseDefinition = registry.registerUseCaseDefinition(ctx)
    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), useCaseDefinition)
    visitDefinitionDeclaration(ctx.definitionDeclaration(), useCaseDefinition)
    visitCaseBody(ctx.caseBody(), useCaseDefinition)
    return useCaseDefinition
}

internal fun SysMLV2Visitor.Companion.visitUseCaseUsage(ctx: UseCaseUsageContext?): Element? {
    if (ctx == null) return null
    val useCaseUsage = registry.registerUseCaseUsage(ctx)
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), useCaseUsage)
    visitActionUsageDeclaration(ctx.actionUsageDeclaration(), useCaseUsage)
    visitCaseBody(ctx.caseBody(), useCaseUsage)
    return useCaseUsage
}

internal fun SysMLV2Visitor.Companion.visitIncludeUseCaseUsage(ctx: IncludeUseCaseUsageContext?): Element? {
    if (ctx == null) return null
    val includeUseCaseUsage = registry.registerIncludeUseCaseUsage(ctx)
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), includeUseCaseUsage)
    if (ctx.ownedReferenceSubsetting() != null) {
        ParseUtil.addRelationship(
            includeUseCaseUsage,
            visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
        )
        if (ctx.featureSpecializationPart() != null) visitFeatureSpecializationPart(
            ctx.featureSpecializationPart(),
            includeUseCaseUsage
        )
    } else if (ctx.usageDeclaration() != null) visitUsageDeclaration(ctx.usageDeclaration(), includeUseCaseUsage)
    if (ctx.valuePart() != null) visitValuePart(ctx.valuePart(), includeUseCaseUsage)
    visitCaseBody(ctx.caseBody(), includeUseCaseUsage)
    return includeUseCaseUsage
}
