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
        if (!super.findElement(resolvingStack)) return false

        decl.element.referencedFeature = generalDecl!!.element as Feature
        decl.element.referencingFeature = owningElementDecl!!.element as Feature
        setSpecialization(owningElementDecl!!, generalDecl!!)
        return true
    }
}