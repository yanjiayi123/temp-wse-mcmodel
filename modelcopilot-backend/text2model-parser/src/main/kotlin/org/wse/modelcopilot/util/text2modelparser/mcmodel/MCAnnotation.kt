package org.wse.modelcopilot.util.text2modelparser.mcmodel

import com.google.protobuf.GeneratedMessage
import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.text2modelparser.protobuf.MCAnnotationPb
import org.wse.modelcopilot.text2modelparser.protobuf.MCElementPb
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext

/**
 * 连接annotatingElement和annotatedElement
 * 一个annotatingElement可以拥有多个annotation，以连接多个annotatedElement
 */
class MCAnnotation(
    parseContext: ParseContext,
    cst: ParserRuleContext,
    val annotatedElement: MCElement
) : MCRelationship(parseContext, "Annotation", cst){

    override fun dumpTree(prefix: String, isLast: Boolean): String {
        val builder = StringBuilder()
        builder.append(super.dumpTree(prefix, isLast))
        if (!isLast) {
            builder.append(annotatedElement.dumpTree("$prefix| ", true))
        } else {
            builder.append(annotatedElement.dumpTree("$prefix  ", true))
        }
        return builder.toString()
    }

    override fun serialize(): GeneratedMessage = MCAnnotationPb.newBuilder()
        .setElementID(elementID)
        .setConcreteElementName(concreteElementName)
        .setLocation(location.serialize())
        .setAnnotatedElement(annotatedElement.serialize() as MCElementPb)
        .build()

}