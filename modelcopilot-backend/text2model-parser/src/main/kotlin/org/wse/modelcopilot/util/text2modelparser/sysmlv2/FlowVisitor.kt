package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FlowConnectionDefinition
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FlowConnectionUsage
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.finder.RedefineAssignment
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceSubsettingAssignment

/**
 * Flow相关文法的visitor
 */


internal fun SysMLV2Visitor.Companion.visitFlowDefinition(ctx: FlowDefinitionContext?): Element? {
    if (ctx == null) return null
    val flowConnectionDefinition: FlowConnectionDefinition = registry.registerFlowConnectionDefinition(ctx)

    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), flowConnectionDefinition)
    visitDefinition(ctx.definition(), flowConnectionDefinition)

    return flowConnectionDefinition
}

internal fun SysMLV2Visitor.Companion.visitMessage(ctx: MessageContext?): Element? {
    if (ctx == null) return null

    val flowConnectionUsage = registry.registerFlowConnectionUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), flowConnectionUsage)
    visitMessageDeclaration(ctx.messageDeclaration(), flowConnectionUsage)
    visitDefinitionBody(ctx.definitionBody(), flowConnectionUsage)

    return flowConnectionUsage
}

internal fun SysMLV2Visitor.Companion.visitMessageDeclaration(
    ctx: MessageDeclarationContext?,
    flowConnectionUsage: FlowConnectionUsage
) {
    if (ctx == null) return

    visitUsageDeclaration(ctx.usageDeclaration(), flowConnectionUsage)
    visitValuePart(ctx.valuePart(), flowConnectionUsage)
    visitFlowPayloadFeatureMember(ctx.flowPayloadFeatureMember())?.let {
        ParseUtil.addRelationship(
            flowConnectionUsage,
            it as Relationship
        )
    }
    ctx.messageEventMember()?.forEach { messageEventMemberContext ->
        visitMessageEventMember(messageEventMemberContext)?.let {
            ParseUtil.addRelationship(
                flowConnectionUsage,
                it as Relationship
            )
        }
    }
}

internal fun SysMLV2Visitor.Companion.visitMessageEventMember(ctx: MessageEventMemberContext?): Element? {
    if (ctx == null) return null

    val parameterMembership = registry.registerParameterMembership(ctx)

    visitMessageEvent(ctx.messageEvent())?.let { ParseUtil.addRelatedElement(parameterMembership, it) }

    return parameterMembership
}

internal fun SysMLV2Visitor.Companion.visitMessageEvent(ctx: MessageEventContext?): Element? {
    if (ctx == null) return null

    val eventOccurrenceUsage = registry.registerEventOccurrenceUsage(ctx)

    visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let {
        ParseUtil.addRelationship(eventOccurrenceUsage, it as Relationship)
    }

    return eventOccurrenceUsage
}

internal fun SysMLV2Visitor.Companion.visitFlowUsage(ctx: FlowUsageContext?): Element? {
    if (ctx == null) return null

    val flowConnectionUsage = registry.registerFlowConnectionUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), flowConnectionUsage)
    visitFlowDeclaration(ctx.flowDeclaration(), flowConnectionUsage)
    visitDefinitionBody(ctx.definitionBody(), flowConnectionUsage)

    return flowConnectionUsage
}

internal fun SysMLV2Visitor.Companion.visitSuccessionFlowUsage(ctx: SuccessionFlowUsageContext?): Element? {
    if (ctx == null) return null

    val successionFlowConnectionUsage = registry.registerSuccessionFlowConnectionUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), successionFlowConnectionUsage)
    visitFlowDeclaration(ctx.flowDeclaration(), successionFlowConnectionUsage)
    visitDefinitionBody(ctx.definitionBody(), successionFlowConnectionUsage)

    return successionFlowConnectionUsage
}

internal fun SysMLV2Visitor.Companion.visitFlowDeclaration(
    ctx: FlowDeclarationContext?,
    flowConnectionUsage: FlowConnectionUsage
) {
    if (ctx == null) return

    visitUsageDeclaration(ctx.usageDeclaration(), flowConnectionUsage)
    visitValuePart(ctx.valuePart(), flowConnectionUsage)
    if (ctx.OF() != null) {
        visitFlowPayloadFeatureMember(ctx.flowPayloadFeatureMember())?.let {
            ParseUtil.addRelationship(
                flowConnectionUsage,
                it as Relationship
            )
        }
    }
    ctx.flowEndMember()?.forEach { flowEndMemberContext ->
        visitFlowEndMember(flowEndMemberContext)?.let {
            ParseUtil.addRelationship(
                flowConnectionUsage,
                it as Relationship
            )
        }
    }
}

internal fun SysMLV2Visitor.Companion.visitFlowPayloadFeatureMember(ctx: FlowPayloadFeatureMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)

    visitFlowPayloadFeature(ctx.flowPayloadFeature())?.let { ParseUtil.addRelatedElement(featureMembership, it) }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitFlowPayloadFeature(ctx: FlowPayloadFeatureContext?): Element? {
    if (ctx == null) return null

    val itemFeature = registry.registerItemFeature(ctx)
    visitPayloadFeature(ctx.payloadFeature(), itemFeature)

    return itemFeature
}

internal fun SysMLV2Visitor.Companion.visitPayloadFeature(ctx: PayloadFeatureContext?, feature: Feature) {
    if (ctx == null) return

    when {
        ctx.payloadFeatureSpecializationPart() != null -> {
            visitIdentification(ctx.identification(), feature)
            visitPayloadFeatureSpecializationPart(ctx.payloadFeatureSpecializationPart(), feature)
            visitValuePart(ctx.valuePart(), feature)
        }

        (ctx.valuePart() != null) and (ctx.payloadFeatureSpecializationPart() == null) -> {
            visitIdentification(ctx.identification(), feature)
            visitValuePart(ctx.valuePart(), feature)
        }
    }
    visitOwnedFeatureTyping(ctx.ownedFeatureTyping())?.let {
        ParseUtil.addRelationship(
            feature,
            it as Relationship
        )
    }
    visitOwnedMultiplicity(ctx.ownedMultiplicity())?.let { ParseUtil.addRelationship(feature, it as Relationship) }
}

internal fun SysMLV2Visitor.Companion.visitPayloadFeatureSpecializationPart(
    ctx: PayloadFeatureSpecializationPartContext?,
    feature: Feature
) {
    if (ctx == null) return
    ctx.featureSpecialization().forEach { featureSpecializationContext ->
        visitFeatureSpecialization(featureSpecializationContext, feature)
    }
    if (ctx.multiplicityPart() != null) visitMultiplicityPart(ctx.multiplicityPart(), feature)
}

internal fun SysMLV2Visitor.Companion.visitFlowEndMember(ctx: FlowEndMemberContext?): Element? {
    if (ctx == null) return null

    val endFeatureMembership = registry.registerEndFeatureMembership(ctx)

    visitFlowEnd(ctx.flowEnd())?.let { ParseUtil.addRelatedElement(endFeatureMembership, it) }

    return endFeatureMembership
}

internal fun SysMLV2Visitor.Companion.visitFlowEnd(ctx: FlowEndContext?): Element? {
    if (ctx == null) return null

    val itemFlowEnd = registry.registerItemFlowEnd(ctx)

    visitFlowEndSubsetting(ctx.flowEndSubsetting())?.let {
        ParseUtil.addRelationship(
            itemFlowEnd,
            it as Relationship
        )
    }
    visitFlowFeatureMember(
        ctx.flowFeatureMember(),
        ctx.flowEndSubsetting().qualifiedName()
    )?.let { ParseUtil.addRelationship(itemFlowEnd, it as Relationship) }

    return itemFlowEnd
}

internal fun SysMLV2Visitor.Companion.visitFlowEndSubsetting(ctx: FlowEndSubsettingContext?): Element? {
    if (ctx == null) return null

    val referenceSubsetting = registry.registerReferenceSubsetting(ctx)

    if (ctx.qualifiedName() != null) {
        registry.addReferenceAssignment(
            ReferenceSubsettingAssignment(
                registry.getDecl(referenceSubsetting)!!,
                referencedFeatureName = ctx.qualifiedName().text
            ), ctx
        )
    } else {
        visitFeatureChainPrefix(ctx.featureChainPrefix())?.let {
            ParseUtil.addRelatedElement(referenceSubsetting, it)
            referenceSubsetting.referencedFeature = it as Feature
        }
    }

    return referenceSubsetting
}

internal fun SysMLV2Visitor.Companion.visitFeatureChainPrefix(ctx: FeatureChainPrefixContext?): Element? {
    if (ctx == null) return null

    val feature = registry.registerFeature(ctx)

    ctx.ownedFeatureChaining()?.forEach { ownedFeatureChainingContext ->
        visitOwnedFeatureChaining(ownedFeatureChainingContext)?.let {
            ParseUtil.addRelationship(
                feature,
                it as Relationship
            )
        }
    }

    return feature
}

internal fun SysMLV2Visitor.Companion.visitFlowFeatureMember(
    ctx: FlowFeatureMemberContext?,
    targetCtx: ParserRuleContext? = null
): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)

    visitFlowFeature(ctx.flowFeature(), targetCtx)?.let { ParseUtil.addRelatedElement(featureMembership, it) }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitFlowFeature(
    ctx: FlowFeatureContext?,
    targetCtx: ParserRuleContext? = null
): Element? {
    if (ctx == null) return null

    val referenceUsage = registry.registerReferenceUsage(ctx)

    visitFlowFeatureRedefinition(ctx.flowFeatureRedefinition(), targetCtx)?.let {
        ParseUtil.addRelationship(
            referenceUsage,
            it as Relationship
        )
    }

    return referenceUsage
}

internal fun SysMLV2Visitor.Companion.visitFlowFeatureRedefinition(
    ctx: FlowFeatureRedefinitionContext?,
    targetCtx: ParserRuleContext? = null
): Element? {
    if (ctx == null) return null

    val redefinition = registry.registerRedefinition(ctx)

    if (ctx.qualifiedName() != null) {
        registry.addReferenceAssignment(
            RedefineAssignment(
                registry.getDecl(redefinition)!!,
                redefinedFeatureName = ctx.qualifiedName().text,
                targetScopeName = targetCtx?.text?.removeSuffix(".")
            ), ctx
        )
    }

    return redefinition
}
