package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException
import java.util.*

/// 设置Subclassification的专有逻辑
class SubclassificationAssignment(
    decl: Decl,
    private val superclassifierName: String? = null,
    private val subclassifierName: String? = null,
    targetScopeName: String? = null
): SpecializationAssignment(decl, generalName = superclassifierName, specificName = subclassifierName, targetScopeName = targetScopeName) {
    override fun setProperty(resolvingStack: Stack<ReferenceAssignment>): Boolean {
        if (decl.element !is Subclassification) {
            throw ModelConstraintViolationException("Find superclass for ${owningElementDecl!!.element.declaredName} but Relationship is not Subclassification", decl)
        }
        if (!super.findElement(resolvingStack)) return false

        if (generalDecl != null && specificDecl == null) { // 寻找父类元素
            decl.element.superclassifier = generalDecl!!.element as Classifier
            decl.element.subclassifier = owningElementDecl!!.element as Classifier
            setSpecialization(owningElementDecl!!, generalDecl!!)
        } else if (specificDecl != null) { // KerML中的双向关系
            decl.element.superclassifier = generalDecl!!.element as Classifier
            decl.element.subclassifier = specificDecl!!.element as Classifier
            setSpecialization(specificDecl!!, generalDecl!!)
        } else {
            throw ParsingException("SubclassificationAssignment", decl)
        }
        return true
    }

    override fun errorMessage(): String {
        return "[File ${decl.file.name} , Line ${decl.lineNumber}] Use undefined subclassification: '$superclassifierName'.\n"
    }
}