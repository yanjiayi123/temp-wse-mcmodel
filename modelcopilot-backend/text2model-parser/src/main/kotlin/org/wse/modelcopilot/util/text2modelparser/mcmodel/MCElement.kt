package org.wse.modelcopilot.util.text2modelparser.mcmodel

import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext

open class MCElement (
    val parseContext: ParseContext,
    val concreteElementName: String = "Element",
    val identification: Identification? = null,
    cst: ParserRuleContext
) {
    val propertyList: MutableMap<String, Any> = HashMap()
    val elementID: String = parseContext.elementIDProvider.getElementID()
    val location: Ref2TextualModel = Ref2TextualModel(cst, parseContext)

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
}