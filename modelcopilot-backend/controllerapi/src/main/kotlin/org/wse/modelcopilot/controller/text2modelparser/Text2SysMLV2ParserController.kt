package org.wse.modelcopilot.controller.text2modelparser

import com.ibm.icu.text.Normalizer2.Mode
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.wse.modelcopilot.controller.ModelCopilotApp
import org.wse.modelcopilot.controller.text2modelparser.dto.*
import org.wse.modelcopilot.util.text2modelparser.base.CodeFile
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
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
        TODO()
    }
    /**
     * 编译单个文件的接口
     * @param textModelsDto 包含目标文件与其他文件的请求体
     * @return 返回文件的模型数据、报错信息的响应实体
     */
    @PostMapping(path = ["/compile/file"])
    fun fetchFileModels(@RequestBody textModelsDto: TextModelsDto): ResponseEntity<TreeDto>{
        // 读取文件列表
        val codeFileList = mutableListOf<SysMLV2File>()
        textModelsDto.files.forEach { textModelDto ->
            codeFileList.add(SysMLV2File(textModelDto.content!!, textModelDto.path!!))
        }
        val result = TreeDto() // 返回结果
        try {
            // 解析
            val parser = SysMLV2CodeParser()
            val rootElement = parser.loadProject(codeFileList[0], codeFileList.drop(1), ModelCopilotApp.libraryScope)
            // 构造树状结构
            val rootModelDto = SysMLV2ModelDto(codeFileList[0].name, "root", "Namespace")
            ControllerUtil.constructJsonTree(codeFileList[0].rootDecl!!, rootModelDto)
            result.root = rootModelDto
            // 画图
            //TODO result.images
        } catch (error: Exception) {
            result.message = error.message
        }
        return ResponseEntity.ok(result)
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

    @GetMapping(path = ["/test/{x}"])
    fun test(@PathVariable("x") x: String): ResponseEntity<String> {
        return ResponseEntity.ok("Welcome ModelCopilot $x")
    }
}