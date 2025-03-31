package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

/**
 * Action相关文法的visitor
 */

internal fun SysMLV2Visitor.Companion.visitActionDefinition(ctx: ActionDefinitionContext?): Element? {
    if (ctx == null) return null

    val actionDefinition = registry.registerActionDefinition(ctx)

    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), actionDefinition)
    visitDefinitionDeclaration(ctx.definitionDeclaration(), actionDefinition)
    visitActionBody(ctx.actionBody(), actionDefinition)
    return actionDefinition
}

internal fun SysMLV2Visitor.Companion.visitActionBody(ctx: ActionBodyContext?, type: Type) {
    if (ctx == null) return
    if (ctx.SEMI() != null) return

    if (registry.curNamespace != type) {
        registry.enterNamespace(type)
        ctx.actionBodyItem()?.forEach { actionBodyItemContext ->
            visitActionBodyItem(actionBodyItemContext, type)
        }
        registry.exitNamespace(ctx)
    } else {
        ctx.actionBodyItem()?.forEach { actionBodyItemContext ->
            visitActionBodyItem(actionBodyItemContext, type)
        }
    }
}

internal fun SysMLV2Visitor.Companion.visitActionBodyItem(ctx: ActionBodyItemContext?, type: Type) {
    if (ctx == null) return
    when {
        ctx.nonBehaviorBodyItem() != null -> visitNonBehaviorBodyItem(ctx.nonBehaviorBodyItem(), type)
        ctx.initialNodeMember() != null -> ParseUtil.addRelationship(
            type,
            visitInitialNodeMember(ctx.initialNodeMember()) as Relationship
        )

        ctx.actionBehaviorMember() != null -> {
            visitSourceSuccessionMember(ctx.sourceSuccessionMember())?.let {
                ParseUtil.addRelationship(type, it)
            }
            ParseUtil.addRelationship(type, visitActionBehaviorMember(ctx.actionBehaviorMember()) as Relationship)
        }

        ctx.guardedSuccessionMember() != null -> ParseUtil.addRelationship(
            type,
            visitGuardedSuccessionMember(ctx.guardedSuccessionMember()) as Relationship
        )
    }
    ctx.actionTargetSuccessionMember().forEach { actionTargetSuccessionMemberCtx ->
        ParseUtil.addRelationship(
            type,
            visitActionTargetSuccessionMember(actionTargetSuccessionMemberCtx) as Relationship
        )
    }
}

internal fun SysMLV2Visitor.Companion.visitNonBehaviorBodyItem(ctx: NonBehaviorBodyItemContext?, type: Type) {
    if (ctx == null) return
    ParseUtil.addRelationship(
        type, when {
            ctx.importRule() != null -> visitImportRule(ctx.importRule())
            ctx.aliasMember() != null -> visitAliasMember(ctx.aliasMember())
            ctx.definitionMember() != null -> visitDefinitionMember(ctx.definitionMember())
            ctx.variantUsageMember() != null -> visitVariantUsageMember(ctx.variantUsageMember())
            ctx.nonOccurrenceUsageMember() != null -> visitNonOccurrenceUsageMember(ctx.nonOccurrenceUsageMember())
            ctx.structureUsageMember() != null -> visitStructureUsageMember(ctx.structureUsageMember())
            else -> throw ParsingException("NonBehaviorBodyItem", ctx, registry.file.name)
        } as Relationship
    )
    visitSourceSuccessionMember(ctx.sourceSuccessionMember())?.let {
        ParseUtil.addRelationship(type, it as Relationship)
    }
}

internal fun SysMLV2Visitor.Companion.visitActionBehaviorMember(ctx: ActionBehaviorMemberContext): Element? {
    return if (ctx.behaviorUsageMember() != null) {
        visitBehaviorUsageMember(ctx.behaviorUsageMember())
    } else {
        visitActionNodeMember(ctx.actionNodeMember())
    }
}

internal fun SysMLV2Visitor.Companion.visitInitialNodeMember(ctx: InitialNodeMemberContext?): Element? {
    if (ctx == null) return null

    val membership = registry.registerMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), membership)
    if (ctx.qualifiedName() != null) {
        registry.addReferenceAssignment(
            ReferenceAssignment(
                registry.getDecl(membership)!!,
                "memberElement",
                ctx.qualifiedName().text,
                Element::class
            ), ctx
        )
    }
    visitRelationshipBody(ctx.relationshipBody(), membership)

    return membership
}

internal fun SysMLV2Visitor.Companion.visitActionNodeMember(ctx: ActionNodeMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), featureMembership)
    visitActionNode(ctx.actionNode())?.let { ParseUtil.addRelatedElement(featureMembership, it) }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitActionTargetSuccessionMember(ctx: ActionTargetSuccessionMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), featureMembership)
    visitActionTargetSuccession(ctx.actionTargetSuccession())?.let {
        ParseUtil.addRelatedElement(
            featureMembership,
            it
        )
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitGuardedSuccessionMember(ctx: GuardedSuccessionMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)

    visitGuardedSuccession(ctx.guardedSuccession())?.let { ParseUtil.addRelatedElement(featureMembership, it) }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitActionUsage(ctx: ActionUsageContext?): Element? {
    if (ctx == null) return null

    val actionUsage = registry.registerActionUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), actionUsage)
    visitActionUsageDeclaration(ctx.actionUsageDeclaration(), actionUsage)
    visitActionBody(ctx.actionBody(), actionUsage)

    return actionUsage
}

internal fun SysMLV2Visitor.Companion.visitPerformActionUsage(ctx: PerformActionUsageContext?): Element? {
    if (ctx == null) return null

    val performActionUsage = registry.registerPerformActionUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), performActionUsage)
    visitPerformActionUsageDeclaration(ctx.performActionUsageDeclaration(), performActionUsage)
    visitActionBody(ctx.actionBody(), performActionUsage)

    return performActionUsage
}

internal fun SysMLV2Visitor.Companion.visitPerformActionUsageDeclaration(
    ctx: PerformActionUsageDeclarationContext?,
    actionUsage: ActionUsage
) {
    if (ctx == null) return

    if (ctx.ownedReferenceSubsetting() != null) {
        visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let {
            ParseUtil.addRelationship(
                actionUsage,
                it as Relationship
            )
        }
        visitFeatureSpecializationPart(ctx.featureSpecializationPart(), actionUsage)
    } else if (ctx.ACTION() != null) {
        visitUsageDeclaration(ctx.usageDeclaration(), actionUsage)
    }
    visitValuePart(ctx.valuePart(), actionUsage)
}

internal fun SysMLV2Visitor.Companion.visitActionUsageDeclaration(
    ctx: ActionUsageDeclarationContext?,
    actionUsage: ActionUsage
) {
    if (ctx == null) return

    visitUsageDeclaration(ctx.usageDeclaration(), actionUsage)
    visitValuePart(ctx.valuePart(), actionUsage)
}

internal fun SysMLV2Visitor.Companion.visitActionNode(ctx: ActionNodeContext?): Element? {
    if (ctx == null) return null

    return when {
        ctx.sendNode() != null -> visitSendNode(ctx.sendNode())
        ctx.acceptNode() != null -> visitAcceptNode(ctx.acceptNode())
        ctx.assignmentNode() != null -> visitAssignmentNode(ctx.assignmentNode())
        ctx.ifNode() != null -> visitIfNode(ctx.ifNode())
        ctx.whileLoopNode() != null -> visitWhileLoopNode(ctx.whileLoopNode())
        ctx.forLoopNode() != null -> visitForLoopNode(ctx.forLoopNode())
        ctx.controlNode() != null -> visitControlNode(ctx.controlNode())
        ctx.terminateNode() != null -> visitTerminateNode(ctx.terminateNode())
        else -> throw ParsingException("ActionNode", ctx, registry.file.name)
    }
}

internal fun SysMLV2Visitor.Companion.visitActionNodeUsageDeclaration(
    ctx: ActionNodeUsageDeclarationContext?,
    actionUsage: ActionUsage
) {
    if (ctx == null) return
    visitUsageDeclaration(ctx.usageDeclaration(), actionUsage)
}

internal fun SysMLV2Visitor.Companion.visitActionNodePrefix(ctx: ActionNodePrefixContext?, actionUsage: ActionUsage) {
    if (ctx == null) return
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), actionUsage)
    visitActionNodeUsageDeclaration(ctx.actionNodeUsageDeclaration(), actionUsage)
}

internal fun SysMLV2Visitor.Companion.visitControlNode(ctx: ControlNodeContext?): Element? {
    if (ctx == null) return null

    return when {
        ctx.mergeNode() != null -> return visitMergeNode(ctx.mergeNode())
        ctx.decisionNode() != null -> return visitDecisionNode(ctx.decisionNode())
        ctx.joinNode() != null -> return visitJoinNode(ctx.joinNode())
        ctx.forkNode() != null -> return visitForkNode(ctx.forkNode())
        else -> throw ParsingException("ControlNode", ctx, registry.file.name)
    }
}

internal fun SysMLV2Visitor.Companion.visitControlNodePrefix(
    ctx: ControlNodePrefixContext?,
    occurrenceUsage: OccurrenceUsage
) {
    if (ctx == null) return

    visitRefPrefix(ctx.refPrefix(), occurrenceUsage)
    if (ctx.INDIVIDUAL() != null) occurrenceUsage.isIndividual = true
    if (ctx.portionKind() != null) {
        occurrenceUsage.portionKind = SysMLV2ParseUtil.portionKindFromStr(ctx.portionKind().text)
        occurrenceUsage.isPortion = true
    }
    ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
        visitUsageExtensionKeyword(usageExtensionKeywordContext, occurrenceUsage)
    }
}

internal fun SysMLV2Visitor.Companion.visitMergeNode(ctx: MergeNodeContext?): Element? {
    if (ctx == null) return null

    val mergeNode = registry.registerMergeNode(ctx)
    mergeNode.isComposite = true

    visitControlNodePrefix(ctx.controlNodePrefix(), mergeNode)
    visitUsageDeclaration(ctx.usageDeclaration(), mergeNode)
    visitActionNodeBody(ctx.actionNodeBody(), mergeNode)

    return mergeNode
}

internal fun SysMLV2Visitor.Companion.visitDecisionNode(ctx: DecisionNodeContext?): Element? {
    if (ctx == null) return null

    val decisionNode = registry.registerDecisionNode(ctx)
    decisionNode.isComposite = true

    visitControlNodePrefix(ctx.controlNodePrefix(), decisionNode)
    visitUsageDeclaration(ctx.usageDeclaration(), decisionNode)
    visitActionNodeBody(ctx.actionNodeBody(), decisionNode)

    return decisionNode
}

internal fun SysMLV2Visitor.Companion.visitJoinNode(ctx: JoinNodeContext?): Element? {
    if (ctx == null) return null

    val joinNode = registry.registerJoinNode(ctx)
    joinNode.isComposite = true

    visitControlNodePrefix(ctx.controlNodePrefix(), joinNode)
    visitUsageDeclaration(ctx.usageDeclaration(), joinNode)
    visitActionNodeBody(ctx.actionNodeBody(), joinNode)

    return joinNode
}

internal fun SysMLV2Visitor.Companion.visitForkNode(ctx: ForkNodeContext?): Element? {
    if (ctx == null) return null

    val forkNode = registry.registerForkNode(ctx)
    forkNode.isComposite = true

    visitControlNodePrefix(ctx.controlNodePrefix(), forkNode)
    visitUsageDeclaration(ctx.usageDeclaration(), forkNode)
    visitActionNodeBody(ctx.actionNodeBody(), forkNode)

    return forkNode
}

internal fun SysMLV2Visitor.Companion.visitActionNodeBody(ctx: ActionNodeBodyContext?, controlNode: ControlNode) {
    if (ctx == null) return

    if (ctx.SEMI() != null) return

    registry.enterNamespace(controlNode)
    ctx.annotatingMember().forEach { annotatingMemberContext ->
        visitAnnotatingMember(annotatingMemberContext)?.let {
            ParseUtil.addRelationship(
                controlNode,
                it as Relationship
            )
        }
    }
    registry.exitNamespace(ctx)
}

internal fun SysMLV2Visitor.Companion.visitAcceptNode(ctx: AcceptNodeContext?): Element? {
    if (ctx == null) return null

    val acceptActionUsage = registry.registerAcceptActionUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), acceptActionUsage)
    visitAcceptNodeDeclaration(ctx.acceptNodeDeclaration(), acceptActionUsage)
    visitActionBody(ctx.actionBody(), acceptActionUsage)

    return acceptActionUsage
}

internal fun SysMLV2Visitor.Companion.visitAcceptNodeDeclaration(
    ctx: AcceptNodeDeclarationContext?,
    actionUsage: ActionUsage
) {
    if (ctx == null) return
    visitActionNodeUsageDeclaration(ctx.actionNodeUsageDeclaration(), actionUsage)
    visitAcceptParameterPart(ctx.acceptParameterPart(), actionUsage)
}

internal fun SysMLV2Visitor.Companion.visitAcceptParameterPart(
    ctx: AcceptParameterPartContext?,
    actionUsage: ActionUsage
) {
    if (ctx == null) return

    visitPayloadParameterMember(ctx.payloadParameterMember())?.let {
        ParseUtil.addRelationship(
            actionUsage,
            it as Relationship
        )
    }
    if (ctx.VIA() != null) {
        visitNodeParameterMember(ctx.nodeParameterMember())?.let {
            ParseUtil.addRelationship(
                actionUsage,
                it as Relationship
            )
        }
    }

}

internal fun SysMLV2Visitor.Companion.visitPayloadParameterMember(ctx: PayloadParameterMemberContext?): Element? {
    if (ctx == null) return null

    val parameterMembership = registry.registerParameterMembership(ctx)

    visitPayloadParameter(ctx.payloadParameter())?.let { ParseUtil.addRelatedElement(parameterMembership, it) }

    return parameterMembership
}

internal fun SysMLV2Visitor.Companion.visitPayloadParameter(ctx: PayloadParameterContext?): Element? {
    if (ctx == null) return null

    val referenceUsage = registry.registerReferenceUsage(ctx)

    when {
        ctx.payloadFeature() != null -> visitPayloadFeature(ctx.payloadFeature(), referenceUsage)
        ctx.triggerValuePart() != null -> {
            visitIdentification(ctx.identification(), referenceUsage)
            visitPayloadFeatureSpecializationPart(ctx.payloadFeatureSpecializationPart(), referenceUsage)
            visitTriggerValuePart(ctx.triggerValuePart(), referenceUsage)
        }
    }

    return referenceUsage
}

internal fun SysMLV2Visitor.Companion.visitTriggerValuePart(ctx: TriggerValuePartContext?, feature: Feature) {
    if (ctx == null) return
    visitTriggerFeatureValue(ctx.triggerFeatureValue())?.let {
        ParseUtil.addRelationship(
            feature,
            it as Relationship
        )
    }
}

internal fun SysMLV2Visitor.Companion.visitTriggerFeatureValue(ctx: TriggerFeatureValueContext?): Element? {
    if (ctx == null) return null

    val featureValue = registry.registerFeatureValue(ctx)

    visitTriggerExpression(ctx.triggerExpression())?.let { ParseUtil.addRelatedElement(featureValue, it) }

    return featureValue
}

internal fun SysMLV2Visitor.Companion.visitTriggerExpression(ctx: TriggerExpressionContext?): Element? {
    if (ctx == null) return null

    val triggerInvocationExpression = registry.registerTriggerInvocationExpression(ctx)

    if (ctx.timeTriggerKind() != null) {
        triggerInvocationExpression.kind = SysMLV2ParseUtil.triggerKindFromStr(ctx.timeTriggerKind().text)
        visitArgumentMember(ctx.argumentMember())?.let {
            ParseUtil.addRelationship(
                triggerInvocationExpression,
                it as Relationship
            )
        }
    } else {
        triggerInvocationExpression.kind = SysMLV2ParseUtil.triggerKindFromStr(ctx.WHEN().text)
        visitArgumentExpressionMember(ctx.argumentExpressionMember())?.let {
            triggerInvocationExpression.ownedRelationship.add(
                it as Relationship
            )
        }
    }

    return triggerInvocationExpression
}


internal fun SysMLV2Visitor.Companion.visitArgumentMember(ctx: ArgumentMemberContext?): Element? {
    if (ctx == null) return null

    val parameterMembership = registry.registerParameterMembership(ctx)
    visitArgument(ctx.argument())?.let {
        ParseUtil.addRelatedElement(parameterMembership, it)
    }

    return parameterMembership
}

internal fun SysMLV2Visitor.Companion.visitArgument(ctx: ArgumentContext?): Element? {
    if (ctx == null) return null

    val feature = registry.registerFeature(ctx)
    visitArgumentValue(ctx.argumentValue())?.let {
        ParseUtil.addRelationship(feature, it as Relationship)
    }

    return feature
}

internal fun SysMLV2Visitor.Companion.visitArgumentValue(ctx: ArgumentValueContext?): Element? {
    if (ctx == null) return null

    val featureValue = registry.registerFeatureValue(ctx)
    visitOwnedExpression(ctx.ownedExpression())?.let {
        ParseUtil.addRelatedElement(featureValue, it)
    }

    return featureValue
}

internal fun SysMLV2Visitor.Companion.visitArgumentExpressionMember(ctx: ArgumentExpressionMemberContext?): Element? {
    if (ctx == null) return null

    val parameterMembership = registry.registerParameterMembership(ctx)

    visitArgumentExpression(ctx.argumentExpression())?.let { ParseUtil.addRelatedElement(parameterMembership, it) }

    return parameterMembership
}

internal fun SysMLV2Visitor.Companion.visitArgumentExpression(ctx: ArgumentExpressionContext?): Element? {
    if (ctx == null) return null

    val feature = registry.registerFeature(ctx)

    visitArgumentExpressionValue(ctx.argumentExpressionValue())?.let {
        ParseUtil.addRelationship(
            feature,
            it as Relationship
        )
    }

    return feature
}

internal fun SysMLV2Visitor.Companion.visitArgumentExpressionValue(ctx: ArgumentExpressionValueContext?): Element? {
    if (ctx == null) return null

    val featureValue = registry.registerFeatureValue(ctx)

    visitOwnedExpressionReference(ctx.ownedExpressionReference())?.let {
        ParseUtil.addRelatedElement(
            featureValue,
            it
        )
    }

    return featureValue
}

internal fun SysMLV2Visitor.Companion.visitSendNode(ctx: SendNodeContext?): Element? {
    if (ctx == null) return null

    val sendActionUsage = registry.registerSendActionUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), sendActionUsage)
    visitActionNodeUsageDeclaration(ctx.actionNodeUsageDeclaration(), sendActionUsage)
    ctx.nodeParameterMember()?.let {
        ParseUtil.addRelationship(sendActionUsage, visitNodeParameterMember(it) as Relationship)
    } ?: { // emptyParameter
        ParseUtil.addRelationship(sendActionUsage, visitEmptyParameterMember(ctx.emptyParameterMember()))
    }
    visitSenderReceiverPart(ctx.senderReceiverPart(), sendActionUsage)
    visitActionBody(ctx.actionBody(), sendActionUsage)

    return sendActionUsage
}

internal fun SysMLV2Visitor.Companion.visitSendNodeDeclaration(
    ctx: SendNodeDeclarationContext?,
    sendActionUsage: SendActionUsage
) {
    if (ctx == null) return
    visitActionNodeUsageDeclaration(ctx.actionNodeUsageDeclaration(), sendActionUsage)
    ParseUtil.addRelationship(sendActionUsage, visitNodeParameterMember(ctx.nodeParameterMember())!!)
    visitSenderReceiverPart(ctx.senderReceiverPart(), sendActionUsage)
}

internal fun SysMLV2Visitor.Companion.visitSenderReceiverPart(
    ctx: SenderReceiverPartContext?,
    sendActionUsage: SendActionUsage
) {
    if (ctx == null) return
    ctx.emptyParameterMember()?.let { ParseUtil.addRelationship(sendActionUsage, visitEmptyParameterMember(it)) }
    ctx.nodeParameterMember().forEach { nodeParameterMemberCtx ->
        ParseUtil.addRelationship(sendActionUsage, visitNodeParameterMember(nodeParameterMemberCtx)!!)
    }
}

internal fun SysMLV2Visitor.Companion.visitNodeParameterMember(ctx: NodeParameterMemberContext?): ParameterMembership? {
    if (ctx == null) return null

    val parameterMembership = registry.registerParameterMembership(ctx)

    ParseUtil.addRelatedElement(parameterMembership, visitNodeParameter(ctx.nodeParameter()))

    return parameterMembership
}

internal fun SysMLV2Visitor.Companion.visitNodeParameter(ctx: NodeParameterContext): ReferenceUsage {
    val referenceUsage = registry.registerReferenceUsage(ctx)

    ParseUtil.addRelationship(referenceUsage, visitFeatureBinding(ctx.featureBinding()))

    return referenceUsage
}

internal fun SysMLV2Visitor.Companion.visitFeatureBinding(ctx: FeatureBindingContext): FeatureValue {
    val featureValue = registry.registerFeatureValue(ctx)

    visitOwnedExpression(ctx.ownedExpression())?.let { ParseUtil.addRelatedElement(featureValue, it) }

    return featureValue
}

internal fun SysMLV2Visitor.Companion.visitEmptyParameterMember(ctx: EmptyParameterMemberContext): ParameterMembership {
    val parameterMembership = registry.registerParameterMembership(ctx)
    val referenceUsage = registry.registerReferenceUsage(ctx)

    ParseUtil.addRelatedElement(parameterMembership, referenceUsage)

    return parameterMembership
}

internal fun SysMLV2Visitor.Companion.visitEmptyUsage(ctx: EmptyUsageContext?): Element? {
    if (ctx == null) return null

    val referenceUsage = registry.registerReferenceUsage(ctx)

    return referenceUsage
}

internal fun SysMLV2Visitor.Companion.visitAssignmentNode(ctx: AssignmentNodeContext?): Element? {
    if (ctx == null) return null

    val assignmentActionUsage = registry.registerAssignmentActionUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), assignmentActionUsage)
    visitAssignmentNodeDeclaration(ctx.assignmentNodeDeclaration(), assignmentActionUsage)
    visitActionBody(ctx.actionBody(), assignmentActionUsage)

    return assignmentActionUsage
}

internal fun SysMLV2Visitor.Companion.visitAssignmentNodeDeclaration(
    ctx: AssignmentNodeDeclarationContext?,
    actionUsage: ActionUsage
) {
    if (ctx == null) return
    visitActionNodeUsageDeclaration(ctx.actionNodeUsageDeclaration(), actionUsage)
    visitAssignmentTargetMember(ctx.assignmentTargetMember())?.let {
        ParseUtil.addRelationship(actionUsage, it as Relationship)
    }
    visitFeatureChainMember(ctx.featureChainMember(), ctx.assignmentTargetMember())?.let {
        ParseUtil.addRelationship(actionUsage, it as Relationship)
    }
    visitNodeParameterMember(ctx.nodeParameterMember())?.let {
        ParseUtil.addRelationship(actionUsage, it as Relationship)
    }
}

internal fun SysMLV2Visitor.Companion.visitAssignmentTargetMember(ctx: AssignmentTargetMemberContext?): Element? {
    if (ctx == null) return null

    val parameterMembership = registry.registerParameterMembership(ctx)

    visitAssignmentTargetParameter(ctx.assignmentTargetParameter())?.let {
        ParseUtil.addRelatedElement(
            parameterMembership,
            it
        )
    }

    return parameterMembership
}

internal fun SysMLV2Visitor.Companion.visitAssignmentTargetParameter(ctx: AssignmentTargetParameterContext?): Element? {
    if (ctx == null) return null

    val referenceUsage = registry.registerReferenceUsage(ctx)

    if (ctx.assignmentTargetBinding() != null) {
        visitAssignmentTargetBinding(ctx.assignmentTargetBinding())?.let {
            ParseUtil.addRelationship(
                referenceUsage,
                it as Relationship
            )
        }
    }

    return referenceUsage
}

internal fun SysMLV2Visitor.Companion.visitAssignmentTargetBinding(ctx: AssignmentTargetBindingContext?): Element? {
    if (ctx == null) return null

    val featureValue = registry.registerFeatureValue(ctx)

    visitTargetExpression(ctx.targetExpression())?.let { ParseUtil.addRelatedElement(featureValue, it) }

    return featureValue
}

internal fun SysMLV2Visitor.Companion.visitFeatureChainMember(
    ctx: FeatureChainMemberContext?,
    targetCtx: ParserRuleContext? = null
): Element? {
    if (ctx == null) return null

    val membership = registry.registerMembership(ctx)

    if (ctx.qualifiedName() != null) {
        registry.addReferenceAssignment(
            ReferenceAssignment(
                registry.getDecl(membership)!!,
                "memberElement",
                ctx.qualifiedName().text,
                Element::class,
                targetCtx?.text?.removeSuffix(".")
            ), ctx
        )
    } else {
        return visitOwnedFeatureChainMember(ctx.ownedFeatureChainMember(), targetCtx)
    }

    return membership
}

internal fun SysMLV2Visitor.Companion.visitOwnedFeatureChainMember(
    ctx: OwnedFeatureChainMemberContext?,
    targetCtx: ParserRuleContext? = null
): Element? {
    if (ctx == null) return null

    val owningMembership = registry.registerOwningMembership(ctx)

    visitOwnedFeatureChain(ctx.ownedFeatureChain(), targetCtx)?.let {
        ParseUtil.addRelatedElement(
            owningMembership,
            it
        )
    }

    return owningMembership
}

internal fun SysMLV2Visitor.Companion.visitTerminateNode(ctx: TerminateNodeContext?): Element? {
    if (ctx == null) return null
    val terminateActionUsage = registry.registerTerminateActionUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), terminateActionUsage)
    visitActionNodeUsageDeclaration(ctx.actionNodeUsageDeclaration(), terminateActionUsage)
    visitNodeParameterMember(ctx.nodeParameterMember())?.let {
        ParseUtil.addRelationship(terminateActionUsage, it)
    }
    visitActionBody(ctx.actionBody(), terminateActionUsage)
    return terminateActionUsage
}

internal fun SysMLV2Visitor.Companion.visitIfNode(ctx: IfNodeContext?): Element? {
    if (ctx == null) return null

    val ifActionUsage = registry.registerIfActionUsage(ctx)

    visitActionNodePrefix(ctx.actionNodePrefix(), ifActionUsage)
    visitExpressionParameterMember(ctx.expressionParameterMember())?.let {
        ParseUtil.addRelationship(
            ifActionUsage,
            it as Relationship
        )
    }
    visitActionBodyParameterMember(ctx.actionBodyParameterMember()[0])?.let {
        ParseUtil.addRelationship(
            ifActionUsage,
            it as Relationship
        )
    }
    if (ctx.ELSE() != null) {
        if (ctx.ifNodeParameterMember() != null) {
            visitIfNodeParameterMember(ctx.ifNodeParameterMember())?.let {
                ParseUtil.addRelationship(
                    ifActionUsage,
                    it as Relationship
                )
            }
        } else {
            visitActionBodyParameterMember(ctx.actionBodyParameterMember()[1]).let {
                ifActionUsage.ownedRelationship.add(
                    it as Relationship
                )
            }
        }
    }

    return ifActionUsage
}

internal fun SysMLV2Visitor.Companion.visitExpressionParameterMember(ctx: ExpressionParameterMemberContext?): Element? {
    if (ctx == null) return null

    val parameterMembership = registry.registerParameterMembership(ctx)

    visitOwnedExpression(ctx.ownedExpression())?.let { ParseUtil.addRelatedElement(parameterMembership, it) }

    return parameterMembership
}

internal fun SysMLV2Visitor.Companion.visitActionBodyParameterMember(ctx: ActionBodyParameterMemberContext?): Element? {
    if (ctx == null) return null

    val parameterMembership = registry.registerParameterMembership(ctx)

    visitActionBodyParameter(ctx.actionBodyParameter())?.let {
        ParseUtil.addRelatedElement(
            parameterMembership,
            it
        )
    }

    return parameterMembership
}

internal fun SysMLV2Visitor.Companion.visitActionBodyParameter(ctx: ActionBodyParameterContext?): Element? {
    if (ctx == null) return null

    val actionUsage = registry.registerActionUsage(ctx)

    visitUsageDeclaration(ctx.usageDeclaration(), actionUsage)

    registry.enterNamespace(actionUsage)
    ctx.actionBodyItem().forEach { actionBodyItemContext ->
        visitActionBodyItem(actionBodyItemContext, actionUsage)
    }
    registry.exitNamespace(ctx)

    return actionUsage
}

internal fun SysMLV2Visitor.Companion.visitIfNodeParameterMember(ctx: IfNodeParameterMemberContext?): Element? {
    if (ctx == null) return null

    val parameterMembership = registry.registerParameterMembership(ctx)

    visitIfNode(ctx.ifNode())?.let { ParseUtil.addRelatedElement(parameterMembership, it) }

    return parameterMembership
}

internal fun SysMLV2Visitor.Companion.visitWhileLoopNode(ctx: WhileLoopNodeContext?): Element? {
    if (ctx == null) return null

    val whileLoopActionUsage = registry.registerWhileLoopActionUsage(ctx)

    visitActionNodePrefix(ctx.actionNodePrefix(), whileLoopActionUsage)
    val iterator = ctx.expressionParameterMember().iterator()
    if (ctx.WHILE() != null) {
        visitExpressionParameterMember(iterator.next())?.let {
            ParseUtil.addRelationship(
                whileLoopActionUsage,
                it as Relationship
            )
        }
    } else if (ctx.LOOP() != null) {
        ParseUtil.addRelationship(whileLoopActionUsage, visitEmptyParameterMember(ctx.emptyParameterMember()))
    }
    visitActionBodyParameterMember(ctx.actionBodyParameterMember())?.let {
        whileLoopActionUsage.ownedRelationship.add(
            it as Relationship
        )
    }
    if (ctx.UNTIL() != null) {
        visitExpressionParameterMember(iterator.next())?.let {
            ParseUtil.addRelationship(
                whileLoopActionUsage,
                it as Relationship
            )
        }
    }

    return whileLoopActionUsage
}

internal fun SysMLV2Visitor.Companion.visitForLoopNode(ctx: ForLoopNodeContext?): Element? {
    if (ctx == null) return null

    val forLoopActionUsage = registry.registerForLoopActionUsage(ctx)

    visitActionNodePrefix(ctx.actionNodePrefix(), forLoopActionUsage)
    visitForVariableDeclarationMember(ctx.forVariableDeclarationMember())?.let {
        forLoopActionUsage.ownedRelationship.add(
            it as Relationship
        )
    }
    visitNodeParameterMember(ctx.nodeParameterMember())?.let {
        ParseUtil.addRelationship(
            forLoopActionUsage,
            it as Relationship
        )
    }
    visitActionBodyParameterMember(ctx.actionBodyParameterMember())?.let {
        forLoopActionUsage.ownedRelationship.add(
            it as Relationship
        )
    }

    return forLoopActionUsage
}

internal fun SysMLV2Visitor.Companion.visitForVariableDeclarationMember(ctx: ForVariableDeclarationMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)

    visitForVariableDeclaration(ctx.forVariableDeclaration())?.let {
        ParseUtil.addRelatedElement(
            featureMembership,
            it
        )
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitForVariableDeclaration(ctx: ForVariableDeclarationContext?): Element? {
    if (ctx == null) return null

    val referenceUsage = registry.registerReferenceUsage(ctx)

    visitUsageDeclaration(ctx.usageDeclaration(), referenceUsage)

    return referenceUsage
}

internal fun SysMLV2Visitor.Companion.visitActionTargetSuccession(ctx: ActionTargetSuccessionContext?): Element? {
    if (ctx == null) return null

    val usage: Usage

    if (ctx.targetSuccession() != null) {
        usage = visitTargetSuccession(ctx.targetSuccession()) as Usage
    } else if (ctx.guardedTargetSuccession() != null) {
        usage = visitGuardedTargetSuccession(ctx.guardedTargetSuccession()) as Usage
    } else {
        usage = visitDefaultTargetSuccession(ctx.defaultTargetSuccession()) as Usage
    }
    visitUsageBody(ctx.usageBody(), usage)

    return usage
}

internal fun SysMLV2Visitor.Companion.visitTargetSuccession(ctx: TargetSuccessionContext?): Element? {
    if (ctx == null) return null

    val successionAsUsage = registry.registerSuccessionAsUsage(ctx)

    ParseUtil.addRelationship(successionAsUsage, visitSourceEndMember(ctx.sourceEndMember()))
    visitConnectorEndMember(ctx.connectorEndMember())?.let {
        ParseUtil.addRelationship(
            successionAsUsage,
            it as Relationship
        )
    }

    return successionAsUsage
}

internal fun SysMLV2Visitor.Companion.visitGuardedTargetSuccession(ctx: GuardedTargetSuccessionContext?): Element? {
    if (ctx == null) return null

    val transitionUsage = registry.registerTransitionUsage(ctx)

    visitGuardExpressionMember(ctx.guardExpressionMember())?.let {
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

    return transitionUsage
}

internal fun SysMLV2Visitor.Companion.visitDefaultTargetSuccession(ctx: DefaultTargetSuccessionContext?): Element? {
    if (ctx == null) return null

    val transitionUsage = registry.registerTransitionUsage(ctx)

    visitTransitionSuccessionMember(ctx.transitionSuccessionMember())?.let {
        transitionUsage.ownedRelationship.add(
            it as Relationship
        )
    }

    return transitionUsage
}

internal fun SysMLV2Visitor.Companion.visitGuardedSuccession(ctx: GuardedSuccessionContext?): Element? {
    if (ctx == null) return null

    val transitionUsage = registry.registerTransitionUsage(ctx)

    visitUsageDeclaration(ctx.usageDeclaration(), transitionUsage)
    ParseUtil.addRelationship(transitionUsage, visitFeatureChainMember(ctx.featureChainMember()) as Relationship)

    visitGuardExpressionMember(ctx.guardExpressionMember())?.let {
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
    visitUsageBody(ctx.usageBody(), transitionUsage)

    return transitionUsage
}