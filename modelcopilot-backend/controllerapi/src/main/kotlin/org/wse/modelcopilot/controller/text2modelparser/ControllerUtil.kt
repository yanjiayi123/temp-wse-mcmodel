package org.wse.modelcopilot.controller.text2modelparser

import org.wse.modelcopilot.controller.text2modelparser.dto.LibraryDto
import org.wse.modelcopilot.controller.text2modelparser.dto.SysMLV2ModelDto
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.base.Scope

/**
 * utility class of Controller API
 */
object ControllerUtil {

    /**
     * 通过Decl构造结构树
     * @param decl 父亲节点的Decl 初始传入文件的rootNamespace对应的Decl
     * @param father 父亲节点
     */
    fun constructJsonTree(decl: Decl, father: SysMLV2ModelDto) {
        decl.ownedScope.nameMap.entries.forEach { entry ->
            val type =
                entry.value.element::class.simpleName!!.substring(0, entry.value.element::class.simpleName!!.length - 4)
            val childNode =
                SysMLV2ModelDto(father.filePath, entry.key, entry.value.lineNumber, entry.value.columnNumber, type)
            father.children.add(childNode)
            constructJsonTree(entry.value, childNode)
        }
    }

    /**
     * 构建library的树状结构
     */
    fun constructLibraryJsonTree(scope: Scope, father: LibraryDto) {
        scope.nameMap.entries.forEach{ entry ->
            val childNode = LibraryDto(entry.key)
            father.children.add(childNode)
            constructLibraryJsonTree(entry.value.ownedScope, childNode)
        }
    }

    /**
     * 从树状结构中根据路径找到指定节点
     */
    fun findInJsonTree(decl: Decl, path: String): Decl? {
        val names = path.split("/")
        return if (names.size == 1) {
            decl.ownedScope.nameMap[path]
        } else {
            decl.ownedScope.nameMap[names[0]]?.let { findInJsonTree(it, names.drop(1).joinToString("/")) }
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