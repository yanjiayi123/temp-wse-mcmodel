package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PortionKind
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

        fun portionKindFromStr(str: String): PortionKind {
            return when(str){
                "snapshot" -> PortionKind.SNAPSHOT
                "timeslice" -> PortionKind.TIMESLICE
                else -> throw IllegalArgumentException()
            }
        }
    }
}