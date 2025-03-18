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
        return parseFeatureChain(decl, resolvingStack)
    }
}