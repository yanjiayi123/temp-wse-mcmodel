package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException

/**
 * 查找引用对象中对featureChain对象的特殊处理，需要逐层查找
 * @param element featureChain对象
 */
class FeatureChainAssignment<T: Element>(
    element: T,
    targetScopeName: String? = null
): ReferenceAssignment<T>(element, "chainingFeature", "featureChaining", Feature::class, targetScopeName) {
    override fun setProperty(symbolTable: Map<Element, Decl>) {
        // 按顺序处理ownedRelationship中的FeatureChaining
        // 先获取所有FeatureChaining
        val featureChainingList = mutableListOf<FeatureChaining>()
        element.ownedRelationship.forEach{
            if (it is FeatureChaining) featureChainingList.add(it)
        }
        if (featureChainingList.size < 2) { // 数量检查
            throw ModelConstraintViolationException("Feature ${element.declaredName}'s feature chaining must have at least two elements", decl!!)
        }

        // 该featureChain是否是一个featureChainMember
        if (!targetScopeName.isNullOrEmpty()) {
            val targetDecl = decl!!.scope.lookup(targetScopeName, symbolTable).firstOrNull()
                ?: throw ModelConstraintViolationException("Feature chain member can't find target feature: $targetScopeName", decl!!)
            targetScope = targetDecl.scope.children.firstOrNull{ it.name == targetScopeName }
        }

        //处理第一个元素
        val name = featureChainingList[0].chainingFeature.declaredName
        if (name != null) {
            if (targetScope == null) targetScope = decl!!.scope
            val results = targetScope!!.lookup(name, symbolTable).mapNotNull { it.element as? Feature }
            if (results.isNotEmpty()) {
                featureChainingList[0].chainingFeature = results.first()
            } else {
                throw ModelConstraintViolationException("Use undefined feature: '$name'", decl!!)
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
                if (membership is FeatureTyping) {
                    for (it in membership.type.ownedRelationship) {
                        if (it.ownedRelatedElement.isNotEmpty() &&
                            it.ownedRelatedElement[0].declaredName == featureChainingList[i].chainingFeature.declaredName) {
                            featureChainingList[i].chainingFeature = it.ownedRelatedElement[0] as Feature
                            curFeature = featureChainingList[i].chainingFeature
                            continue@outer
                        }
                    }
                }
            }
            throw ModelConstraintViolationException("Use undefined feature chain: '$parsedFeatureChain'", decl!!)
        }
    }
}