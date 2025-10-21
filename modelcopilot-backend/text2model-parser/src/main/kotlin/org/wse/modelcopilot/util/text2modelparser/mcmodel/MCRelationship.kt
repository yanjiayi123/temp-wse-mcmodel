package org.wse.modelcopilot.util.text2modelparser.mcmodel

import com.google.protobuf.Any
import com.google.protobuf.GeneratedMessage
import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.text2modelparser.protobuf.MCAnnotatingElementPb
import org.wse.modelcopilot.text2modelparser.protobuf.MCElementPb
import org.wse.modelcopilot.text2modelparser.protobuf.MCRelationshipPb
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext

open class MCRelationship(
    parseContext: ParseContext,
    concreteElementName: String = "Relationship",
    cst: ParserRuleContext
) : MCElement(parseContext, concreteElementName, null, cst) {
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

    override fun serialize(): GeneratedMessage {
        return MCRelationshipPb.newBuilder()
            .setElementID(elementID)
            .setConcreteElementName(concreteElementName)
            .setLocation(location.serialize())
            .setTarget(Any.newBuilder().setValue(target!!.serialize().toByteString()).build())
            .addAllAnnotations(annotations.map { it.serialize() as MCAnnotatingElementPb })
            .build()
    }
}