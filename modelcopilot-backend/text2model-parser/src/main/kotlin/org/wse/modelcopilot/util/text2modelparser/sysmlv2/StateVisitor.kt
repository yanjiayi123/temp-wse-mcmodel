package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.EndFeatureMembership
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Type
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

/**
 * state相关文法的visitor
 */


internal fun SysMLV2Visitor.Companion.visitStateDefinition(ctx: StateDefinitionContext?): Element? {
    if (ctx == null) return null

    val stateDefinition = registry.registerStateDefinition(ctx)

    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), stateDefinition)
    visitDefinitionDeclaration(ctx.definitionDeclaration(), stateDefinition)
    visitStateDefBody(ctx.stateDefBody(), stateDefinition)
    return stateDefinition
}

internal fun SysMLV2Visitor.Companion.visitStateDefBody(ctx: StateDefBodyContext?, stateDefinition: StateDefinition) {
    if (ctx == null) return

    if (ctx.SEMI() != null) return

    stateDefinition.isParallel = false
    ctx.isParallel?.let { stateDefinition.isParallel = true }

    registry.enterNamespace(stateDefinition)
    ctx.stateBodyItem().forEach { stateBodyItemCtx ->
        visitStateBodyItem(stateBodyItemCtx, stateDefinition)
    }
    registry.exitNamespace(ctx)
}

internal fun SysMLV2Visitor.Companion.visitStateBodyPart(ctx: StateBodyPartContext?, type: Type) {
    ctx?.stateBodyItem()?.forEach { stateBodyItemCtx ->
        visitStateBodyItem(stateBodyItemCtx, type)
    }
}

internal fun SysMLV2Visitor.Companion.visitStateBodyItem(ctx: StateBodyItemContext?, type: Type) {
    if (ctx == null) return
    when {
        ctx.nonBehaviorBodyItem() != null -> visitNonBehaviorBodyItem(ctx.nonBehaviorBodyItem(), type)
        ctx.behaviorUsageMember() != null -> {
            visitSourceSuccessionMember(ctx.sourceSuccessionMember())?.let {
                ParseUtil.addRelationship(type, it as Relationship)
            }
            ParseUtil.addRelationship(type, visitBehaviorUsageMember(ctx.behaviorUsageMember()) as Relationship)
            ctx.targetTransitionUsageMember().forEach { targetTransitionUsageMemberCtx ->
                ParseUtil.addRelationship(
                    type,
                    visitTargetTransitionUsageMember(targetTransitionUsageMemberCtx) as Relationship
                )
            }
        }

        ctx.transitionUsageMember() != null -> ParseUtil.addRelationship(
            type,
            visitTransitionUsageMember(ctx.transitionUsageMember()) as Relationship
        )

        ctx.entryActionMember() != null -> {
            ParseUtil.addRelationship(type, visitEntryActionMember(ctx.entryActionMember()) as Relationship)
            ctx.entryTransitionMember().forEach { entryTransitionMemberCtx ->
                ParseUtil.addRelationship(
                    type,
                    visitEntryTransitionMember(entryTransitionMemberCtx) as Relationship
                )
            }
        }

        ctx.doActionMember() != null -> ParseUtil.addRelationship(
            type,
            visitDoActionMember(ctx.doActionMember()) as Relationship
        )

        ctx.exitActionMember() != null -> ParseUtil.addRelationship(
            type,
            visitExitActionMember(ctx.exitActionMember()) as Relationship
        )
    }
}

internal fun SysMLV2Visitor.Companion.visitEntryActionMember(ctx: EntryActionMemberContext?): Element? {
    if (ctx == null) return null

    val stateSubactionMembership = registry.registerStateSubactionMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), stateSubactionMembership)
    stateSubactionMembership.kind = SysMLV2ParseUtil.stateSubactionKindFromStr("entry")
    visitStateActionUsage(ctx.stateActionUsage())?.let { ParseUtil.addRelatedElement(stateSubactionMembership, it) }

    return stateSubactionMembership
}


internal fun SysMLV2Visitor.Companion.visitDoActionMember(ctx: DoActionMemberContext?): Element? {
    if (ctx == null) return null

    val stateSubactionMembership = registry.registerStateSubactionMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), stateSubactionMembership)
    stateSubactionMembership.kind = SysMLV2ParseUtil.stateSubactionKindFromStr("do")
    visitStateActionUsage(ctx.stateActionUsage())?.let { ParseUtil.addRelatedElement(stateSubactionMembership, it) }

    return stateSubactionMembership
}

internal fun SysMLV2Visitor.Companion.visitExitActionMember(ctx: ExitActionMemberContext?): Element? {
    if (ctx == null) return null

    val stateSubactionMembership = registry.registerStateSubactionMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), stateSubactionMembership)
    stateSubactionMembership.kind = SysMLV2ParseUtil.stateSubactionKindFromStr("exit")
    visitStateActionUsage(ctx.stateActionUsage())?.let { ParseUtil.addRelatedElement(stateSubactionMembership, it) }

    return stateSubactionMembership
}

internal fun SysMLV2Visitor.Companion.visitEntryTransitionMember(ctx: EntryTransitionMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), featureMembership)
    when {
        ctx.guardedTargetSuccession() != null -> featureMembership.ownedRelatedElement.add(
            visitGuardedTargetSuccession(ctx.guardedTargetSuccession()) as Element
        )

        ctx.transitionSuccession() != null -> featureMembership.ownedRelatedElement.add(
            visitTransitionSuccession(
                ctx.transitionSuccession()
            ) as Element
        )
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitStateActionUsage(ctx: StateActionUsageContext?): Element? {
    if (ctx == null) return null

    if (ctx.SEMI() != null) {
        val actionUsage = registry.registerActionUsage(ctx)
        return actionUsage
    }
    return when {
        ctx.statePerformActionUsage() != null -> visitStatePerformActionUsage(ctx.statePerformActionUsage())
        ctx.stateAcceptActionUsage() != null -> visitStateAcceptActionUsage(ctx.stateAcceptActionUsage())
        ctx.stateSendActionUsage() != null -> visitStateSendActionUsage(ctx.stateSendActionUsage())
        ctx.stateAssignmentActionUsage() != null -> visitStateAssignmentActionUsage(ctx.stateAssignmentActionUsage())
        else -> throw ParsingException("StateActionUsage", ctx, registry.file.name)
    }
}

internal fun SysMLV2Visitor.Companion.visitStatePerformActionUsage(ctx: StatePerformActionUsageContext): PerformActionUsage {
    val performActionUsage = registry.registerPerformActionUsage(ctx)
    visitPerformActionUsageDeclaration(ctx.performActionUsageDeclaration(), performActionUsage)
    visitActionBody(ctx.actionBody(), performActionUsage)
    return performActionUsage
}

internal fun SysMLV2Visitor.Companion.visitStateAcceptActionUsage(ctx: StateAcceptActionUsageContext): AcceptActionUsage {
    val acceptActionUsage = registry.registerAcceptActionUsage(ctx)
    visitAcceptNodeDeclaration(ctx.acceptNodeDeclaration(), acceptActionUsage)
    visitActionBody(ctx.actionBody(), acceptActionUsage)
    return acceptActionUsage
}

internal fun SysMLV2Visitor.Companion.visitStateSendActionUsage(ctx: StateSendActionUsageContext): SendActionUsage {
    val sendActionUsage = registry.registerSendActionUsage(ctx)
    visitSendNodeDeclaration(ctx.sendNodeDeclaration(), sendActionUsage)
    visitActionBody(ctx.actionBody(), sendActionUsage)
    return sendActionUsage
}

internal fun SysMLV2Visitor.Companion.visitStateAssignmentActionUsage(ctx: StateAssignmentActionUsageContext): AssignmentActionUsage {
    val assignmentActionUsage = registry.registerAssignmentActionUsage(ctx)
    visitAssignmentNodeDeclaration(ctx.assignmentNodeDeclaration(), assignmentActionUsage)
    visitActionBody(ctx.actionBody(), assignmentActionUsage)
    return assignmentActionUsage
}

internal fun SysMLV2Visitor.Companion.visitTransitionUsageMember(ctx: TransitionUsageMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), featureMembership)
    visitTransitionUsage(ctx.transitionUsage())?.let { ParseUtil.addRelatedElement(featureMembership, it) }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitTargetTransitionUsageMember(ctx: TargetTransitionUsageMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), featureMembership)
    visitTargetTransitionUsage(ctx.targetTransitionUsage())?.let {
        ParseUtil.addRelatedElement(
            featureMembership,
            it
        )
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitStateUsage(ctx: StateUsageContext?): Element? {
    if (ctx == null) return null

    val stateUsage = registry.registerStateUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), stateUsage)
    visitActionUsageDeclaration(ctx.actionUsageDeclaration(), stateUsage)
    visitStateUsageBody(ctx.stateUsageBody(), stateUsage)

    return stateUsage
}

internal fun SysMLV2Visitor.Companion.visitStateUsageBody(ctx: StateUsageBodyContext?, stateUsage: StateUsage) {
    if (ctx == null) return

    when {
        ctx.SEMI() != null -> return
        ctx.stateBodyPart() != null -> {
            stateUsage.isParallel = false
            ctx.PARALLEL()?.let { stateUsage.isParallel = true }

            registry.enterNamespace(stateUsage)
            visitStateBodyPart(ctx.stateBodyPart(), stateUsage)
            registry.exitNamespace(ctx)
        }
    }
}

internal fun SysMLV2Visitor.Companion.visitExhibitStateUsage(ctx: ExhibitStateUsageContext?): Element? {
    if (ctx == null) return null

    val exhibitStateUsage = registry.registerExhibitStateUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), exhibitStateUsage)
    if (ctx.STATE() != null) {
        visitUsageDeclaration(ctx.usageDeclaration(), exhibitStateUsage)
    } else {
        visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let {
            ParseUtil.addRelationship(exhibitStateUsage, it as Relationship)
        }
        visitFeatureSpecializationPart(ctx.featureSpecializationPart(), exhibitStateUsage)
    }
    visitValuePart(ctx.valuePart(), exhibitStateUsage)
    visitStateUsageBody(ctx.stateUsageBody(), exhibitStateUsage)

    return exhibitStateUsage
}

internal fun SysMLV2Visitor.Companion.visitTransitionUsage(ctx: TransitionUsageContext?): Element? {
    if (ctx == null) return null

    val transitionUsage = registry.registerTransitionUsage(ctx)

    if (ctx.FIRST() != null) {
        visitUsageDeclaration(ctx.usageDeclaration(), transitionUsage)
    }
    registry.enterNamespace(transitionUsage)

    ParseUtil.addRelationship(transitionUsage, visitFeatureChainMember(ctx.featureChainMember()) as Relationship)
    ctx.emptyParameterMember().forEach {
        ParseUtil.addRelationship(transitionUsage, visitEmptyParameterMember(it))
    }
    visitTriggerActionMember(ctx.triggerActionMember())?.let {
        ParseUtil.addRelationship(
            transitionUsage,
            it as Relationship
        )
    }
    visitGuardExpressionMember(ctx.guardExpressionMember())?.let {
        ParseUtil.addRelationship(
            transitionUsage,
            it as Relationship
        )
    }
    visitEffectBehaviorMember(ctx.effectBehaviorMember())?.let {
        ParseUtil.addRelationship(
            transitionUsage,
            it as Relationship
        )
    }
    visitTransitionSuccessionMember(ctx.transitionSuccessionMember())?.let {
        transitionUsage.ownedRelationship.add(
            it as Relationship
        )
    }
    visitActionBody(ctx.actionBody(), transitionUsage)
    registry.exitNamespace(ctx)

    return transitionUsage
}

internal fun SysMLV2Visitor.Companion.visitTargetTransitionUsage(ctx: TargetTransitionUsageContext?): Element? {
    if (ctx == null) return null

    val transitionUsage = registry.registerTransitionUsage(ctx)
    ctx.emptyParameterMember().forEach {
        ParseUtil.addRelationship(transitionUsage, visitEmptyParameterMember(it))
    }

    visitTriggerActionMember(ctx.triggerActionMember())?.let {
        ParseUtil.addRelationship(
            transitionUsage,
            it as Relationship
        )
    }
    visitGuardExpressionMember(ctx.guardExpressionMember())?.let {
        ParseUtil.addRelationship(
            transitionUsage,
            it as Relationship
        )
    }
    visitEffectBehaviorMember(ctx.effectBehaviorMember())?.let {
        ParseUtil.addRelationship(
            transitionUsage,
            it as Relationship
        )
    }
    visitTransitionSuccessionMember(ctx.transitionSuccessionMember())?.let {
        transitionUsage.ownedRelationship.add(
            it as Relationship
        )
    }
    visitActionBody(ctx.actionBody(), transitionUsage)

    return transitionUsage
}

internal fun SysMLV2Visitor.Companion.visitTriggerActionMember(ctx: TriggerActionMemberContext?): Element? {
    if (ctx == null) return null

    val transitionFeatureMembership = registry.registerTransitionFeatureMembership(ctx)

    transitionFeatureMembership.kind = SysMLV2ParseUtil.transitionFeatureKindFromStr(ctx.ACCEPT().text)
    visitTriggerAction(ctx.triggerAction())?.let { ParseUtil.addRelatedElement(transitionFeatureMembership, it) }

    return transitionFeatureMembership
}

internal fun SysMLV2Visitor.Companion.visitTriggerAction(ctx: TriggerActionContext?): Element? {
    if (ctx == null) return null

    val acceptActionUsage = registry.registerAcceptActionUsage(ctx)

    visitAcceptParameterPart(ctx.acceptParameterPart(), acceptActionUsage)

    return acceptActionUsage
}

internal fun SysMLV2Visitor.Companion.visitGuardExpressionMember(ctx: GuardExpressionMemberContext?): Element? {
    if (ctx == null) return null

    val transitionFeatureMembership = registry.registerTransitionFeatureMembership(ctx)

    transitionFeatureMembership.kind = SysMLV2ParseUtil.transitionFeatureKindFromStr(ctx.IF().text)
    visitOwnedExpression(ctx.ownedExpression())?.let {
        ParseUtil.addRelatedElement(
            transitionFeatureMembership,
            it
        )
    }

    return transitionFeatureMembership
}

internal fun SysMLV2Visitor.Companion.visitEffectBehaviorMember(ctx: EffectBehaviorMemberContext?): Element? {
    if (ctx == null) return null

    val transitionFeatureMembership = registry.registerTransitionFeatureMembership(ctx)

    transitionFeatureMembership.kind = SysMLV2ParseUtil.transitionFeatureKindFromStr(ctx.DO().text)
    visitEffectBehaviorUsage(ctx.effectBehaviorUsage())?.let {
        transitionFeatureMembership.ownedRelatedElement.add(
            it
        )
    }

    return transitionFeatureMembership
}

internal fun SysMLV2Visitor.Companion.visitEffectBehaviorUsage(ctx: EffectBehaviorUsageContext?): Element? {
    if (ctx == null) return null

    if (ctx.emptyActionUsage() != null) {
        val actionUsage = registry.registerActionUsage(ctx)
        return actionUsage
    }

    return when {
        ctx.transitionPerformActionUsage() != null -> visitTransitionPerformActionUsage(ctx.transitionPerformActionUsage())
        ctx.transitionAcceptActionUsage() != null -> visitTransitionAcceptActionUsage(ctx.transitionAcceptActionUsage())
        ctx.transitionSendActionUsage() != null -> visitTransitionSendActionUsage(ctx.transitionSendActionUsage())
        ctx.transitionAssignmentActionUsage() != null -> visitTransitionAssignmentActionUsage(ctx.transitionAssignmentActionUsage())
        else -> throw ParsingException("EffectBehaviorUsage", ctx, registry.file.name)
    }
}

internal fun SysMLV2Visitor.Companion.visitTransitionPerformActionUsage(ctx: TransitionPerformActionUsageContext): PerformActionUsage {
    val performActionUsage = registry.registerPerformActionUsage(ctx)
    visitPerformActionUsageDeclaration(ctx.performActionUsageDeclaration(), performActionUsage)
    ctx.actionBodyItem().forEach {
        visitActionBodyItem(it, performActionUsage)
    }
    return performActionUsage
}

internal fun SysMLV2Visitor.Companion.visitTransitionAcceptActionUsage(ctx: TransitionAcceptActionUsageContext): AcceptActionUsage {
    val acceptActionUsage = registry.registerAcceptActionUsage(ctx)
    visitAcceptNodeDeclaration(ctx.acceptNodeDeclaration(), acceptActionUsage)
    ctx.actionBodyItem().forEach {
        visitActionBodyItem(it, acceptActionUsage)
    }
    return acceptActionUsage
}

internal fun SysMLV2Visitor.Companion.visitTransitionSendActionUsage(ctx: TransitionSendActionUsageContext): SendActionUsage {
    val sendActionUsage = registry.registerSendActionUsage(ctx)
    visitSendNodeDeclaration(ctx.sendNodeDeclaration(), sendActionUsage)
    ctx.actionBodyItem().forEach {
        visitActionBodyItem(it, sendActionUsage)
    }
    return sendActionUsage
}

internal fun SysMLV2Visitor.Companion.visitTransitionAssignmentActionUsage(ctx: TransitionAssignmentActionUsageContext): AssignmentActionUsage {
    val assignmentActionUsage = registry.registerAssignmentActionUsage(ctx)
    visitAssignmentNodeDeclaration(ctx.assignmentNodeDeclaration(), assignmentActionUsage)
    ctx.actionBodyItem().forEach {
        visitActionBodyItem(it, assignmentActionUsage)
    }
    return assignmentActionUsage
}

internal fun SysMLV2Visitor.Companion.visitTransitionSuccessionMember(ctx: TransitionSuccessionMemberContext?): Element? {
    if (ctx == null) return null

    val owningMembership = registry.registerOwningMembership(ctx)

    visitTransitionSuccession(ctx.transitionSuccession())?.let { ParseUtil.addRelatedElement(owningMembership, it) }

    return owningMembership
}

internal fun SysMLV2Visitor.Companion.visitTransitionSuccession(ctx: TransitionSuccessionContext?): Element? {
    if (ctx == null) return null

    val successionAsUsage = registry.registerSuccessionAsUsage(ctx)

    visitEmptyEndMember(ctx.emptyEndMember()).let {
        ParseUtil.addRelationship(
            successionAsUsage,
            it as Relationship
        )
    }
    visitConnectorEndMember(ctx.connectorEndMember())?.let {
        ParseUtil.addRelationship(
            successionAsUsage,
            it as Relationship
        )
    }

    return successionAsUsage
}

internal fun SysMLV2Visitor.Companion.visitEmptyEndMember(ctx: EmptyEndMemberContext): EndFeatureMembership {
    val endFeatureMembership = registry.registerEndFeatureMembership(ctx)
    val referenceUsage = registry.registerReferenceUsage(ctx)
    ParseUtil.addRelatedElement(endFeatureMembership, referenceUsage)
    return endFeatureMembership
}