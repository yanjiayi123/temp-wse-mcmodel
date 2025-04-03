package org.wse.modelcopilot.util.text2modelparser.kerml

import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*

/**
 * utility class for KerML code parser
 */
object KerMLParseUtil {
    /**
     * Convert a string to an enumeration type VisibilityKind
     */
    fun visibilityFromStr(str: String): VisibilityKind {
        return when (str) {
            "public" -> VisibilityKind.PUBLIC
            "private" -> VisibilityKind.PRIVATE
            "protected" -> VisibilityKind.PROTECTED
            else -> throw IllegalArgumentException()
        }
    }
}