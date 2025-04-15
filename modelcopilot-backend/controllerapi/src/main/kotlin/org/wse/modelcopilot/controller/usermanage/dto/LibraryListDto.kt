package org.wse.modelcopilot.controller.usermanage.dto

/**
 * 自定义库文件项目列表元素
 * @property id 库文件id
 * @property name 库文件名
 * @property alive 库文件是否激活
 */
data class LibraryListItem (
    val id: String = "id",
    val name: String = "name",
    val alive: Boolean = false
)

/**
 * 库文件列表接口返回体
 * @property libraries 库文件列表
 */
data class LibraryListDto (
    val libraries: MutableList<LibraryListItem> = mutableListOf()
)