package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.exceptions.SemanticException

class SysmlFile(val content: String, val name: String) {
    var isParsed : Boolean = false
    var isProcessImport : Boolean = false
    val importList = mutableListOf<Decl>()
    val referenceList = mutableListOf<ReferenceAssignment<*>>()
    var rootScope = Scope()
}

/**
 * visitor的错误监听器
 */
class MyErrorListener : BaseErrorListener() {
    val errors = mutableListOf<String>()
    override fun syntaxError(
        recognizer: Recognizer<*, *>?,
        offendingSymbol: Any?,
        line: Int,
        charPositionInLine: Int,
        msg: String?,
        e: RecognitionException?
    ) {
        println("Syntax error detected: Line:${line}, error:${msg}")
        errors.add("Line:${line},error:${msg}")
    }
}

class SysMLV2CodeParser {
    val errorListener = MyErrorListener()

    /**
     * 项目解析入口
     * @param primaryFile 用户当前编译的文件
     * @param otherFiles 项目中的所有其他文件
     */
    fun loadProject(primaryFile: SysmlFile, otherFiles: List<SysmlFile>): Element? {
        val primaryVisitor = SysmlVisitor()
        val rootNamespace = primaryVisitor.parse(primaryFile, errorListener)

        val globalScope = Scope()
        globalScope.merge(primaryFile.rootScope)

        // 处理import
        processImport(primaryFile, globalScope, otherFiles.toMutableList().apply { add(primaryFile) })

        // 设置派生属性
        if (rootNamespace != null) SysmlParseUtil.processElement(rootNamespace)

        // 处理引用
        val referenceList = primaryVisitor.getReferenceAssignments()
        referenceList.forEach { referenceAssignment ->
            referenceAssignment.setProperty()
        }

        return rootNamespace
    }

    /**
     * 处理一个文件中的所有import
     * @param file 要处理的sysml文件
     * @param globalScope 全局作用域，维护项目中的所有元素
     * @param fileList 项目中的所有文件
     */
    fun processImport(file: SysmlFile, globalScope: Scope, fileList: MutableList<SysmlFile>) {
        file.importList.forEach { importDecl ->
            val importElement = importDecl.element
            // import的qualifiedName
            val name : String = if (importElement is MembershipImport) {
                importElement.importedMembership.declaredName!!
            } else if (importElement is NamespaceImport) {
                importElement.importedNamespace.declaredName!!
            } else {throw SemanticException("")}

            //TODO 判断是否在系统库中 是则直接导入

            // 根据名称从全局scope中找到要import的元素
            val importedDecl: Decl = findImportElement(globalScope, name, fileList)
            val importedFile = fileList.first { it.name == importedDecl.fileName } // 要import的元素所在的文件
            if (importedFile != file && !importedFile.isProcessImport) { // 若该文件还没有完成import，递归处理
                processImport(importedFile, globalScope, fileList) //TODO 循环导入判断
            }

            // 在importElement中保存正确的要导入的元素 并把要导入的内容添加进该importElement所在的scope
            //TODO recursive
            if (importElement is MembershipImport) {
                importElement.importedMembership = importedDecl.element.owningRelationship as Membership
                importDecl.scope.importMembership(importedDecl)
            } else if (importElement is NamespaceImport) {
                importElement.importedNamespace = importedDecl.element as Namespace
                importDecl.scope.importNamespace(importedDecl)
            }


        }

        //TODO 是否需要设置好派生属性

        // 完成referenceAssignment
        file.referenceList.forEach { referenceAssignment ->
            referenceAssignment.setProperty()
        }
        file.isProcessImport = true
    }

    /**
     * 找到要import的element，若当前已经解析的文件中找不到则继续解析项目中的其他文件直到找到
     * @param globalScope 维护项目中所有元素
     * @param name 要import的元素的qualifiedName
     * @param fileList 项目中的文件列表
     */
    private fun findImportElement(globalScope: Scope, name: String, fileList: List<SysmlFile>): Decl {
        var decl: Decl? = null // 查找结果
        while (true) {
            // 从全局作用域查找
            decl = globalScope.lookupQualified(name)
            if (decl != null) break // 已解析到 直接返回

            // 还未解析 找一个没有解析过的文件解析
            val newFile = fileList.firstOrNull { !it.isParsed }
            if (newFile == null) { // 所有文件都解析过 找不到
                throw SemanticException("can't find import $name")
            }

            val visitor = SysmlVisitor()
            visitor.parse(newFile, errorListener)
            globalScope.merge(newFile.rootScope)

        }
        return decl!!
    }


    /**
     * 解析单个文件
     */
    fun parse(text: String) : Element? {
        return loadProject(SysmlFile(text, ""), listOf<SysmlFile>())
    }
}