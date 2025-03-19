package org.wse.modelcopilot.util.text2modelparser.constraints

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*

// Processing derivation constraints
class DerivationConstraints(val globalSymbolTable : MutableList<Element>) {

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


        if (element is Relationship) processRelationship(element)
        if (element is Namespace) processNamespace(element)

    }

    private fun processRelationship(relationship: Relationship) {
        relationship.ownedRelatedElement.forEach {
            it.owningRelationship = relationship
            processElement(it)
        }

        if (relationship is Featuring) processFeaturing(relationship)
        if (relationship is Membership) processMembership(relationship)
        // TODO: 如何处理子类继承了多个父类？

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

        if (namespace is Type) processType(namespace)

        //TODO ownedMember

    }

    // TODO
    private fun processFeaturing(featuring: Featuring) {
        // type and feature is not derived?
        featuring.type = featuring.owningRelatedElement as Type
        if (featuring.ownedRelatedElement.isNotEmpty()) {
            featuring.feature = featuring.ownedRelatedElement[0] as Feature
        }
    }

    // TODO
    private fun processMembership(membership: Membership) {

    }

    // TODO
    private fun processType(type: Type) {
        if (type is Feature) processFeature(type)
    }

    // TODO
    private fun processFeature(feature: Feature) {
        feature.isComposite = true

        // deriveFeatureChainingFeature has been processed in FeatureChainAssignment
        // deriveFeatureFeaturingType
        val featuringTypes: MutableList<Type> =
            globalSymbolTable.filterIsInstance<Featuring>().filter { it.feature == feature }.map { it.type }
                .toMutableList()

        if (feature.chainingFeature.isNotEmpty()) {
            featuringTypes.addAll(feature.chainingFeature.first().featuringType)
        }
        feature.featuringType = featuringTypes

    }
}