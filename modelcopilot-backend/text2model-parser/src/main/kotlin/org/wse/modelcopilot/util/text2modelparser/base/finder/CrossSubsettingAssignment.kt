package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.CrossSubsetting
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import java.util.*
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException

/// CrossSubsetting的专有处理
class CrossSubsettingAssignment (
    decl: Decl,
    val crossedFeatureName: String? = null,
    val crossingFeatureName: String? = null,
    targetScopeName: String? = null
) : SubsettingAssignment(decl, crossedFeatureName, crossingFeatureName, targetScopeName) {
    override fun setProperty(resolvingStack: Stack<ReferenceAssignment>): Boolean {
        if (decl.element !is CrossSubsetting) {
            throw ModelConstraintViolationException("Find crossedFeature for ${owningElementDecl!!.element.declaredName} but Relationship is not CrossSubsetting", decl)
        }
        if (!super.findElement(resolvingStack)) return false

        decl.element.crossedFeature = generalDecl!!.element as Feature
        decl.element.subsettedFeature = decl.element.crossedFeature
        decl.element.crossingFeature = owningElementDecl!!.element as Feature
        decl.element.subsettingFeature = decl.element.crossingFeature
        setSpecialization(owningElementDecl!!, generalDecl!!)
        return true
    }

    override fun errorMessage(): String {
        return "[File ${decl.file.name} , Line ${decl.lineNumber}] Use undefined cross subsetting: '$crossedFeatureName'.\n"
    }
}