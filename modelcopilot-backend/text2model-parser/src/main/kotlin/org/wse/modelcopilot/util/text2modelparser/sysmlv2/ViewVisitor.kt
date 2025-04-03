package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.MembershipExpose
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.NamespaceExpose
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewDefinition
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewUsage
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil

/**
 * View相关文法的visitor
 */


internal fun SysMLV2Visitor.Companion.visitViewDefinition(ctx: ViewDefinitionContext?): Element? {
    if (ctx == null) return null
    val viewDefinition = registry.registerViewDefinition(ctx)
    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), viewDefinition)
    visitDefinitionDeclaration(ctx.definitionDeclaration(), viewDefinition)
    visitViewDefinitionBody(ctx.viewDefinitionBody(), viewDefinition)
    return viewDefinition
}

internal fun SysMLV2Visitor.Companion.visitViewDefinitionBody(
    ctx: ViewDefinitionBodyContext?,
    viewDefinition: ViewDefinition
) {
    if (ctx == null) return
    registry.enterNamespace(viewDefinition)
    ctx.viewDefinitionBodyItem().forEach { viewDefinitionBodyItemCtx ->
        visitViewDefinitionBodyItem(viewDefinitionBodyItemCtx, viewDefinition)
    }
    registry.exitNamespace(ctx)
}

internal fun SysMLV2Visitor.Companion.visitViewDefinitionBodyItem(
    ctx: ViewDefinitionBodyItemContext?,
    viewDefinition: ViewDefinition
) {
    if (ctx == null) return
    when {
        ctx.definitionBodyItem() != null -> visitDefinitionBodyItem(ctx.definitionBodyItem(), viewDefinition)
        ctx.elementFilterMember() != null -> ParseUtil.addRelationship(
            viewDefinition,
            visitElementFilterMember(ctx.elementFilterMember()) as Relationship
        )

        ctx.viewRenderingMember() != null -> ParseUtil.addRelationship(
            viewDefinition,
            visitViewRenderingMember(ctx.viewRenderingMember()) as Relationship
        )
    }
}

internal fun SysMLV2Visitor.Companion.visitViewRenderingMember(ctx: ViewRenderingMemberContext?): Element? {
    if (ctx == null) return null
    val viewRenderingMembership = registry.registerViewRenderingMembership(ctx)
    visitViewRenderingUsage(ctx.viewRenderingUsage())?.let {
        ParseUtil.addRelatedElement(
            viewRenderingMembership,
            it
        )
    }
    return viewRenderingMembership
}

internal fun SysMLV2Visitor.Companion.visitViewRenderingUsage(ctx: ViewRenderingUsageContext?): Element? {
    if (ctx == null) return null
    val renderingUsage = registry.registerRenderingUsage(ctx)
    visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let {
        ParseUtil.addRelationship(
            renderingUsage,
            it as Relationship
        )
    }
    visitFeatureSpecializationPart(ctx.featureSpecializationPart(), renderingUsage)
    when {
        ctx.usageExtensionKeyword() != null -> ctx.usageExtensionKeyword().forEach { usageExtensionKetwordCtx ->
            visitUsageExtensionKeyword(usageExtensionKetwordCtx, renderingUsage)
        }

        ctx.usageBody() != null -> visitUsageBody(ctx.usageBody(), renderingUsage)
    }
    visitUsage(ctx.usage(), renderingUsage)
    return renderingUsage
}

internal fun SysMLV2Visitor.Companion.visitViewUsage(ctx: ViewUsageContext?): Element? {
    if (ctx == null) return null
    val viewUsage = registry.registerViewUsage(ctx)
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), viewUsage)
    if (ctx.usageDeclaration() != null) visitUsageDeclaration(ctx.usageDeclaration(), viewUsage)
    if (ctx.valuePart() != null) visitValuePart(ctx.valuePart(), viewUsage)
    visitViewBody(ctx.viewBody(), viewUsage)
    return viewUsage
}

internal fun SysMLV2Visitor.Companion.visitViewBody(ctx: ViewBodyContext?, viewUsage: ViewUsage) {
    if (ctx == null) return
    registry.enterNamespace(viewUsage)
    ctx.viewBodyItem().forEach { viewBodyItemCtx ->
        visitViewBodyItem(viewBodyItemCtx, viewUsage)
    }
    registry.exitNamespace(ctx)
}

internal fun SysMLV2Visitor.Companion.visitViewBodyItem(ctx: ViewBodyItemContext?, viewUsage: ViewUsage) {
    if (ctx == null) return
    when {
        ctx.definitionBodyItem() != null -> visitDefinitionBodyItem(ctx.definitionBodyItem(), viewUsage)
        ctx.elementFilterMember() != null -> ParseUtil.addRelationship(
            viewUsage,
            visitElementFilterMember(ctx.elementFilterMember()) as Relationship
        )

        ctx.expose() != null -> ParseUtil.addRelationship(viewUsage, visitExpose(ctx.expose()) as Relationship)
        ctx.viewRenderingMember() != null -> ParseUtil.addRelationship(
            viewUsage,
            visitViewRenderingMember(ctx.viewRenderingMember()) as Relationship
        )
    }
}

internal fun SysMLV2Visitor.Companion.visitExpose(ctx: ExposeContext?): Element? {
    if (ctx == null) return null
    when {
        ctx.membershipExpose() != null -> {
            val membershipExpose = registry.registerMembershipExpose(ctx)
            visitMembershipExpose(ctx.membershipExpose(), membershipExpose)
            visitRelationshipBody(ctx.relationshipBody(), membershipExpose)
            return membershipExpose
        }

        ctx.namespaceExpose() != null -> {
            val namespaceExpose = registry.registerNamespaceExpose(ctx)
            visitNamespaceExpose(ctx.namespaceExpose(), namespaceExpose)
            visitRelationshipBody(ctx.relationshipBody(), namespaceExpose)
            return namespaceExpose
        }
    }
    return null
}

internal fun SysMLV2Visitor.Companion.visitMembershipExpose(
    ctx: MembershipExposeContext?,
    membershipExpose: MembershipExpose
) {
    if (ctx == null) return
    visitImportedMembership(ctx.importedMembership(), membershipExpose)
}

internal fun SysMLV2Visitor.Companion.visitNamespaceExpose(
    ctx: NamespaceExposeContext?,
    namespaceExpose: NamespaceExpose
) {
    if (ctx == null) return
    when {
        ctx.importedNamespace() != null -> visitImportedNamespace(ctx.importedNamespace(), namespaceExpose)
        ctx.filterPackage() != null -> visitFilterPackage(ctx.filterPackage())?.let {
            namespaceExpose.ownedRelatedElement.add(
                it
            )
        }
    }
}

internal fun SysMLV2Visitor.Companion.visitViewpointDefinition(ctx: ViewpointDefinitionContext?): Element? {
    if (ctx == null) return null
    val viewpointDefinition = registry.registerViewpointDefinition(ctx)
    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), viewpointDefinition)
    visitDefinitionDeclaration(ctx.definitionDeclaration(), viewpointDefinition)
    visitRequirementBody(ctx.requirementBody(), viewpointDefinition)
    return viewpointDefinition
}

internal fun SysMLV2Visitor.Companion.visitViewpointUsage(ctx: ViewpointUsageContext?): Element? {
    if (ctx == null) return null
    val viewpointUsage = registry.registerViewpointUsage(ctx)
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), viewpointUsage)
    visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), viewpointUsage)
    visitRequirementBody(ctx.requirementBody(), viewpointUsage)
    return viewpointUsage
}

internal fun SysMLV2Visitor.Companion.visitRenderingDefinition(ctx: RenderingDefinitionContext?): Element? {
    if (ctx == null) return null
    val renderingDefinition = registry.registerRenderingDefinition(ctx)
    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), renderingDefinition)
    visitDefinition(ctx.definition(), renderingDefinition)
    return renderingDefinition
}

internal fun SysMLV2Visitor.Companion.visitRenderingUsage(ctx: RenderingUsageContext?): Element? {
    if (ctx == null) return null
    val renderingUsage = registry.registerRenderingUsage(ctx)
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), renderingUsage)
    visitUsage(ctx.usage(), renderingUsage)
    return renderingUsage
}