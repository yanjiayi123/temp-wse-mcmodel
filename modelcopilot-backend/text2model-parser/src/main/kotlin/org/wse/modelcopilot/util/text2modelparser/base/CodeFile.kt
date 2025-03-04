package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException

interface CodeFile : Comparable<CodeFile> {
    val content: String
    val name: String
    val type: CodeFileType
    var isParsed: Boolean
    var isProcessImport: Boolean
    val importList: MutableList<Decl>
    val referenceList: MutableList<ReferenceAssignment<*>>
    var rootScope: Scope
    val globalSymbolTable : MutableMap<Element, Decl>

    override fun compareTo(other: CodeFile): Int {
        val nameCompare = this.name.compareTo(other.name)
        if (nameCompare != 0) {
            return nameCompare // 文件名不同，以文件名作为比较结果
        }
        // 文件名相同，以文件内容作为比较结果
        return this.content.compareTo(other.content)
    }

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
                    val targetDecl = referenceAssignment.decl!!.scope.lookup(referenceAssignment.targetScopeName, globalSymbolTable, referenceList).firstOrNull()
                        ?: throw ModelConstraintViolationException(
                            "Feature chain member can't find target feature: $referenceAssignment.targetScopeName",
                            referenceAssignment.decl!!
                        )
                    referenceAssignment.targetScope = ParseUtil.findScopeForDeclWithParent(targetDecl, globalSymbolTable, referenceList)

                    // 如果目标作用域的元素有引用需要处理，先处理它
                    referenceList.find { (it.element as? Relationship)?.owningRelatedElement == targetDecl.element && !it.processed}?.setProperty(globalSymbolTable, referenceList)
                }
                referenceAssignment.setProperty(globalSymbolTable, referenceList)
            }
        }
        referenceList.forEach { referenceAssignment ->
            if (referenceAssignment is FeatureChainAssignment && !referenceAssignment.processed) {
                referenceAssignment.setProperty(globalSymbolTable, referenceList)
            }
        }
    }
}