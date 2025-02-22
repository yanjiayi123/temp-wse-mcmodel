package org.wse.modelcopilot.util.text2modelparser.exceptions

import org.wse.modelcopilot.util.text2modelparser.sysmlv2.Decl

/**
 * Exception thrown when parsing encounters an error that does not meet the model constraints
 * @param message Error message
 * @param lineNumber The line number where the error occurred
 * @param fileName The file name where the error occurred
 */
class ModelConstraintViolationException(override val message: String, val lineNumber: Int, val fileName: String) : Exception(
    "File $fileName , Line $lineNumber: $message"
) {
    constructor(message: String, decl: Decl) : this(message, decl.lineNumber, decl.fileName)
}