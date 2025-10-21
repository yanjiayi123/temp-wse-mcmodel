package org.wse.modelcopilot.util.text2modelparser.base

import org.antlr.v4.runtime.ParserRuleContext
import org.antlr.v4.runtime.Token
import org.antlr.v4.runtime.tree.TerminalNode
import org.wse.modelcopilot.text2modelparser.protobuf.Location

/**
 * the location of AST in its textual notation
 */
class Ref2TextualModel private constructor(
    val fileName: String,
    val startLine: Int,
    val startCol: Int,
    val endLine: Int,
    val endCol: Int
) {
    /**
     * 从cst构造
     */
    constructor(cst: ParserRuleContext, context: ParseContext)
            : this(
        fileName = context.fileName,
        startLine = if (cst is TerminalNode) cst.symbol.line else cst.start.line,
        startCol = if (cst is TerminalNode) cst.symbol.charPositionInLine + 1 else cst.start.charPositionInLine + 1,
        endLine = if (cst is TerminalNode) cst.symbol.line else cst.stop.line,
        endCol = if (cst is TerminalNode) cst.symbol.charPositionInLine + cst.symbol.text.length else cst.stop.charPositionInLine + cst.stop.text.length
    )

    /**
     * 从pb反序列化
     */
    constructor(
        pb: Location
    ) : this(pb.fileName, pb.startLine, pb.startCol, pb.endLine, pb.endCol)

    /**
     * 序列化为pb
     */
    fun serialize(): Location = Location.newBuilder()
        .setFileName(fileName)
        .setStartLine(startLine)
        .setStartCol(startCol)
        .setEndLine(endLine)
        .setEndCol(endCol)
        .build()

    override fun toString(): String {
        return "[file: $fileName, line: $startLine]"
    }
}