package org.wse.modelcopilot.util.text2modelparser.kerml

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.*
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2Visitor

//TODO 和SysMLCodeParser大量重复代码未合并
class KerMLCodeParser {
    internal val libraryFileMap = mutableMapOf<String, CodeFile>() // 保存系统库的索引，在解析前构建完成。key是库名，value是库的代码文件

    private val errorListener = ErrorListener() // antlr解析的错误监听器

    /**
     * 项目解析入口
     * @param primaryFile 用户当前编译的文件
     * @param otherFiles 项目中的所有其他文件
     */
    fun loadProject(primaryFile: KerMLFile, otherFiles: List<KerMLFile>): Element? {
        val globalScope = Scope()
        // 解析primary file
        val primaryVisitor = KerMLVisitor()
        val rootNamespace = primaryVisitor.parse(primaryFile, errorListener, globalScope)

        // 处理import
        processImport(primaryFile, globalScope, otherFiles.toMutableList().apply { add(primaryFile) })

        // 处理import时已处理引用

        return rootNamespace
    }
    /**
     * 处理一个文件中的所有import
     * @param file 要处理的kerml文件
     * @param globalScope 全局作用域，维护项目中的所有元素
     * @param fileList 项目中的所有文件
     */
    private fun processImport(file: KerMLFile, globalScope: Scope, fileList: MutableList<KerMLFile>) {
        file.importList.forEach { importDecl ->
            val importElement = importDecl.element
            // import的qualifiedName
            val name : String = when (importElement) {
                is MembershipImport -> {
                    importElement.importedMembership.declaredName!!
                }

                is NamespaceImport -> {
                    importElement.importedNamespace.declaredName!!
                }

                else -> {throw ModelConstraintViolationException("Import isn't MembershipImport or NamespaceImport.", importDecl)
                }
            }

            // 根据名称从全局scope中找到要import的元素
            val importedDecl: Decl = findImportElement(globalScope, name, fileList)
                ?: throw ModelConstraintViolationException("Import not found: $name.", importDecl)
            val importedFile = importedDecl.file as KerMLFile // 要import的元素所在的文件 //TODO 这样无法获取系统库文件
            if (importedFile != file && !importedFile.isProcessImport) { // 若该文件还没有完成import，递归处理
                processImport(importedFile, globalScope, fileList) //TODO 循环导入判断
            }

            // 在importElement中保存正确的要导入的元素 并把要导入的内容添加进该importElement所在的scope
            //TODO recursive
            if (importElement is MembershipImport) {
                importElement.importedMembership = importedDecl.element.owningRelationship as Membership
                importDecl.owningScope.importMembership(importedDecl)
            } else if (importElement is NamespaceImport) {
                importElement.importedNamespace = importedDecl.element as Namespace
                importDecl.owningScope.importNamespace(importedDecl)
            }
        }

        //TODO 是否需要设置好派生属性

        // 完成referenceAssignment
        file.processReference()
        file.isProcessImport = true
    }

    /**
     * 找到要import的element，若当前已经解析的文件中找不到则继续解析项目中的其他文件直到找到
     * @param globalScope 维护项目中所有元素
     * @param name 要import的元素的qualifiedName
     * @param fileList 项目中的文件列表
     */
    private fun findImportElement(globalScope: Scope, name: String, fileList: List<KerMLFile>): Decl? {
        var decl: Decl? = globalScope.lookupImport(name)  // 查找结果
        if (decl != null) return decl // 已解析到 直接返回

        // 还未解析到 先从系统库中查找
        libraryFileMap[name.split(NAMESPACE_OPERATOR).first()]?.let { libraryCodeFile ->
            val visitor = when (libraryCodeFile.type) {
                CodeFileType.KERML -> KerMLVisitor()
                CodeFileType.SYSMLV2 -> SysMLV2Visitor()
            }
            visitor.parse(libraryCodeFile, errorListener, globalScope)
            return globalScope.lookupImport(name)
        }

        // 不在系统库中 逐个文件查找
        while (true) {
            // 找一个没有解析过的文件解析
            val newFile = fileList.firstOrNull { !it.isParsed }
            if (newFile == null) { // 所有文件都解析过 找不到
                return null
            }

            val visitor = SysMLV2Visitor()
            visitor.parse(newFile, errorListener, globalScope)
            decl = globalScope.lookupImport(name)
            if (decl != null) break
        }
        return decl
    }

    /**
     * 解析单个文件
     */
    fun parse(text: String) : Element? {
        return loadProject(KerMLFile(text, ""), listOf<KerMLFile>())
    }

}