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
        // importedMembership在处理import时设置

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

        // membership
        namespace.membership.addAll(namespace.ownedMembership)
        namespace.membership.addAll(namespace.importedMembership)

        //member
        namespace.membership.forEach { membership ->
            namespace.member.add(membership.memberElement)
        }

        // ownedMember
        //TODO The owned members of this Namespace, which are the ownedMemberElements of the ownedMemberships of the Namespace. 可能有误
        namespace.ownedMembership.forEach { membership ->
            namespace.ownedMember.add(membership.memberElement)
        }

        if (namespace is Type) processType(namespace)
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
        //TODO memberElementId

        // membershipOwningNamespace
        membership.membershipOwningNamespace = membership.owningRelatedElement as Namespace

        if (membership is OwningMembership) processOwningMembership(membership)
    }

    //TODO
    private fun processOwningMembership(owningMembership: OwningMembership) {
        if (owningMembership is FeatureMembership) processFeatureMembership(owningMembership)
    }

    //TODO
    private fun processFeatureMembership(featureMembership: FeatureMembership) {
        // ownedMemberFeature
        featureMembership.ownedMemberFeature = featureMembership.feature
        //owningType
        featureMembership.owningType = featureMembership.owningRelatedElement as Type
    }

    // TODO
    private fun processType(type: Type) {
        //TODO directedFeature
        //TODO endFeature
        //TODO feature
        //TODO featureMembership
        //TODO inheritedFeature
        //TODO inheritedMembership
        //TODO input
        //TODO intersectingType
        //TODO isConjugated
        //TODO multiplicity
        //TODO output
        //TODO ownedConjugator
        //TODO ownedDifferencing
        //TODO ownedDisjoining

        // ownedFeatureMembership
        type.ownedMember.filterIsInstance<FeatureMembership>().filter { it.owningType == type }.toCollection(type.ownedFeatureMembership)

        // ownedFeature
        type.ownedFeatureMembership.map { it.ownedMemberFeature }.toCollection(type.ownedFeature)

        // ownedEndFeature
        type.endFeature.intersect(type.ownedFeature.toSet()).toCollection(type.ownedEndFeature)

        //TODO ownedIntersecting
        //TODO ownedSpecialization
        //TODO ownedUnioning
        //TODO unioningType

        if (type is Feature) processFeature(type)
    }

    // TODO
    private fun processFeature(feature: Feature) {
        feature.isComposite = true

        // deriveFeatureChainingFeature has been processed in FeatureChainAssignment

        // featureTarget
        if (feature.featureTarget == null) feature.featureTarget = feature

        // deriveFeatureFeaturingType
        val featuringTypes: MutableList<Type> =
            globalSymbolTable.filterIsInstance<Featuring>().filter { it.feature == feature }.map { it.type }
                .toMutableList()

        if (feature.chainingFeature.isNotEmpty()) {
            featuringTypes.addAll(feature.chainingFeature.first().featuringType)
        }
        feature.featuringType = featuringTypes

        if (feature is Usage) processUsage(feature)
        if (feature is Connector) processConnector(feature)
    }

    //TODO
    private fun processUsage(usage: Usage) {
        if (usage is OccurrenceUsage) processOccurrenceUsage(usage)
    }

    //TODO
    private fun processOccurrenceUsage(occurrenceUsage: OccurrenceUsage) {
        if (occurrenceUsage is ActionUsage) processActionUsage(occurrenceUsage)
    }

    //TODO
    private fun processConnector(connector: Connector) {
        //TODO association
        // 不知道怎么和Association关联 下面的属性临时供画图使用

        connector.ownedRelationship.forEach { relationship ->
            if (relationship.ownedRelatedElement.isNotEmpty()) {
                relationship.ownedRelatedElement[0].ownedRelationship.filterIsInstance<ReferenceSubsetting>().map { it.referencedFeature }.toCollection(connector.relatedFeature)
            }
        }
        if (connector.relatedFeature.size == 1) {
            connector.targetFeature.addAll(connector.relatedFeature)
        } else {
            connector.targetFeature.addAll(connector.relatedFeature.drop(1))
        }

    }

    //TODO
    private fun processActionUsage(actionUsage: ActionUsage) {
        if (actionUsage is TransitionUsage) processTransitionUsage(actionUsage)
    }

    private fun processTransitionUsage(transitionUsage: TransitionUsage) {
        // effectAction
        transitionUsage.ownedRelationship.filterIsInstance<TransitionFeatureMembership>()
            .filter { it.kind == TransitionFeatureKind.EFFECT && it.ownedMemberFeature is ActionUsage }
            .map { it.ownedMemberFeature as ActionUsage }
            .toCollection(transitionUsage.effectAction)

        // guardExpression
        transitionUsage.ownedRelationship.filterIsInstance<TransitionFeatureMembership>()
            .filter { it.kind == TransitionFeatureKind.GUARD && it.ownedMemberFeature is Expression }
            .map { it.ownedMemberFeature as Expression }
            .toCollection(transitionUsage.guardExpression)

        // triggerAction
        transitionUsage.ownedRelationship.filterIsInstance<TransitionFeatureMembership>()
            .filter { it.kind == TransitionFeatureKind.TRIGGER && it.ownedMemberFeature is AcceptActionUsage }
            .map { it.ownedMemberFeature as AcceptActionUsage }
            .toCollection(transitionUsage.triggerAction)

        // source
        //TODO 这里是按spec中sourceFeature的逻辑获取 source不知道怎么取
        transitionUsage.ownedMembership.asSequence().filter { it !is FeatureMembership }
            .map { it.memberElement }
            .filterIsInstance<Feature>()
            .map { it.featureTarget }
            .filterIsInstance<ActionUsage>().firstOrNull()?.let { transitionUsage.source = it }

        // succession
        //TODO 文法中TransitionSuccessionMember创建一个OwningMembership
        // 但succession要求ownedFeature中的Succession即FeatureMembership连接的Succession 类型不符
        // 这里直接用了member中的Succession
        transitionUsage.succession = transitionUsage.member.filterIsInstance<Succession>().first()

        // target
        //TODO 不应该有空的情况
        transitionUsage.succession.targetFeature.filterIsInstance<ActionUsage>().firstOrNull()?.let { transitionUsage.target = it }
    }
}