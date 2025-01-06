package org.wse.modelcopilot.util.text2modelparser.sysmlv2.dto

/**
 * 树图数据的返回体
 * @property message 处理结果消息，仅在顶层使用，如果为空则表示处理成功
 * @property images 每个文件返回一个图片，包含其对应文件的相对路径
 * @property root 总的项目树图
 */
class TreeDto {
    var message: String? = null
    var images: MutableList<ImageDto> = mutableListOf()
    var root: SysMLV2ModelDto = SysMLV2ModelDto(
        name = "",
        type = "",
        filePath = "111"
    )
}