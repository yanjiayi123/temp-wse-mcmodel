package org.wse.modelcopilot.util.text2modelparser.mcmodel

import com.google.protobuf.GeneratedMessage
import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.text2modelparser.protobuf.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext

class MCMembership(
    parseContext: ParseContext,
    concreteElementName: String = "Membership",
    cst: ParserRuleContext,
) : MCRelationship(parseContext, concreteElementName, cst) {
    var visibility: Visibility = Visibility.PUBLIC

    override fun dumpTree(prefix: String, isLast: Boolean): String {
        val branch = if (isLast) LAST_DUMP_OP else LIST_DUMP_OP
        val builder = StringBuilder()
        builder.append("$prefix$branch$concreteElementName(visibility=$visibility")
        propertyList.forEach { (k, v) ->
            builder.append(", $k=$v")
        }
        builder.append(")\n")
        if (!isLast) {
            builder.append(target!!.dumpTree("$prefix| ", true))
        } else {
            builder.append(target!!.dumpTree("$prefix  ", true))
        }
        return builder.toString()
    }

    override fun serialize(): GeneratedMessage {
        return MCMembershipPb.newBuilder()
            .setSuper(super.serialize() as MCRelationshipPb)
            .setVisibility(when(visibility) {
                Visibility.PUBLIC -> MCMembershipPb.Visibility.PUBLIC
                Visibility.PROTECTED -> MCMembershipPb.Visibility.PROTECTED
                Visibility.PRIVATE -> MCMembershipPb.Visibility.PRIVATE
            })
            .build()
    }
}