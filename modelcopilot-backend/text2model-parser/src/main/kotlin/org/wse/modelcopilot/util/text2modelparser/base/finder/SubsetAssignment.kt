package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Subsetting
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

/// 设置子集化的专有逻辑
class SubsetAssignment (
    decl: Decl,
    val subsettedFeatureName: String? = null,
    val subsettingFeatureName: String? = null,
    targetScopeName: String? = null
):SpecializationAssignment(decl, targetScopeName) {
    override fun setProperty(referenceAssignmentList: List<ReferenceAssignment>) {
        if (decl.element !is Subsetting) {
            throw ModelConstraintViolationException("Find superclass for ${owningElementDecl!!.element.declaredName} but Relationship is not Subset", decl)
        }
        if (targetScope == null) targetScope = decl.owningScope
        if (subsettedFeatureName != null && subsettingFeatureName == null) { // 寻找父集
            val targetDecl = targetScope!!.lookup(subsettedFeatureName, referenceAssignmentList, targetScope?.owningDecl)
            decl.element.subsettedFeature = targetDecl?.element as? Feature
                ?: throw ModelConstraintViolationException("Use undefined subsetted feature name: '$subsettedFeatureName'", decl)
            decl.element.subsettingFeature = owningElementDecl!!.element as Feature
            setSpecialization(owningElementDecl!!, targetDecl)
        } else if (subsettedFeatureName != null && subsettingFeatureName != null) {
            val subsettingDecl = targetScope!!.lookup(subsettingFeatureName, referenceAssignmentList, targetScope?.owningDecl)
            decl.element.subsettingFeature = subsettingDecl?.element as? Feature
                ?: throw ModelConstraintViolationException("Use undefined subsetting feature name: '$subsettingFeatureName'", decl)
            val subsettedDecl = targetScope!!.lookup(subsettedFeatureName, referenceAssignmentList, targetScope?.owningDecl)
            decl.element.subsettedFeature = subsettedDecl?.element as? Feature
                ?: throw ModelConstraintViolationException("Use undefined subsetted feature name: '$subsettedFeatureName'", decl)
            setSpecialization(subsettingDecl, subsettedDecl)
        } else {
            throw ParsingException("SubsetAssignment", decl)
        }
    }
}