package org.wse.modelcopilot.controller.text2modelparser

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.wse.modelcopilot.controller.text2modelparser.dto.*

@RestController
@RequestMapping(path = ["/api/text2model"])
class Text2SysMLV2ParserController {

    @PostMapping(path = ["/models"])
    fun fetchModels(@RequestBody textModelsDto: TextModelsDto): ResponseEntity<SysMLV2ModelDto> {
        return try {
            println("后端开始处理树图")
            // TODO: 实现获取模型树的逻辑
            ResponseEntity.ok(SysMLV2ModelDto())
        } catch (e: Exception) {
            ResponseEntity.status(400).build()
        }
    }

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