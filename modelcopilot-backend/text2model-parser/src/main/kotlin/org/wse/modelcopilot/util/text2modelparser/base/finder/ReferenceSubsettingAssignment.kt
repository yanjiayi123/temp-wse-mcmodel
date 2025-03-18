package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.metamodel.generated.kerml.elements.ReferenceSubsetting
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import java.util.*

//TODO 不能处理同一命名空间下多个匿名ReferenceSubsetting引用同一元素
class ReferenceSubsettingAssignment (
    decl: Decl,
    val referencedFeatureName: String? = null,
    val referencingFeatureName: String? = null,
    targetScopeName: String? = null
) : SubsetAssignment(decl, referencedFeatureName, referencingFeatureName, targetScopeName) {
    override fun setProperty(resolvingStack: Stack<ReferenceAssignment>): Boolean {
        if (decl.element !is ReferenceSubsetting) {
            throw ModelConstraintViolationException("Find referencedFeature for ${owningElementDecl!!.element.declaredName} but Relationship is not ReferenceSubsetting", decl)
        }
        if (targetScope == null) targetScope = decl.owningScope
        // 可能与被引用元素同名
        val targetDecl = if (decl.element.owningRelatedElement?.declaredName == referencedFeatureName) {
            targetScope!!.fullResolution(
                name = referencedFeatureName!!,
                resolvingStack = resolvingStack,
                visitorDecl = targetScope?.owningDecl,
                exceptDecl = owningElementDecl!!
            )
        } else {
            targetScope!!.fullResolution(
                name = referencedFeatureName!!,
                resolvingStack = resolvingStack,
                visitorDecl = targetScope?.owningDecl
            )
        }

        decl.element.referencedFeature = targetDecl?.element as? Feature
            ?: return false//throw ModelConstraintViolationException("Use undefined referenced feature name: '$referencedFeatureName'", decl)
        decl.element.referencingFeature = owningElementDecl!!.element as Feature
        setSpecialization(owningElementDecl!!, targetDecl)
        return true
    }

    /**
     * 为匿名的ReferenceUsage命名
     */
    override fun nameAnonymous() {
/*        if (owningElementDecl != null && owningElementDecl!!.element is Usage && owningElementDecl!!.element.declaredName == null) {
            owningElementDecl!!.element.declaredName = referencedFeatureName!!.split(NAMESPACE_OPERATOR).last()
            owningElementDecl!!.owningScope.createNameMap()
        }*/
    }
}