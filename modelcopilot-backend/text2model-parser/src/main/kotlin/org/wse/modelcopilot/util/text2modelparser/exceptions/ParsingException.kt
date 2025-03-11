package org.wse.modelcopilot.util.text2modelparser.exceptions

import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.util.text2modelparser.base.Decl

/**
 * The exception is thrown when parsing does not meet the expected rules.
 * It is necessary to check whether the lexical parsing and grammatical parsing are consistent.
 */
class ParsingException(
    private val ruleName: String,
    private val lineNumber: Int,
    private val fileName: String
) : Exception(
    "File $fileName , Line $lineNumber: Parsing error in rule $ruleName, parsing logic conflicts with syntax rules."
) {
    constructor(ruleName: String, ctx: ParserRuleContext, fileName: String) : this(ruleName, ctx.start.line, fileName)

    constructor(ruleName: String, decl: Decl) : this(ruleName, decl.lineNumber, decl.file.name)
}