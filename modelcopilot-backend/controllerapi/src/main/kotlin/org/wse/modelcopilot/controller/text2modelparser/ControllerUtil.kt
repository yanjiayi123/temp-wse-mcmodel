package org.wse.modelcopilot.controller.text2modelparser

import org.wse.modelcopilot.controller.text2modelparser.dto.LibraryDto
import org.wse.modelcopilot.controller.text2modelparser.dto.SysMLV2ModelDto
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.base.Scope

/**
 * utility class of Controller API
 */
object ControllerUtil {

    /**
     * Recursively construct a structure tree for json use from model instance.
     * 基于element的构造 暂时弃用
     * @param element model instance element
     * @param father father node in json tree
     */
    fun constructJsonTree(path: String, element: Element, father: SysMLV2ModelDto) {
        val type = element::class.simpleName!!.substring(0, element::class.simpleName!!.length - 4)

        if (VISABLE_ELEMENTS_IN_EXPLORER.contains(type) && element.declaredName != null) {
            val curNode = SysMLV2ModelDto(path, element.declaredName!!, type)
            father.children.add(curNode)
            element.ownedRelationship.forEach {
                constructJsonTree(path, it, curNode)
            }
            if (element is Relationship) {
                element.ownedRelatedElement.forEach {
                    constructJsonTree(path, it, curNode)
                }
            }
        } else {
            element.ownedRelationship.forEach {
                constructJsonTree(path, it, father)
            }
            if (element is Relationship) {
                element.ownedRelatedElement.forEach {
                    constructJsonTree(path, it, father)
                }
            }
        }
    }

    /**
     * 通过Decl构造结构树
     * @param decl 父亲节点的Decl 初始传入文件的rootNamespace对应的Decl
     * @param father 父亲节点
     */
    fun constructJsonTree(decl: Decl, father: SysMLV2ModelDto) {
        decl.ownedScope.nameMap.entries.forEach { entry ->
            val type = entry.value.element::class.simpleName!!.substring(0, entry.value.element::class.simpleName!!.length - 4)
            val childNode = SysMLV2ModelDto(father.filePath, entry.key, type)
            father.children.add(childNode)
            constructJsonTree(entry.value, childNode)
        }
    }

    fun constructLibraryJsonTree(scope: Scope, father: LibraryDto) {
        scope.nameMap.entries.forEach{ entry ->
            val childNode = LibraryDto(entry.key)
            father.children.add(childNode)
            constructLibraryJsonTree(entry.value.ownedScope, childNode)
        }
    }

    fun findInJsonTree(decl: Decl, path: String): Decl? {
        val names = path.split("/")
        if (names.size == 1) {
            return decl.ownedScope.nameMap[path]
        } else {
            return decl.ownedScope.nameMap[names[0]]?.let { findInJsonTree(it, names.drop(1).joinToString("/")) }
        }
    }

    // The type of nodes displayed in the json tree
    private val VISABLE_ELEMENTS_IN_EXPLORER = hashSetOf( //todo:the configuration might be generated automatically later
        "Namespace",
        "PartDefinition",
        "PartUsage",
        "AttributeDefinition",
        "AttributeUsage",
        "EnumerationDefinition",
        "EnumerationUsage",
        "Package"
    )
}