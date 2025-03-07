package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Specialization
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Type
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException

open class SpecializationAssignment(
    decl: Decl,
    targetScopeName: String? = null
):ReferenceAssignment(decl, "", "", Feature::class, targetScopeName) {
    protected fun setSpecialization(specificDecl: Decl, generalDecl: Decl) {
        if (decl.element !is Specialization) {
            throw ModelConstraintViolationException("Specialization failed.", decl)
        }
        decl.element.specific = specificDecl.element as Type
        decl.element.general = generalDecl.element as Type
        specificDecl.generalDecl.add(generalDecl)
    }
}