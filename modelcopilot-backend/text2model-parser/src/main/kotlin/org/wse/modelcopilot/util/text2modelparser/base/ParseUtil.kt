package org.wse.modelcopilot.util.text2modelparser.base

import com.google.gson.JsonParser
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Membership
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLFile
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLVisitor
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2File
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2Visitor
import java.io.File

/**
 * AST2Model 工具类
 */
object ParseUtil {
    /**
     * Establish bidirectional relationship between a Relationship and its ownedRelatedElement
     */
    fun addRelatedElement(relationship: Relationship, element: Element) {
        relationship.ownedRelatedElement.add(element)
        element.owningRelationship = relationship

        if (relationship is Membership) {
            relationship.memberElement = element
            //todo memberShortName
        }
    }

    /**
     * Establish bidirectional relationship between a Element and its ownedRelationship
     */
    fun addRelationship(element: Element, relationship: Relationship) {
        element.ownedRelationship.add(relationship)
        relationship.owningRelatedElement = element
    }

    /**
     * 预处理referenceAssignment 为一些查找中需要用到的属性赋好值
     */
    fun preProcessReferenceAssignment(referenceAssignmentList: List<ReferenceAssignment>) {
        // 设置拥有的要设置属性的元素的decl
        referenceAssignmentList.forEach {
            it.findOwningElementDecl()
        }
        // 将referenceAssignment加入其owningElementDecl
        referenceAssignmentList.forEach {
            it.owningElementDecl?.referenceAssignmentList?.add(it)
        }
        // 为需要命名的匿名元素命名
        referenceAssignmentList.forEach {
            it.nameAnonymous()
        }
    }

    /**
     * 处理reference的查找 抛出包含每个失败查找的报错信息
     * @param referenceAssignmentList 要处理的列表
     */
    fun processReferenceAssignment(referenceAssignmentList: List<ReferenceAssignment>) {
        referenceAssignmentList
            .filter { it.resolveState == ResolveState.UNRESOLVED }
            .forEach { it.process() }

        val errorMsg = referenceAssignmentList.filter {
            it.resolveState != ResolveState.RESOLVED
        }.joinToString(separator = "") {it.errorMessage()}

        if (errorMsg.isNotEmpty()) {
            throw Exception(errorMsg)
        }
    }

    /**
     * 解析所有系统库
     */
    fun parseLibrary(libraryScope: Scope) {
        val libraryFileMap = buildLibraryFileMap()
        // 解析所有文件
        libraryFileMap.values.forEach{ codeFile ->
            val visitor = when (codeFile.type) {
                CodeFileType.KERML -> KerMLVisitor()
                CodeFileType.SYSMLV2 -> SysMLV2Visitor()
            }
            visitor.parse(codeFile, ErrorListener(), libraryScope)
        }

        // 处理reference
        libraryFileMap.values.forEach{ codeFile ->
            preProcessReferenceAssignment(codeFile.referenceList)
        }
        libraryFileMap.values.forEach{ codeFile ->
            processReferenceAssignment(codeFile.referenceList)
        }
    }

    /**
     * 构造系统库的索引
     */
    private fun buildLibraryFileMap(): Map<String, ModelCodeFile> {
        val libraryFileMap = mutableMapOf<String, ModelCodeFile>()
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

}