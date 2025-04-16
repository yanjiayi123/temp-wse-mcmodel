package org.wse.modelcopilot.controller.text2modelparser.dto

/**
 * 树图数据的返回体
 * @property message 处理结果消息，如果为空则表示处理成功
 * @property images 每个文件返回一个图片，包含其对应文件的相对路径
 * @property root 解析后的结构树，因为会解析出多棵树，故第一层的name/type/filePath均可以为空，只需要保证其子节点正确即可
 */
class TreeDto(
    var message: String? = null,
    var images: MutableList<ImageDto> = mutableListOf(),
    var root: SysMLV2ModelDto = SysMLV2ModelDto(
        name = "",
        type = "",
        lineNumber = 0,
        columnNumber = 0,
        filePath = ""
    )
)