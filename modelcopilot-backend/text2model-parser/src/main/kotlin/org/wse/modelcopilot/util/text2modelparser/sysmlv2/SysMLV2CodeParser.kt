package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.*
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLCodeParser
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLVisitor
import java.util.*

/**
 * 提供SysMLV2代码的解析接口
 */
class SysMLV2CodeParser : KerMLCodeParser() {
    private val errorListener = ErrorListener() // antlr解析的错误监听器

    /**
     * 项目解析入口
     * @param primaryFile 用户当前编译的文件
     * @param otherFiles 项目中的所有其他文件
     * @param libraryScope 解析完成的系统库的作用域
     */
    override fun loadProject(primaryFile: CodeFile, otherFiles: List<CodeFile>, libraryScope: Scope?): Element? {
        val globalScope = Scope()

        // 加载系统库
        libraryScope?.let { globalScope.merge(it) }

        // 解析primary file
        val primaryVisitor =  when(primaryFile.type){
            CodeFileType.SYSMLV2 ->  SysMLV2Visitor()
            CodeFileType.KERML -> KerMLVisitor()
        }
        val rootNamespace = primaryVisitor.parse(primaryFile, errorListener, globalScope)

        // 处理import
        val visitedFile = TreeSet<CodeFile>()
        visitedFile.add(primaryFile)
        processImport(primaryFile, globalScope, otherFiles.toMutableList().apply { add(primaryFile) }, visitedFile)

        // 设置派生属性
        if (rootNamespace != null) SysMLV2ParseUtil.processElement(rootNamespace)

        // 处理import时已处理引用

        return rootNamespace
    }

    override fun findImportElement(globalScope: Scope, name: String, fileList: List<CodeFile>): Decl? {
        var decl: Decl? = globalScope.lookupImport(name)  // 查找结果
        if (decl != null) return decl // 已解析到 直接返回

        // 还未解析到 逐个文件查找
        while (true) {
            // 找一个没有解析过的文件解析
            val newFile = fileList.firstOrNull { !it.isParsed }
            if (newFile == null) { // 所有文件都解析过 找不到
                return null
            }

            val visitor = when(newFile.type) {
                CodeFileType.KERML -> KerMLVisitor()
                CodeFileType.SYSMLV2 -> SysMLV2Visitor()
            }
            visitor.parse(newFile, errorListener, globalScope)
            decl = globalScope.lookupImport(name)
            if (decl != null) break
        }
        return decl
    }

    /**
     * 解析单个文件
     */
    override fun parse(text: String, scope: Scope?) : Element? {
        return loadProject(SysMLV2File(text, ""), listOf<SysMLV2File>(), scope)
    }
}