package org.wse.modelcopilot.util.text2modelparser.mcmodel

import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.util.text2modelparser.base.Identification
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext
import org.wse.modelcopilot.util.text2modelparser.base.QualifiedName

class MCReference(
    val name: QualifiedName,
    val type: String,
    parseContext: ParseContext,
    cst: ParserRuleContext
) : MCElement(
    parseContext, "Reference", Identification(name.toString()), cst
) {

}