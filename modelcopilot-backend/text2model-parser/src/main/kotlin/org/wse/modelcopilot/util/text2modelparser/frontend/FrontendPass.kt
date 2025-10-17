package org.wse.modelcopilot.util.text2modelparser.frontend

import org.wse.modelcopilot.util.text2modelparser.base.Pass
import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCElement
import org.antlr.v4.runtime.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext

abstract class FrontendPass : Pass<TextualModel, MCElement> {
    abstract val parseContext: ParseContext
    val errorListener: ErrorListener by lazy { ErrorListener() }

    /**
     * 自定义的错误监听器
     * 不直接抛出异常而是把错误都保存
     */
    inner class ErrorListener : BaseErrorListener() {

        override fun syntaxError(
            recognizer: Recognizer<*, *>?,
            offendingSymbol: Any?,
            line: Int,
            charPositionInLine: Int,
            msg: String?,
            exception: RecognitionException?
        ) {
            parseContext.logger.error("[File ${parseContext.fileName} , Line $line] syntax error:$msg", this::class)
        }
    }
}