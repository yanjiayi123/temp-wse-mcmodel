package org.wse.modelcopilot.controller.text2modelparser.dto

/**
 * 图片接口的返回体
 * @property imageData Base64编码的图片数据
 * @property message 处理报错消息，如果为空则表示处理成功
 */
class ImageDto {
    var imageData: String = ""
    var message: String = ""
}