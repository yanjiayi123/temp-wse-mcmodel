package org.wse.modelcopilot.controller.text2modelparser

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.wse.modelcopilot.controller.text2modelparser.dto.*
import org.wse.modelcopilot.controller.text2modelparser.CatchError.*

@RestController
@RequestMapping(path = ["/api/text2model"])
class Text2SysMLV2ParserController {
    /**
     * 获取模型数据的接口
     * @param textModelsDto 包含文本描述的请求体
     * @return 返回包含模型数据、图片数据、报错信息的响应实体
     */
    @PostMapping(path = ["/models"])
    fun fetchModels(@RequestBody textModelsDto: TextModelsDto): ResponseEntity<TreeDto> {
        return try {
            val files = textModelsDto.files
            if (files.isEmpty()) {
                return ResponseEntity.ok(TreeDto().apply {
                    message = "未上传任何文件"
                })
            }
            val result = TreeDto().apply {
                message = CatchError().parseFiles(textModelsDto).flatten().joinToString("\n")
                images = listOf()
                // TODO 放入的生成图片
                root = SysMLV2ModelDto().apply {
                    // TODO 后端格式对齐
                    name = "ModelCopilot"
                    type = "directory"
                    filePath = "ModelCopilot.sysml"
                    children = mutableListOf(
                        SysMLV2ModelDto().apply {
                            name = "ModelCopilot"
                            type = "package"
                            filePath = "ModelCopilot.sysml"
                            children = createModelStructure()
                        }
                    )
                }
            }
            ResponseEntity.ok(result)
        } catch (e: Exception) {
            ResponseEntity.ok(TreeDto().apply {
                message = "树图生成失败：${e.message}"
            })
        }
    }

    private fun createModelStructure(): MutableList<SysMLV2ModelDto> {
    return mutableListOf(
        createPartDef("Universe", listOf(
            createAttribute("name")
        )),
        createPartDef("SystemUniverse", listOf(
            createSubclassification("Universe")
        )),
        createPartDef("ModelUniverse", listOf(
            createSubclassification("Universe")
        )),
        createPartDef("Model"),
        createPartDef("ModelEnsemble", listOf(
            createPart("model")
        )),
        createPartDef("Capability"),
        createPartDef("ApplicationCapability", listOf(
            createSubclassification("Capability")
        )),
        createPartDef("AssessmentCapability", listOf(
            createSubclassification("Capability")
        )),
        createPartDef("ModelHandlingCapability", listOf(
            createSubclassification("Capability")
        )),
        createPartDef("DecisionMaking", listOf(
            createSubclassification("ApplicationCapability")
        )),
        createPartDef("Uncertainty", listOf(
            createSubclassification("ApplicationCapability")
        ))
    )
}

private fun createSubclassification(targetName: String): SysMLV2ModelDto {
    return SysMLV2ModelDto().apply {
        name = "Subclassification"
        type = ""
        filePath = "ModelCopilot.sysml"
        children = mutableListOf(
            SysMLV2ModelDto().apply {
                name = targetName
                type = ""
                filePath = "ModelCopilot.sysml"
                children = mutableListOf()
            }
        )
    }
}

    private fun createPartDef(name: String, children: List<SysMLV2ModelDto> = emptyList()): SysMLV2ModelDto {
        return SysMLV2ModelDto().apply {
            this.name = name
            this.type = "part_def"
            this.filePath = "ModelCopilot.sysml"
            this.children = children.toMutableList()
        }
    }

    private fun createAttribute(name: String): SysMLV2ModelDto {
        return SysMLV2ModelDto().apply {
            this.name = name
            this.type = "attribute"
            this.filePath = "ModelCopilot.sysml"
            this.children = mutableListOf()
        }
    }

    private fun createPart(name: String): SysMLV2ModelDto {
        return SysMLV2ModelDto().apply {
            this.name = name
            this.type = "part"
            this.filePath = "ModelCopilot.sysml"
            this.children = mutableListOf()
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
                "PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHhtbG5zOnhsaW5rPSJodHRwOi8vd3d3LnczLm9yZy8xOTk5L3hsaW5rIiBjb250ZW50U3R5bGVUeXBlPSJ0ZXh0L2NzcyIgaGVpZ2h0PSIzMDFweCIgcHJlc2VydmVBc3BlY3RSYXRpbz0ibm9uZSIgc3R5bGU9IndpZHRoOjEwMTlweDtoZWlnaHQ6MzAxcHg7YmFja2dyb3VuZDojRkZGRkZGOyIgdmVyc2lvbj0iMS4xIiB2aWV3Qm94PSIwIDAgMTAxOSAzMDEiIHdpZHRoPSIxMDE5cHgiIHpvb21BbmRQYW49Im1hZ25pZnkiPjxkZWZzLz48Zz48cG9seWdvbiBmaWxsPSIjRkZGRkZGIiBwb2ludHM9IjQsNC41MTE3LDExNCw0LjUxMTcsMTE0LDI5LDQsMjksNCw0LjUxMTciIHN0eWxlPSJzdHJva2U6IzAwMDAwMDtzdHJva2Utd2lkdGg6MTsiLz48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxNCIgZm9udC13ZWlnaHQ9ImJvbGQiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iMTAwLjIwOCIgeD0iOCIgeT0iMTYuNzU1OSI+TW9kZWwgQ29waWxvdDwvdGV4dD48cG9seWdvbiBmaWxsPSIjRkZGRkZGIiBwb2ludHM9IjQsMjIsMTAxOCwyMiwxMDE4LDI4NCw0LDI4NCw0LDIyIiBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7Ii8+PHJlY3QgZmlsbD0iI0QxREZGMiIgaGVpZ2h0PSI1MC42MjExIiBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7IiB3aWR0aD0iODgiIHg9IjQ3IiB5PSIyNiIvPjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjEyIiBmb250LXN0eWxlPSJpdGFsaWMiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iNTguNTk5NiIgeD0iNjEuNSIgeT0iNDMuMDY2NCI+JiMxNzE7cGFydCBkZWYmIzE4Nzs8L3RleHQ+PHRleHQgZmlsbD0iIzAwMDAwMCIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiIGZvbnQtc2l6ZT0iMTQiIGZvbnQtd2VpZ2h0PSJib2xkIiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjgzLjAwODgiIHg9IjUwIiB5PSI1OC4zNzciPlVuY2VydGFpbnR5PC90ZXh0PjxsaW5lIHN0eWxlPSJzdHJva2U6IzAwMDAwMDtzdHJva2Utd2lkdGg6MTsiIHgxPSI0NyIgeDI9IjEzNSIgeTE9IjY2LjkwMDQiIHkyPSI2Ni45MDA0Ii8+PHRleHQgZmlsbD0iIzAwMDAwMCIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiIGZvbnQtc2l6ZT0iMTIiIGZvbnQtc3R5bGU9Iml0YWxpYyIgbGVuZ3RoQWRqdXN0PSJzcGFjaW5nIiB0ZXh0TGVuZ3RoPSIwIiB4PSI5MSIgeT0iNjkuOTAwNCIvPjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjE0IiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjAiIHg9IjUxIiB5PSI3Ni42MjExIi8+PHJlY3QgZmlsbD0iI0QxREZGMiIgaGVpZ2h0PSI1MC42MjExIiBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7IiB3aWR0aD0iMTIxIiB4PSIyMTIuNSIgeT0iMjYiLz48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxMiIgZm9udC1zdHlsZT0iaXRhbGljIiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjU4LjU5OTYiIHg9IjI0My41IiB5PSI0My4wNjY0Ij4mIzE3MTtwYXJ0IGRlZiYjMTg3OzwvdGV4dD48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxNCIgZm9udC13ZWlnaHQ9ImJvbGQiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iMTE0LjY5MzQiIHg9IjIxNS41IiB5PSI1OC4zNzciPkRlY2lzaW9uTWFraW5nPC90ZXh0PjxsaW5lIHN0eWxlPSJzdHJva2U6IzAwMDAwMDtzdHJva2Utd2lkdGg6MTsiIHgxPSIyMTIuNSIgeDI9IjMzMy41IiB5MT0iNjYuOTAwNCIgeTI9IjY2LjkwMDQiLz48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxMiIgZm9udC1zdHlsZT0iaXRhbGljIiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjAiIHg9IjI3MyIgeT0iNjkuOTAwNCIvPjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjE0IiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjAiIHg9IjIxNi41IiB5PSI3Ni42MjExIi8+PHJlY3QgZmlsbD0iI0QxREZGMiIgaGVpZ2h0PSI1MC42MjExIiBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7IiB3aWR0aD0iMTY2IiB4PSI4IiB5PSIxMjcuOTMiLz48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxMiIgZm9udC1zdHlsZT0iaXRhbGljIiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjU4LjU5OTYiIHg9IjYxLjUiIHk9IjE0NC45OTY0Ij4mIzE3MTtwYXJ0IGRlZiYjMTg3OzwvdGV4dD48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxNCIgZm9udC13ZWlnaHQ9ImJvbGQiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iMTU5LjMwNDciIHg9IjExIiB5PSIxNjAuMzA3Ij5Bc3Nlc3NtZW50Q2FwYWJpbGl0eTwvdGV4dD48bGluZSBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7IiB4MT0iOCIgeDI9IjE3NCIgeTE9IjE2OC44MzA0IiB5Mj0iMTY4LjgzMDQiLz48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxMiIgZm9udC1zdHlsZT0iaXRhbGljIiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjAiIHg9IjkxIiB5PSIxNzEuODMwNCIvPjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjE0IiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjAiIHg9IjEyIiB5PSIxNzguNTUxMSIvPjxyZWN0IGZpbGw9IiNEMURGRjIiIGhlaWdodD0iNTAuNjIxMSIgc3R5bGU9InN0cm9rZTojMDAwMDAwO3N0cm9rZS13aWR0aDoxOyIgd2lkdGg9IjE2MSIgeD0iMTkyLjUiIHk9IjEyNy45MyIvPjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjEyIiBmb250LXN0eWxlPSJpdGFsaWMiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iNTguNTk5NiIgeD0iMjQzLjUiIHk9IjE0NC45OTY0Ij4mIzE3MTtwYXJ0IGRlZiYjMTg3OzwvdGV4dD48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxNCIgZm9udC13ZWlnaHQ9ImJvbGQiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iMTU0LjQ5MjIiIHg9IjE5NS41IiB5PSIxNjAuMzA3Ij5BcHBsaWNhdGlvbkNhcGFiaWxpdHk8L3RleHQ+PGxpbmUgc3R5bGU9InN0cm9rZTojMDAwMDAwO3N0cm9rZS13aWR0aDoxOyIgeDE9IjE5Mi41IiB4Mj0iMzUzLjUiIHkxPSIxNjguODMwNCIgeTI9IjE2OC44MzA0Ii8+PHRleHQgZmlsbD0iIzAwMDAwMCIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiIGZvbnQtc2l6ZT0iMTIiIGZvbnQtc3R5bGU9Iml0YWxpYyIgbGVuZ3RoQWRqdXN0PSJzcGFjaW5nIiB0ZXh0TGVuZ3RoPSIwIiB4PSIyNzMiIHk9IjE3MS44MzA0Ii8+PHRleHQgZmlsbD0iIzAwMDAwMCIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiIGZvbnQtc2l6ZT0iMTQiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iMCIgeD0iMTk2LjUiIHk9IjE3OC41NTExIi8+PHJlY3QgZmlsbD0iI0QxREZGMiIgaGVpZ2h0PSI1MC42MjExIiBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7IiB3aWR0aD0iMTg4IiB4PSIzNzEiIHk9IjEyNy45MyIvPjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjEyIiBmb250LXN0eWxlPSJpdGFsaWMiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iNTguNTk5NiIgeD0iNDM1LjUiIHk9IjE0NC45OTY0Ij4mIzE3MTtwYXJ0IGRlZiYjMTg3OzwvdGV4dD48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxNCIgZm9udC13ZWlnaHQ9ImJvbGQiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iMTgxLjMyMzIiIHg9IjM3NCIgeT0iMTYwLjMwNyI+TW9kZWxIYW5kbGluZ0NhcGFiaWxpdHk8L3RleHQ+PGxpbmUgc3R5bGU9InN0cm9rZTojMDAwMDAwO3N0cm9rZS13aWR0aDoxOyIgeDE9IjM3MSIgeDI9IjU1OSIgeTE9IjE2OC44MzA0IiB5Mj0iMTY4LjgzMDQiLz48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxMiIgZm9udC1zdHlsZT0iaXRhbGljIiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjAiIHg9IjQ2NSIgeT0iMTcxLjgzMDQiLz48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxNCIgbGVuZ3RoQWRqdXN0PSJzcGFjaW5nIiB0ZXh0TGVuZ3RoPSIwIiB4PSIzNzUiIHk9IjE3OC41NTExIi8+PHJlY3QgZmlsbD0iI0QxREZGMiIgaGVpZ2h0PSI1MC42MjExIiBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7IiB3aWR0aD0iNzkiIHg9IjIzMy41IiB5PSIyMjkuODYiLz48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxMiIgZm9udC1zdHlsZT0iaXRhbGljIiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjU4LjU5OTYiIHg9IjI0My41IiB5PSIyNDYuOTI2NCI+JiMxNzE7cGFydCBkZWYmIzE4Nzs8L3RleHQ+PHRleHQgZmlsbD0iIzAwMDAwMCIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiIGZvbnQtc2l6ZT0iMTQiIGZvbnQtd2VpZ2h0PSJib2xkIiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjcyLjQ4MTQiIHg9IjIzNi41IiB5PSIyNjIuMjM3Ij5DYXBhYmlsaXR5PC90ZXh0PjxsaW5lIHN0eWxlPSJzdHJva2U6IzAwMDAwMDtzdHJva2Utd2lkdGg6MTsiIHgxPSIyMzMuNSIgeDI9IjMxMi41IiB5MT0iMjcwLjc2MDQiIHkyPSIyNzAuNzYwNCIvPjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjEyIiBmb250LXN0eWxlPSJpdGFsaWMiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iMCIgeD0iMjczIiB5PSIyNzMuNzYwNCIvPjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjE0IiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjAiIHg9IjIzNy41IiB5PSIyODAuNDgxMSIvPjxyZWN0IGZpbGw9IiNEMURGRjIiIGhlaWdodD0iNTAuNjIxMSIgc3R5bGU9InN0cm9rZTojMDAwMDAwO3N0cm9rZS13aWR0aDoxOyIgd2lkdGg9IjExOSIgeD0iNTc3LjUiIHk9IjEyNy45MyIvPjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjEyIiBmb250LXN0eWxlPSJpdGFsaWMiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iNTguNTk5NiIgeD0iNjA3LjUiIHk9IjE0NC45OTY0Ij4mIzE3MTtwYXJ0IGRlZiYjMTg3OzwvdGV4dD48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxNCIgZm9udC13ZWlnaHQ9ImJvbGQiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iMTEzLjAxMTciIHg9IjU4MC41IiB5PSIxNjAuMzA3Ij5Nb2RlbEVuc2VtYmxlPC90ZXh0PjxsaW5lIHN0eWxlPSJzdHJva2U6IzAwMDAwMDtzdHJva2Utd2lkdGg6MTsiIHgxPSI1NzcuNSIgeDI9IjY5Ni41IiB5MT0iMTY4LjgzMDQiIHkyPSIxNjguODMwNCIvPjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjEyIiBmb250LXN0eWxlPSJpdGFsaWMiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iMCIgeD0iNjM3IiB5PSIxNzEuODMwNCIvPjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjE0IiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjAiIHg9IjU4MS41IiB5PSIxNzguNTUxMSIvPjxyZWN0IGZpbGw9IiNEMURGRjIiIGhlaWdodD0iNTAuNjIxMSIgcng9IjEyLjUiIHJ5PSIxMi41IiBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7IiB3aWR0aD0iOTgiIHg9IjY0MyIgeT0iMjYiLz48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxMiIgZm9udC1zdHlsZT0iaXRhbGljIiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjM2LjE1MjMiIHg9IjY3NCIgeT0iNDMuMDY2NCI+JiMxNzE7cGFydCYjMTg3OzwvdGV4dD48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxNCIgZm9udC13ZWlnaHQ9ImJvbGQiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iOTEuNjkwNCIgeD0iNjQ2IiB5PSI1OC4zNzciPm1vZGVsOk1vZGVsPC90ZXh0PjxsaW5lIHN0eWxlPSJzdHJva2U6IzAwMDAwMDtzdHJva2Utd2lkdGg6MTsiIHgxPSI2NDMiIHgyPSI3NDEiIHkxPSI2Ni45MDA0IiB5Mj0iNjYuOTAwNCIvPjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjEyIiBmb250LXN0eWxlPSJpdGFsaWMiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iMCIgeD0iNjkyIiB5PSI2OS45MDA0Ii8+PHRleHQgZmlsbD0iIzAwMDAwMCIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiIGZvbnQtc2l6ZT0iMTQiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iMCIgeD0iNjQ3IiB5PSI3Ni42MjExIi8+PHJlY3QgZmlsbD0iI0QxREZGMiIgaGVpZ2h0PSI1MC42MjExIiBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7IiB3aWR0aD0iNjUiIHg9IjcxNC41IiB5PSIxMjcuOTMiLz48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxMiIgZm9udC1zdHlsZT0iaXRhbGljIiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjU4LjU5OTYiIHg9IjcxNy41IiB5PSIxNDQuOTk2NCI+JiMxNzE7cGFydCBkZWYmIzE4Nzs8L3RleHQ+PHRleHQgZmlsbD0iIzAwMDAwMCIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiIGZvbnQtc2l6ZT0iMTQiIGZvbnQtd2VpZ2h0PSJib2xkIiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjQzLjY4MTYiIHg9IjcyNSIgeT0iMTYwLjMwNyI+TW9kZWw8L3RleHQ+PGxpbmUgc3R5bGU9InN0cm9rZTojMDAwMDAwO3N0cm9rZS13aWR0aDoxOyIgeDE9IjcxNC41IiB4Mj0iNzc5LjUiIHkxPSIxNjguODMwNCIgeTI9IjE2OC44MzA0Ii8+PHRleHQgZmlsbD0iIzAwMDAwMCIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiIGZvbnQtc2l6ZT0iMTIiIGZvbnQtc3R5bGU9Iml0YWxpYyIgbGVuZ3RoQWRqdXN0PSJzcGFjaW5nIiB0ZXh0TGVuZ3RoPSIwIiB4PSI3NDciIHk9IjE3MS44MzA0Ii8+PHRleHQgZmlsbD0iIzAwMDAwMCIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiIGZvbnQtc2l6ZT0iMTQiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iMCIgeD0iNzE4LjUiIHk9IjE3OC41NTExIi8+PHJlY3QgZmlsbD0iI0QxREZGMiIgaGVpZ2h0PSI1MC42MjExIiBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7IiB3aWR0aD0iMTEyIiB4PSI3NTkiIHk9IjI2Ii8+PHRleHQgZmlsbD0iIzAwMDAwMCIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiIGZvbnQtc2l6ZT0iMTIiIGZvbnQtc3R5bGU9Iml0YWxpYyIgbGVuZ3RoQWRqdXN0PSJzcGFjaW5nIiB0ZXh0TGVuZ3RoPSI1OC41OTk2IiB4PSI3ODUuNSIgeT0iNDMuMDY2NCI+JiMxNzE7cGFydCBkZWYmIzE4Nzs8L3RleHQ+PHRleHQgZmlsbD0iIzAwMDAwMCIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiIGZvbnQtc2l6ZT0iMTQiIGZvbnQtd2VpZ2h0PSJib2xkIiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjEwNi43Mjk1IiB4PSI3NjIiIHk9IjU4LjM3NyI+TW9kZWxVbml2ZXJzZTwvdGV4dD48bGluZSBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7IiB4MT0iNzU5IiB4Mj0iODcxIiB5MT0iNjYuOTAwNCIgeTI9IjY2LjkwMDQiLz48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxMiIgZm9udC1zdHlsZT0iaXRhbGljIiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjAiIHg9IjgxNSIgeT0iNjkuOTAwNCIvPjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjE0IiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjAiIHg9Ijc2MyIgeT0iNzYuNjIxMSIvPjxyZWN0IGZpbGw9IiNEMURGRjIiIGhlaWdodD0iNTAuNjIxMSIgc3R5bGU9InN0cm9rZTojMDAwMDAwO3N0cm9rZS13aWR0aDoxOyIgd2lkdGg9IjEyMCIgeD0iODg5IiB5PSIyNiIvPjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjEyIiBmb250LXN0eWxlPSJpdGFsaWMiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iNTguNTk5NiIgeD0iOTE5LjUiIHk9IjQzLjA2NjQiPiYjMTcxO3BhcnQgZGVmJiMxODc7PC90ZXh0Pjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjE0IiBmb250LXdlaWdodD0iYm9sZCIgbGVuZ3RoQWRqdXN0PSJzcGFjaW5nIiB0ZXh0TGVuZ3RoPSIxMTQuNTc3MSIgeD0iODkyIiB5PSI1OC4zNzciPlN5c3RlbVVuaXZlcnNlPC90ZXh0PjxsaW5lIHN0eWxlPSJzdHJva2U6IzAwMDAwMDtzdHJva2Utd2lkdGg6MTsiIHgxPSI4ODkiIHgyPSIxMDA5IiB5MT0iNjYuOTAwNCIgeTI9IjY2LjkwMDQiLz48dGV4dCBmaWxsPSIjMDAwMDAwIiBmb250LWZhbWlseT0ic2Fucy1zZXJpZiIgZm9udC1zaXplPSIxMiIgZm9udC1zdHlsZT0iaXRhbGljIiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjAiIHg9Ijk0OSIgeT0iNjkuOTAwNCIvPjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjE0IiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjAiIHg9Ijg5MyIgeT0iNzYuNjIxMSIvPjxyZWN0IGZpbGw9IiNEMURGRjIiIGhlaWdodD0iODEuMjQyMiIgc3R5bGU9InN0cm9rZTojMDAwMDAwO3N0cm9rZS13aWR0aDoxOyIgd2lkdGg9Ijg5IiB4PSI4NzguNSIgeT0iMTEyLjYyIi8+PHRleHQgZmlsbD0iIzAwMDAwMCIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiIGZvbnQtc2l6ZT0iMTIiIGZvbnQtc3R5bGU9Iml0YWxpYyIgbGVuZ3RoQWRqdXN0PSJzcGFjaW5nIiB0ZXh0TGVuZ3RoPSI1OC41OTk2IiB4PSI4OTMuNSIgeT0iMTI5LjY4NjQiPiYjMTcxO3BhcnQgZGVmJiMxODc7PC90ZXh0Pjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjE0IiBmb250LXdlaWdodD0iYm9sZCIgbGVuZ3RoQWRqdXN0PSJzcGFjaW5nIiB0ZXh0TGVuZ3RoPSI2My4wNDc5IiB4PSI4OTIiIHk9IjE0NC45OTciPlVuaXZlcnNlPC90ZXh0PjxsaW5lIHN0eWxlPSJzdHJva2U6IzAwMDAwMDtzdHJva2Utd2lkdGg6MTsiIHgxPSI4NzguNSIgeDI9Ijk2Ny41IiB5MT0iMTUzLjUyMDQiIHkyPSIxNTMuNTIwNCIvPjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjEyIiBmb250LXN0eWxlPSJpdGFsaWMiIGxlbmd0aEFkanVzdD0ic3BhY2luZyIgdGV4dExlbmd0aD0iNTYuMjczNCIgeD0iODk1LjUiIHk9IjE2My41ODY4Ij5hdHRyaWJ1dGVzPC90ZXh0Pjx0ZXh0IGZpbGw9IiMwMDAwMDAiIGZvbnQtZmFtaWx5PSJzYW5zLXNlcmlmIiBmb250LXNpemU9IjE0IiBsZW5ndGhBZGp1c3Q9InNwYWNpbmciIHRleHRMZW5ndGg9IjgxLjY4OTUiIHg9Ijg4Mi41IiB5PSIxNzguNTUxNiI+bmFtZTpTdHJpbmc8L3RleHQ+PHBhdGggZD0iTTkxLDc3LjAxIEM5MSw5Mi4zOCA5MSwxMTIuMDkgOTEsMTI3LjQ3ICIgZmlsbD0ibm9uZSIgc3R5bGU9InN0cm9rZTojMDAwMDAwO3N0cm9rZS13aWR0aDoxOyIvPjxwb2x5Z29uIGZpbGw9IiNGRkZGRkYiIHBvaW50cz0iOTEsMTI3LjQ3LDg2LDExNS40Nyw5NiwxMTUuNDcsOTEsMTI3LjQ3IiBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7Ii8+PHBhdGggZD0iTTI3Myw3Ny4wMSBDMjczLDkyLjM4IDI3MywxMTIuMDkgMjczLDEyNy40NyAiIGZpbGw9Im5vbmUiIHN0eWxlPSJzdHJva2U6IzAwMDAwMDtzdHJva2Utd2lkdGg6MTsiLz48cG9seWdvbiBmaWxsPSIjRkZGRkZGIiBwb2ludHM9IjI3MywxMjcuNDcsMjY4LDExNS40NywyNzgsMTE1LjQ3LDI3MywxMjcuNDciIHN0eWxlPSJzdHJva2U6IzAwMDAwMDtzdHJva2Utd2lkdGg6MTsiLz48cGF0aCBkPSJNMTM1Ljk5LDE3OC45NCBDMTY1Ljc4LDE5NS4zIDIwNC41LDIxNi41NiAyMzMuMTcsMjMyLjMgIiBmaWxsPSJub25lIiBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7Ii8+PHBvbHlnb24gZmlsbD0iI0ZGRkZGRiIgcG9pbnRzPSIyMzMuMTcsMjMyLjMsMjIwLjI0NDgsMjMwLjkwNzYsMjI1LjA1NzUsMjIyLjE0MTksMjMzLjE3LDIzMi4zIiBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7Ii8+PHBhdGggZD0iTTI3MywxNzguOTQgQzI3MywxOTQuMzEgMjczLDIxNC4wMiAyNzMsMjI5LjQxICIgZmlsbD0ibm9uZSIgc3R5bGU9InN0cm9rZTojMDAwMDAwO3N0cm9rZS13aWR0aDoxOyIvPjxwb2x5Z29uIGZpbGw9IiNGRkZGRkYiIHBvaW50cz0iMjczLDIyOS40MSwyNjgsMjE3LjQxLDI3OCwyMTcuNDEsMjczLDIyOS40MSIgc3R5bGU9InN0cm9rZTojMDAwMDAwO3N0cm9rZS13aWR0aDoxOyIvPjxwYXRoIGQ9Ik00MTcuNTQsMTc4Ljk0IEMzODUuMzQsMTk1LjcgMzQzLjI0LDIxNy42MSAzMTIuNzksMjMzLjQ2ICIgZmlsbD0ibm9uZSIgc3R5bGU9InN0cm9rZTojMDAwMDAwO3N0cm9rZS13aWR0aDoxOyIvPjxwb2x5Z29uIGZpbGw9IiNGRkZGRkYiIHBvaW50cz0iMzEyLjc5LDIzMy40NiwzMjEuMTI2MiwyMjMuNDg0NiwzMjUuNzQzLDIzMi4zNTUxLDMxMi43OSwyMzMuNDYiIHN0eWxlPSJzdHJva2U6IzAwMDAwMDtzdHJva2Utd2lkdGg6MTsiLz48cGF0aCBkPSJNNjc4LjQsNzcuMDEgQzY2OS45NCw5Mi4zOCA2NTkuMSwxMTIuMDkgNjUwLjYzLDEyNy40NyAiIGZpbGw9Im5vbmUiIHN0eWxlPSJzdHJva2U6IzAwMDAwMDtzdHJva2Utd2lkdGg6MTsiLz48cG9seWdvbiBmaWxsPSIjMDAwMDAwIiBwb2ludHM9IjY1MC42MywxMjcuNDcsNjUwLjAxODMsMTIwLjI4NDksNjU2LjQxNTQsMTE2Ljk1NjcsNjU3LjAyNzEsMTI0LjE0MTgsNjUwLjYzLDEyNy40NyIgc3R5bGU9InN0cm9rZTojMDAwMDAwO3N0cm9rZS13aWR0aDoxOyIvPjxwYXRoIGQ9Ik03MDUuNiw3Ny4wMSBDNzE0LjA2LDkyLjM4IDcyNC45LDExMi4wOSA3MzMuMzcsMTI3LjQ3ICIgZmlsbD0ibm9uZSIgc3R5bGU9InN0cm9rZTojMDAwMDAwO3N0cm9rZS13aWR0aDoxOyIvPjxwb2x5Z29uIGZpbGw9IiNGRkZGRkYiIHBvaW50cz0iNzMzLjM3LDEyNy40Nyw3MjMuMjA0LDExOS4zNjczLDczMS45NjUxLDExNC41NDYxLDczMy4zNywxMjcuNDciIHN0eWxlPSJzdHJva2U6IzAwMDAwMDtzdHJva2Utd2lkdGg6MTsiLz48ZWxsaXBzZSBjeD0iNzI5LjcwOTQiIGN5PSIxMTIuMTcxMiIgZmlsbD0iIzAwMDAwMCIgcng9IjEuMjUiIHJ5PSIxLjI1IiBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7Ii8+PGVsbGlwc2UgY3g9IjcyMi43MDA1IiBjeT0iMTE2LjAyODEiIGZpbGw9IiMwMDAwMDAiIHJ4PSIxLjI1IiByeT0iMS4yNSIgc3R5bGU9InN0cm9rZTojMDAwMDAwO3N0cm9rZS13aWR0aDoxOyIvPjxwYXRoIGQ9Ik04NDEuNyw3Ny4wMSBDODUzLjE5LDg3LjY0IDg2Ni45MiwxMDAuMzUgODc5LjgsMTEyLjI3ICIgZmlsbD0ibm9uZSIgc3R5bGU9InN0cm9rZTojMDAwMDAwO3N0cm9rZS13aWR0aDoxOyIvPjxwb2x5Z29uIGZpbGw9IiNGRkZGRkYiIHBvaW50cz0iODc5LjgsMTEyLjI3LDg2Ny41OTcsMTA3Ljc4ODEsODc0LjM4OTgsMTAwLjQ0OTMsODc5LjgsMTEyLjI3IiBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7Ii8+PHBhdGggZD0iTTk0Mi41Nyw3Ny4wMSBDOTM5LjgxLDg3LjY0IDkzNi41LDEwMC4zNSA5MzMuNCwxMTIuMjcgIiBmaWxsPSJub25lIiBzdHlsZT0ic3Ryb2tlOiMwMDAwMDA7c3Ryb2tlLXdpZHRoOjE7Ii8+PHBvbHlnb24gZmlsbD0iI0ZGRkZGRiIgcG9pbnRzPSI5MzMuNCwxMTIuMjcsOTMxLjU4MzUsOTkuMzk3NSw5NDEuMjYxMiwxMDEuOTE2Miw5MzMuNCwxMTIuMjciIHN0eWxlPSJzdHJva2U6IzAwMDAwMDtzdHJva2Utd2lkdGg6MTsiLz48L2c+PC9zdmc+"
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