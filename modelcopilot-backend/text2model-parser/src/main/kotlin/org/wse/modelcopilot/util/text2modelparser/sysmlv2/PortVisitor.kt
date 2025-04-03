package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConjugatedPortDefinition
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PortDefinition
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment

/**
 * Port相关文法的visitor
 */


internal fun SysMLV2Visitor.Companion.visitPortDefinition(ctx: PortDefinitionContext?): Element? {
    if (ctx == null) return null
    val portDefinition = registry.registerPortDefinition(ctx)
    visitDefinitionPrefix(ctx.definitionPrefix(), portDefinition)
    visitDefinition(ctx.definition(), portDefinition)
    visitConjugatedPortDefinitionMember(ctx.conjugatedPortDefinitionMember(), portDefinition)?.let {
        portDefinition.ownedRelationship.add(
            it as Relationship
        )
    }
    return portDefinition
}

internal fun SysMLV2Visitor.Companion.visitConjugatedPortDefinitionMember(
    ctx: ConjugatedPortDefinitionMemberContext?,
    portDefinition: PortDefinition
): Element? {
    if (ctx == null) return null
    val owningMembership = registry.registerOwningMembership(ctx)
    ParseUtil.addRelatedElement(
        owningMembership,
        visitConjugatedPortDefinition(ctx.conjugatedPortDefinition(), portDefinition) as Element
    )
    return owningMembership
}

internal fun SysMLV2Visitor.Companion.visitConjugatedPortDefinition(
    ctx: ConjugatedPortDefinitionContext?,
    portDefinition: PortDefinition
): Element? {
    if (ctx == null) return null

    val conjugatedPortDefinition: ConjugatedPortDefinition = registry.registerConjugatedPortDefinition(ctx)
    // TODO: should be processed through effectiveName().
    conjugatedPortDefinition.declaredName = '~' + portDefinition.declaredName.toString()
    ParseUtil.addRelationship(conjugatedPortDefinition, visitPortConjugation(ctx.portConjugation()) as Relationship)
    return conjugatedPortDefinition
}

internal fun SysMLV2Visitor.Companion.visitPortConjugation(ctx: PortConjugationContext?): Element? {
    //{SysML::PortConjugation}
    if (ctx == null) return null
    val portConjugation = registry.registerPortConjugation(ctx)
    return portConjugation
}

internal fun SysMLV2Visitor.Companion.visitConjugatedPortTyping(ctx: ConjugatedPortTypingContext?): Element? {
    if (ctx == null) return null
    val conjugatedPortTyping = registry.registerConjugatedPortTyping(ctx)
    registry.addReferenceAssignment(
        ReferenceAssignment(
            registry.getDecl(conjugatedPortTyping)!!,
            "conjugatedPortDefinition",
            ctx.conjugatedQualifiedName().text,
            ConjugatedPortDefinition::class
        ), ctx
    )
    return conjugatedPortTyping
}

internal fun SysMLV2Visitor.Companion.visitPortUsage(ctx: PortUsageContext?): Element? {
    if (ctx == null) return null
    val portUsage = registry.registerPortUsage(ctx)
    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), portUsage)
    visitUsage(ctx.usage(), portUsage)
    return portUsage
}