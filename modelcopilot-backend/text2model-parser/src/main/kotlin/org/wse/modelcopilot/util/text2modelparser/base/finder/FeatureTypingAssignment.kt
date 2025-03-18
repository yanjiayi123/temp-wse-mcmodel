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
): SpecializationAssignment(decl, generalName = typeName, specificName = typedFeatureName, targetScopeName = targetScopeName) {
    override fun setProperty(resolvingStack: Stack<ReferenceAssignment>): Boolean {
        if (decl.element !is FeatureTyping) {
            throw ModelConstraintViolationException("Find type for featureTyping but Relationship is not FeatureTyping", decl)
        }
        if (!super.findElement(resolvingStack)) return false

        if (typeName != null) {
            decl.element.type = generalDecl!!.element as Type
            if (owningElementDecl != null && owningElementDecl!!.element is Feature) {
                decl.element.typedFeature = owningElementDecl!!.element as Feature
                setSpecialization(owningElementDecl!!, generalDecl!!)
            }
        } else if (typedFeatureName != null) {
            decl.element.typedFeature = specificDecl!!.element as Feature
            if (owningElementDecl != null && owningElementDecl!!.element is Type) {
                decl.element.type = owningElementDecl!!.element as Type
                setSpecialization(specificDecl!!, owningElementDecl!!)
            }
        }
        return true
    }

    override fun errorMessage(): String {
        return "[File ${decl.file.name} , Line ${decl.lineNumber}] Use undefined type name: '$typeName'.\n"
    }
}