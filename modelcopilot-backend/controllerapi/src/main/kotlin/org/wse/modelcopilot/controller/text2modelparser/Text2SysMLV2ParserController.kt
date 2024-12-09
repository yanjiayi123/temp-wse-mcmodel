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
            val files = textModelsDto.files
            if (files.isEmpty()) {
                return ResponseEntity.badRequest().build()
            }

            // 判断是文件夹还是单文件
            val isDirectory = files.size > 1 || files[0].path.contains("/")
            
            val root = SysMLV2ModelDto().apply {
                if (isDirectory) {
                    // 如果是文件夹，使用"前端测试文件"作为根目录
                    name = "前端测试文件"
                    type = "directory"
                    children = generateRandomStructure(files[0].path) + generateRandomStructure(files[1].path)
                } else {
                    // 如果是单文件，直接显示结构
                    name = "packages"
                    type = "structure"
                    filePath = files[0].path
                    children = generateRandomStructure(files[0].path)
                }
            }

            ResponseEntity.ok(root)
        } catch (e: Exception) {
            ResponseEntity.status(400).build()
        }
    }

    private fun generateRandomStructure(filePath: String): MutableList<SysMLV2ModelDto> {
        return mutableListOf(
            SysMLV2ModelDto().apply {
                name = "packages"
                type = "structure"
                this.filePath = filePath
                children = mutableListOf(
                    SysMLV2ModelDto().apply {
                        name = "Package1"
                        type = "structure"
                        this.filePath = filePath
                        children = mutableListOf()
                    },
                    SysMLV2ModelDto().apply {
                        name = "Package2"
                        type = "structure"
                        this.filePath = filePath
                        children = mutableListOf()
                    }
                )
            },
            SysMLV2ModelDto().apply {
                name = "parts"
                type = "structure"
                this.filePath = filePath
                children = mutableListOf(
                    SysMLV2ModelDto().apply {
                        name = "Part1"
                        type = "structure"
                        this.filePath = filePath
                        children = mutableListOf()
                    },
                    SysMLV2ModelDto().apply {
                        name = "Part2"
                        type = "structure"
                        this.filePath = filePath
                        children = mutableListOf()
                    }
                )
            }
        )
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