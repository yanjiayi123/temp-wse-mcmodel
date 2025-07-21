package org.wse.modelcopilot.controller.text2modelparser

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.wse.modelcopilot.controller.ModelCopilotApp
import org.wse.modelcopilot.controller.text2modelparser.dto.*
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeFile
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLFile
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.Instance2Diagram
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2File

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
        //println("视图类型：" + textModelsDto.viewType)
        val answer = TreeDto().apply {
            root = SysMLV2ModelDto("ProjectRoot", "root", 0, 0, "Namespace")
        }
        val codeFileList = textModelsDto.files.map {
            when(it.language){
                "sysmlv2" -> SysMLV2File(it.content!!, it.path!!)
                "kerml" -> KerMLFile(it.content!!,it.path!!)
                else -> {
                    answer.message = "language must be sysml or kerml."
                    return ResponseEntity.ok(answer)
                }
            }
        }.toMutableList()
        answer.message = ""
        // 循环每轮解析一个主文件
        val parser = ModelCodeParser()
        try {
            parser.resolveProject(codeFileList, ModelCopilotApp.libraryScope )
        } catch (error: Exception) {
            answer.message = error.message
            return ResponseEntity.ok(answer)
        }
        codeFileList.forEach { codeFile ->
            val rootElement = codeFile.rootDecl!!.element
            val result = TreeDto()
            try {
                // 构造树状结构
                val currentRoot = SysMLV2ModelDto(codeFile.name, "root", 0, 0, "Namespace")
                ControllerUtil.constructJsonTree(codeFile.rootDecl!!, currentRoot)
                result.root = currentRoot
                // 画图
                if (rootElement != null){
                    val imageMessages = Instance2Diagram.transFromInstance(rootElement,codeFile.name)
                    for (imageMessage in imageMessages){
                        val imageDto = ImageDto()
                        imageDto.imageFilePath = imageMessage.imageFilePath
                        imageDto.imageData = imageMessage.imageData
                        imageDto.imageStruPath = imageMessage.imageStruPath
                        result.images.add(imageDto)
                    }
                }
            } catch (error:Exception){
                result.message = error.message
            }
            answer.root.children.addAll(result.root.children ?: emptyList())
            answer.images.addAll(result.images)
            if (result.message != null) {
                answer.message += result.message
            }
        }

        return ResponseEntity.ok(answer)
    }
    /**
     * 编译单个文件的接口
     * @param textModelsDto 包含目标文件与其他文件的请求体
     * @return 返回文件的模型数据、报错信息的响应实体
     */
    @PostMapping(path = ["/compile/file"])
    fun fetchFileModels(@RequestBody textModelsDto: TextModelsDto): ResponseEntity<TreeDto>{
        // 读取文件列表
        val codeFileList = mutableListOf<ModelCodeFile>()
        textModelsDto.files.forEach {
            when(it.language){
                "sysmlv2" ->codeFileList.add(SysMLV2File(it.content!!, it.path!!))
                "kerml" ->codeFileList.add(KerMLFile(it.content!!,it.path!!))
            }
        }
        val result = TreeDto() // 返回结果
        try {
            // 解析
            val parser = ModelCodeParser()
            val rootElement = parser.resolveSingleFile(codeFileList[0], codeFileList.drop(1), ModelCopilotApp.libraryScope)
            /*if (parser.warningList.isNotEmpty()) {
                if (result.message == null) result.message = ""
                result.message += parser.warningList.joinToString("\n")
            }*/
            // 构造树状结构
            val rootModelDto = SysMLV2ModelDto(codeFileList[0].name, "root", 0, 0, "Namespace")
            ControllerUtil.constructJsonTree(codeFileList[0].rootDecl!!, rootModelDto)
            result.root = rootModelDto
            // 画图
            if (rootElement != null){
                val imageMessages = Instance2Diagram.transFromInstance(rootElement,codeFileList[0].name)
                for (imageMessage in imageMessages){
                    val imageDto = ImageDto()
                    imageDto.imageData = imageMessage.imageData
                    imageDto.imageFilePath = imageMessage.imageFilePath
                    imageDto.imageStruPath = imageMessage.imageStruPath
                    result.images.add(imageDto)
                }
            }

        } catch (error: Exception) {
            if (result.message == null) result.message = ""
            result.message += error.message
        }
        return ResponseEntity.ok(result)
    }
    /**
     * 可视化单个文件的接口(与文件解析接口共同使用)
     * @param textModelsDto 包含目标文件与其他文件的请求体
     * @return 返回生成的图像数据、报错信息的响应实体
     */
    @PostMapping(path = ["/visualize/file"])
    fun fetchFileImage(@RequestBody textModelsDto: TextModelsDto): ResponseEntity<TreeDto> = fetchFileModels(textModelsDto)

    /**
     * 部分可视化的接口
     * @param textModelsDto 包含绘图相关参数的请求体
     * @return 返回生成的图像数据、报错信息的响应实体
     */
    @PostMapping(path = ["/visualize/partial"])
    fun fetchPartialImage(@RequestBody textModelsDto: TextModelsDto): ResponseEntity<TreeDto> {
        // 先对文件解析 逻辑同文件解析接口
        val codeFileList = mutableListOf<ModelCodeFile>()
        textModelsDto.files.forEach {
            when(it.language){
                "sysmlv2" ->codeFileList.add(SysMLV2File(it.content!!, it.path!!))
                "kerml" ->codeFileList.add(KerMLFile(it.content!!,it.path!!))
            }
        }
        val parser = ModelCodeParser()
        parser.resolveSingleFile(codeFileList[0], codeFileList.drop(1), ModelCopilotApp.libraryScope)
        val targetDecl = ControllerUtil.findInJsonTree(codeFileList[0].rootDecl!!, textModelsDto.struPath)
        val result = TreeDto() // 返回结果
        if (targetDecl == null) { // 找不到
            result.message = "This path cannot be found."
        } else {
            val imageMessages = Instance2Diagram.transFromInstance(targetDecl.element,codeFileList[0].name)
            for (imageMessage in imageMessages){
                val imageDto = ImageDto()
                imageDto.imageData = imageMessage.imageData
                imageDto.imageFilePath = imageMessage.imageFilePath
                imageDto.imageStruPath = imageMessage.imageStruPath
                result.images.add(imageDto)
            }
        }
        return ResponseEntity.ok(result)
    }

    /**
     * 获取库函数的接口
     * @param language 库函数对应的编程语言
     * @return 返回库函数
     */
    @GetMapping("/library")
    fun getLibrary(@RequestParam("language") language: String): ResponseEntity<LibraryDto> {
        // 返回库函数json结构
        val root = LibraryDto("") // 根节点不命名
        ControllerUtil.constructLibraryJsonTree(ModelCopilotApp.libraryScope, root)
        return ResponseEntity.ok(root)
    }
}