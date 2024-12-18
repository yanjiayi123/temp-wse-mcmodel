package org.wse.modelcopilot.controller.text2modelparser

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.wse.modelcopilot.controller.text2modelparser.dto.*
import org.wse.modelcopilot.controller.text2modelparser.CatchError.*

@RestController
@RequestMapping(path = ["/api/text2model"])
class Text2SysMLV2ParserController {
    // 使用单个 Set 来跟踪所有结构元素名称
    private val usedStructureNames = mutableSetOf<String>()

    /**
     * 获取模型数据的接口
     * @param textModelsDto 包含文本描述的请求体
     * @return 返回包含模型数据的响应实体
     * data
     */
    @PostMapping(path = ["/models"])
    fun fetchModels(@RequestBody textModelsDto: TextModelsDto): ResponseEntity<SysMLV2ModelDto> {
        return try {
            // 每次请求前清空已使用的名称集合
            usedStructureNames.clear()

            val files = textModelsDto.files
            if (files.isEmpty()) {
                return ResponseEntity.ok(SysMLV2ModelDto().apply {
                    message = "未上传任何文件"
                })
            }

            // 判断是文件夹还是单文件
            val isDirectory = files.size > 1 || files[0].path.contains("/")
            val root = SysMLV2ModelDto().apply {
                if (isDirectory) {
                    // 如果是文件夹，使用"前端测试文件"作为根目录
                    name = "前端测试文件"
                    type = "directory"
                    children = generateRandomStructure(files[0].path) + generateRandomStructure(files[1].path)
                    message = CatchError().parseFiles(textModelsDto).flatten().joinToString("\n")
                    println("报错信息")
                    println(message)
                } else {
                    // 如果是单文件，直接显示结构
                    name = "packages"
                    type = "structure"
                    filePath = files[0].path
                    children = generateRandomStructure(files[0].path)
                    message = CatchError().parseFiles(textModelsDto).flatten().joinToString("\n")
                    println("报错信息")
                    println(message)
                }
            }
            ResponseEntity.ok(root)
        } catch (e: Exception) {
            ResponseEntity.ok(SysMLV2ModelDto().apply {
                message = "树图生成失败：${e.message}"
            })
        }
    }

    private fun generateRandomStructure(filePath: String): MutableList<SysMLV2ModelDto> {
        return mutableListOf(
            SysMLV2ModelDto().apply {
                name = generateUniqueName("packages", usedStructureNames)
                type = "structure"
                this.filePath = filePath
                children = mutableListOf(
                    SysMLV2ModelDto().apply {
                        name = generateUniqueName("Package", usedStructureNames)
                        type = "structure"
                        this.filePath = filePath
                        children = mutableListOf()
                    },
                    SysMLV2ModelDto().apply {
                        name = generateUniqueName("Package", usedStructureNames)
                        type = "structure"
                        this.filePath = filePath
                        children = mutableListOf()
                    }
                )
            },
            SysMLV2ModelDto().apply {
                name = generateUniqueName("parts", usedStructureNames)
                type = "structure"
                this.filePath = filePath
                children = mutableListOf(
                    SysMLV2ModelDto().apply {
                        name = generateUniqueName("Part", usedStructureNames)
                        type = "structure"
                        this.filePath = filePath
                        children = mutableListOf()
                    },
                    SysMLV2ModelDto().apply {
                        name = generateUniqueName("Part", usedStructureNames)
                        type = "structure"
                        this.filePath = filePath
                        children = mutableListOf()
                    }
                )
            }
        )
    }

    private fun generateUniqueName(prefix: String, usedNames: MutableSet<String>): String {
        var counter = 1
        var name = "$prefix$counter"
        while (usedNames.contains(name)) {
            counter++
            name = "$prefix$counter"
        }
        usedNames.add(name)
        return name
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
            // 获取当前选中的结构元素路径
            val targetPath = drawDto.targetPath
            if (targetPath.isEmpty()) {
                return ResponseEntity.badRequest().body(ImageDto().apply {
                    message = "未指定目标元素路径"
                })
            }

            // 根据文件路径和结构元素路径生成图片
            // 这里是模拟实现，实际需要根据文件内容和结构元素生成对应的图片
            val imageData = if (drawDto.format == "svg") {
                // 生成 SVG 格式的示例图片
                "PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxMDAiIGhlaWdodD0iMTAwIj48cmVjdCB3aWR0aD0iODAiIGhlaWdodD0iODAiIHg9IjEwIiB5PSIxMCIgc3R5bGU9ImZpbGw6bm9uZTtzdHJva2U6YmxhY2s7Ii8+PHRleHQgeD0iMjAiIHk9IjUwIj4ke3RhcmdldFBhdGh9PC90ZXh0Pjwvc3ZnPg=="
            } else {
                // 生成 PNG 格式的示例图片
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg=="
            }

            ResponseEntity.ok(ImageDto().apply {
                this.imageData = imageData
                this.message = ""
            })
        } catch (e: Exception) {
            ResponseEntity.status(400).body(ImageDto().apply {
                message = "图像生成失败：${e.message}"
            })
        }
    }

    @GetMapping(path = ["/test/{x}"])
    fun test(@PathVariable("x") x: String): ResponseEntity<String> {
        return ResponseEntity.ok("Welcome ModelCopilot $x")
    }
}