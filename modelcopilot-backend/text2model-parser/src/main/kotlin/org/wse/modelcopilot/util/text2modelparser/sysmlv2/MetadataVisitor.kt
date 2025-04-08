package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.OwningMembership
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.MetadataUsage
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil

/**
 * Metadata相关文法的visitor
 */


internal fun SysMLV2Visitor.Companion.visitMetadataDefinition(ctx: MetadataDefinitionContext?): Element? {
    if (ctx == null) return null
    val metadataDefinition = registry.registerMetadataDefinition(ctx)

    if (ctx.isAbstract != null) metadataDefinition.isAbstract = true
    ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordCtx ->
        visitDefinitionExtensionKeyword(definitionExtensionKeywordCtx, metadataDefinition)
    }
    visitDefinition(ctx.definition(), metadataDefinition)
    return metadataDefinition
}

internal fun SysMLV2Visitor.Companion.visitPrefixMetadataAnnotation(ctx: PrefixMetadataAnnotationContext?): Element? {
    if (ctx == null) return null

    val annotation = registry.registerAnnotation(ctx)
    visitPrefixMetadataUsage((ctx.prefixMetadataUsage())).let {
        annotation.annotatingElement = it
        ParseUtil.addRelatedElement(annotation, it)
    }
    return annotation
}

internal fun SysMLV2Visitor.Companion.visitPrefixMetadataMember(ctx: PrefixMetadataMemberContext?): OwningMembership? {
    if (ctx == null) return null
    val owningMembership = registry.registerOwningMembership(ctx)
    ParseUtil.addRelatedElement(owningMembership, visitPrefixMetadataUsage(ctx.prefixMetadataUsage()))
    return owningMembership
}

internal fun SysMLV2Visitor.Companion.visitPrefixMetadataUsage(ctx: PrefixMetadataUsageContext): MetadataUsage {
    val metadataUsage: MetadataUsage = registry.registerMetadataUsage(ctx)
    ParseUtil.addRelationship(metadataUsage, visitOwnedFeatureTyping(ctx.ownedFeatureTyping()) as Relationship)
    return metadataUsage
}

internal fun SysMLV2Visitor.Companion.visitMetadataUsage(ctx: MetadataUsageContext?): Element? {
    if (ctx == null) return null
    val metadataUsage = registry.registerMetadataUsage(ctx)

    ctx.usageExtensionKeyword().forEach {
        visitUsageExtensionKeyword(it, metadataUsage)
    }
    visitMetadataUsageDeclaration(ctx.metadataUsageDeclaration(), metadataUsage)
    ctx.annotation().forEach {
        val annotation = visitAnnotation(it)
        metadataUsage.annotation.add(annotation)
        ParseUtil.addRelationship(metadataUsage, annotation as Relationship)
    }
    visitMetadataBody(ctx.metadataBody(), metadataUsage)

    return metadataUsage
}

internal fun SysMLV2Visitor.Companion.visitMetadataUsageDeclaration(
    ctx: MetadataUsageDeclarationContext?,
    metadataUsage: MetadataUsage
) {
    if (ctx == null) return
    if (ctx.identification() != null) visitIdentification(ctx.identification(), metadataUsage)
    ParseUtil.addRelationship(metadataUsage, visitOwnedFeatureTyping(ctx.ownedFeatureTyping()) as Relationship)
}

internal fun SysMLV2Visitor.Companion.visitMetadataBody(ctx: MetadataBodyContext?, usage: Usage) {
    if (ctx != null && ctx.SEMI() == null) {
        registry.enterNamespace(usage)
        ctx.definitionMember()?.forEach { definitionMemberContext ->
            visitDefinitionMember(definitionMemberContext).let {
                ParseUtil.addRelationship(usage, it as Relationship)
            }
        }
        ctx.metadataBodyUsageMember()?.forEach { metadataBodyUsageMemberContext ->
            visitMetadataBodyUsageMember(metadataBodyUsageMemberContext).let {
                ParseUtil.addRelationship(usage, it as Relationship)
            }
        }
        ctx.aliasMember()?.forEach { aliasMemberContext ->
            visitAliasMember(aliasMemberContext).let {
                ParseUtil.addRelationship(usage, it as Relationship)
            }
        }
        ctx.importRule()?.forEach { importRuleContext ->
            visitImportRule(importRuleContext).let {
                ParseUtil.addRelationship(usage, it as Relationship)
            }
        }
        registry.exitNamespace(ctx)
    }
}

internal fun SysMLV2Visitor.Companion.visitMetadataBodyUsageMember(ctx: MetadataBodyUsageMemberContext?): Element? {
    if (ctx == null) return null
    val featureMembership = registry.registerFeatureMembership(ctx)
    ParseUtil.addRelatedElement(featureMembership, visitMetadataBodyUsage(ctx.metadataBodyUsage())!!)
    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitMetadataBodyUsage(ctx: MetadataBodyUsageContext?): Element? {
    if (ctx == null) return null
    val referenceUsage = registry.registerReferenceUsage(ctx)
    ParseUtil.addRelationship(referenceUsage, visitOwnedRedefinition(ctx.ownedRedefinition()) as Relationship)
    ctx.featureSpecializationPart()?.let { visitFeatureSpecializationPart(it, referenceUsage) }
    ctx.valuePart()?.let { visitValuePart(it, referenceUsage) }
    visitMetadataBody(ctx.metadataBody(), referenceUsage)
    return referenceUsage
}

internal fun SysMLV2Visitor.Companion.visitExtendedDefinition(ctx: ExtendedDefinitionContext?): Element? {
    if (ctx == null) return null
    val definition = registry.registerDefinition(ctx)
    visitBasicDefinitionPrefix(ctx.basicDefinitionPrefix(), definition)
    ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordContext ->
        visitDefinitionExtensionKeyword(definitionExtensionKeywordContext, definition)
    }
    visitDefinition(ctx.definition(), definition)
    return definition
}

internal fun SysMLV2Visitor.Companion.visitExtendedUsage(ctx: ExtendedUsageContext?): Element? {
    if (ctx == null) return null
    val usage = registry.registerUsage(ctx)
    visitUnextendedUsagePrefix(ctx.unextendedUsagePrefix(), usage)
    ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
        visitUsageExtensionKeyword(usageExtensionKeywordContext, usage)
    }
    visitUsage(ctx.usage(), usage)
    return usage
}