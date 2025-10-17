package org.wse.modelcopilot.util.text2modelparser.base

/**
 * 解析中一次转换操作的接口
 * @param Input 输入模型
 * @param Output 转换后的输出模型
 */
interface Pass<in Input, out Output> {
    fun run(input: Input): Output
}