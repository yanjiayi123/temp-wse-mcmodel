package org.wse.modelcopilot.util.text2modelparser.sysmlv2.dto

/**
 * 图片接口的返回体
 * @property imageData Base64编码的图片数据
 * @property imageFilePath 图片对应文件的从根目录的相对路径
 * @property message 处理报错消息，如果为空则表示处理成功 (目前不用)
 */
class ImageDto(imageData : String) {
    var imageData: String = "base64"
    var imageFilePath: String = "path"
    var message: String? = ""

    init {
        this.imageData = imageData
    }
}