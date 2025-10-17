package org.wse.modelcopilot.util.text2modelparser.backend

import org.wse.modelcopilot.util.text2modelparser.base.Pass
import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCElement

/**
 * 后端对MCModel的转换接口
 */
interface Backend {
    fun run(input: MCElement): Any
}