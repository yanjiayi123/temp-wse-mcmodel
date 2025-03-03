package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException

interface CodeFile {
    val content: String
    val name: String
    val type: CodeFileType
    var isParsed: Boolean
    var isProcessImport: Boolean
    val importList: MutableList<Decl>
    val referenceList: MutableList<ReferenceAssignment<*>>
    var rootScope: Scope
    val globalSymbolTable : MutableMap<Element, Decl>

    /**
     * 处理引用
     */
    fun processReference() {
        referenceList.forEach { referenceAssignment ->
            // featureChain最后处理
            if (referenceAssignment !is FeatureChainAssignment && !referenceAssignment.processed) {
                // 如果指定了feature chain的前一个元素，将这个元素设为目标作用域
                if (!referenceAssignment.targetScopeName.isNullOrEmpty()) {
                    // 先找到targetScope对应的decl
                    val targetDecl = referenceAssignment.decl!!.scope.lookup(referenceAssignment.targetScopeName, globalSymbolTable).firstOrNull()
                        ?: throw ModelConstraintViolationException(
                            "Feature chain member can't find target feature: $referenceAssignment.targetScopeName",
                            referenceAssignment.decl!!
                        )
                    referenceAssignment.targetScope = ParseUtil.findScopeForDecl(targetDecl)

                    // 如果targetDecl有父类，把它父类的作用域也加入
                    val parentClassScope = ParseUtil.getParentClassScope(targetDecl.element, globalSymbolTable)
                    if (parentClassScope != null) { // 存在父类作用域
                        referenceAssignment.targetScope = referenceAssignment.targetScope ?: Scope()
                        referenceAssignment.targetScope!!.merge(parentClassScope)
                    }

                    // 如果目标作用域的元素有引用需要处理，先处理它
                    referenceList.find { it.element == targetDecl.element && !it.processed}?.setProperty(globalSymbolTable)
                }
                referenceAssignment.setProperty(globalSymbolTable)
            }
        }
        referenceList.forEach { referenceAssignment ->
            if (referenceAssignment is FeatureChainAssignment) {
                referenceAssignment.setProperty(globalSymbolTable)
            }
        }
    }
}