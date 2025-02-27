package org.wse.modelcopilot.util.text2modelparser.sysmlv2

data class SysMLV2File(
    val content: String, val name: String,
    var isParsed: Boolean = false,
    var isProcessImport: Boolean = false,
    val importList: MutableList<Decl> = mutableListOf(),
    val referenceList: MutableList<ReferenceAssignment<*>> = mutableListOf(),
    var rootScope: Scope = Scope()
) :Comparable<SysMLV2File> {
    override fun compareTo(other: SysMLV2File): Int {
        val nameCompare = this.name.compareTo(other.name)
        if (nameCompare != 0) {
            return nameCompare // 文件名不同，以文件名作为比较结果
        }
        // 文件名相同，以文件内容作为比较结果
        return this.content.compareTo(other.content)
    }
}