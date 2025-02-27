package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*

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

    /**
     * Establish bidirectional relationship between a Relationship and its ownedRelatedElement
     */
    fun addRelatedElement(relationship: Relationship, element: Element) {
        relationship.ownedRelatedElement.add(element)
        element.owningRelationship = relationship
    }

    /**
     * Establish bidirectional relationship between a Element and its ownedRelationship
     */
    fun addRelationship(element: Element, relationship: Relationship) {
        element.ownedRelationship.add(relationship)

    }

    /**
     * Set derived properties, starting from the topmost Element
     */
    fun processElement(element: Element) {
        element.ownedRelationship.forEach {
            it.owningRelatedElement = element
            processElement(it)
        }
        // attribute
        //TODO isLibraryElement
        //TODO name
        //TODO ownedAnnotation

        // ownedElement
        element.ownedRelationship.forEach {
            element.ownedElement.addAll(it.ownedRelatedElement)
        }
        // owner
        element.owner = element.owningRelationship?.owningRelatedElement
        // owningMembership
        if (element.owningRelationship is Membership) {
            element.owningMembership = element.owningRelationship as OwningMembership
        }
        // owningNamespace
        element.owningNamespace = element.owningMembership?.membershipOwningNamespace // 未设置

        //TODO qualifiedName
        //TODO shortName
        //TODO textualRepresentation

        if (element is Relationship) {
            processRelationship(element)
        } else if (element is Namespace) {
            processNamespace(element)
        }
    }

    private fun processRelationship(relationship: Relationship) {
        relationship.ownedRelatedElement.forEach {
            it.owningRelationship = relationship
            processElement(it)
        }
    }

    private fun processNamespace(namespace: Namespace) {
        //TODO importedMembership
        //TODO member
        //TODO membership

        namespace.ownedRelationship.forEach {
            // ownedImport
            if (it is Import && it.importOwningNamespace == namespace) {
                namespace.ownedImport.add(it)
            }
            // ownedMembership
            if (it is Membership && it.membershipOwningNamespace == namespace) {
                namespace.ownedMembership.add(it)
            }
        }

        //TODO ownedMember

    }
}