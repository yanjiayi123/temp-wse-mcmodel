package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.metamodel.generated.kerml.elements.ReferenceSubsetting
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException

class ReferenceSubsettingAssignment (
    decl: Decl,
    val referencedFeatureName: String? = null,
    val referencingFeatureName: String? = null,
    targetScopeName: String? = null
) : SubsetAssignment(decl, referencedFeatureName, referencingFeatureName, targetScopeName) {
    override fun setProperty(referenceAssignmentList: List<ReferenceAssignment>) {
        if (decl.element !is ReferenceSubsetting) {
            throw ModelConstraintViolationException("Find referencedFeature for ${owningElementDecl!!.element.declaredName} but Relationship is not ReferenceSubsetting", decl)
        }
        super.setProperty(referenceAssignmentList)
        val targetDecl = targetScope!!.fullResolution(referencedFeatureName!!, referenceAssignmentList, targetScope?.owningDecl)
        decl.element.referencedFeature = targetDecl?.element as? Feature
            ?: throw ModelConstraintViolationException("Use undefined referenced feature name: '$referencedFeatureName'", decl)
        decl.element.referencingFeature = owningElementDecl!!.element as Feature
    }

    /**
     * 为匿名的ReferenceUsage命名
     */
    override fun nameAnonymous() {
        if (owningElementDecl != null && owningElementDecl!!.element.declaredName == null) {
            owningElementDecl!!.element.declaredName = referencedFeatureName
            owningElementDecl!!.owningScope.createNameMap()
        }
    }
}