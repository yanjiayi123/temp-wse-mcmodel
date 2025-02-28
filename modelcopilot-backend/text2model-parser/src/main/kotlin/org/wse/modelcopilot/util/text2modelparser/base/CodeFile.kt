package org.wse.modelcopilot.util.text2modelparser.base

interface CodeFile {
    val content: String
    val name: String
    val type: CodeFileType
    var isParsed: Boolean
    var isProcessImport: Boolean
    val importList: MutableList<Decl>
    val referenceList: MutableList<ReferenceAssignment<*>>
    var rootScope: Scope
}