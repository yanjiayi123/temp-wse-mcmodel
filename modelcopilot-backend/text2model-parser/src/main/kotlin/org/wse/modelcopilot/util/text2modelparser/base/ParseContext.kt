package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.util.text2modelparser.mcmodel.ElementIDProvider
import org.wse.modelcopilot.util.text2modelparser.mcmodel.ElementIDProviderUUID

/**
 * 解析中的上下文信息
 */
class ParseContext (
    val elementIDProvider: ElementIDProvider = ElementIDProviderUUID()
) {
    var fileName = ""
    val logger = ParserLog.logger()
}