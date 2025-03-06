package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException

/**
 * 查找引用对象中对featureChain对象的特殊处理，需要逐层查找
 * @param element featureChain对象
 */
class FeatureChainAssignment<T: Element>(
    element: T,
    targetScopeName: String? = null
): ReferenceAssignment<T>(element, "chainingFeature", "featureChaining", Feature::class, targetScopeName) {
    override fun setProperty(symbolTable: Map<Element, Decl>, referenceAssignmentList: List<ReferenceAssignment<*>>) {
        // 按顺序处理ownedRelationship中的FeatureChaining
        // 先获取所有FeatureChaining
        val featureChainingList = mutableListOf<FeatureChaining>()
        element.ownedRelationship.forEach{
            if (it is FeatureChaining) featureChainingList.add(it)
        }
        if (featureChainingList.size < 2) { // 数量检查
            throw ModelConstraintViolationException("Feature ${element.declaredName}'s feature chaining must have at least two elements", decl!!)
        }

        //处理第一个元素
        val name = featureChainingList[0].chainingFeature.declaredName
        if (name != null) {
            if (targetScope == null) targetScope = decl!!.owningScope
            val firstFeature = targetScope!!.lookup(name, symbolTable, referenceAssignmentList)?.element as? Feature
            if (firstFeature != null) {
                featureChainingList[0].chainingFeature = firstFeature
            } else {
                throw ModelConstraintViolationException("Use undefined feature: '$name'", decl!!)
            }
        }

        //处理后面的元素
        var parsedFeatureChain : String = featureChainingList[0].chainingFeature.declaredName!!
        var curFeature = featureChainingList[0].chainingFeature
        for (i in 1 until featureChainingList.size) {
            parsedFeatureChain = parsedFeatureChain + '.' + featureChainingList[i].chainingFeature.declaredName
            // 从curFeature的作用域及其所有父类的作用域查找
            val targetDecl = symbolTable[curFeature]?.let {curFeatureDecl ->
                featureChainingList[i].chainingFeature.declaredName?.let { targetName ->
                    curFeatureDecl.ownedScope.lookupCur(targetName, symbolTable, referenceAssignmentList)
                }
            }
            if (targetDecl != null) {
                featureChainingList[i].chainingFeature = targetDecl.element as Feature
                curFeature = featureChainingList[i].chainingFeature
            } else {
                throw ModelConstraintViolationException("Use undefined feature chain: '$parsedFeatureChain'", decl!!)
            }
        }
    }
}