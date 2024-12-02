package org.wse.modelcopilot.controller.text2modelparser

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.wse.modelcopilot.controller.text2modelparser.dto.*

@RestController
@RequestMapping(path = ["/api/text2model"])
class Text2SysMLV2ParserController {

    /**
     * 获取模型数据的接口
     * @param textModelsDto 包含文本描述的请求体
     * @return 返回包含模型数据的响应实体
     * data
     */
    @PostMapping(path = ["/models"])
    fun fetchModels(@RequestBody textModelsDto: TextModelsDto): ResponseEntity<SysMLV2ModelDto> {
        return try {
            // TODO: 实现获取模型树的逻辑
            ResponseEntity.ok(SysMLV2ModelDto())
        } catch (e: Exception) {
            ResponseEntity.status(400).build()
        }
    }

    /**
     * 生成图像的接口
     * @param drawDto 包含绘图相关参数的请求体
     * @return 返回生成的图像数据
     * 成功时返回200状态码和图像数据
     * 失败时返回400状态码
     */
    @PostMapping(path = ["/img"])
    fun fetchImage(@RequestBody drawDto: DrawDto): ResponseEntity<ImageDto> {
        return try {
            // TODO: 实现图像生成逻辑
            ResponseEntity.ok(ImageDto())
        } catch (e: Exception) {
            ResponseEntity.status(400).build()
        }
    }

    @GetMapping(path = ["/test/{x}"])
    fun test(@PathVariable("x") x: String): ResponseEntity<String> {
        return ResponseEntity.ok("Welcome ModelCopilot $x")
    }
}