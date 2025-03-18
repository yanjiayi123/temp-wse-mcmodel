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
        if (!super.findElement(resolvingStack)) return false

        if (redefinedFeatureName != null && redefiningFeatureName == null) { // 寻找被重定义元素
            decl.element.redefinedFeature = generalDecl!!.element as Feature
            decl.element.redefiningFeature = owningElementDecl!!.element as Feature
            setSpecialization(owningElementDecl!!, generalDecl!!)
        } else if (redefinedFeatureName != null && redefiningFeatureName != null) { // 双向寻找
            decl.element.redefinedFeature = generalDecl!!.element as Feature
            decl.element.redefiningFeature = specificDecl!!.element as Feature
            setSpecialization(specificDecl!!, generalDecl!!)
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

    override fun errorMessage(): String {
        return "[File ${decl.file.name} , Line ${decl.lineNumber}] Use undefined redefinition: '$redefinedFeatureName'.\n"
    }
}