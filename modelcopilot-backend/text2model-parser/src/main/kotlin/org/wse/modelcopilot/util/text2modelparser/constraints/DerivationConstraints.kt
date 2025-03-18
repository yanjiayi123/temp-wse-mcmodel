package org.wse.modelcopilot.util.text2modelparser.constraints

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*

// Processing derivation constraints
object DerivationConstraints {
    fun processElement(element: Element) {

        element.ownedRelationship.forEach {
            it.owningRelatedElement = element
            processElement(it)
        }
        // attribute
        //TODO isLibraryElement
        //TODO name
        //TODO ownedAnnotation

        // deriveElementOwnedElement
        element.ownedRelationship.forEach {
            element.ownedElement.addAll(it.ownedRelatedElement)
        }
        // deriveElementOwner
        element.owner = element.owningRelationship?.owningRelatedElement
        // owningMembership
        if (element.owningRelationship is Membership) {
            element.owningMembership = element.owningRelationship as OwningMembership
        }
        // deriveOwningNamespace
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
            // deriveNamespaceOwnedImport
            if (it is Import && it.importOwningNamespace == namespace) {
                namespace.ownedImport.add(it)
            }
            // deriveNamespaceOwnedMembership
            if (it is Membership && it.membershipOwningNamespace == namespace) {
                namespace.ownedMembership.add(it)
            }
        }

        //TODO ownedMember

    }
}