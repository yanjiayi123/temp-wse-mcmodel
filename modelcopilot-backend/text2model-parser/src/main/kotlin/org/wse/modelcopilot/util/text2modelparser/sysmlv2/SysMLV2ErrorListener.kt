package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.*

/**
 * 自定义的错误监听器
 */
class SysMLV2ErrorListener : BaseErrorListener() {
    val errors = mutableListOf<String>()
    override fun syntaxError(
        recognizer: Recognizer<*, *>?,
        offendingSymbol: Any?,
        line: Int,
        charPositionInLine: Int,
        msg: String?,
        exception: RecognitionException?
    ) {
        errors.add("Line:${line},error:${msg}")
    }
}