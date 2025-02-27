package org.wse.modelcopilot.controller.text2modelparser.dto

/**
 * 图片接口的返回体
 * @property imageData Base64编码的图片数据
 * @property imageFilePath 图片对应文件的从根目录的相对路径
 * @property errorMessage 处理报错消息，如果为空则表示处理成功 (目前不用)
 */
class ImageDto(
    var imageData: String = "base64",
    var imageFilePath: String = "path",
    var errorMessage: String? = null)