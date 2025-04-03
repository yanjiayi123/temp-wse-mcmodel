package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.finder.*
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

/**
 * Defenition和Usage相关文法的visitor
 */


internal fun SysMLV2Visitor.Companion.visitBasicDefinitionPrefix(
    ctx: BasicDefinitionPrefixContext?,
    definition: Definition
) {
    if (ctx == null) return
    if (ctx.isAbstract != null)
        definition.isAbstract = true
    else if (ctx.isVariation != null)
        definition.isVariation = true
}

internal fun SysMLV2Visitor.Companion.visitDefinitionExtensionKeyword(
    ctx: DefinitionExtensionKeywordContext?,
    definition: Definition
) {
    if (ctx == null) return
    ParseUtil.addRelationship(definition, visitPrefixMetadataMember(ctx.prefixMetadataMember()) as Relationship)
}

internal fun SysMLV2Visitor.Companion.visitDefinitionPrefix(ctx: DefinitionPrefixContext?, definition: Definition) {
    if (ctx == null) return
    visitBasicDefinitionPrefix(ctx.basicDefinitionPrefix(), definition)
    ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordCtx ->
        visitDefinitionExtensionKeyword(definitionExtensionKeywordCtx, definition)
    }
}

internal fun SysMLV2Visitor.Companion.visitDefinition(ctx: DefinitionContext?, definition: Definition) {
    visitDefinitionDeclaration(ctx?.definitionDeclaration(), definition)
    visitDefinitionBody(ctx?.definitionBody(), definition)
}

internal fun SysMLV2Visitor.Companion.visitDefinitionDeclaration(
    ctx: DefinitionDeclarationContext?,
    definition: Definition
) {
    if (ctx == null) return

    visitIdentification(ctx.identification(), definition)
    visitSubclassificationPart(ctx.subclassificationPart(), definition)
}

internal fun SysMLV2Visitor.Companion.visitDefinitionBody(ctx: DefinitionBodyContext?, type: Type) {
    if (ctx == null) return
    registry.enterNamespace(type)
    ctx.definitionBodyItem()?.forEach { definitionBodyItemCtx ->
        visitDefinitionBodyItem(definitionBodyItemCtx, type)
    }
    registry.exitNamespace(ctx)
}

internal fun SysMLV2Visitor.Companion.visitDefinitionBodyItem(ctx: DefinitionBodyItemContext?, type: Type) {
    if (ctx == null) return
    when {
        ctx.definitionMember() != null -> ParseUtil.addRelationship(
            type,
            visitDefinitionMember(ctx.definitionMember()) as Relationship
        )

        ctx.variantUsageMember() != null -> ParseUtil.addRelationship(
            type,
            visitVariantUsageMember(ctx.variantUsageMember()) as Relationship
        )

        ctx.nonOccurrenceUsageMember() != null -> ParseUtil.addRelationship(
            type,
            visitNonOccurrenceUsageMember(ctx.nonOccurrenceUsageMember()) as Relationship
        )

        ctx.occurrenceUsageMember() != null -> {
            ParseUtil.addRelationship(type, visitOccurrenceUsageMember(ctx.occurrenceUsageMember()) as Relationship)
            if (ctx.sourceSuccessionMember() != null) {
                ParseUtil.addRelationship(
                    type,
                    visitSourceSuccessionMember(ctx.sourceSuccessionMember()) as Relationship
                )
            }

        }

        ctx.aliasMember() != null -> ParseUtil.addRelationship(
            type,
            visitAliasMember(ctx.aliasMember()) as Relationship
        )

        else -> ParseUtil.addRelationship(type, visitImportRule(ctx.importRule()) as Relationship)
    }
}

internal fun SysMLV2Visitor.Companion.visitDefinitionMember(ctx: DefinitionMemberContext?): Element? {
    if (ctx == null) return null

    val owningMembership: OwningMembership = registry.registerOwningMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), owningMembership)
    visitDefinitionElement(ctx.definitionElement())?.let { ParseUtil.addRelatedElement(owningMembership, it) }
    return owningMembership
}

internal fun SysMLV2Visitor.Companion.visitVariantUsageMember(ctx: VariantUsageMemberContext?): Element? {
    if (ctx == null) return null

    val variantMembership = registry.registerVariantMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), variantMembership)
    visitVariantUsageElement(ctx.variantUsageElement())?.let { ParseUtil.addRelatedElement(variantMembership, it) }

    return variantMembership
}

internal fun SysMLV2Visitor.Companion.visitNonOccurrenceUsageMember(ctx: NonOccurrenceUsageMemberContext?): Element? {
    if (ctx == null) return null
    val featureMembership: FeatureMembership = registry.registerFeatureMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), featureMembership)
    visitNonOccurrenceUsageElement(ctx.nonOccurrenceUsageElement())?.let {
        ParseUtil.addRelatedElement(featureMembership, it)
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitOccurrenceUsageMember(ctx: OccurrenceUsageMemberContext?): Element? {
    if (ctx == null) return null
    val featureMembership = registry.registerFeatureMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), featureMembership)
    visitOccurrenceUsageElement(ctx.occurrenceUsageElement())?.let {
        ParseUtil.addRelatedElement(
            featureMembership,
            it
        )
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitStructureUsageMember(ctx: StructureUsageMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), featureMembership)
    visitStructureUsageElement(ctx.structureUsageElement())?.let {
        ParseUtil.addRelatedElement(
            featureMembership,
            it
        )
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitBehaviorUsageMember(ctx: BehaviorUsageMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), featureMembership)
    visitBehaviorUsageElement(ctx.behaviorUsageElement())?.let {
        ParseUtil.addRelatedElement(
            featureMembership,
            it
        )
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitRefPrefix(ctx: RefPrefixContext?, usage: Usage) {
    if (ctx == null) return
    ctx.featureDirection()?.let { usage.direction = SysMLV2ParseUtil.featureDirectionFromStr(it.text) }
    ctx.isAbstract?.let { usage.isAbstract = true }
    ctx.isVariation?.let { usage.isVariation = true }
    ctx.isReadOnly?.let { usage.isReadOnly = true }
    ctx.isDerived?.let { usage.isDerived = true }
}

internal fun SysMLV2Visitor.Companion.visitBasicUsagePrefix(ctx: BasicUsagePrefixContext?, usage: Usage) {
    if (ctx == null) return
    visitRefPrefix(ctx.refPrefix(), usage)
    if (ctx.isReference != null) {
        usage.isReference = true
    }
}

internal fun SysMLV2Visitor.Companion.visitEndUsagePrefix(ctx: EndUsagePrefixContext?, usage: Usage) {
    if (ctx == null) return
    ctx.isEnd?.let { usage.isEnd = true }
    ctx.ownedCrossFeatureMember()?.let {
        ParseUtil.addRelationship(usage, visitOwnedCrossFeatureMember(it) as Relationship)
    }
    //TODO 对于 isEnd = true 且 mayTimeVary = true 的 Usage 解析，必须将 isConstant 设置为 true
}

internal fun SysMLV2Visitor.Companion.visitOwnedCrossFeatureMember(ctx: OwnedCrossFeatureMemberContext?): OwningMembership? {
    if (ctx == null) return null
    val owningMembership = registry.registerOwningMembership(ctx)
    ParseUtil.addRelatedElement(owningMembership, visitOwnedCrossFeature(ctx.ownedCrossFeature()))
    return owningMembership
}

internal fun SysMLV2Visitor.Companion.visitOwnedCrossFeature(ctx: OwnedCrossFeatureContext): ReferenceUsage {
    val referenceUsage = registry.registerReferenceUsage(ctx)
    visitBasicUsagePrefix(ctx.basicUsagePrefix(), referenceUsage)
    visitUsageDeclaration(ctx.usageDeclaration(), referenceUsage)
    return referenceUsage
}

internal fun SysMLV2Visitor.Companion.visitUsageExtensionKeyword(ctx: UsageExtensionKeywordContext?, usage: Usage) {
    if (ctx == null) return
    visitPrefixMetadataMember(ctx.prefixMetadataMember())?.let {
        ParseUtil.addRelationship(
            usage,
            it as Relationship
        )
    }
}

internal fun SysMLV2Visitor.Companion.visitUnextendedUsagePrefix(ctx: UnextendedUsagePrefixContext, usage: Usage) {
    visitEndUsagePrefix(ctx.endUsagePrefix(), usage)
    visitBasicUsagePrefix(ctx.basicUsagePrefix(), usage)
}

internal fun SysMLV2Visitor.Companion.visitUsagePrefix(ctx: UsagePrefixContext?, usage: Usage) {
    if (ctx == null) return
    visitUnextendedUsagePrefix(ctx.unextendedUsagePrefix(), usage)
    ctx.usageExtensionKeyword().forEach { usageExtensionKeywordCtx ->
        visitUsageExtensionKeyword(usageExtensionKeywordCtx, usage)
    }
}

internal fun SysMLV2Visitor.Companion.visitUsage(ctx: UsageContext?, usage: Usage) {
    if (ctx == null) return
    if (ctx.usageDeclaration() != null) visitUsageDeclaration(ctx.usageDeclaration(), usage)
    visitUsageCompletion(ctx.usageCompletion(), usage)
}

internal fun SysMLV2Visitor.Companion.visitUsageDeclaration(ctx: UsageDeclarationContext?, usage: Usage) {
    if (ctx == null) return
    //visitFeatureDeclaration(ctx?.featureDeclaration(), usage)
    visitIdentification(ctx.identification(), usage)
    visitFeatureSpecializationPart(ctx.featureSpecializationPart(), usage)
}

internal fun SysMLV2Visitor.Companion.visitUsageCompletion(ctx: UsageCompletionContext?, usage: Usage) {
    if (ctx == null) return
    ctx.valuePart()?.let { visitValuePart(it, usage) }
    visitUsageBody(ctx.usageBody(), usage)
}

internal fun SysMLV2Visitor.Companion.visitUsageBody(ctx: UsageBodyContext?, usage: Usage) {
    visitDefinitionBody(ctx?.definitionBody(), usage)
}

internal fun SysMLV2Visitor.Companion.visitValuePart(ctx: ValuePartContext?, feature: Feature) {
    if (ctx == null) return

    visitFeatureValue(ctx.featureValue())?.let { ParseUtil.addRelationship(feature, it as Relationship) }
}

internal fun SysMLV2Visitor.Companion.visitFeatureValue(ctx: FeatureValueContext?): Element? {
    if (ctx == null) return null
    val featureValue: FeatureValue = registry.registerFeatureValue(ctx)
    ctx.ASSIGN_OP()?.let { featureValue.isInitial = true }
    ctx.DEFAULT()?.let { featureValue.isDefault = true }
    visitOwnedExpression(ctx.ownedExpression())?.let { ParseUtil.addRelatedElement(featureValue, it) }
    return featureValue
}

internal fun SysMLV2Visitor.Companion.visitDefaultReferenceUsage(ctx: DefaultReferenceUsageContext?): Element? {
    if (ctx == null) return null
    val referenceUsage = registry.registerReferenceUsage(ctx)

    visitRefPrefix(ctx.refPrefix(), referenceUsage)
    visitUsageDeclaration(ctx.usageDeclaration(), referenceUsage)
    visitValuePart(ctx.valuePart(), referenceUsage)
    visitUsageBody(ctx.usageBody(), referenceUsage)

    return referenceUsage
}

internal fun SysMLV2Visitor.Companion.visitReferenceUsage(ctx: ReferenceUsageContext?): Element? {
    if (ctx == null) return null
    val referenceUsage = registry.registerReferenceUsage(ctx)

    visitEndUsagePrefix(ctx.endUsagePrefix(), referenceUsage)
    visitRefPrefix(ctx.refPrefix(), referenceUsage)
    visitUsage(ctx.usage(), referenceUsage)
    return referenceUsage
}

internal fun SysMLV2Visitor.Companion.visitVariantReference(ctx: VariantReferenceContext?): Element? {
    if (ctx == null) return null
    val referenceUsage = registry.registerReferenceUsage(ctx)

    ParseUtil.addRelationship(
        referenceUsage,
        visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
    )
    ctx.featureSpecialization().forEach { featureSpecializationCtx ->
        visitFeatureSpecialization(featureSpecializationCtx, referenceUsage)
    }
    visitUsageBody(ctx.usageBody(), referenceUsage)
    return referenceUsage
}

internal fun SysMLV2Visitor.Companion.visitNonOccurrenceUsageElement(ctx: NonOccurrenceUsageElementContext?): Element? {
    if (ctx == null) return null
    return when {
        ctx.defaultReferenceUsage() != null -> visitDefaultReferenceUsage(ctx.defaultReferenceUsage())
        ctx.referenceUsage() != null -> visitReferenceUsage(ctx.referenceUsage())
        ctx.attributeUsage() != null -> visitAttributeUsage(ctx.attributeUsage())
        ctx.enumerationUsage() != null -> visitEnumerationUsage(ctx.enumerationUsage())
        ctx.bindingConnectorAsUsage() != null -> visitBindingConnectorAsUsage(ctx.bindingConnectorAsUsage())
        ctx.successionAsUsage() != null -> visitSuccessionAsUsage(ctx.successionAsUsage())
        ctx.extendedUsage() != null -> visitExtendedUsage(ctx.extendedUsage())
        else -> throw ParsingException("NonOccurrenceUsageElement", ctx, registry.file.name)
    }
}

internal fun SysMLV2Visitor.Companion.visitOccurrenceUsageElement(ctx: OccurrenceUsageElementContext?): Element? {
    if (ctx == null) return null
    return when {
        ctx.structureUsageElement() != null -> visitStructureUsageElement(ctx.structureUsageElement())
        ctx.behaviorUsageElement() != null -> visitBehaviorUsageElement(ctx.behaviorUsageElement())
        else -> throw ParsingException("OccurrenceUsageElement", ctx, registry.file.name)
    }
}

internal fun SysMLV2Visitor.Companion.visitStructureUsageElement(ctx: StructureUsageElementContext?): Element? {
    if (ctx == null) return null
    when {
        ctx.occurrenceUsage() != null -> return visitOccurrenceUsage(ctx.occurrenceUsage())
        ctx.individualUsage() != null -> return visitIndividualUsage(ctx.individualUsage())
        ctx.portionUsage() != null -> return visitPortionUsage(ctx.portionUsage())
        ctx.eventOccurrenceUsage() != null -> return visitEventOccurrenceUsage(ctx.eventOccurrenceUsage())
        ctx.itemUsage() != null -> return visitItemUsage(ctx.itemUsage())
        ctx.partUsage() != null -> return visitPartUsage(ctx.partUsage())
        ctx.viewUsage() != null -> return visitViewUsage(ctx.viewUsage())
        ctx.renderingUsage() != null -> return visitRenderingUsage(ctx.renderingUsage())
        ctx.portUsage() != null -> return visitPortUsage(ctx.portUsage())
        ctx.connectionUsage() != null -> return visitConnectionUsage(ctx.connectionUsage())
        ctx.interfaceUsage() != null -> return visitInterfaceUsage(ctx.interfaceUsage())
        ctx.allocationUsage() != null -> return visitAllocationUsage(ctx.allocationUsage())
        ctx.message() != null -> return visitMessage(ctx.message())
        ctx.flowUsage() != null -> return visitFlowUsage(ctx.flowUsage())
        ctx.successionFlowUsage() != null -> return visitSuccessionFlowUsage(ctx.successionFlowUsage())
        else -> throw ParsingException("StructureUsageElement", ctx, registry.file.name)
    }
}

internal fun SysMLV2Visitor.Companion.visitBehaviorUsageElement(ctx: BehaviorUsageElementContext?): Element? {
    if (ctx == null) return null
    when {
        ctx.actionUsage() != null -> return visitActionUsage(ctx.actionUsage())
        ctx.calculationUsage() != null -> return visitCalculationUsage(ctx.calculationUsage())
        ctx.stateUsage() != null -> return visitStateUsage(ctx.stateUsage())
        ctx.constraintUsage() != null -> return visitConstraintUsage(ctx.constraintUsage())
        ctx.requirementUsage() != null -> return visitRequirementUsage(ctx.requirementUsage())
        ctx.concernUsage() != null -> return visitConcernUsage(ctx.concernUsage())
        ctx.caseUsage() != null -> return visitCaseUsage(ctx.caseUsage())
        ctx.analysisCaseUsage() != null -> return visitAnalysisCaseUsage(ctx.analysisCaseUsage())
        ctx.verificationCaseUsage() != null -> return visitVerificationCaseUsage(ctx.verificationCaseUsage())
        ctx.useCaseUsage() != null -> return visitUseCaseUsage(ctx.useCaseUsage())
        ctx.viewpointUsage() != null -> return visitViewpointUsage(ctx.viewpointUsage())
        ctx.performActionUsage() != null -> return visitPerformActionUsage(ctx.performActionUsage())
        ctx.exhibitStateUsage() != null -> return visitExhibitStateUsage(ctx.exhibitStateUsage())
        ctx.includeUseCaseUsage() != null -> return visitIncludeUseCaseUsage(ctx.includeUseCaseUsage())
        ctx.assertConstraintUsage() != null -> return visitAssertConstraintUsage(ctx.assertConstraintUsage())
        ctx.satisfyRequirementUsage() != null -> return visitSatisfyRequirementUsage(ctx.satisfyRequirementUsage())
        else -> throw ParsingException("BehaviorUsageElement", ctx, registry.file.name)
    }
}

internal fun SysMLV2Visitor.Companion.visitVariantUsageElement(ctx: VariantUsageElementContext?): Element? {
    if (ctx == null) return null
    return when {
        ctx.variantReference() != null -> visitVariantReference(ctx.variantReference())
        ctx.referenceUsage() != null -> visitReferenceUsage(ctx.referenceUsage())
        ctx.attributeUsage() != null -> visitAttributeUsage(ctx.attributeUsage())
        ctx.bindingConnectorAsUsage() != null -> visitBindingConnectorAsUsage(ctx.bindingConnectorAsUsage())
        ctx.successionAsUsage() != null -> visitSuccessionAsUsage(ctx.successionAsUsage())
        ctx.occurrenceUsage() != null -> visitOccurrenceUsage(ctx.occurrenceUsage())
        ctx.individualUsage() != null -> visitIndividualUsage(ctx.individualUsage())
        ctx.portionUsage() != null -> visitPortionUsage(ctx.portionUsage())
        ctx.eventOccurrenceUsage() != null -> visitEventOccurrenceUsage(ctx.eventOccurrenceUsage())
        ctx.itemUsage() != null -> visitItemUsage(ctx.itemUsage())
        ctx.partUsage() != null -> visitPartUsage(ctx.partUsage())
        ctx.viewUsage() != null -> visitViewUsage(ctx.viewUsage())
        ctx.renderingUsage() != null -> visitRenderingUsage(ctx.renderingUsage())
        ctx.portUsage() != null -> visitPortUsage(ctx.portUsage())
        ctx.connectionUsage() != null -> visitConnectionUsage(ctx.connectionUsage())
        ctx.interfaceUsage() != null -> visitInterfaceUsage(ctx.interfaceUsage())
        ctx.allocationUsage() != null -> visitAllocationUsage(ctx.allocationUsage())
        ctx.message() != null -> visitMessage(ctx.message())
        ctx.flowUsage() != null -> visitFlowUsage(ctx.flowUsage())
        ctx.successionAsUsage() != null -> visitSuccessionAsUsage(ctx.successionAsUsage())
        ctx.behaviorUsageElement() != null -> visitBehaviorUsageElement(ctx.behaviorUsageElement())
        else -> throw ParsingException("VariantUsageElement", ctx, registry.file.name)
    }
}

internal fun SysMLV2Visitor.Companion.visitSubclassificationPart(
    ctx: SubclassificationPartContext?,
    classifier: Classifier
) {
    if (ctx == null) return
    ctx.ownedRelationship.forEach { ownedSubclassificationCtx ->
        ParseUtil.addRelationship(
            classifier,
            visitOwnedSubclassification(ownedSubclassificationCtx) as Relationship
        )
    }
}

internal fun SysMLV2Visitor.Companion.visitOwnedSubclassification(ctx: OwnedSubclassificationContext?): Element? {
    if (ctx == null) return null
    val subclassification: Subclassification = registry.registerSubclassification(ctx)

    registry.addReferenceAssignment(
        SubclassificationAssignment(
            registry.getDecl(subclassification)!!,
            superclassifierName = ctx.qualifiedName()?.text
        ), ctx
    )

    return subclassification
}

internal fun SysMLV2Visitor.Companion.visitFeatureSpecializationPart(
    ctx: FeatureSpecializationPartContext?,
    feature: Feature
) {
    if (ctx == null) return
    if (ctx.leftFeature.isNotEmpty()) {
        ctx.leftFeature.forEach {
            visitFeatureSpecialization(it, feature)
        }
        if (ctx.multiplicityPart() != null) visitMultiplicityPart(ctx.multiplicityPart(), feature)
        ctx.rightFeature.forEach {
            visitFeatureSpecialization(it, feature)
        }
    } else {
        visitMultiplicityPart(ctx.multiplicityPart(), feature)
        ctx.featureSpecialization().forEach {
            visitFeatureSpecialization(it, feature)
        }
    }
}

internal fun SysMLV2Visitor.Companion.visitFeatureSpecialization(ctx: FeatureSpecializationContext?, feature: Feature) {
    if (ctx == null) return
    when {
        ctx.typings() != null -> visitTypings(ctx.typings(), feature)
        ctx.subsettings() != null -> visitSubsettings(ctx.subsettings(), feature)
        ctx.references() != null -> visitReferences(ctx.references(), feature)
        ctx.crosses() != null -> visitCrosses(ctx.crosses(), feature)
        ctx.redefinitions() != null -> visitRedefinitions(ctx.redefinitions(), feature)
    }
}

internal fun SysMLV2Visitor.Companion.visitTypings(ctx: TypingsContext?, feature: Feature) {
    visitTypedBy(ctx!!.typedBy(), feature)
    ctx.featureTyping()?.forEach {
        ParseUtil.addRelationship(feature, visitFeatureTyping(it) as Relationship)
    }
}

internal fun SysMLV2Visitor.Companion.visitTypedBy(ctx: TypedByContext, feature: Feature) {
    ParseUtil.addRelationship(feature, visitFeatureTyping(ctx.featureTyping()) as Relationship)
}

internal fun SysMLV2Visitor.Companion.visitFeatureTyping(ctx: FeatureTypingContext?): Element? {
    ctx?.ownedFeatureTyping()?.let { return visitOwnedFeatureTyping(it) }
    ctx?.conjugatedPortTyping()?.let { return visitConjugatedPortTyping(it) }
    return null
}

internal fun SysMLV2Visitor.Companion.visitOwnedFeatureTyping(ctx: OwnedFeatureTypingContext?): Element? {
    if (ctx == null) return null

    val featureTyping = registry.registerFeatureTyping(ctx)

    registry.addReferenceAssignment(
        FeatureTypingAssignment(
            registry.getDecl(featureTyping)!!,
            typeName = ctx.qualifiedName()?.text
        ), ctx
    )
    if (ctx.ownedFeatureChain() != null) {
        ParseUtil.addRelatedElement(featureTyping, visitOwnedFeatureChain(ctx.ownedFeatureChain())!!)
    }

    return featureTyping
}

internal fun SysMLV2Visitor.Companion.visitSubsettings(ctx: SubsettingsContext?, feature: Feature) {
    visitSubsets(ctx!!.subsets(), feature)
    ctx.ownedSubsetting()?.forEach {
        ParseUtil.addRelationship(feature, visitOwnedSubsetting(it) as Relationship)
    }
}

internal fun SysMLV2Visitor.Companion.visitSubsets(ctx: SubsetsContext, feature: Feature) {
    ParseUtil.addRelationship(feature, visitOwnedSubsetting(ctx.ownedSubsetting()) as Relationship)
}

internal fun SysMLV2Visitor.Companion.visitOwnedSubsetting(ctx: OwnedSubsettingContext?): Element? {
    if (ctx == null) return null
    val subsetting = registry.registerSubsetting(ctx)

    registry.addReferenceAssignment(
        SubsettingAssignment(
            registry.getDecl(subsetting)!!,
            subsettedFeatureName = ctx.qualifiedName()?.text
        ), ctx
    )
    if (ctx.ownedFeatureChain() != null) {
        ParseUtil.addRelatedElement(
            subsetting,
            visitOwnedFeatureChain(ctx.ownedFeatureChain(), needReference = false)!!
        )
    }

    return subsetting
}

internal fun SysMLV2Visitor.Companion.visitReferences(ctx: ReferencesContext?, feature: Feature) {
    if (ctx == null) return
    ParseUtil.addRelationship(
        feature,
        visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
    )
}

internal fun SysMLV2Visitor.Companion.visitOwnedReferenceSubsetting(ctx: OwnedReferenceSubsettingContext?): Element? {
    if (ctx == null) return null
    val referenceSubsetting = registry.registerReferenceSubsetting(ctx)

    registry.addReferenceAssignment(
        ReferenceSubsettingAssignment(
            registry.getDecl(referenceSubsetting)!!,
            referencedFeatureName = ctx.qualifiedName()?.text
        ), ctx
    )
    if (ctx.ownedFeatureChain() != null) {
        ParseUtil.addRelatedElement(
            referenceSubsetting,
            visitOwnedFeatureChain(ctx.ownedFeatureChain(), needReference = false)!!
        )
    }
    return referenceSubsetting
}

internal fun SysMLV2Visitor.Companion.visitCrosses(ctx: CrossesContext, feature: Feature) {
    ParseUtil.addRelationship(feature, visitOwnedCrossSubsetting(ctx.ownedCrossSubsetting()))
}

internal fun SysMLV2Visitor.Companion.visitOwnedCrossSubsetting(ctx: OwnedCrossSubsettingContext): CrossSubsetting {
    val crossSubsetting = registry.registerCrossSubsetting(ctx)

    registry.addReferenceAssignment(
        CrossSubsettingAssignment(
            registry.getDecl(crossSubsetting)!!,
            crossedFeatureName = ctx.qualifiedName()?.text
        ), ctx
    )
    if (ctx.ownedFeatureChain() != null) {
        ParseUtil.addRelatedElement(
            crossSubsetting,
            visitOwnedFeatureChain(ctx.ownedFeatureChain(), needReference = false)!!
        )
    }

    return crossSubsetting
}

internal fun SysMLV2Visitor.Companion.visitRedefinitions(ctx: RedefinitionsContext, feature: Feature) {
    visitRedefines(ctx.redefines(), feature)
    ctx.ownedRedefinition()?.forEach {
        ParseUtil.addRelationship(feature, visitOwnedRedefinition(it) as Relationship)
    }
}

internal fun SysMLV2Visitor.Companion.visitRedefines(ctx: RedefinesContext, feature: Feature) {
    ParseUtil.addRelationship(feature, visitOwnedRedefinition(ctx.ownedRedefinition()) as Relationship)
}


internal fun SysMLV2Visitor.Companion.visitOwnedRedefinition(ctx: OwnedRedefinitionContext?): Element? {
    if (ctx == null) return null
    val redefinition = registry.registerRedefinition(ctx)

    registry.addReferenceAssignment(
        RedefineAssignment(
            registry.getDecl(redefinition)!!,
            redefinedFeatureName = ctx.qualifiedName()?.text
        ), ctx
    )
    if (ctx.ownedFeatureChain() != null) {
        ParseUtil.addRelatedElement(
            redefinition,
            visitOwnedFeatureChain(ctx.ownedFeatureChain(), needReference = false)!!
        )
    }
    return redefinition
}

/**
 * @param needReference 处理带有featureChain的特化时会连带处理featureChain，不添加额外的ReferenceAssignment
 */
internal fun SysMLV2Visitor.Companion.visitOwnedFeatureChain(
    ctx: OwnedFeatureChainContext?,
    targetCtx: ParserRuleContext? = null,
    needReference: Boolean = true
): Element? {
    if (ctx == null) return null
    val feature = registry.registerFeature(ctx)

    ctx.ownedFeatureChaining().forEach { ownedFeatureChainingCtx ->
        ParseUtil.addRelationship(feature, visitOwnedFeatureChaining(ownedFeatureChainingCtx) as Relationship)
    }
    if (needReference) {
        registry.addReferenceAssignment(
            FeatureChainAssignment(
                registry.getDecl(feature)!!,
                targetCtx?.text?.removeSuffix(".")
            ), ctx
        )
    }
    return feature
}

internal fun SysMLV2Visitor.Companion.visitOwnedFeatureChaining(ctx: OwnedFeatureChainingContext?): Element? {
    if (ctx == null) return null
    val featureChaining = registry.registerFeatureChaining(ctx)
    featureChaining.chainingFeature.declaredName = ctx.qualifiedName().text
    return featureChaining
}

internal fun SysMLV2Visitor.Companion.visitMultiplicityPart(ctx: MultiplicityPartContext?, feature: Feature) {
    if (ctx == null) return

    if (ctx.ownedMultiplicity() != null) {
        ParseUtil.addRelationship(feature, visitOwnedMultiplicity(ctx.ownedMultiplicity()) as Relationship)
    }
    if (ctx.isOrdered != null) feature.isOrdered = true
    if (ctx.isNonunique != null) feature.isUnique = false
}

internal fun SysMLV2Visitor.Companion.visitOwnedMultiplicity(ctx: OwnedMultiplicityContext?): Element? {
    if (ctx == null) return null

    val owningMembership = registry.registerOwningMembership(ctx)
    ParseUtil.addRelatedElement(owningMembership, visitMultiplicityRange(ctx.multiplicityRange())!!)

    return owningMembership
}

internal fun SysMLV2Visitor.Companion.visitMultiplicityRange(ctx: MultiplicityRangeContext?): Element? {
    if (ctx == null) return null
    val multiplicityRange = registry.registerMultiplicityRange(ctx)
    ctx.ownedRelationship.forEach {
        ParseUtil.addRelationship(multiplicityRange, visitMultiplicityExpressionMember(it) as Relationship)
    }
    // 设置multiplicityRange上下界
    multiplicityRange.upperBound = multiplicityRange.ownedRelationship[0].ownedRelatedElement[0] as Expression
    if (multiplicityRange.ownedRelationship.size > 1) {
        multiplicityRange.lowerBound = multiplicityRange.ownedRelationship[1].ownedRelatedElement[0] as Expression
    }
    return multiplicityRange
}

internal fun SysMLV2Visitor.Companion.visitMultiplicityExpressionMember(ctx: MultiplicityExpressionMemberContext?): Element? {
    if (ctx == null) return null
    val owningMembership = registry.registerOwningMembership(ctx)
    if (ctx.literalExpression() != null) {
        ParseUtil.addRelatedElement(owningMembership, visitLiteralExpression(ctx.literalExpression())!!)
    } else {
        ParseUtil.addRelatedElement(
            owningMembership,
            visitFeatureReferenceExpression(ctx.featureReferenceExpression())!!
        )
    }
    return owningMembership
}

internal fun SysMLV2Visitor.Companion.visitAttributeDefinition(ctx: AttributeDefinitionContext?): Element? {
    if (ctx == null) return null

    val attributeDefinition: AttributeDefinition = registry.registerAttributeDefinition(ctx)

    visitDefinitionPrefix(ctx.definitionPrefix(), attributeDefinition)
    visitDefinition(ctx.definition(), attributeDefinition)
    return attributeDefinition
}

internal fun SysMLV2Visitor.Companion.visitAttributeUsage(ctx: AttributeUsageContext?): Element? {
    if (ctx == null) return null

    val attributeUsage: AttributeUsage = registry.registerAttributeUsage(ctx)
    visitUsagePrefix(ctx.usagePrefix(), attributeUsage)
    visitUsage(ctx.usage(), attributeUsage)
    return attributeUsage
}

internal fun SysMLV2Visitor.Companion.visitEnumerationDefinition(ctx: EnumerationDefinitionContext?): Element? {
    if (ctx == null) return null
    val enumerationDefinition = registry.registerEnumerationDefinition(ctx)
    ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordCtx ->
        visitDefinitionExtensionKeyword(definitionExtensionKeywordCtx, enumerationDefinition)
    }
    visitDefinitionDeclaration(ctx.definitionDeclaration(), enumerationDefinition)
    visitEnumerationBody(ctx.enumerationBody(), enumerationDefinition)
    return enumerationDefinition
}

internal fun SysMLV2Visitor.Companion.visitEnumerationBody(
    ctx: EnumerationBodyContext?,
    enumerationDefinition: EnumerationDefinition
) {
    if (ctx == null) return

    registry.enterNamespace(enumerationDefinition)
    ctx.annotatingMember().forEach { annotatingMemberContext ->
        visitAnnotatingMember(annotatingMemberContext)?.let {
            ParseUtil.addRelationship(
                enumerationDefinition,
                it as Relationship
            )
        }
    }
    ctx.enumerationUsageMember().forEach { enumerationUsageMemberCtx ->
        visitEnumerationUsageMember(enumerationUsageMemberCtx)?.let {
            ParseUtil.addRelationship(
                enumerationDefinition,
                it as Relationship
            )
        }
    }
    registry.exitNamespace(ctx)
}

internal fun SysMLV2Visitor.Companion.visitEnumerationUsageMember(ctx: EnumerationUsageMemberContext?): Element? {
    if (ctx == null) return null
    val variantMembership = registry.registerVariantMembership(ctx)
    visitMemberPrefix(ctx.memberPrefix(), variantMembership)
    visitEnumeratedValue(ctx.enumeratedValue())?.let { ParseUtil.addRelatedElement(variantMembership, it) }
    return variantMembership
}

internal fun SysMLV2Visitor.Companion.visitEnumeratedValue(ctx: EnumeratedValueContext?): Element? {
    if (ctx == null) return null
    val enumerationUsage = registry.registerEnumerationUsage(ctx)
    ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
        visitUsageExtensionKeyword(usageExtensionKeywordContext, enumerationUsage)
    }
    visitUsage(ctx.usage(), enumerationUsage)
    return enumerationUsage
}

internal fun SysMLV2Visitor.Companion.visitEnumerationUsage(ctx: EnumerationUsageContext?): Element? {
    if (ctx == null) return null
    val enumerationUsage = registry.registerEnumerationUsage(ctx)
    visitUsagePrefix(ctx.usagePrefix(), enumerationUsage)
    visitUsage(ctx.usage(), enumerationUsage)
    return enumerationUsage
}

internal fun SysMLV2Visitor.Companion.visitItemDefinition(ctx: ItemDefinitionContext?): Element? {
    if (ctx == null) return null
    val itemDefinition: ItemDefinition = registry.registerItemDefinition(ctx)

    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), itemDefinition)
    visitDefinition(ctx.definition(), itemDefinition)
    return itemDefinition
}

internal fun SysMLV2Visitor.Companion.visitItemUsage(ctx: ItemUsageContext?): Element? {
    if (ctx == null) return null
    val itemUsage = registry.registerItemUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), itemUsage)
    visitUsage(ctx.usage(), itemUsage)
    return itemUsage
}

internal fun SysMLV2Visitor.Companion.visitPartDefinition(ctx: PartDefinitionContext?): Element? {
    if (ctx == null) return null

    val partDefinition: PartDefinition = registry.registerPartDefinition(ctx)

    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), partDefinition)
    visitDefinition(ctx.definition(), partDefinition)
    return partDefinition
}

internal fun SysMLV2Visitor.Companion.visitPartUsage(ctx: PartUsageContext?): Element? {
    if (ctx == null) return null
    val partUsage: PartUsage = registry.registerPartUsage(ctx)
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), partUsage)
    visitUsage(ctx.usage(), partUsage)
    return partUsage
}