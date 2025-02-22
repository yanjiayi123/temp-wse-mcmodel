package org.wse.modelcopilot.util.text2modelparser.sysmlv2

data class SysMLV2File(
    val content: String, val name: String,
    var isParsed: Boolean = false,
    var isProcessImport: Boolean = false,
    val importList: MutableList<Decl> = mutableListOf(),
    val referenceList: MutableList<ReferenceAssignment<*>> = mutableListOf(),
    var rootScope: Scope = Scope()
)