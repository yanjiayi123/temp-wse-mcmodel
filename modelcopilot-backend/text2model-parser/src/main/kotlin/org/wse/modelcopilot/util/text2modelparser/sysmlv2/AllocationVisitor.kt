package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.finder.*
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

internal fun SysMLV2Visitor.Companion.visitAllocationDefinition(ctx: AllocationDefinitionContext?): Element? {
    if (ctx == null) return null
    val allocationDefinition: AllocationDefinition = registry.registerAllocationDefinition(ctx)

    visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), allocationDefinition)
    visitDefinition(ctx.definition(), allocationDefinition)
    return allocationDefinition
}

internal fun SysMLV2Visitor.Companion.visitAllocationUsage(ctx: AllocationUsageContext?): Element? {
    if (ctx == null) return null

    val allocationUsage = registry.registerAllocationUsage(ctx)

    visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), allocationUsage)
    visitAllocationUsageDeclaration(ctx.allocationUsageDeclaration(), allocationUsage)
    visitUsageBody(ctx.usageBody(), allocationUsage)

    return allocationUsage
}

internal fun SysMLV2Visitor.Companion.visitAllocationUsageDeclaration(
    ctx: AllocationUsageDeclarationContext?,
    allocationUsage: AllocationUsage
) {
    if (ctx == null) return

    visitUsageDeclaration(ctx.usageDeclaration(), allocationUsage)
    visitConnectorPart(ctx.connectorPart(), allocationUsage)
}
