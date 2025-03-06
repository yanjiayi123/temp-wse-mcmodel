package org.wse.modelcopilot.util.text2modelparser.exceptions

import org.antlr.v4.runtime.ParserRuleContext

/**
 * The exception is thrown when parsing does not meet the expected rules.
 * It is necessary to check whether the lexical parsing and grammatical parsing are consistent.
 */
class ParsingException(
    val ruleName: String,
    val ctx: ParserRuleContext,
    val fileName: String
) : Exception(
    "File $fileName , Line ${ctx.start.line}: Parsing error in rule $ruleName, parsing logic conflicts with syntax rules."
)