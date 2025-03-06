package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Redefinition
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException

class RedefineAssignment<T : Redefinition>(
    element: T,
    val redefinedFeatureName: String? = null,
    val redefiningFeatureName: String? = null,
    targetScopeName: String? = null
) : ReferenceAssignment<T>(element, "", "", Feature::class, targetScopeName) {
    override fun setProperty(symbolTable: Map<Element, Decl>, referenceAssignmentList: List<ReferenceAssignment<*>>) {
        if (targetScope == null) targetScope = decl!!.owningScope
        if (redefinedFeatureName != null) { // 寻找被重定义元素
            val targetElement = if (element.owningRelatedElement?.declaredName == redefinedFeatureName) {
                targetScope!!.lookupExcept( // 被重定义元素可能和重定义元素同名 搜索时排除重定义元素
                    redefinedFeatureName,
                    symbolTable,
                    referenceAssignmentList,
                    symbolTable[element.owningRelatedElement]!!
                )?.element
            } else {
                targetScope!!.lookup(
                    redefinedFeatureName,
                    symbolTable,
                    referenceAssignmentList
                )?.element
            }
            element.redefinedFeature = targetElement as? Feature
                ?: throw ModelConstraintViolationException(
                    "Use undefined redefinedFeature name: '$redefinedFeatureName'",
                    decl!!
                )

            if (redefiningFeatureName == null) {
                (element.owningRelatedElement as? Feature)?.let { element.redefiningFeature = it }
            }
        }
        if (redefiningFeatureName != null) { // 寻找重定义元素
            element.redefiningFeature =
                targetScope!!.lookup(redefiningFeatureName, symbolTable, referenceAssignmentList)?.element as? Feature
                    ?: throw ModelConstraintViolationException(
                        "Use undefined redefiningFeature name: '$redefiningFeatureName'",
                        decl!!
                    )
            if (redefinedFeatureName == null) {
                (element.owningRelatedElement as? Feature)?.let { element.redefinedFeature = it }
            }
        }
    }

    fun nameAnonymous(symbolTable: Map<Element, Decl>) {
        // 匿名重定义默认继承其名称
        if (redefinedFeatureName != null && element.owningRelatedElement?.declaredName == null) {
            element.owningRelatedElement?.declaredName = redefinedFeatureName
            symbolTable[element]?.owningScope?.createNameMap()
        }
    }
}