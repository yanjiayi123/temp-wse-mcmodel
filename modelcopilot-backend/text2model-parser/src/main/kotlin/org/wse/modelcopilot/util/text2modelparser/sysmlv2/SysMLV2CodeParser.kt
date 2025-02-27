package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.base.ErrorListener
import org.wse.modelcopilot.util.text2modelparser.base.Scope
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import com.google.gson.JsonParser
import org.wse.modelcopilot.util.text2modelparser.base.CodeFile
import java.io.File

/**
 * 提供SysMLV2代码的解析接口
 */
class SysMLV2CodeParser {
    private val BASE_RESOURCES_PATH = "sysmlv2" // SysMLV2库根目录 对应src/main/resources/sysmlv2
    private val JSON_FILE_NAME = ".meta.json" // 保存index的json文件的名称
    internal val libraryFileMap = mutableMapOf<String, CodeFile>() // 保存系统库的索引，在解析前构建完成。key是库名，value是库的代码文件

    private val errorListener = ErrorListener() // antlr解析的错误监听器

    /**
     * 项目解析入口
     * @param primaryFile 用户当前编译的文件
     * @param otherFiles 项目中的所有其他文件
     */
    fun loadProject(primaryFile: SysMLV2File, otherFiles: List<SysMLV2File>): Element? {
        // 加载系统库
        buildLibraryFileMap()

        // 解析primary file
        val primaryVisitor = SysMLV2Visitor()
        val rootNamespace = primaryVisitor.parse(primaryFile, errorListener)

        val globalScope = Scope()
        globalScope.merge(primaryFile.rootScope)

        // 处理import
        processImport(primaryFile, globalScope, otherFiles.toMutableList().apply { add(primaryFile) })

        // 设置派生属性
        if (rootNamespace != null) SysMLV2ParseUtil.processElement(rootNamespace)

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
    private fun processImport(file: SysMLV2File, globalScope: Scope, fileList: MutableList<SysMLV2File>) {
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

            //TODO 判断是否在系统库中 是则直接导入

            // 根据名称从全局scope中找到要import的元素
            val importedDecl: Decl = findImportElement(globalScope, name, fileList)
                ?: throw ModelConstraintViolationException("Import not found.", importDecl)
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
    private fun findImportElement(globalScope: Scope, name: String, fileList: List<SysMLV2File>): Decl? {
        var decl: Decl?  // 查找结果
        while (true) {
            // 从全局作用域查找
            decl = globalScope.lookupQualified(name)
            if (decl != null) break // 已解析到 直接返回

            // 还未解析 找一个没有解析过的文件解析
            val newFile = fileList.firstOrNull { !it.isParsed }
            if (newFile == null) { // 所有文件都解析过 找不到
                return null
            }

            val visitor = SysMLV2Visitor()
            visitor.parse(newFile, errorListener)
            globalScope.merge(newFile.rootScope)

        }
        return decl
    }

    /**
     * 构造系统库的索引，方便后续import时直接获取库文件
     */
    //TODO 待改进为直接加载系统库的model instance
    internal fun buildLibraryFileMap() {
        libraryFileMap.clear()
        val classLoader = Thread.currentThread().contextClassLoader
        // 遍历所有json文件获取索引
        findJsonPaths(classLoader).forEach { jsonPath ->
            val jsonContent = classLoader.getResourceAsStream(jsonPath)?.use { it.bufferedReader().readText()}
            val jsonObject = JsonParser.parseString(jsonContent).asJsonObject
            val indexObject = jsonObject.getAsJsonObject("index")

            val parentDir = jsonPath.substringBeforeLast('/') // 当前json文件所在目录
            indexObject.entrySet().forEach { entry ->
                val libraryFileName = entry.value.asString
                val libraryFilePath = "$parentDir/$libraryFileName"
                // 读取文件内容
                val codeContent = classLoader.getResourceAsStream(libraryFilePath)?.use {it.bufferedReader().readText()}
                if (codeContent != null) {
                    libraryFileMap[entry.key]=SysMLV2File(codeContent, libraryFileName.split('/').last())
                }
            }
        }
    }

    /**
     * 找到所有的.meta.json文件
     */
    private fun findJsonPaths(classLoader: ClassLoader) : List<String> {
        val jsonPaths = mutableListOf<String>()
        val resource = classLoader.getResource(BASE_RESOURCES_PATH) ?: return jsonPaths

        when (resource.protocol) {
            "file" -> {
                val rootDir = File(resource.toURI())
                rootDir.walk().filter { it.isFile && it.name.endsWith(JSON_FILE_NAME)}.forEach { file -> // 找到所有目录下的json文件
                    // 转换为Resources的相对路径
                    val path = rootDir.toPath().relativize(file.toPath()).toString()
                        .replace(File.separatorChar, '/') // 统一使用 / 分隔
                    jsonPaths.add("$BASE_RESOURCES_PATH/$path")
                }
            }
            "jar" -> {
                //TODO 是否需要处理jar包情况
            }
        }
        return jsonPaths
    }

    /**
     * 解析单个文件
     */
    fun parse(text: String) : Element? {
        return loadProject(SysMLV2File(text, ""), listOf<SysMLV2File>())
    }
}