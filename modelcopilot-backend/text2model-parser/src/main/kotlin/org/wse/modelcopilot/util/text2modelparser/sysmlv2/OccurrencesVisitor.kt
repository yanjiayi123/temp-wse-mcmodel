package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.EndFeatureMembership
import org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureMembership
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.OccurrenceDefinition
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.OccurrenceUsage
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ReferenceUsage
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.SuccessionAsUsage
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil

/**
 * Occurrences相关文法的visitor
 */


internal fun SysMLV2Visitor.Companion.visitOccurrenceDefinitionPrefix(
    ctx: OccurrenceDefinitionPrefixContext?,
    occurrenceDefinition: OccurrenceDefinition
) {
    if (ctx == null) return
    visitBasicDefinitionPrefix(ctx.basicDefinitionPrefix(), occurrenceDefinition)
    if (ctx.isIndividual != null) occurrenceDefinition.isIndividual = true
    ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordCtx ->
        visitDefinitionExtensionKeyword(definitionExtensionKeywordCtx, occurrenceDefinition)
    }
}

internal fun SysMLV2Visitor.Companion.visitOccurrenceDefinition(ctx: OccurrenceDefinitionContext?): Element? {
    if (ctx == null) return null
    val occurrenceDefinition = registry.registerOccurrenceDefinition(ctx)
    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), occurrenceDefinition)
    visitDefinition(ctx.definition(), occurrenceDefinition)
    return occurrenceDefinition
}

internal fun SysMLV2Visitor.Companion.visitIndividualDefinition(ctx: IndividualDefinitionContext?): Element? {
    if (ctx == null) return null
    val occurrenceDefinition: OccurrenceDefinition = registry.registerOccurrenceDefinition(ctx)

    visitBasicDefinitionPrefix(ctx.basicDefinitionPrefix(), occurrenceDefinition)
    if (ctx.isIndividual != null) occurrenceDefinition.isIndividual = true
    ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordCtx ->
        visitDefinitionExtensionKeyword(definitionExtensionKeywordCtx, occurrenceDefinition)
    }
    visitDefinition(ctx.definition(), occurrenceDefinition)
    return occurrenceDefinition
}

internal fun SysMLV2Visitor.Companion.visitOccurrenceUsagePrefix(
    ctx: OccurrenceUsagePrefixContext?,
    occurrenceUsage: OccurrenceUsage
) {
    if (ctx == null) return
    visitEndUsagePrefix(ctx.endUsagePrefix(), occurrenceUsage)
    visitBasicUsagePrefix(ctx.basicUsagePrefix(), occurrenceUsage)
    if (ctx.isIndividual != null) occurrenceUsage.isIndividual = true
    if (ctx.kind != null) occurrenceUsage.portionKind = SysMLV2ParseUtil.portionKindFromStr(ctx.kind.text)
    ctx.usageExtensionKeyword().forEach { usageExtensionKeywordCtx ->
        visitUsageExtensionKeyword(usageExtensionKeywordCtx, occurrenceUsage)
    }
}

internal fun SysMLV2Visitor.Companion.visitOccurrenceUsage(ctx: OccurrenceUsageContext?): Element? {
    if (ctx == null) return null
    val occurrenceUsage = registry.registerOccurrenceUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), occurrenceUsage)
    visitUsage(ctx.usage(), occurrenceUsage)

    return occurrenceUsage
}

internal fun SysMLV2Visitor.Companion.visitIndividualUsage(ctx: IndividualUsageContext?): Element? {
    if (ctx == null) return null
    val occurrenceUsage = registry.registerOccurrenceUsage(ctx)

    visitBasicUsagePrefix(ctx.basicUsagePrefix(), occurrenceUsage)
    occurrenceUsage.isIndividual = true
    ctx.usageExtensionKeyword().forEach { usageExtensionKeywordCtx ->
        visitUsageExtensionKeyword(usageExtensionKeywordCtx, occurrenceUsage)
    }
    visitUsage(ctx.usage(), occurrenceUsage)

    return occurrenceUsage
}

internal fun SysMLV2Visitor.Companion.visitPortionUsage(ctx: PortionUsageContext?): Element? {
    if (ctx == null) return null
    val occurrenceUsage = registry.registerOccurrenceUsage(ctx)

    visitBasicUsagePrefix(ctx.basicUsagePrefix(), occurrenceUsage)
    if (ctx.isIndividual != null) occurrenceUsage.isIndividual = true
    occurrenceUsage.portionKind = SysMLV2ParseUtil.portionKindFromStr(ctx.kind.text)
    ctx.usageExtensionKeyword().forEach { usageExtensionKeywordCtx ->
        visitUsageExtensionKeyword(usageExtensionKeywordCtx, occurrenceUsage)
    }
    visitUsage(ctx.usage(), occurrenceUsage)

    return occurrenceUsage
}

internal fun SysMLV2Visitor.Companion.visitEventOccurrenceUsage(ctx: EventOccurrenceUsageContext?): Element? {
    if (ctx == null) return null
    val occurrenceUsage = registry.registerOccurrenceUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), occurrenceUsage)
    if (ctx.ownedReferenceSubsetting() != null) {
        ParseUtil.addRelationship(
            occurrenceUsage,
            visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
        )
        if (ctx.featureSpecializationPart() != null) {
            visitFeatureSpecializationPart(ctx.featureSpecializationPart(), occurrenceUsage)
        }
    } else {
        if (ctx.usageDeclaration() != null) {
            visitUsageDeclaration(ctx.usageDeclaration(), occurrenceUsage)
        }
    }
    visitUsageCompletion(ctx.usageCompletion(), occurrenceUsage)

    return occurrenceUsage
}

internal fun SysMLV2Visitor.Companion.visitSourceSuccessionMember(ctx: SourceSuccessionMemberContext?): FeatureMembership? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)
    ParseUtil.addRelatedElement(featureMembership, visitSourceSuccession(ctx.sourceSuccession()))
    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitSourceSuccession(ctx: SourceSuccessionContext): SuccessionAsUsage {
    val successionAsUsage = registry.registerSuccessionAsUsage(ctx)
    ParseUtil.addRelationship(successionAsUsage, visitSourceEndMember(ctx.sourceEndMember()))
    return successionAsUsage
}

internal fun SysMLV2Visitor.Companion.visitSourceEndMember(ctx: SourceEndMemberContext): EndFeatureMembership {
    val endFeatureMembership = registry.registerEndFeatureMembership(ctx)
    ParseUtil.addRelatedElement(endFeatureMembership, visitSourceEnd(ctx.sourceEnd()))
    return endFeatureMembership
}

internal fun SysMLV2Visitor.Companion.visitSourceEnd(ctx: SourceEndContext): ReferenceUsage {
    val referenceUsage = registry.registerReferenceUsage(ctx)
    ctx.ownedMultiplicity()?.let {
        ParseUtil.addRelationship(referenceUsage, visitOwnedMultiplicity(it) as Relationship)
    }
    return referenceUsage
}