package org.wse.modelcopilot.util.text2modelparser.mcmodel

import com.google.protobuf.GeneratedMessage
import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.text2modelparser.protobuf.MCElementPb
import org.wse.modelcopilot.util.text2modelparser.base.Identification
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext
import org.wse.modelcopilot.util.text2modelparser.base.Ref2TextualModel

/**
 * 所有MCModel的基类
 */
open class MCElement (
    val parseContext: ParseContext,
    val concreteElementName: String = "Element",
    val identification: Identification? = null,
    val location: Ref2TextualModel,
    val elementID: String,
    val propertyList: MutableMap<String, Any> = HashMap()
) {
    /**
     * 从cst构造
     */
    constructor(
        parseContext: ParseContext,
        concreteElementName: String = "Element",
        identification: Identification? = null,
        cst: ParserRuleContext
    ) : this(
        parseContext = parseContext,
        concreteElementName = concreteElementName,
        identification = identification,
        location = Ref2TextualModel(cst, parseContext),
        elementID = parseContext.elementIDProvider.getElementID()
    )

    /**
     * 反序列化
     */
    constructor(
        parseContext: ParseContext,
        pb: MCElementPb
    ) : this(
        parseContext = parseContext,
        concreteElementName = pb.concreteElementName,
        identification = Identification(pb.identification),
        location = Ref2TextualModel(pb.location),
        elementID = pb.elementID
    )

    /**
     * 用属性名获取属性，不存在时会抛出异常
     */
    fun getProperty(name: String) : Any{
        if (!propertyList.containsKey(name)) {
            parseContext.logger.error("Property $name in concrete name $concreteElementName not found", this::class)
            throw Exception("Property $name not found in concrete name $concreteElementName")
        }
        return propertyList[name]!!
    }

    /**
     * 树状结构可视化
     */
    open fun dumpTree(prefix: String = "", isLast: Boolean = true): String {
        val branch = if (isLast) LAST_DUMP_OP else LIST_DUMP_OP
        val builder = StringBuilder()
        builder.append("$prefix$branch$concreteElementName(name=$identification")
        propertyList.forEach { (k, v) ->
            builder.append(", $k=$v")
        }
        builder.append(")\n")

        return builder.toString()
    }

    /**
     * pb序列化
     */
    open fun serialize(): GeneratedMessage = MCElementPb.newBuilder()
        .setElementID(elementID)
        .setConcreteElementName(concreteElementName)
        .setIdentification(identification?.toString() ?: "")
        .setLocation(location.serialize())
        .build()
}