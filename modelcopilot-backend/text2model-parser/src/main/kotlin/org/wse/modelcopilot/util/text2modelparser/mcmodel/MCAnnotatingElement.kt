package org.wse.modelcopilot.util.text2modelparser.mcmodel

import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext

class MCAnnotatingElement(
    parseContext: ParseContext,
    identification: Identification? = null,
    cst: ParserRuleContext,
    val annotationType: AnnotatingElementType,
    val body: String,
    val locale: String? = null,
    val language: String? = null,
) : MCElement(parseContext, annotationType.toString(), identification, cst) {
    // 连接annotated elements
    val annotations: MutableList<MCAnnotation> = mutableListOf()

    override fun dumpTree(prefix: String, isLast: Boolean): String {
        val branch = if (isLast) LAST_DUMP_OP else LIST_DUMP_OP
        val builder = StringBuilder()
        builder.append("$prefix$branch$concreteElementName(")
        val list = mutableListOf<String>()
        if (identification != null) {
            list.add("name=$identification")
        }
        list.add("body=$body")
        if (locale != null) {
            list.add("locale=$locale")
        }
        if (language != null) {
            list.add("language=$language")
        }
        builder.append("${list.joinToString(", ")}, ")
        if (annotations.isNotEmpty()) {
            builder.append("annotated=")
            builder.append(annotations.joinToString(", ") { it.annotatedElement.identification.toString() })
        }
        builder.append(")\n")
        return builder.toString()
    }
}