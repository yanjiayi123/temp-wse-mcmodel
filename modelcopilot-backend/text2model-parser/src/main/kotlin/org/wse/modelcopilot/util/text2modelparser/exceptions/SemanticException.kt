package org.wse.modelcopilot.util.text2modelparser.exceptions

class SemanticException(message: String, lineNumber: Int? = null) : Exception(
    if (lineNumber != null) "Line $lineNumber: $message" else message
) {
}