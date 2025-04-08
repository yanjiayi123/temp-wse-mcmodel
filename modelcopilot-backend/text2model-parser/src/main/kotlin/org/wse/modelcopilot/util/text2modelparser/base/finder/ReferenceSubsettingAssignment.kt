package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.metamodel.generated.kerml.elements.ReferenceSubsetting
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import java.util.*

/// ReferenceSubsetting的名称解析处理
class ReferenceSubsettingAssignment (
    decl: Decl,
    val referencedFeatureName: String? = null,
    val referencingFeatureName: String? = null,
    targetScopeName: String? = null
) : SubsettingAssignment(decl, referencedFeatureName, referencingFeatureName, targetScopeName) {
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

    override fun errorMessage(): String {
        return "[File ${decl.file.name} , Line ${decl.lineNumber}] Use undefined reference subsetting: '$referencedFeatureName'.\n"
    }
}