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
     * @return 返回包含模型数据、图片数据、报错信息的响应实体
     */
    @PostMapping(path = ["/models/project"])
    fun fetchProjectModels(@RequestBody textModelsDto: TextModelsDto): ResponseEntity<TreeDto> {
        TODO()
    }
    @PostMapping(path = ["/models/file"])
    fun fetchFileModels(@RequestBody textModelDto: TextModelDto): ResponseEntity<TreeDto>{
        TODO()
    }
    /**
     * 生成图像的接口
     * @param textModelDto 包含绘图相关参数的请求体
     * @return 返回生成的图像数据
     * 成功时返回200状态码和图像数据
     * 失败时返回400状态码
     */
    @PostMapping(path = ["/img"])
    fun fetchImage(@RequestBody textModelDto: TextModelDto): ResponseEntity<TreeDto> {
        TODO()
    }

    @GetMapping(path = ["/test/{x}"])
    fun test(@PathVariable("x") x: String): ResponseEntity<String> {
        return ResponseEntity.ok("Welcome ModelCopilot $x")
    }
}