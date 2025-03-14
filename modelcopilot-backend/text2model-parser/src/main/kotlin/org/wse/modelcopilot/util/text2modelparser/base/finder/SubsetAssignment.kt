package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Subsetting
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException
import java.util.*

/// 设置子集化的专有逻辑
open class SubsetAssignment (
    decl: Decl,
    val subsettedFeatureName: String? = null,
    val subsettingFeatureName: String? = null,
    targetScopeName: String? = null
):SpecializationAssignment(decl, subsettedFeatureName, targetScopeName) {
    override fun setProperty(resolvingStack: Stack<ReferenceAssignment>): Boolean {
        if (decl.element !is Subsetting) {
            throw ModelConstraintViolationException("Find superclass for ${owningElementDecl!!.element.declaredName} but Relationship is not Subset", decl)
        }
        if (targetScope == null) targetScope = decl.owningScope
        if (subsettedFeatureName != null && subsettingFeatureName == null) { // 寻找父集
            val targetDecl = targetScope!!.fullResolution(
                name = subsettedFeatureName,
                resolvingStack = resolvingStack,
                visitorDecl = targetScope?.owningDecl
            )
            decl.element.subsettedFeature = targetDecl?.element as? Feature
                ?: return false//throw ModelConstraintViolationException("Use undefined subsetted feature name: '$subsettedFeatureName'", decl)
            decl.element.subsettingFeature = owningElementDecl!!.element as Feature
            setSpecialization(owningElementDecl!!, targetDecl)
        } else if (subsettedFeatureName != null && subsettingFeatureName != null) {
            val subsettingDecl = targetScope!!.fullResolution(
                name = subsettingFeatureName,
                resolvingStack = resolvingStack,
                visitorDecl = targetScope?.owningDecl
            )
            decl.element.subsettingFeature = subsettingDecl?.element as? Feature
                ?: return false//throw ModelConstraintViolationException("Use undefined subsetting feature name: '$subsettingFeatureName'", decl)
            val subsettedDecl = targetScope!!.fullResolution(
                name = subsettedFeatureName,
                resolvingStack = resolvingStack,
                visitorDecl = targetScope?.owningDecl
            )
            decl.element.subsettedFeature = subsettedDecl?.element as? Feature
                ?: return false//throw ModelConstraintViolationException("Use undefined subsetted feature name: '$subsettedFeatureName'", decl)
            setSpecialization(subsettingDecl, subsettedDecl)
        } else {
            throw ParsingException("SubsetAssignment", decl)
        }
        return true
    }
}