package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.finder.*
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException


internal fun SysMLV2Visitor.Companion.visitConnectionDefinition(ctx: ConnectionDefinitionContext?): Element? {
    if (ctx == null) return null
    val connectionDefinition: ConnectionDefinition = registry.registerConnectionDefinition(ctx)

    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), connectionDefinition)
    visitDefinition(ctx.definition(), connectionDefinition)
    return connectionDefinition
}

internal fun SysMLV2Visitor.Companion.visitConnectionUsage(ctx: ConnectionUsageContext?): Element? {
    if (ctx == null) return null

    val connectionUsage = registry.registerConnectionUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), connectionUsage)
    if (ctx.CONNECTION() != null) {
        visitUsageDeclaration(ctx.usageDeclaration(), connectionUsage)
        visitValuePart(ctx.valuePart(), connectionUsage)
        visitConnectorPart(ctx.connectorPart(), connectionUsage)
    } else if (ctx.CONNECT() != null) {
        visitConnectorPart(ctx.connectorPart(), connectionUsage)
    }
    visitUsageBody(ctx.usageBody(), connectionUsage)

    return connectionUsage
}

internal fun SysMLV2Visitor.Companion.visitConnectorPart(ctx: ConnectorPartContext?, connectionUsage: ConnectionUsage) {
    if (ctx == null) return

    if (ctx.binaryConnectorPart() != null) {
        visitBinaryConnectorPart(ctx.binaryConnectorPart(), connectionUsage)
    } else {
        visitNaryConnectorPart(ctx.naryConnectorPart(), connectionUsage)
    }
}

internal fun SysMLV2Visitor.Companion.visitBinaryConnectorPart(ctx: BinaryConnectorPartContext?, connector: Connector) {
    if (ctx == null) return

    visitConnectorEndMember(ctx.connectorEndMember()[0])?.let {
        ParseUtil.addRelationship(
            connector,
            it as Relationship
        )
    }
    visitConnectorEndMember(ctx.connectorEndMember()[1])?.let {
        ParseUtil.addRelationship(
            connector,
            it as Relationship
        )
    }
}

internal fun SysMLV2Visitor.Companion.visitNaryConnectorPart(ctx: NaryConnectorPartContext?, connector: Connector) {
    if (ctx == null) return

    registry.enterNamespace(connector)
    ctx.connectorEndMember()?.forEach { connectorEndMemberContext ->
        visitConnectorEndMember(connectorEndMemberContext)?.let {
            ParseUtil.addRelationship(
                connector,
                it as Relationship
            )
        }
    }
    registry.exitNamespace(ctx)
}

internal fun SysMLV2Visitor.Companion.visitConnectorEndMember(ctx: ConnectorEndMemberContext?): Element? {
    if (ctx == null) return null

    val endFeatureMembership = registry.registerEndFeatureMembership(ctx)

    visitConnectorEnd(ctx.connectorEnd())?.let { ParseUtil.addRelatedElement(endFeatureMembership, it) }

    return endFeatureMembership
}

internal fun SysMLV2Visitor.Companion.visitConnectorEnd(ctx: ConnectorEndContext?): Element? {
    if (ctx == null) return null

    val referenceUsage = registry.registerReferenceUsage(ctx)

    ctx.ownedCrossMultiplicityMember()?.let {
        ParseUtil.addRelationship(referenceUsage, visitOwnedCrossMultiplicityMember(it))
    }

    if (ctx.REFERENCES() != null)
        referenceUsage.declaredName = ctx.NAME().text
    visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let {
        ParseUtil.addRelationship(
            referenceUsage,
            it as Relationship
        )
    }

    return referenceUsage
}

internal fun SysMLV2Visitor.Companion.visitOwnedCrossMultiplicityMember(ctx: OwnedCrossMultiplicityMemberContext): OwningMembership {
    val owningMembership = registry.registerOwningMembership(ctx)
    ParseUtil.addRelatedElement(owningMembership, visitOwnedCrossMultiplicity(ctx.ownedCrossMultiplicity()))
    return owningMembership
}

internal fun SysMLV2Visitor.Companion.visitOwnedCrossMultiplicity(ctx: OwnedCrossMultiplicityContext): Feature {
    val feature = registry.registerFeature(ctx)
    ParseUtil.addRelationship(feature, visitOwnedMultiplicity(ctx.ownedMultiplicity()) as Relationship)
    return feature
}

internal fun SysMLV2Visitor.Companion.visitBindingConnectorAsUsage(ctx: BindingConnectorAsUsageContext?): Element? {
    if (ctx == null) return null

    val bindingConnectorAsUsage = registry.registerBindingConnectorAsUsage(ctx)

    visitUsagePrefix(ctx.usagePrefix(), bindingConnectorAsUsage)
    if (ctx.BINDING() != null) {
        visitUsageDeclaration(ctx.usageDeclaration(), bindingConnectorAsUsage)
    }
    visitConnectorEndMember(ctx.connectorEndMember()[0])?.let {
        ParseUtil.addRelationship(
            bindingConnectorAsUsage,
            it as Relationship
        )
    }
    visitConnectorEndMember(ctx.connectorEndMember()[1])?.let {
        ParseUtil.addRelationship(
            bindingConnectorAsUsage,
            it as Relationship
        )
    }
    visitUsageBody(ctx.usageBody(), bindingConnectorAsUsage)

    return bindingConnectorAsUsage
}

internal fun SysMLV2Visitor.Companion.visitSuccessionAsUsage(ctx: SuccessionAsUsageContext?): Element? {
    if (ctx == null) return null

    val successionAsUsage = registry.registerSuccessionAsUsage(ctx)

    visitUsagePrefix(ctx.usagePrefix(), successionAsUsage)
    if (ctx.SUCCESSION() != null) {
        visitUsageDeclaration(ctx.usageDeclaration(), successionAsUsage)
    }
    visitConnectorEndMember(ctx.connectorEndMember()[0])?.let {
        ParseUtil.addRelationship(
            successionAsUsage,
            it as Relationship
        )
    }
    visitConnectorEndMember(ctx.connectorEndMember()[1])?.let {
        ParseUtil.addRelationship(
            successionAsUsage,
            it as Relationship
        )
    }
    visitUsageBody(ctx.usageBody(), successionAsUsage)

    return successionAsUsage
}

