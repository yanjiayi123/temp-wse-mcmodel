package org.wse.modelcopilot.controller.text2modelparser

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.wse.modelcopilot.controller.text2modelparser.dto.*
import org.wse.modelcopilot.util.model2diagramgenerator.Instance2Diagram
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser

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
        return try {
            println(1222)
            val files = textModelsDto.files
            if (files.isEmpty()) {
                return ResponseEntity.ok(TreeDto().apply {
                    message = "未上传任何文件"
                })
            }
            val result = TreeDto().apply {
                message = CatchError().parseFiles(textModelsDto).flatten().joinToString("\n")
                images = mutableListOf()
                // TODO 放入的生成图片
                root = SysMLV2ModelDto(
                    filePath = "",
                    name = textModelsDto.root, // 自动识别目录名(后端不用再解析地址具体内容)
                    type = "directory"
                ).apply {
                    // TODO 后端格式对齐
                    textModelsDto.files.forEach {
                        val parser = SysMLV2CodeParser()
                        val jsonRoot = SysMLV2ModelDto(it.path, "rootNamespace", "Namespace")
                        val rootNamespace = parser.parse(it.content)
                        if (rootNamespace != null) {
                            ControllerUtil.constructJsonTree(it.path, rootNamespace, jsonRoot)
                        }
                        children.add(jsonRoot)
                        //children.add(SysMLV2ModelDto(filePath = "ModelCopilot.sysml", name = "ModelCopilot", type = "structure"))
//                        Instance2Diagram.trans(it.content)
//                        images.add(ImageDto(Instance2Diagram.svg2Base64()).apply { imageFilePath = it.path })
                    }
                }
            }
            println(result.root.children.size)
            ResponseEntity.ok(result)
        } catch (e: Exception) {
            ResponseEntity.ok(TreeDto().apply {
                message = "项目树生成失败：${e.message}"
            })
        }
    }
    @PostMapping(path = ["/models/file"])
    fun fetchFileModels(@RequestBody textModelDto: TextModelDto): ResponseEntity<TreeDto>{
        return try {
            println(1222)
            val result = TreeDto().apply {
                message = CatchError().parseFile(textModelDto).joinToString("\n")
                images = mutableListOf()
                // TODO 放入的生成图片
                root = SysMLV2ModelDto(
                    filePath = "",
                    name = textModelDto.path, // 自动识别目录名(后端不用再解析地址具体内容)
                    type = "file"
                ).apply {
                    val parser = SysMLV2CodeParser()
                    val jsonRoot = SysMLV2ModelDto(textModelDto.path, "rootNamespace", "Namespace")
                    val rootNamespace = parser.parse(textModelDto.content)
                    if (rootNamespace != null) {
                        ControllerUtil.constructJsonTree(textModelDto.path, rootNamespace, jsonRoot)
                    }
                    children.add(jsonRoot)
                    //children.add(SysMLV2ModelDto(filePath = "ModelCopilot.sysml", name = "ModelCopilot", type = "structure"))
//                    Instance2Diagram.trans(textModelDto.content)
//                    images.add(ImageDto(Instance2Diagram.svg2Base64()).apply { imageFilePath = textModelDto.path })
                }
            }
            println(result.root.children.size)
            ResponseEntity.ok(result)
        } catch (e: Exception) {
            ResponseEntity.ok(TreeDto().apply {
                message = "文件树生成失败：${e.message}"
            })
        }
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
        return try {
            println(1222)
            val result = TreeDto().apply {
                message = CatchError().parseFile(textModelDto).joinToString("\n")
                images = mutableListOf()
                // TODO 放入的生成图片
                root = SysMLV2ModelDto(
                    filePath = "",
                    name = textModelDto.path, // 自动识别目录名(后端不用再解析地址具体内容)
                    type = "file"
                ).apply {
                    val parser = SysMLV2CodeParser()
                    val jsonRoot = SysMLV2ModelDto(textModelDto.path, "rootNamespace", "Namespace")
                    val rootNamespace = parser.parse(textModelDto.content)
                    if (rootNamespace != null) {
                        ControllerUtil.constructJsonTree(textModelDto.path, rootNamespace, jsonRoot)
                    }
                    children.add(jsonRoot)
                    //children.add(SysMLV2ModelDto(filePath = "ModelCopilot.sysml", name = "ModelCopilot", type = "structure"))
                    Instance2Diagram.trans(textModelDto.content)
                    images.add(ImageDto(Instance2Diagram.svg2Base64()).apply { imageFilePath = textModelDto.path })
                }
            }
            println(result.root.children.size)
            ResponseEntity.ok(result)
        } catch (e: Exception) {
            ResponseEntity.ok(TreeDto().apply {
                message = "图像生成失败：${e.message}"
            })
        }
    }

    @GetMapping(path = ["/test/{x}"])
    fun test(@PathVariable("x") x: String): ResponseEntity<String> {
        return ResponseEntity.ok("Welcome ModelCopilot $x")
    }
}