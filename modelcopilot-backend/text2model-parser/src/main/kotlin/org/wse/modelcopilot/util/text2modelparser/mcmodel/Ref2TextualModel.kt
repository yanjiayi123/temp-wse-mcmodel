package org.wse.modelcopilot.util.text2modelparser.mcmodel

import org.antlr.v4.runtime.ParserRuleContext
import org.antlr.v4.runtime.Token
import org.antlr.v4.runtime.tree.TerminalNode
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext

/**
 * the location of AST in its textual notation
 */
class Ref2TextualModel(
    cst: ParserRuleContext,
    context: ParseContext
) {
    private val fileName: String
    private val startLine: Int
    private val startCol: Int
    private val endLine: Int
    private val endCol: Int

    init {
        val startToken: Token
        val endToken: Token
        if (cst is TerminalNode) {
            startToken = cst.symbol
            endToken = cst.symbol
        } else {
            startToken = cst.start
            endToken = cst.stop
        }

        fileName = context.fileName
        startLine = startToken.line
        startCol = startToken.charPositionInLine + 1 // 从0开始 +1改为从1开始
        endLine = endToken.line
        endCol = endToken.charPositionInLine + endToken.text.length
    }

    override fun toString(): String {
        return "[file: $fileName, line: $startLine]"
    }
}