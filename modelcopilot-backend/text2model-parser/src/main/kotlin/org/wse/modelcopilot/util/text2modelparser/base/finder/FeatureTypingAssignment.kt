package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import java.util.*

/// FeatureTyping的专有处理
class FeatureTypingAssignment (
    decl: Decl,
    val typeName: String? = null,
    val typedFeatureName: String? = null,
    targetScopeName: String? = null
): SpecializationAssignment(decl, typeName, targetScopeName) {
    override fun setProperty(resolvingStack: Stack<ReferenceAssignment>): Boolean {
        if (decl.element !is FeatureTyping) {
            throw ModelConstraintViolationException("Find type for featureTyping but Relationship is not FeatureTyping", decl)
        }
        if (targetScope == null) targetScope = decl.owningScope
        if (typeName != null) {
            val targetDecl = targetScope!!.fullResolution(
                name = typeName,
                resolvingStack = resolvingStack,
                visitorDecl = targetScope?.owningDecl
            )
            decl.element.type = targetDecl?.element as? Type
                ?: return false//throw ModelConstraintViolationException("Use undefined type name: '$typeName'", decl)
            if (owningElementDecl != null && owningElementDecl!!.element is Feature) {
                decl.element.typedFeature = owningElementDecl!!.element as Feature
                setSpecialization(owningElementDecl!!, targetDecl)
            }
        } else if (typedFeatureName != null) {
            val targetDecl = targetScope!!.fullResolution(
                name = typedFeatureName,
                resolvingStack = resolvingStack,
                visitorDecl = targetScope?.owningDecl
            )
            decl.element.typedFeature = targetDecl?.element as? Feature
                ?: return false//throw ModelConstraintViolationException("Use undefined typedFeature name: '$typedFeatureName'", decl)
            if (owningElementDecl != null && owningElementDecl!!.element is Type) {
                decl.element.type = owningElementDecl!!.element as Type
                setSpecialization(targetDecl, owningElementDecl!!)
            }
        }
        return true
    }
}