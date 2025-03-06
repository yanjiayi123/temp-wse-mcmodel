package org.wse.modelcopilot.controller.text2modelparser

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.wse.modelcopilot.controller.text2modelparser.dto.*

@RestController
@RequestMapping(path = ["/api/text2model"])
class Text2SysMLV2ParserController {
    /**
     * 编译单个项目的接口
     * @param textModelsDto 包含项目所有文件的请求体
     * @return 返回项目的模型数据、报错信息的响应实体
     */
    @PostMapping(path = ["/compile/project"])
    fun fetchProjectModels(@RequestBody textModelsDto: TextModelsDto): ResponseEntity<TreeDto> {
        TODO()
    }
    /**
     * 编译单个文件的接口
     * @param textModelsDto 包含目标文件与其他文件的请求体
     * @return 返回文件的模型数据、报错信息的响应实体
     */
    @PostMapping(path = ["/compile/file"])
    fun fetchFileModels(@RequestBody textModelsDto: TextModelsDto): ResponseEntity<TreeDto>{
        TODO()
    }
    /**
     * 可视化单个文件的接口
     * @param textModelsDto 包含目标文件与其他文件的请求体
     * @return 返回生成的图像数据、报错信息的响应实体
     */
    @PostMapping(path = ["/visualize/file"])
    fun fetchFileImage(@RequestBody textModelsDto: TextModelsDto): ResponseEntity<TreeDto> {
        TODO()
    }
    /**
     * 生成图像的接口
     * @param textModelsDto 包含绘图相关参数的请求体
     * @return 返回生成的图像数据、报错信息的响应实体
     */
    @PostMapping(path = ["/visualize/partial"])
    fun fetchPartialImage(@RequestBody textModelsDto: TextModelsDto): ResponseEntity<TreeDto> {
        TODO()
    }

    @GetMapping(path = ["/test/{x}"])
    fun test(@PathVariable("x") x: String): ResponseEntity<String> {
        return ResponseEntity.ok("Welcome ModelCopilot $x")
    }
}