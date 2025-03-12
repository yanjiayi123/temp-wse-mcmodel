package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.finder.RedefineAssignment
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment
import com.google.gson.JsonParser
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLFile
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLVisitor
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2File
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2Visitor
import java.io.File

object ParseUtil {
    /**
     * Establish bidirectional relationship between a Relationship and its ownedRelatedElement
     */
    fun addRelatedElement(relationship: Relationship, element: Element) {
        relationship.ownedRelatedElement.add(element)
        element.owningRelationship = relationship
    }

    /**
     * Establish bidirectional relationship between a Element and its ownedRelationship
     */
    fun addRelationship(element: Element, relationship: Relationship) {
        element.ownedRelationship.add(relationship)
        relationship.owningRelatedElement = element
    }

    /**
     * 返回一个element的所有父类element
     */
    fun findParentClass(element: Element) : List<Element> {
        val list = mutableListOf<Element>()
        element.ownedRelationship.forEach { relationShip ->
            val targetElement = when (relationShip) {
                is FeatureTyping -> relationShip.type
                is Subclassification -> relationShip.superclassifier
                is Redefinition -> relationShip.redefinedFeature
                is Subsetting -> relationShip.subsettedFeature
                else -> null
            }
            targetElement?.let { element -> // 存在父类元素
                list.add(element)
            }
        }
        return list
    }

    /**
     * 处理一组referenceAssignment 需要提供相关的所有元素到Decl的map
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

    fun processReferenceAssignment(referenceAssignmentList: List<ReferenceAssignment>) {
        referenceAssignmentList.forEach {
            if (!it.isProcessed) {
                it.process()
            }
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
        // 逐个文件处理import
        libraryFileMap.values.forEach{ codeFile ->
            processLibraryImport(codeFile, libraryScope)
        }
    }

    /**
     * 处理一个系统库文件中的import
     */
    private fun processLibraryImport(file: ModelCodeFile, libraryScope: Scope, visitedFiles: MutableSet<ModelCodeFile> = mutableSetOf()) {
        if (file in visitedFiles) return
        visitedFiles.add(file)
        file.importList.forEach { importDecl ->
            val name : String = when (importDecl.element) {
                is MembershipImport -> {
                    importDecl.element.importedMembership.declaredName!!
                }
                is NamespaceImport -> {
                    importDecl.element.importedNamespace.declaredName!!
                }
                else -> {throw ModelConstraintViolationException("Import isn't MembershipImport or NamespaceImport.", importDecl)
                }
            }
            val importedDecl = libraryScope.lookupImport(name)
                ?: throw ModelConstraintViolationException("Import $name isn't found.", importDecl)
            if (!importedDecl.file.isProcessImport) {
                processLibraryImport(importedDecl.file, libraryScope, visitedFiles)
            }
            if (importDecl.element is MembershipImport) {
                importDecl.element.importedMembership = importedDecl.element.owningRelationship as Membership
                importDecl.owningScope.importMembership(importedDecl, importDecl.element.visibility, importDecl.element.isRecursive)
            } else if (importDecl.element is NamespaceImport) {
                importDecl.element.importedNamespace = importedDecl.element as Namespace
                importDecl.owningScope.importNamespace(importedDecl, importDecl.element.visibility, importDecl.element.isRecursive)
            }
        }
        preProcessReferenceAssignment(file.referenceList)
        processReferenceAssignment(file.referenceList)
        file.isProcessImport = true
    }

    /**
     * 构造系统库的索引
     */
    internal fun buildLibraryFileMap(): Map<String, ModelCodeFile> {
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