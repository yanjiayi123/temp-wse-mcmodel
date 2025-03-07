package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Redefinition
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException

/// 设置重定义的专有逻辑
class RedefineAssignment(
    decl: Decl,
    val redefinedFeatureName: String? = null,
    val redefiningFeatureName: String? = null,
    targetScopeName: String? = null
) : ReferenceAssignment(decl, "", "", Feature::class, targetScopeName) {
    override fun setProperty(symbolTable: Map<Element, Decl>, referenceAssignmentList: List<ReferenceAssignment>) {
        if (decl.element !is Redefinition) {
            throw ModelConstraintViolationException("Find define for ${(decl.element as Relationship).owningRelatedElement?.declaredName} but Relationship is not Redefine", decl)
        }
        if (targetScope == null) targetScope = decl.owningScope
        if (redefinedFeatureName != null) { // 寻找被重定义元素
            val targetDecl = if (decl.element.owningRelatedElement?.declaredName == redefinedFeatureName) {
                targetScope!!.lookupExcept( // 被重定义元素可能和重定义元素同名 搜索时排除重定义元素
                    redefinedFeatureName,
                    symbolTable,
                    referenceAssignmentList,
                    symbolTable[decl.element.owningRelatedElement]!!
                )
            } else {
                targetScope!!.lookup(
                    redefinedFeatureName,
                    symbolTable,
                    referenceAssignmentList
                )
            }
            decl.element.redefinedFeature = targetDecl?.element as? Feature
                ?: throw ModelConstraintViolationException(
                    "Use undefined redefinedFeature name: '$redefinedFeatureName'",
                    decl
                )

            if (redefiningFeatureName == null) {
                (decl.element.owningRelatedElement as? Feature)?.let { decl.element.redefiningFeature = it }
                //todo general decl
            }
        }
        if (redefiningFeatureName != null) { // 寻找重定义元素
            decl.element.redefiningFeature =
                targetScope!!.lookup(redefiningFeatureName, symbolTable, referenceAssignmentList)?.element as? Feature
                    ?: throw ModelConstraintViolationException(
                        "Use undefined redefiningFeature name: '$redefiningFeatureName'",
                        decl
                    )
            if (redefinedFeatureName == null) {
                (decl.element.owningRelatedElement as? Feature)?.let { decl.element.redefinedFeature = it }
            }
        }
    }

    fun nameAnonymous(symbolTable: Map<Element, Decl>) {
        // 匿名重定义默认继承其名称
        if (redefinedFeatureName != null && decl.element is Relationship && decl.element.owningRelatedElement?.declaredName == null) {
            decl.element.owningRelatedElement?.declaredName = redefinedFeatureName
            symbolTable[decl.element.owningRelatedElement]?.owningScope?.createNameMap()
        }
    }
}