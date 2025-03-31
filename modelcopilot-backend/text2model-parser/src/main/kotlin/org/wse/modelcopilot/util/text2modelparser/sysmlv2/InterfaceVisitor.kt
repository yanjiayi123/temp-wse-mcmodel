package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Type
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.InterfaceUsage
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

/**
 * Interface相关文法的visitor
 */


internal fun SysMLV2Visitor.Companion.visitInterfaceDefinition(ctx: InterfaceDefinitionContext?): Element? {
    if (ctx == null) return null

    val interfaceDefinition = registry.registerInterfaceDefinition(ctx)

    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), interfaceDefinition)
    visitDefinitionDeclaration(ctx.definitionDeclaration(), interfaceDefinition)
    visitInterfaceBody(ctx.interfaceBody(), interfaceDefinition)

    return interfaceDefinition
}

internal fun SysMLV2Visitor.Companion.visitInterfaceBody(ctx: InterfaceBodyContext?, type: Type) {
    if (ctx == null) return
    if (ctx.SEMI() != null) return

    registry.enterNamespace(type)
    ctx.interfaceBodyItem()?.forEach { interfaceBodyItemContext ->
        visitInterfaceBodyItem(interfaceBodyItemContext, type)
    }
    registry.exitNamespace(ctx)
}

internal fun SysMLV2Visitor.Companion.visitInterfaceBodyItem(ctx: InterfaceBodyItemContext?, type: Type) {
    if (ctx == null) return

    when {
        ctx.definitionMember() != null -> visitDefinitionMember(ctx.definitionMember())?.let {
            type.ownedRelationship.add(
                it as Relationship
            )
        }

        ctx.variantUsageMember() != null -> visitVariantUsageMember(ctx.variantUsageMember())?.let {
            type.ownedRelationship.add(
                it as Relationship
            )
        }

        ctx.interfaceNonOccurrenceUsageMember() != null -> visitInterfaceNonOccurrenceUsageMember(ctx.interfaceNonOccurrenceUsageMember())?.let {
            type.ownedRelationship.add(
                it as Relationship
            )
        }

        ctx.interfaceOccurrenceUsageMember() != null -> {
            visitSourceSuccessionMember(ctx.sourceSuccessionMember())?.let {
                ParseUtil.addRelationship(
                    type,
                    it as Relationship
                )
            }
            visitInterfaceOccurrenceUsageMember(ctx.interfaceOccurrenceUsageMember())?.let {
                type.ownedRelationship.add(
                    it as Relationship
                )
            }
        }

        ctx.aliasMember() != null -> visitAliasMember(ctx.aliasMember())?.let {
            ParseUtil.addRelationship(
                type,
                it as Relationship
            )
        }

        ctx.importRule() != null -> visitImportRule(ctx.importRule())?.let {
            ParseUtil.addRelationship(
                type,
                it as Relationship
            )
        }
    }
}

internal fun SysMLV2Visitor.Companion.visitInterfaceNonOccurrenceUsageMember(ctx: InterfaceNonOccurrenceUsageMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), featureMembership)
    visitInterfaceNonOccurrenceUsageElement(ctx.interfaceNonOccurrenceUsageElement())?.let {
        featureMembership.ownedRelatedElement.add(
            it
        )
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitInterfaceNonOccurrenceUsageElement(ctx: InterfaceNonOccurrenceUsageElementContext?): Element? {
    if (ctx == null) return null

    return when {
        ctx.referenceUsage() != null -> visitReferenceUsage(ctx.referenceUsage())
        ctx.attributeUsage() != null -> visitAttributeUsage(ctx.attributeUsage())
        ctx.enumerationUsage() != null -> visitEnumerationUsage(ctx.enumerationUsage())
        ctx.bindingConnectorAsUsage() != null -> visitBindingConnectorAsUsage(ctx.bindingConnectorAsUsage())
        ctx.successionAsUsage() != null -> visitSuccessionAsUsage(ctx.successionAsUsage())
        else -> throw ParsingException("InterfaceNonOccurrenceUsageElement", ctx, registry.file.name)
    }
}

internal fun SysMLV2Visitor.Companion.visitInterfaceOccurrenceUsageMember(ctx: InterfaceOccurrenceUsageMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), featureMembership)
    visitInterfaceOccurrenceUsageElement(ctx.interfaceOccurrenceUsageElement())?.let {
        featureMembership.ownedRelatedElement.add(
            it
        )
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitInterfaceOccurrenceUsageElement(ctx: InterfaceOccurrenceUsageElementContext?): Element? {
    if (ctx == null) return null

    return when {
        ctx.defaultInterfaceEnd() != null -> visitDefaultInterfaceEnd(ctx.defaultInterfaceEnd())
        ctx.structureUsageElement() != null -> visitStructureUsageElement(ctx.structureUsageElement())
        ctx.behaviorUsageElement() != null -> visitBehaviorUsageElement(ctx.behaviorUsageElement())
        else -> throw ParsingException("InterfaceOccurrenceUsageElement", ctx, registry.file.name)
    }
}

internal fun SysMLV2Visitor.Companion.visitDefaultInterfaceEnd(ctx: DefaultInterfaceEndContext?): Element? {
    if (ctx == null) return null

    val portUsage = registry.registerPortUsage(ctx)

    ctx.END().let { portUsage.isEnd = true }
    visitUsage(ctx.usage(), portUsage)

    return portUsage
}

internal fun SysMLV2Visitor.Companion.visitInterfaceUsage(ctx: InterfaceUsageContext?): Element? {
    if (ctx == null) return null

    val interfaceUsage = registry.registerInterfaceUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), interfaceUsage)
    visitInterfaceUsageDeclaration(ctx.interfaceUsageDeclaration(), interfaceUsage)
    visitInterfaceBody(ctx.interfaceBody(), interfaceUsage)

    return interfaceUsage
}

internal fun SysMLV2Visitor.Companion.visitInterfaceUsageDeclaration(
    ctx: InterfaceUsageDeclarationContext?,
    interfaceUsage: InterfaceUsage
) {
    if (ctx == null) return

    visitUsageDeclaration(ctx.usageDeclaration(), interfaceUsage)
    visitInterfacePart(ctx.interfacePart(), interfaceUsage)
}

internal fun SysMLV2Visitor.Companion.visitInterfacePart(ctx: InterfacePartContext?, interfaceUsage: InterfaceUsage) {
    if (ctx == null) return

    if (ctx.binaryInterfacePart() != null) {
        visitBinaryInterfacePart(ctx.binaryInterfacePart(), interfaceUsage)
    } else {
        visitNaryInterfacePart(ctx.naryInterfacePart(), interfaceUsage)
    }
}

internal fun SysMLV2Visitor.Companion.visitBinaryInterfacePart(
    ctx: BinaryInterfacePartContext?,
    interfaceUsage: InterfaceUsage
) {
    if (ctx == null) return

    ctx.interfaceEndMember()?.forEach { interfaceEndMemberContext ->
        visitInterfaceEndMember(interfaceEndMemberContext)?.let {
            ParseUtil.addRelationship(
                interfaceUsage,
                it as Relationship
            )
        }
    }
}

internal fun SysMLV2Visitor.Companion.visitNaryInterfacePart(
    ctx: NaryInterfacePartContext?,
    interfaceUsage: InterfaceUsage
) {
    if (ctx == null) return

    registry.enterNamespace(interfaceUsage)
    ctx.interfaceEndMember()?.forEach { interfaceEndMemberContext ->
        visitInterfaceEndMember(interfaceEndMemberContext)?.let {
            ParseUtil.addRelationship(
                interfaceUsage,
                it as Relationship
            )
        }
    }
    registry.exitNamespace(ctx)
}

internal fun SysMLV2Visitor.Companion.visitInterfaceEndMember(ctx: InterfaceEndMemberContext?): Element? {
    if (ctx == null) return null

    val endFeatureMembership = registry.registerEndFeatureMembership(ctx)

    visitInterfaceEnd(ctx.interfaceEnd())?.let { ParseUtil.addRelatedElement(endFeatureMembership, it) }

    return endFeatureMembership
}

internal fun SysMLV2Visitor.Companion.visitInterfaceEnd(ctx: InterfaceEndContext?): Element? {
    if (ctx == null) return null

    val portUsage = registry.registerPortUsage(ctx)

    ctx.ownedCrossMultiplicityMember()?.let {
        ParseUtil.addRelationship(portUsage, visitOwnedCrossMultiplicityMember(it))
    }

    if (ctx.REFERENCES() != null) portUsage.declaredName = ctx.NAME().text
    visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let {
        ParseUtil.addRelationship(
            portUsage,
            it as Relationship
        )
    }

    return portUsage
}
