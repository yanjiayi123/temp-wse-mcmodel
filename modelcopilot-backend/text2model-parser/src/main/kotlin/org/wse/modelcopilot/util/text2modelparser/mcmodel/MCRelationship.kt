package org.wse.modelcopilot.util.text2modelparser.mcmodel

import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext

open class MCRelationship(
    parseContext: ParseContext,
    concreteElementName: String = "Relationship",
    identification: Identification? = null,
    cst: ParserRuleContext
) : MCElement(parseContext, concreteElementName, identification, cst) {
    var target: MCElement? = null
    val annotations: MutableList<MCAnnotatingElement> = mutableListOf()

    override fun dumpTree(prefix: String, isLast: Boolean): String {
        val branch = if (isLast) LAST_DUMP_OP else LIST_DUMP_OP
        val builder = StringBuilder()
        builder.append("$prefix$branch$concreteElementName")
        if (propertyList.isNotEmpty()) {
            builder.append("(")
            builder.append(propertyList.entries.joinToString(", ") { (k, v) -> "$k=$v" })
            builder.append(")")
        }
        builder.append("\n")
        if (!isLast) {
            builder.append(target!!.dumpTree("$prefix| ", true))
        } else {
            builder.append(target!!.dumpTree("$prefix  ", true))
        }
        return builder.toString()
    }
}