package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Redefinition
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.base.NAMESPACE_OPERATOR
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException
import java.util.*

/// 设置重定义的专有逻辑
class RedefineAssignment(
    decl: Decl,
    val redefinedFeatureName: String? = null,
    val redefiningFeatureName: String? = null,
    targetScopeName: String? = null
) : SpecializationAssignment(decl, generalName = redefinedFeatureName, specificName = redefiningFeatureName, targetScopeName = targetScopeName) {
    override fun setProperty(resolvingStack: Stack<ReferenceAssignment>): Boolean {
        if (decl.element !is Redefinition) {
            throw ModelConstraintViolationException("Find define for ${(decl.element as Relationship).owningRelatedElement?.declaredName} but Relationship is not Redefine", decl)
        }
        if (targetScope == null) targetScope = decl.owningScope
        if (redefinedFeatureName != null && redefiningFeatureName == null) { // 寻找被重定义元素
            val targetDecl = if (decl.element.owningRelatedElement?.declaredName == redefinedFeatureName) {
                targetScope!!.fullResolution( // 被重定义元素可能和重定义元素同名 搜索时排除重定义元素
                    name = redefinedFeatureName,
                    resolvingStack = resolvingStack,
                    visitorDecl = targetScope?.owningDecl,
                    exceptDecl = owningElementDecl!!
                )
            } else {
                targetScope!!.fullResolution(
                    name = redefinedFeatureName,
                    resolvingStack = resolvingStack,
                    visitorDecl = targetScope?.owningDecl
                )
            }
            decl.element.redefinedFeature = targetDecl?.element as? Feature
                ?: return false/*throw ModelConstraintViolationException(
                    "Use undefined redefinedFeature name: '$redefinedFeatureName'",
                    decl
                )*/

            decl.element.redefiningFeature = owningElementDecl!!.element as Feature
            setSpecialization(owningElementDecl!!, targetDecl)
        } else if (redefinedFeatureName != null && redefiningFeatureName != null) { // 双向寻找
            val redefinedDecl = targetScope!!.fullResolution(
                name = redefinedFeatureName,
                resolvingStack = resolvingStack,
                visitorDecl = targetScope?.owningDecl
            )
            decl.element.redefinedFeature = redefinedDecl?.element as? Feature
                ?: return false/*throw ModelConstraintViolationException(
                    "Use undefined redefinedFeature name: '$redefinedFeatureName'", decl)*/
            val redefiningDecl = targetScope!!.fullResolution(
                name = redefiningFeatureName,
                resolvingStack = resolvingStack,
                visitorDecl = targetScope?.owningDecl
            )
            decl.element.redefiningFeature = redefiningDecl?.element as? Feature
                ?: return false/*throw ModelConstraintViolationException(
                    "Use undefined redefiningFeature name: '$redefiningFeatureName'", decl
                )*/
            setSpecialization(redefiningDecl, redefinedDecl)
        } else {
            throw ParsingException("RedefineAssignment", decl)
        }
        return true
    }

    /**
     * 匿名的重定义元素默认与被重定义元素同名 为这种情况的匿名元素命名
     */
    override fun nameAnonymous() {
        if (redefinedFeatureName != null && owningElementDecl != null && owningElementDecl!!.element.declaredName == null) {
            owningElementDecl!!.element.declaredName = redefinedFeatureName.split(NAMESPACE_OPERATOR).last()
            owningElementDecl!!.owningScope.createNameMap()
        }
    }
}