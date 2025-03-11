package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

/// 设置Subclassification的专有逻辑
class SubclassificationAssignment(
    decl: Decl,
    private val superclassifierName: String? = null,
    private val subclassifierName: String? = null,
    targetScopeName: String? = null
): SpecializationAssignment(decl, targetScopeName) {
    override fun setProperty(referenceAssignmentList: List<ReferenceAssignment>) {
        if (decl.element !is Subclassification) {
            throw ModelConstraintViolationException("Find superclass for ${owningElementDecl!!.element.declaredName} but Relationship is not Subclassification", decl)
        }
        if (targetScope == null) targetScope = decl.owningScope
        if (superclassifierName != null && subclassifierName == null) { // 寻找父类元素 //TODO 可能还需要判断是否持有featureChain来确认是否是仅赋值父类元素
            val targetDecl = targetScope!!.fullResolution(superclassifierName, referenceAssignmentList, targetScope?.owningDecl)
            decl.element.superclassifier = targetDecl?.element as? Classifier
                ?: throw ModelConstraintViolationException("Use undefined superclassifier name: '$superclassifierName'.", decl)
            decl.element.subclassifier = owningElementDecl!!.element as Classifier
            setSpecialization(owningElementDecl!!, targetDecl)
        } else if (superclassifierName != null && subclassifierName != null) { // KerML中的双向关系
            val superDecl = targetScope!!.fullResolution(superclassifierName, referenceAssignmentList, targetScope?.owningDecl)
            decl.element.superclassifier = superDecl?.element as? Classifier
                ?: throw ModelConstraintViolationException("Use undefined superclassifier name: '$superclassifierName'.", decl)
            val subDecl = targetScope!!.fullResolution(subclassifierName, referenceAssignmentList, targetScope?.owningDecl)
            decl.element.subclassifier = subDecl?.element as? Classifier
                ?: throw ModelConstraintViolationException("Use undefined subclassifier name: '$subclassifierName'.", decl)
            setSpecialization(subDecl, superDecl)
        } else {
            throw ParsingException("SubclassificationAssignment", decl)
        }
    }
}