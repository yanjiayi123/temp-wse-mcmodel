package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureChaining
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Membership
import org.wse.modelcopilot.util.text2modelparser.exceptions.SemanticException

class FeatureChainAssignment<T: Element>(
    element: T
): ReferenceAssignment<T>(element, "chainingFeature", "featureChaining", Feature::class) {
    override fun setProperty() {
        if (decl == null) {
            throw SemanticException("Element ${element.declaredName} can not find Decl.")
        }
        // 按顺序处理ownedRelationship中的FeatureChaining
        // 先获取所有FeatureChaining
        val featureChainingList = mutableListOf<FeatureChaining>()
        element.ownedRelationship.forEach{
            if (it is FeatureChaining) featureChainingList.add(it)
        }
        if (featureChainingList.size < 2) { // 数量检查
            throw SemanticException("Feature ${element.declaredName}'s feature chaining must have at least two elements", decl!!.lineNumber)
        }

        // 该featureChain是否是一个featureChainMember
        if (!targetScopeName.isNullOrEmpty()) {
            val targetDecl = decl!!.scope.lookup(targetScopeName).firstOrNull()
                ?: throw SemanticException("Feature chain member can't find target feature: $targetScopeName", decl!!.lineNumber)
            targetScope = targetDecl.scope.children.firstOrNull{ it.name == targetScopeName }
        }

        //处理第一个元素
        val name = featureChainingList[0].chainingFeature.declaredName
        if (name != null) {
            if (targetScope == null) targetScope = decl!!.scope
            val results = targetScope!!.lookup(name).mapNotNull { it.element as? Feature }
            if (results.isNotEmpty()) {
                featureChainingList[0].chainingFeature = results.first()
            } else {
                throw SemanticException("Use undefined feature: '$name'", decl!!.lineNumber)
            }
        }

        //处理后面的元素
        var parsedFeatureChain : String = featureChainingList[0].chainingFeature.declaredName!!
        var curFeature = featureChainingList[0].chainingFeature
        outer@ for (i in 1 until featureChainingList.size) {
            parsedFeatureChain = parsedFeatureChain + '.' + featureChainingList[i].chainingFeature.declaredName
            // 遍历上一个feature的所有membership
            for (membership in curFeature.ownedRelationship) {
                if (membership is Membership &&
                    membership.ownedRelatedElement.isNotEmpty() &&
                    membership.ownedRelatedElement[0].declaredName == featureChainingList[i].chainingFeature.declaredName) {
                    featureChainingList[i].chainingFeature = membership.ownedRelatedElement[0] as Feature
                    curFeature = featureChainingList[i].chainingFeature
                    continue@outer
                }
            }
            throw SemanticException("Use undefined feature chain: '$parsedFeatureChain'", decl!!.lineNumber)
        }
    }
}