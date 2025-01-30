package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.util.text2modelparser.exceptions.SemanticException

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

        fun featureDirectionFromStr(str:String): FeatureDirectionKind{
            return when(str){
                "in" -> FeatureDirectionKind.IN
                "out" ->FeatureDirectionKind.OUT
                "inout" ->FeatureDirectionKind.INOUT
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

        fun stateSubactionKindFromStr(str: String): StateSubactionKind {
            return when(str) {
                "entry" -> StateSubactionKind.ENTRY
                "do" -> StateSubactionKind.DO
                "exit" -> StateSubactionKind.EXIT
                else -> throw IllegalArgumentException()
            }
        }

        //TODO
        fun transitionFeatureKindFromStr(str: String): TransitionFeatureKind {
            return when(str) {
                "accept" -> TransitionFeatureKind.TRIGGER
                "if" -> TransitionFeatureKind.GUARD
                "do" -> TransitionFeatureKind.EFFECT
                else -> throw IllegalArgumentException()
            }
        }

        fun triggerKindFromStr(str: String): TriggerKind {
            return when(str) {
                "at" -> TriggerKind.AT
                "after" -> TriggerKind.AFTER
                "when" -> TriggerKind.WHEN
                else -> throw IllegalArgumentException()
            }
        }


    }
}