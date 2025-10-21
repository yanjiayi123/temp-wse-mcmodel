package org.wse.modelcopilot.util.text2modelparser.mcmodel

import com.google.protobuf.GeneratedMessage
import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.text2modelparser.protobuf.MCMembershipPb
import org.wse.modelcopilot.text2modelparser.protobuf.MCNamespacePb
import org.wse.modelcopilot.util.text2modelparser.base.Identification
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext
import org.wse.modelcopilot.util.text2modelparser.base.Ref2TextualModel

class MCNamespace(
    parseContext: ParseContext,
    concreteElementName: String,
    identification: Identification?,
    location: Ref2TextualModel,
    elementID: String,
    val isRoot: Boolean
) : MCElement(parseContext, concreteElementName, identification, location, elementID) {
    val memberships: MutableList<MCMembership> = mutableListOf()

    /**
     * 从cst构造
     */
    constructor(
        parseContext: ParseContext,
        concreteElementName: String = "Namespace",
        identification: Identification? = null,
        cst: ParserRuleContext,
        isRoot: Boolean = false
    ) : this(
        parseContext = parseContext,
        concreteElementName = concreteElementName,
        identification = identification,
        location = Ref2TextualModel(cst, parseContext),
        elementID = parseContext.elementIDProvider.getElementID(),
        isRoot = isRoot
    )

    /**
     * 反序列化
     */
    constructor(
        parseContext: ParseContext,
        pb: MCNamespacePb
    ) : this(
        parseContext = parseContext,
        concreteElementName = pb.concreteElementName,
        identification = Identification(pb.identification),
        location = Ref2TextualModel(pb.location),
        elementID = pb.elementID,
        isRoot = pb.isRoot
    )

    fun addMembership(mcMembership: MCMembership) {
        memberships.add(mcMembership)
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

    override fun serialize(): GeneratedMessage {
        return MCNamespacePb.newBuilder()
            .setElementID(elementID)
            .setConcreteElementName(concreteElementName)
            .setIdentification(identification?.toString() ?: "")
            .setLocation(location.serialize())
            .setIsRoot(isRoot)
            .addAllMemberships(memberships.map { it.serialize() as MCMembershipPb }.toList())
            .build()
    }
}