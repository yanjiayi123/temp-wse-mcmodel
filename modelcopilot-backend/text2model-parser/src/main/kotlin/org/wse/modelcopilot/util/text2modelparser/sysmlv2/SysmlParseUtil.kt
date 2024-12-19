package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.VisibilityKind

class SysmlParseUtil private constructor() {
    companion object {
        fun visibilityFromStr(str: String): VisibilityKind{
            return when(str){
                "public" -> VisibilityKind.PUBLIC
                "private" -> VisibilityKind.PRIVATE
                "protected" -> VisibilityKind.PROTECTED
                else -> throw IllegalArgumentException()
            }
        }
    }
}