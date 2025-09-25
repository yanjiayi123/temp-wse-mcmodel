package org.wse.modelcopilot.controller.usermanage.dto

/**
 * 无返回值接口的报错信息返回体
 * @property message 报错信息
 * @property id 项目id
 */
data class Message (
    var message: String? = null,
    var id: String? = null,
)