package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Specialization
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Type
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException

/**
 * 和特化相关的ReferenceAssignment的共同父类
 */
open class SpecializationAssignment(
    decl: Decl,
    generalName: String? = null,
    targetScopeName: String? = null
):ReferenceAssignment(decl, generalName?:"", "", Feature::class, targetScopeName) {
    /**
     * 设置特化和泛化关系
     */
    protected fun setSpecialization(specificDecl: Decl, generalDecl: Decl) {
        if (decl.element !is Specialization) {
            throw ModelConstraintViolationException("Specialization failed.", decl)
        }
        decl.element.specific = specificDecl.element as Type
        decl.element.general = generalDecl.element as Type
        specificDecl.generalDecl.add(generalDecl)
    }
}