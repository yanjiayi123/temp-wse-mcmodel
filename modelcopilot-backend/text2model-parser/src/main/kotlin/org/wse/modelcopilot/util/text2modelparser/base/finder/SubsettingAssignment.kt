package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Subsetting
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException
import java.util.*

/// 设置子集化的专有逻辑
open class SubsettingAssignment (
    decl: Decl,
    val subsettedFeatureName: String? = null,
    val subsettingFeatureName: String? = null,
    targetScopeName: String? = null
):SpecializationAssignment(decl, generalName = subsettedFeatureName, specificName = subsettingFeatureName, targetScopeName = targetScopeName) {
    override fun setProperty(resolvingStack: Stack<ReferenceAssignment>): Boolean {
        if (decl.element !is Subsetting) {
            throw ModelConstraintViolationException("Find superclass for ${owningElementDecl!!.element.declaredName} but Relationship is not Subset", decl)
        }
        if (!super.findElement(resolvingStack)) return false

        if (subsettedFeatureName != null && subsettingFeatureName == null) { // 寻找父集
            decl.element.subsettedFeature = generalDecl!!.element as Feature
            decl.element.subsettingFeature = owningElementDecl!!.element as Feature
            setSpecialization(owningElementDecl!!, generalDecl!!)
        } else if (subsettedFeatureName != null && subsettingFeatureName != null) {
            decl.element.subsettingFeature = specificDecl!!.element as Feature
            decl.element.subsettedFeature = generalDecl!!.element as Feature
            setSpecialization(specificDecl!!, generalDecl!!)
        } else {
            throw ParsingException("SubsetAssignment", decl)
        }
        return true
    }

    override fun errorMessage(): String {
        return "[File ${decl.file.name} , Line ${decl.lineNumber}] Use undefined subsetted name: '$subsettedFeatureName'.\n"
    }
}