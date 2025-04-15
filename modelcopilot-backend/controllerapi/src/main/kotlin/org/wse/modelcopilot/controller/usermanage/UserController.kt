package org.wse.modelcopilot.controller.usermanage

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.wse.modelcopilot.controller.usermanage.dto.*

@RestController
@RequestMapping(path = ["/api/user"])
class UserController {
    /**
     * 用户登录接口
     * @param loginDto 包含用户登录信息的请求体
     * @return 返回对应用户的基本信息
     */
    @PostMapping(path = ["/account/login"])
    fun userLogin(@RequestBody loginDto: LoginDto): ResponseEntity<UserDto> {
        val answer = UserDto().apply {}
        return ResponseEntity.ok(answer)
    }

    /**
     * 用户注册接口
     * @param signupDto 包含用户注册信息的请求体
     * @return 返回报错信息
     */
    @PostMapping(path = ["/account/signup"])
    fun userSignup(@RequestBody signupDto: SignupDto): ResponseEntity<Message> {
        val answer = Message().apply {}
        return ResponseEntity.ok(answer)
    }

    /**
     * 密码重置接口
     * @param retrievalDto 包含用户重置密码的请求体
     * @return 返回报错信息
     */
    @PutMapping(path = ["/account/retrieval"])
    fun userRetrieval(@RequestBody retrievalDto: RetrievalDto): ResponseEntity<Message> {
        val answer = Message().apply {}
        return ResponseEntity.ok(answer)
    }

    /**
     * 用户信息修改接口
     * @param token 用户标识符
     * @param userDto 包含用户信息修改的请求体
     * @return 返回报错信息
     */
    @PutMapping(path = ["/account/retrieval"])
    fun userModify(@RequestHeader("Authorization") token: String,
                   @RequestBody userDto: UserDto): ResponseEntity<Message> {
        val answer = Message().apply {}
        return ResponseEntity.ok(answer)
    }

    /**
     * 项目上传存储接口
     * @param token 用户标识符
     * @param projectDto 包含项目信息的请求体
     * @return 返回报错信息
     */
    @PostMapping(path = ["/project/save"])
    fun projectSave(@RequestHeader("Authorization") token: String,
                   @RequestBody projectDto: ProjectDto): ResponseEntity<Message> {
        val answer = Message().apply {}
        return ResponseEntity.ok(answer)
    }

    /**
     * 项目删除接口
     * @param token 用户标识符
     * @param projectId 项目id
     * @return 返回报错信息
     */
    @DeleteMapping(path = ["/project/delete"])
    fun projectDelete(@RequestHeader("Authorization") token: String,
                    @RequestBody projectId: String): ResponseEntity<Message> {
        val answer = Message().apply {}
        return ResponseEntity.ok(answer)
    }

    /**
     * 项目列表接口
     * @param token 用户标识符
     * @return 返回用户项目列表
     */
    @GetMapping(path = ["/project/list"])
    fun projectList(@RequestHeader("Authorization") token: String): ResponseEntity<ProjectListDto> {
        val answer = ProjectListDto().apply {}
        return ResponseEntity.ok(answer)
    }

    /**
     * 项目获取接口
     * @param token 用户标识符
     * @param projectId 项目id
     * @return 返回指定项目信息
     */
    @GetMapping(path = ["/project/get"])
    fun projectGet(@RequestHeader("Authorization") token: String,
                   @RequestParam("projectId") projectId: String): ResponseEntity<ProjectDto> {
        val answer = ProjectDto().apply {}
        return ResponseEntity.ok(answer)
    }

    /**
     * 项目文件变更接口
     * @param token 用户标识符
     * @param projectFileDto 包含项目文件变更信息的请求体
     * @return 返回报错信息
     */
    @PostMapping(path = ["/project/file"])
    fun projectFile(@RequestHeader("Authorization") token: String,
                    @RequestBody projectFileDto: ProjectFileDto): ResponseEntity<Message> {
        val answer = Message().apply {}
        return ResponseEntity.ok(answer)
    }

    /**
     * 项目图片变更接口
     * @param token 用户标识符
     * @param diagramDto 包含项目图片变更信息的请求体
     * @return 返回报错信息
     */
    @PostMapping(path = ["/project/diagram"])
    fun projectDiagram(@RequestHeader("Authorization") token: String,
                    @RequestBody diagramDto: DiagramDto): ResponseEntity<Message> {
        val answer = Message().apply {}
        return ResponseEntity.ok(answer)
    }

    /**
     * 自定义库文件变更接口
     * @param token 用户标识符
     * @param libraryFileDto 包含库文件变更信息的请求体
     * @return 返回报错信息
     */
    @PostMapping(path = ["/library/file"])
    fun libraryFileDiagram(@RequestHeader("Authorization") token: String,
                       @RequestBody libraryFileDto: LibraryFileDto): ResponseEntity<Message> {
        val answer = Message().apply {}
        return ResponseEntity.ok(answer)
    }

    /**
     * 自定义库文件获取接口
     * @param token 用户标识符
     * @param libraryId 库文件id
     * @return 返回指定库文件信息
     */
    @GetMapping(path = ["/library/get"])
    fun libraryGet(@RequestHeader("Authorization") token: String,
                   @RequestParam("libraryId") libraryId: String): ResponseEntity<LibraryFileDto> {
        val answer = LibraryFileDto().apply {}
        return ResponseEntity.ok(answer)
    }

    /**
     * 自定义库文件列表接口
     * @param token 用户标识符
     * @return 返回用户项目列表
     */
    @GetMapping(path = ["/library/list"])
    fun libraryList(@RequestHeader("Authorization") token: String): ResponseEntity<LibraryListDto> {
        val answer = LibraryListDto().apply {}
        return ResponseEntity.ok(answer)
    }
}