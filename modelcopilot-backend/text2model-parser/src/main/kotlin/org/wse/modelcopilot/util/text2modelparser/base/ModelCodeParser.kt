package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.constraints.DerivationConstraints
import org.wse.modelcopilot.util.text2modelparser.constraints.SemanticConstraints
import org.wse.modelcopilot.util.text2modelparser.constraints.ValidationConstraints
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLFile
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLVisitor
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2File
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2Visitor

/**
 * 代码解析接口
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

        // 处理reference
        fileList.forEach {
            ParseUtil.processReferenceAssignment(it.referenceList)
        }

        // 处理约束
        fileList.forEach { file ->
            file.rootDecl?.element?.let {
                DerivationConstraints(file.globalSymbolTable.keys.toList() as MutableList<Element>).processElement(it)
                SemanticConstraints(file.globalSymbolTable.keys.toList() as MutableList<Element>).processElement(it)
                ValidationConstraints(file.globalSymbolTable.keys.toList() as MutableList<Element>).processElement(it)
            }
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

        // 处理reference
        ParseUtil.processReferenceAssignment(primaryFile.referenceList)

        // 处理约束
        if (rootNamespace != null) {
            DerivationConstraints(primaryFile.globalSymbolTable.keys.toList() as MutableList<Element>).processElement(rootNamespace)
            SemanticConstraints(primaryFile.globalSymbolTable.keys.toList() as MutableList<Element>).processElement(rootNamespace)
            ValidationConstraints(primaryFile.globalSymbolTable.keys.toList() as MutableList<Element>).processElement(rootNamespace)
        }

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
     * 解析单个sysml文件
     * 目前只用于测试的接口
     */
    internal fun parseSysml(text: String, scope: Scope? = null) : Element? {
        return resolveSingleFile(SysMLV2File(text, ""), listOf<SysMLV2File>(), scope)
    }

    /**
     * 解析单个kerml文件
     * 目前只用于测试的接口
     */
    internal fun parseKerml(text: String, scope: Scope? = null) : Element? {
        return resolveSingleFile(KerMLFile(text, ""), listOf<KerMLFile>(), scope)
    }
}