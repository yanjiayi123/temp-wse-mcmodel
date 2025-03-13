package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLFile
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLVisitor
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2File
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2ParseUtil
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2Visitor
import java.util.*

/**
 * 提供SysMLV2代码的解析接口
 */
class ModelCodeParser {
    private val errorListener = ErrorListener() // antlr解析的错误监听器

    fun resolveProject(fileList: MutableList<ModelCodeFile>, libraryScope: Scope) : List<Element>{
        val globalScope = Scope()

        // 加载系统库
        globalScope.merge(libraryScope)

        // 解析每个文件的元素声明
        fileList.forEach {
            parseFile(it, globalScope)
        }

        // referenceAssignment预处理
        fileList.forEach {
            ParseUtil.preProcessReferenceAssignment(it.referenceList)
        }

        // 处理import
        fileList.forEach {
            if (!it.isProcessImport) {
                processImport(it)
            }
        }

        // 设置派生属性
        fileList.forEach {
            it.rootDecl?.element?.let { SysMLV2ParseUtil.processElement(it) }
        }

        // 返回每个文件的rootNamespace
        val results = mutableListOf<Element>()
        fileList.forEach {
            results.add(it.rootDecl!!.element)
        }
        return results
    }

    /**
     * 解析项目中的单个文件
     * @param primaryFile 用户当前编译的文件
     * @param otherFiles 项目中的所有其他文件
     * @param libraryScope 解析完成的系统库的作用域
     */
    fun resolveSingleFile(primaryFile: ModelCodeFile, otherFiles: List<ModelCodeFile>, libraryScope: Scope? = null): Element? {
        val globalScope = Scope()

        // 加载系统库
        libraryScope?.let { globalScope.merge(it) }

        // 解析primary file
        val rootNamespace = parseFile(primaryFile, globalScope)

        // 解析其他文件
        otherFiles.forEach {
            parseFile(it, globalScope)
        }

        // referenceAssignment预处理
        ParseUtil.preProcessReferenceAssignment(primaryFile.referenceList)
        otherFiles.forEach {
            ParseUtil.preProcessReferenceAssignment(it.referenceList)
        }

        // 处理import
        processImport(primaryFile)

        // 设置派生属性
        if (rootNamespace != null) SysMLV2ParseUtil.processElement(rootNamespace)

        // 处理import时已处理引用

        return rootNamespace
    }

    private fun parseFile(file: ModelCodeFile, globalScope: Scope) : Element? {
        val visitor = when(file.type) {
            CodeFileType.SYSMLV2 -> SysMLV2Visitor()
            CodeFileType.KERML -> KerMLVisitor()
        }
        return visitor.parse(file, errorListener, globalScope)
    }

    /**
     * 处理一个文件中的所有import
     * @param file 要处理的sysml文件
     * @param globalScope 全局作用域，维护项目中的所有元素
     * @param fileList 项目中的所有文件
     * @param visitedFile 已经访问过的文件列表，保证每个文件只访问一次，避免循环导入
     */
    private fun processImport(file: ModelCodeFile, visitedFile: MutableSet<ModelCodeFile> = mutableSetOf()) {
        if (file in visitedFile) return
        visitedFile.add(file)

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

                else -> {throw ModelConstraintViolationException("Import isn't MembershipImport or NamespaceImport.", importDecl)}
            }

            // 根据名称从全局scope中找到要import的元素
            val importedDecl: Decl = importDecl.owningScope.fullResolution(name)
                ?: throw ModelConstraintViolationException("Import $name not found.", importDecl)
            val importedFile = importedDecl.file // 要import的元素所在的文件
            if (importedFile != file && !importedFile.isProcessImport) { // 若该文件还没有完成import，递归处理
                if (visitedFile.contains(importedFile)) {
                    // 发生了循环导入
                    throw ModelConstraintViolationException("A circular import occurred. Please check the import dependencies.", importDecl)
                }
                visitedFile.add(importedFile)
                processImport(importedFile, visitedFile) // 递归处理import
                visitedFile.remove(importedFile)
            }

            // 在importElement中保存正确的要导入的元素 并把要导入的内容添加进该importElement所在的scope
            if (importElement is MembershipImport) {
                importElement.importedMembership = importedDecl.element.owningRelationship as Membership
                importDecl.owningScope.importMembership(importedDecl, importElement.visibility, importElement.isRecursive)
            } else if (importElement is NamespaceImport) {
                importElement.importedNamespace = importedDecl.element as Namespace
                importDecl.owningScope.importNamespace(importedDecl, importElement.visibility, importElement.isRecursive)
            }
        }

        //TODO 是否需要设置好派生属性

        // 完成referenceAssignment
        file.processReference()

        file.isProcessImport = true
    }

    /**
     * 解析单个sysml文件
     * 目前只用于测试的接口
     */
    fun parseSysml(text: String, scope: Scope? = null) : Element? {
        return resolveSingleFile(SysMLV2File(text, ""), listOf<SysMLV2File>(), scope)
    }

    /**
     * 解析单个kerml文件
     * 目前只用于测试的接口
     */
    fun parseKerml(text: String, scope: Scope? = null) : Element? {
        return resolveSingleFile(KerMLFile(text, ""), listOf<KerMLFile>(), scope)
    }
}