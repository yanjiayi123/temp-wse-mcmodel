package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureDirectionKind
import org.wse.modelcopilot.metamodel.generated.kerml.elements.VisibilityKind
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PortionKind
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.StateSubactionKind
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.TransitionFeatureKind
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.TriggerKind

/**
 * utility class for SysMLV2 code parser
 */
object SysMLV2ParseUtil {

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

    /**
     * Convert a string to an enumeration type FeatureDirectionKind
     */
    fun featureDirectionFromStr(str: String): FeatureDirectionKind {
        return when (str) {
            "in" -> FeatureDirectionKind.IN
            "out" -> FeatureDirectionKind.OUT
            "inout" -> FeatureDirectionKind.INOUT
            else -> throw IllegalArgumentException()
        }
    }

    /**
     * Convert a string to an enumeration type PortionKind
     */
    fun portionKindFromStr(str: String): PortionKind {
        return when (str) {
            "snapshot" -> PortionKind.SNAPSHOT
            "timeslice" -> PortionKind.TIMESLICE
            else -> throw IllegalArgumentException()
        }
    }

    /**
     * Convert a string to an enumeration type StateSubactionKind
     */
    fun stateSubactionKindFromStr(str: String): StateSubactionKind {
        return when (str) {
            "entry" -> StateSubactionKind.ENTRY
            "do" -> StateSubactionKind.DO
            "exit" -> StateSubactionKind.EXIT
            else -> throw IllegalArgumentException()
        }
    }

    /**
     * Convert a string to an enumeration type TransitionFeatureKind
     */
    fun transitionFeatureKindFromStr(str: String): TransitionFeatureKind {
        return when (str) {
            "accept" -> TransitionFeatureKind.TRIGGER
            "if" -> TransitionFeatureKind.GUARD
            "do" -> TransitionFeatureKind.EFFECT
            else -> throw IllegalArgumentException()
        }
    }

    /**
     * Convert a string to an enumeration type TriggerKind
     */
    fun triggerKindFromStr(str: String): TriggerKind {
        return when (str) {
            "at" -> TriggerKind.AT
            "after" -> TriggerKind.AFTER
            "when" -> TriggerKind.WHEN
            else -> throw IllegalArgumentException()
        }
    }
}