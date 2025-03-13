package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import java.util.*

/**
 * 查找引用对象中对featureChain对象的特殊处理，需要逐层查找
 * @param decl featureChain对象
 */
class FeatureChainAssignment(
    decl: Decl,
    targetScopeName: String? = null
): ReferenceAssignment(decl, "chainingFeature", "featureChaining", Feature::class, targetScopeName) {
    override fun setProperty(resolvingStack: Stack<ReferenceAssignment>): Boolean {
        // 按顺序处理ownedRelationship中的FeatureChaining
        // 先获取所有FeatureChaining
        val featureChainingList = mutableListOf<FeatureChaining>()
        decl.element.ownedRelationship.forEach{
            if (it is FeatureChaining) featureChainingList.add(it)
        }
        if (featureChainingList.size < 2) { // 数量检查
            throw ModelConstraintViolationException("Feature ${decl.element.declaredName}'s feature chaining must have at least two elements", decl)
        }

        //处理第一个元素
        val name = featureChainingList[0].chainingFeature.declaredName
        var curFeatureDecl : Decl? = null
        if (name != null) {
            if (targetScope == null) targetScope = decl.owningScope
            curFeatureDecl = targetScope!!.fullResolution(
                name = name,
                resolvingStack = resolvingStack,
                visitorDecl = targetScope?.owningDecl
            )
            if (curFeatureDecl != null) {
                featureChainingList[0].chainingFeature = curFeatureDecl.element as Feature
            } else {
                return false//throw ModelConstraintViolationException("Use undefined feature: '$name'", decl)
            }
        }

        //处理后面的元素
        var parsedFeatureChain : String = name!!
        for (i in 1 until featureChainingList.size) {
            parsedFeatureChain = parsedFeatureChain + '.' + featureChainingList[i].chainingFeature.declaredName
            // 从curFeature的作用域及其所有父类的作用域查找
            val targetDecl = featureChainingList[i].chainingFeature.declaredName?.let {
                curFeatureDecl!!.ownedScope.localResolution(
                    name = it,
                    resolvingStack = resolvingStack,
                    visitorDecl = curFeatureDecl!!
                )
            }
            if (targetDecl != null) {
                featureChainingList[i].chainingFeature = targetDecl.element as Feature
                curFeatureDecl = targetDecl
            } else {
                return false//throw ModelConstraintViolationException("Use undefined feature chain: '$parsedFeatureChain'", decl)
            }
        }
        return true
    }
}