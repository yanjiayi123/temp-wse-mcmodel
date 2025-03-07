package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import com.google.gson.JsonParser
import org.wse.modelcopilot.util.text2modelparser.base.*
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLFile
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLVisitor
import java.io.File
import java.util.*

/**
 * 提供SysMLV2代码的解析接口
 */
class SysMLV2CodeParser {
    internal val libraryFileMap = mutableMapOf<String, CodeFile>() // 保存系统库的索引，在解析前构建完成。key是库名，value是库的代码文件

    private val errorListener = ErrorListener() // antlr解析的错误监听器

    /**
     * 项目解析入口
     * @param primaryFile 用户当前编译的文件
     * @param otherFiles 项目中的所有其他文件
     */
    fun loadProject(primaryFile: SysMLV2File, otherFiles: List<SysMLV2File>): Element? {
        val globalScope = Scope()
        val symbolTable = mutableMapOf<Element, Decl>()
        // 加载系统库
//        buildLibraryFileMap()
        // 解析系统库
        parseLibrary(globalScope, symbolTable)

        // 解析primary file
        val primaryVisitor = SysMLV2Visitor()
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

    /**
     * 处理一个文件中的所有import
     * @param file 要处理的sysml文件
     * @param globalScope 全局作用域，维护项目中的所有元素
     * @param fileList 项目中的所有文件
     * @param visitedFile 已经访问过的文件列表，保证每个文件只访问一次，避免循环导入
     */
    fun processImport(file: CodeFile, globalScope: Scope, fileList: MutableList<SysMLV2File>, visitedFile: TreeSet<CodeFile>) {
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
            val importedDecl: Decl = findImportElement(globalScope, name, fileList)
                ?: throw ModelConstraintViolationException("Import not found.", importDecl)
            val importedFile = importedDecl.file // 要import的元素所在的文件
            if (importedFile != file && !importedFile.isProcessImport) { // 若该文件还没有完成import，递归处理
                if (visitedFile.contains(importedFile)) {
                    // 发生了循环导入
                    throw ModelConstraintViolationException("A circular import occurred. Please check the import dependencies.", importDecl)
                }
                visitedFile.add(importedFile)
                processImport(importedFile, globalScope, fileList, visitedFile) // 递归处理import
                visitedFile.remove(importedFile)
            }

            // 在importElement中保存正确的要导入的元素 并把要导入的内容添加进该importElement所在的scope
            if (importElement is MembershipImport) {
                importElement.importedMembership = importedDecl.element.owningRelationship as Membership
                importDecl.owningScope.importMembership(importedDecl, importElement.isRecursive)
            } else if (importElement is NamespaceImport) {
                importElement.importedNamespace = importedDecl.element as Namespace
                importDecl.owningScope.importNamespace(importedDecl, importElement.isRecursive)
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
    private fun findImportElement(globalScope: Scope, name: String, fileList: List<SysMLV2File>): Decl? {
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
     * 解析所有系统库
     */
    fun parseLibrary(libraryScope: Scope, symbolTable: MutableMap<Element, Decl>) {
        val libraryFileMap = buildLibraryFileMap()
        // 解析所有文件
        libraryFileMap.values.forEach{ codeFile ->
            val visitor = when (codeFile.type) {
                CodeFileType.KERML -> KerMLVisitor()
                CodeFileType.SYSMLV2 -> SysMLV2Visitor()
            }
            visitor.parse(codeFile, errorListener, libraryScope)

            symbolTable.putAll(codeFile.globalSymbolTable)
        }
        // 逐个文件处理import
        libraryFileMap.values.forEach{ codeFile ->
            codeFile.importList.forEach { importDecl ->
                val importElement = importDecl.element
                val name : String = when (importElement) {
                    is MembershipImport -> {
                        importElement.importedMembership.declaredName!!
                    }
                    is NamespaceImport -> {
                        importElement.importedNamespace.declaredName!!
                    }
                    else -> {throw ModelConstraintViolationException("Import isn't MembershipImport or NamespaceImport.", importDecl)}
                }
                val importedDecl = libraryScope.lookupImport(name)
                    ?: throw ModelConstraintViolationException("Import $name isn't found.", importDecl)
                if (importElement is MembershipImport) {
                    importElement.importedMembership = importedDecl.element.owningRelationship as Membership
                    importDecl.owningScope.importMembership(importedDecl, importElement.isRecursive)
                } else if (importElement is NamespaceImport) {
                    importElement.importedNamespace = importedDecl.element as Namespace
                    importDecl.owningScope.importNamespace(importedDecl, importElement.isRecursive)
                }
            }
        }
        // 逐个文件处理referenceAssignment
        libraryFileMap.values.forEach{ codeFile ->
            ParseUtil.processReferenceAssignment(symbolTable, codeFile.referenceList)
            codeFile.isProcessImport = true
        }
    }

    /**
     * 构造系统库的索引
     */
    fun buildLibraryFileMap(): Map<String, CodeFile> {
        val libraryFileMap = mutableMapOf<String, CodeFile>()
        val classLoader = javaClass.classLoader
        // 遍历所有json文件获取索引
        findJsonPaths(classLoader).forEach { jsonPath ->
            val jsonContent = classLoader.getResourceAsStream(jsonPath)?.use { it.bufferedReader().readText()}
            val jsonObject = JsonParser.parseString(jsonContent).asJsonObject
            val indexObject = jsonObject.getAsJsonObject(LIBRARY_JSON_INDEX_PROPERTY)

            val parentDir = jsonPath.substringBeforeLast('/') // 当前json文件所在目录
            indexObject.entrySet().forEach { entry ->
                val libraryFileName = entry.value.asString
                val libraryFilePath = "$parentDir/$libraryFileName"
                // 读取文件内容
                val codeContent = classLoader.getResourceAsStream(libraryFilePath)?.use {it.bufferedReader().readText()}
                if (codeContent != null) {
                    if (libraryFileName.endsWith("sysml")) {
                        libraryFileMap[entry.key]= SysMLV2File(codeContent, libraryFileName.split('/').last())
                    } else if (libraryFileName.endsWith("kerml")) {
                        libraryFileMap[entry.key]= KerMLFile(codeContent, libraryFileName.split('/').last())
                    }
                }
            }
        }

        // 只保留支持的系统库
        //TODO 删除
        val filterMap = libraryFileMap.filterKeys { SUPPORTED_LIBRARIES.contains(it) }

        return filterMap
    }

    /**
     * 找到所有的.meta.json文件
     */
    private fun findJsonPaths(classLoader: ClassLoader) : List<String> {
        val jsonPaths = mutableListOf<String>()
        val resource = classLoader.getResource(SYSMLV2_LIBRARY_RESOURCES_PATH) ?: return jsonPaths

        when (resource.protocol) {
            "file" -> {
                val rootDir = File(resource.toURI())
                rootDir.walk().filter { it.isFile && it.name.endsWith(LIBRARY_JSON_FILE_NAME)}.forEach { file -> // 找到所有目录下的json文件
                    // 转换为Resources的相对路径
                    val path = rootDir.toPath().relativize(file.toPath()).toString()
                        .replace(File.separatorChar, '/') // 统一使用 / 分隔
                    jsonPaths.add("$SYSMLV2_LIBRARY_RESOURCES_PATH/$path")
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