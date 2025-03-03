package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException

import org.wse.modelcopilot.util.text2modelparser.base.*

data class SysMLV2File(
    override val content: String,
    override val name: String,
    override val type: CodeFileType = CodeFileType.SYSMLV2,
    override var isParsed: Boolean = false,
    override var isProcessImport: Boolean = false,
    override val importList: MutableList<Decl> = mutableListOf(),
    override val referenceList: MutableList<ReferenceAssignment<*>> = mutableListOf(),
    override var rootScope: Scope = Scope(),
    override val globalSymbolTable: MutableMap<Element, Decl> = mutableMapOf()
) :CodeFile, Comparable<SysMLV2File> {
    override fun compareTo(other: SysMLV2File): Int {
        val nameCompare = this.name.compareTo(other.name)
        if (nameCompare != 0) {
            return nameCompare // 文件名不同，以文件名作为比较结果
        }
        // 文件名相同，以文件内容作为比较结果
        return this.content.compareTo(other.content)
    }
}