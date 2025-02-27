package org.wse.modelcopilot.util.text2modelparser.exceptions

import org.wse.modelcopilot.util.text2modelparser.sysmlv2.Decl

/**
 * Exception thrown when parsing encounters an error that does not meet the model constraints
 * @param constraintFailureMessage Error message
 * @param constraint Violated Constraints
 * @param lineNumber The line number where the error occurred
 * @param fileName The file name where the error occurred
 */
class ModelConstraintViolationException(
    val constraintFailureMessage: String,
    val lineNumber: Int,
    val fileName: String,
    val constraint: String? = null,//TODO 未完成，暂时设为可空
) : Exception(
    "[File $fileName , Line $lineNumber] Violation of model constraints: $constraintFailureMessage. Constraint: $constraint"
) {
    /**
     * Another constructor that gets the error location from decl
     * @param decl Registration information of the element where the error occurred
     */
    constructor(message: String, decl: Decl, constraint: String? = null) : this(
        message,
        decl.lineNumber,
        decl.fileName,
        constraint
    )
}