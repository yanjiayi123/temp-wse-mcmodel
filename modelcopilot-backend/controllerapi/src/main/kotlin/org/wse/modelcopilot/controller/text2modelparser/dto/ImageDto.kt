package org.wse.modelcopilot.controller.text2modelparser.dto

import org.wse.modelcopilot.db.tables.ViewType

/**
 * 图片接口的返回体
 * @property imageData Base64编码的svg图片数据
 * @property imageFilePath 图片对应文件的路径
 * @property imageStruPath 图片对应文件内的结构路径(至少包含一个元素，用/分割)
 * @property viewType 图片视图类型
 */
class ImageDto(
    var imageData: String = "base64",
    var imageFilePath: String = "path",
    var imageStruPath: String = "structurePath",
    var viewType: ViewType = ViewType.GENERAL)