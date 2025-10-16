package org.wse.modelcopilot.util.text2modelparser.mcmodel

import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext

class MCNamespace(
    parseContext: ParseContext,
    concreteElementName: String = "Namespace",
    identification: Identification? = null,
    cst: ParserRuleContext,
    val isRoot: Boolean = false
) : MCElement(parseContext, concreteElementName, identification, cst) {
    val memberships: MutableList<MCRelationship> = mutableListOf()

    fun addMembership(mcRelationship: MCRelationship) {
        memberships.add(mcRelationship)
    }

    override fun dumpTree(prefix: String, isLast: Boolean): String {
        val builder = StringBuilder()
        if (isRoot) {
            builder.appendLine("RootNamespace")
        } else {
            val branch = if (isLast) LAST_DUMP_OP else LIST_DUMP_OP
            builder.append("$prefix$branch$concreteElementName(name=$identification")
            propertyList.forEach { (k, v) ->
                builder.append(", $k=$v")
            }
            builder.append(")\n")
        }
        val childPrefix = prefix + if (isLast) "   " else "|  "

        val printableRelationships = mutableListOf<MCRelationship>()
        printableRelationships.addAll(memberships)

        printableRelationships.forEachIndexed { idx, membership ->
            builder.append(membership.dumpTree(childPrefix, idx == printableRelationships.lastIndex))
        }
        return builder.toString()
    }
}