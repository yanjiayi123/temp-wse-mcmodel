package org.wse.modelcopilot.controller.usermanage

import org.bson.types.ObjectId
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import org.wse.modelcopilot.controller.usermanage.dto.*
import org.wse.modelcopilot.user.MongoManager
import org.wse.modelcopilot.user.actions.*
import org.wse.modelcopilot.user.tables.*
import java.time.Instant
import org.springframework.web.bind.annotation.GetMapping
import org.wse.modelcopilot.user.actions.FeedbackDao
import org.wse.modelcopilot.user.tables.Feedback
import java.util.Base64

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
        val answer = UserDto()
        val user = UserDao(MongoManager.getCollection<User>("User"))
            .getUserLogin(loginDto.name, loginDto.pwd)
        user.fold(
            onSuccess = { foundUser ->
                foundUser?.let {
                    answer.id = it.id.toString()
                    answer.email = it.email
                    answer.level = it.level
                    answer.preferences = it.preferences
                } ?: run {
                    answer.message = "Wrong username or password."
                }
            },
            onFailure = { e ->
                answer.message = "Login failed: ${e.message}"
            }
        )
        return ResponseEntity.ok(answer)
    }

    /**
     * 用户注册接口
     * @param signupDto 包含用户注册信息的请求体
     * @return 返回报错信息
     */
    @PostMapping(path = ["/account/signup"])
    fun userSignup(@RequestBody signupDto: SignupDto): ResponseEntity<Message> {
        val answer = Message()
        val userDao = UserDao(MongoManager.getCollection<User>("User"))
        // 检查用户名是否已存在
        userDao.getUserByName(signupDto.name).fold(
            onSuccess = { existingUser ->
                if (existingUser != null) {
                    answer.message = "Username already exists."
                } else {
                    // 创建新用户
                    val newUser = User(
                        name = signupDto.name,
                        pwd = signupDto.pwd,
                        email = signupDto.email
                    )
                    userDao.addUser(newUser).fold(
                        onSuccess = {},
                        onFailure = { e ->
                            answer.message = "Signup failed: ${e.message}"
                        }
                    )
                }
            },
            onFailure = { e ->
                answer.message = "Error checking username: ${e.message}"
            }
        )
        return ResponseEntity.ok(answer)
    }

    /**
     * 密码重置接口
     * @param retrievalDto 包含用户重置密码的请求体
     * @return 返回报错信息
     */
    @PutMapping(path = ["/account/retrieval"])
    fun userRetrieval(@RequestBody retrievalDto: RetrievalDto): ResponseEntity<Message> {
        val answer = Message()
        val userDao = UserDao(MongoManager.getCollection<User>("User"))
        // 先验证用户名和邮箱是否匹配
        userDao.getUserByEmail(retrievalDto.name, retrievalDto.email).fold(
            onSuccess = { existingUser ->
                if (existingUser == null) {
                    answer.message = "User not found with matching name and email."
                } else {
                    // 更新密码
                    val updatedUser = existingUser.copy(pwd = retrievalDto.pwd)
                    userDao.updateUser(updatedUser).fold(
                        onSuccess = {},
                        onFailure = { e ->
                            answer.message = "Password update failed: ${e.message}"
                        }
                    )
                }
            },
            onFailure = { e ->
                answer.message = "Verification failed: ${e.message}"
            }
        )
        return ResponseEntity.ok(answer)
    }

    /*/**
     * 用户信息修改接口
     * @param token 用户标识符
     * @param userDto 包含用户信息修改的请求体
     * @return 返回报错信息
     */
    @PutMapping(path = ["/account/modify"])
    fun userModify(@RequestHeader("Authorization") token: String,
                   @RequestBody userDto: UserDto): ResponseEntity<Message> {
        val answer = Message().apply {}
        // TODO: 未来可能加入的用户个性化信息系统
        return ResponseEntity.ok(answer)
    }*/

    /**
     * 用户反馈接口
     * @param token 用户token
     * @param email 用户邮箱
     * @param text 反馈文本
     * @param image 反馈图片（可选，最大10MB，存入GridFS）
     */
    @PostMapping(path = ["/feedback/submit"])
    fun feedback(
        @RequestHeader("Authorization") token: String,
        @RequestParam("email") email: String,
        @RequestParam("text") text: String,
        @RequestParam("image", required = false) image: MultipartFile?
    ): ResponseEntity<Message> {
        val answer = Message()
        try {
            val userId = ObjectId(token)
            val userDao = UserDao(MongoManager.getCollection<User>("User"))
            val user = userDao.getUserById(userId.toString()).getOrNull()
            if (user == null) {
                answer.message = "User not found."
                return ResponseEntity.ok(answer)
            }
            val imageBytes = image?.bytes // 存储为base64
            if (imageBytes != null && imageBytes.size > 10 * 1024 * 1024) {
                answer.message = "Image size exceeds 10MB."
                return ResponseEntity.ok(answer)
            }
            val feedback = Feedback(
                userId = userId.toString(),
                email = email,
                text = text,
                image = imageBytes
            )
            FeedbackDao(MongoManager.getCollection<Feedback>("Feedback")).addFeedback(feedback)
        } catch (e: Exception) {
            answer.message = e.message
        }
        return ResponseEntity.ok(answer)
    }

    /*/**
     * 获取所有用户反馈内容接口
     * 返回所有反馈的id、邮箱、用户id、图片（Base64字符串）等
     */
    @GetMapping("/feedback/all")
    fun getAllFeedback(): ResponseEntity<List<Map<String, Any?>>> {
        val feedbackDao = FeedbackDao(MongoManager.getCollection<Feedback>("Feedback"))
        val feedbackList = feedbackDao.getAll()
        val result = feedbackList.map { fb ->
            mapOf(
                "id" to (fb.id?.toHexString() ?: ""),
                "userId" to fb.userId,
                "email" to fb.email,
                "text" to fb.text,
                // 直接使用<img :src="'data:image/jpeg;base64,'+image" />显示图片
                "image" to (fb.image?.let { Base64.getEncoder().encodeToString(it) }),
                "createdAt" to fb.createdAt.time
            )
        }
        return ResponseEntity.ok(result)
    }*/

    /**
     * 项目上传存储接口
     * @param token 用户标识符
     * @param projectDto 包含项目信息的请求体
     * @return 返回报错信息
     */
    @PostMapping(path = ["/project/save"])
    fun projectSave(@RequestHeader("Authorization") token: String,
                   @RequestBody projectDto: ProjectDto): ResponseEntity<Message> {
        val answer = Message()
        try {
            val userId = ObjectId(token)
            val userDao = UserDao(MongoManager.getCollection<User>("User"))
            // 验证用户是否存在
            userDao.getUserById(userId.toString()).fold(
                onSuccess = { existingUser ->
                    if (existingUser == null) {
                        answer.message = "User not found."
                    } else {
                        // 转换DTO到数据库实体
                        val project = Project(
                            userId = userId.toString(),
                            name = projectDto.name,
                            files = projectDto.files.map { fileDto ->
                                ProjectNode(
                                    id = fileDto.fileId ?: ObjectId().toString(),
                                    type = fileDto.type ?: "file",
                                    parents = fileDto.parents,
                                    children = fileDto.children,
                                    filePath = fileDto.filePath ?: "",
                                    content = fileDto.content ?: "",
                                    language = fileDto.language ?: "",
                                    version = fileDto.version ?: "",
                                    extensions = fileDto.extensions
                                )
                            }.toMutableList(),
                        )
                        // 保存项目到数据库
                        ProjectDao(MongoManager.getCollection<Project>("Project")).addProject(project).fold(
                            onSuccess = {
                                answer.id = it.id.toString()
                            },
                            onFailure = { e ->
                                answer.message = "Save failed: ${e.message}"
                            }
                        )
                    }
                },
                onFailure = { e ->
                    answer.message = "User verification failed: ${e.message}"
                }
            )
        } catch (e: IllegalArgumentException) {
            answer.message = "Invalid user token format."
        }
        return ResponseEntity.ok(answer)
    }

    /**
     * 项目删除接口
     * @param token 用户标识符
     * @param projectId 项目id
     * @return 返回报错信息
     */
    @PostMapping(path = ["/project/delete"])
    fun projectDelete(@RequestHeader("Authorization") token: String,
                    @RequestBody request: Map<String, String>): ResponseEntity<Message> {
        val projectId = request["projectId"] ?: ""
        val answer = Message()
        try {
            val userId = ObjectId(token)
            val userDao = UserDao(MongoManager.getCollection<User>("User"))
            // 验证用户是否存在
            userDao.getUserById(userId.toString()).fold(
                onSuccess = { existingUser ->
                    if (existingUser == null) {
                        answer.message = "User not found."
                    } else {
                        // 验证项目归属并删除
                        ProjectDao(MongoManager.getCollection<Project>("Project")).getProjectById(projectId).fold(
                            onSuccess = { project ->
                                if (project?.userId == userId.toString()) {
                                    ProjectDao(MongoManager.getCollection("Project")).deleteProject(projectId).fold(
                                        onSuccess = { if (it <= 0) answer.message = "Target project does not exist." },
                                        onFailure = { e -> answer.message = "Delete error: ${e.message}" }
                                    )
                                } else answer.message = "Project does not belong to user."
                            },
                            onFailure = { e -> answer.message = "Project query failed: ${e.message}" }
                        )
                    }
                },
                onFailure = { e ->
                    answer.message = "User verification failed: ${e.message}"
                }
            )
        } catch (e: Error) {
            answer.message = e.message
        }
        return ResponseEntity.ok(answer)
    }

    /**
     * 项目重命名接口
     * @param token 用户标识符
     * @param request 包含项目ID和新名称的请求体
     * @return 返回报错信息
     */
    @PostMapping(path = ["/project/rename"])
    fun projectRename(@RequestHeader("Authorization") token: String,
                     @RequestBody request: Map<String, String>): ResponseEntity<Message> {
        val projectId = request["projectId"] ?: ""
        val newName = request["newName"] ?: ""
        val answer = Message()
        
        if (newName.trim().isEmpty()) {
            answer.message = "Project name cannot be empty."
            return ResponseEntity.ok(answer)
        }
        
        try {
            val userId = ObjectId(token)
            val userDao = UserDao(MongoManager.getCollection<User>("User"))
            // 验证用户是否存在
            userDao.getUserById(userId.toString()).fold(
                onSuccess = { existingUser ->
                    if (existingUser == null) {
                        answer.message = "User not found."
                    } else {
                        // 验证项目归属并重命名
                        ProjectDao(MongoManager.getCollection<Project>("Project")).getProjectById(projectId).fold(
                            onSuccess = { project ->
                                if (project?.userId == userId.toString()) {
                                    ProjectDao(MongoManager.getCollection("Project")).renameProject(projectId, newName.trim()).fold(
                                        onSuccess = { 
                                            if (it > 0) {
                                                answer.id = projectId
                                            } else {
                                                answer.message = "Target project does not exist."
                                            }
                                        },
                                        onFailure = { e -> 
                                            answer.message = "Rename error: ${e.message}" 
                                        }
                                    )
                                } else {
                                    answer.message = "Project does not belong to user."
                                }
                            },
                            onFailure = { e -> 
                                answer.message = "Project query failed: ${e.message}" 
                            }
                        )
                    }
                },
                onFailure = { e ->
                    answer.message = "User verification failed: ${e.message}"
                }
            )
        } catch (e: IllegalArgumentException) {
            answer.message = "Invalid user token format."
        }
        return ResponseEntity.ok(answer)
    }

    /**
     * 项目列表接口
     * @param token 用户标识符
     * @return 返回用户项目列表
     */
    @GetMapping(path = ["/project/list"])
    fun projectList(@RequestHeader("Authorization") token: String): ResponseEntity<ProjectListDto> {
        val answer = ProjectListDto()
        try {
            val userId = ObjectId(token)
            val userDao = UserDao(MongoManager.getCollection<User>("User"))
            userDao.getUserById(userId.toString()).fold(
                onSuccess = { user ->
                    if (user == null) {
                        answer.message = "User not found."
                    } else {
                        ProjectDao(MongoManager.getCollection<Project>("Project"))
                            .getProjectsByUser(userId.toString())
                            .fold(
                                onSuccess = { projects ->
                                    answer.projects = projects.map { project ->
                                        ProjectListItem(
                                            id = project.id.toString(),
                                            name = project.name,
                                            createdAt = project.createdAt.toEpochMilli()
                                        )
                                    }.toMutableList()
                                },
                                onFailure = { e ->
                                    answer.message = "Failed to get projects: ${e.message}"
                                }
                            )
                    }
                },
                onFailure = { e ->
                    answer.message = "User verification failed: ${e.message}"
                }
            )
        } catch (e: IllegalArgumentException) {
            answer.message = "Invalid user token format."
        }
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
        val answer = ProjectDto()
        try {
            val userId = ObjectId(token)
            val userDao = UserDao(MongoManager.getCollection<User>("User"))
            // 验证用户是否存在
            userDao.getUserById(userId.toString()).fold(
                onSuccess = { user ->
                    if (user == null) {
                        answer.message = "User not found."
                    } else {
                        // 获取并验证项目
                        ProjectDao(MongoManager.getCollection<Project>("Project")).getProjectById(projectId).fold(
                            onSuccess = { project ->
                                if (project?.userId == userId.toString()) {
                                    // 转换项目数据到DTO
                                    answer.id = project.id.toString()
                                    answer.name = project.name
                                    answer.createdAt = project.createdAt.toEpochMilli()
                                    answer.files = project.files.map { file ->
                                        ProjectFileDto(
                                            fileId = file.id,
                                            type = file.type,
                                            parents = file.parents,
                                            children = file.children,
                                            filePath = file.filePath,
                                            content = file.content,
                                            language = file.language,
                                            version = file.version,
                                            extensions = file.extensions
                                        )
                                    }.toMutableList()
                                    answer.diagrams = project.diagrams.map { diagram ->
                                        DiagramDto(
                                            diagramId = diagram.id,
                                            filePath = diagram.filePath,
                                            struPath = diagram.struPath,
                                            viewType = diagram.viewType,
                                            data = diagram.data,
                                            createdAt = diagram.createdAt.toEpochMilli()
                                        )
                                    }.toMutableList()
                                } else {
                                    answer.message = "Project does not belong to user."
                                }
                            },
                            onFailure = { e -> answer.message = "Project query failed: ${e.message}" }
                        )
                    }
                },
                onFailure = { e -> answer.message = "User verification failed: ${e.message}" }
            )
        } catch (e: Error) {
            answer.message = e.message
        }
        return ResponseEntity.ok(answer)
    }

    /**
     * 项目文件变更接口
     * @param token 用户标识符
     * @param projectFileDto 包含项目文件变更信息的请求体
     * @return 返回报错信息
     */
    @PutMapping(path = ["/project/file"])
    fun projectFileMod(@RequestHeader("Authorization") token: String,
                    @RequestBody projectFileDto: ProjectFileDto): ResponseEntity<Message> {
        val answer = Message()
        try {
            val userId = ObjectId(token)
            val projectId = projectFileDto.projectId ?: throw IllegalArgumentException("Missing projectId")
            val fileId = projectFileDto.fileId
            // 验证用户和项目归属
            val message = verifyProject(userId, projectId)
            if (message.isNotEmpty()) {
                answer.message = message
                return ResponseEntity.ok(answer)
            }
            handleModifyFile(projectId, fileId, projectFileDto, answer)
        } catch (e: IllegalArgumentException) {
            answer.message = "Invalid ID format: ${e.message}"
        }
        return ResponseEntity.ok(answer)
    }

    @PostMapping(path = ["/project/file"])
    fun projectFileAdd(@RequestHeader("Authorization") token: String,
                    @RequestBody projectFileDto: ProjectFileDto): ResponseEntity<Message> {
        val answer = Message()
        try {
            val userId = ObjectId(token)
            val projectId = projectFileDto.projectId ?: throw IllegalArgumentException("Missing projectId")
            val fileId = projectFileDto.fileId
            // 验证用户和项目归属
            val message = verifyProject(userId, projectId)
            if (message.isNotEmpty()) {
                answer.message = message
                return ResponseEntity.ok(answer)
            }
            handleAddFile(projectId, projectFileDto, answer)
        } catch (e: IllegalArgumentException) {
            answer.message = "Invalid ID format: ${e.message}"
        }
        return ResponseEntity.ok(answer)
    }

    @DeleteMapping(path = ["/project/file"])
    fun projectFileDel(@RequestHeader("Authorization") token: String,
                    @RequestBody projectFileDto: ProjectFileDto): ResponseEntity<Message> {
        val answer = Message()
        try {
            val userId = ObjectId(token)
            val projectId = projectFileDto.projectId ?: throw IllegalArgumentException("Missing projectId")
            val fileId = projectFileDto.fileId
            // 验证用户和项目归属
            val message = verifyProject(userId, projectId)
            if (message.isNotEmpty()) {
                answer.message = message
                return ResponseEntity.ok(answer)
            }
            handleDeleteFile(projectId, fileId, answer)
        } catch (e: IllegalArgumentException) {
            answer.message = "Invalid ID format: ${e.message}"
        }
        return ResponseEntity.ok(answer)
    }

    private fun verifyProject(userId: ObjectId, projectId: String): String {
        // 验证用户和项目归属
        var message = ""
        UserDao(MongoManager.getCollection<User>("User")).getUserById(userId.toString()).fold(
            onSuccess = user@{ user ->
                if (user == null) {
                    message = "User not found."
                    return@user
                }
                ProjectDao(MongoManager.getCollection<Project>("Project")).getProjectById(projectId).fold(
                    onSuccess = project@{ project ->
                        if (project?.userId != userId.toString()) {
                            message = "Project does not belong to user."
                            return@project
                        }
                    },
                    onFailure = { e -> message = "Project query failed: ${e.message}" }
                )
            },
            onFailure = { e -> message = "User verification failed: ${e.message}" }
        )
        return message
    }

    private fun handleAddFile(projectId: String, dto: ProjectFileDto, answer: Message) {
        val newNode = ProjectNode(
            id = dto.fileId?: ObjectId().toString(),
            type = dto.type ?: "file",
            parents = dto.parents,
            children = dto.children,
            filePath = dto.filePath ?: "",
            content = dto.content ?: "",
            language = dto.language ?: "",
            version = dto.version ?: "",
            extensions = dto.extensions
        )
        ProjectDao(MongoManager.getCollection("Project")).addFileToProject(projectId, newNode).fold(
            onSuccess = { modified ->
                if (modified > 0) answer.id = newNode.id
                else answer.message = "No changes made."
            },
            onFailure = { e -> answer.message = "ProjectFile add failed: ${e.message}" }
        )
    }

    private fun handleDeleteFile(projectId: String, fileId: String?, answer: Message) {
        if (fileId.isNullOrEmpty()) {
            answer.message = "File ID required for delete."
            return
        }
        ProjectDao(MongoManager.getCollection("Project")).deleteFileFromProject(projectId, fileId).fold(
            onSuccess = { modified ->
                if (modified > 0) answer.id = fileId
                else answer.message = "File not found."
            },
            onFailure = { e -> answer.message = "ProjectFile delete failed: ${e.message}" }
        )
    }

    private fun handleModifyFile(projectId: String, fileId: String?, dto: ProjectFileDto, answer: Message) {
        if (fileId.isNullOrEmpty()) {
            answer.message = "File ID required for modify."
            return
        }
        val updateNode = ProjectNode(
            id = fileId,
            type = dto.type ?: "file",
            parents = dto.parents,
            children = dto.children,
            filePath = dto.filePath ?: "",
            content = dto.content ?: "",
            language = dto.language ?: "",
            version = dto.version ?: "",
            extensions = dto.extensions
        )
        ProjectDao(MongoManager.getCollection("Project")).updateFileInProject(projectId, fileId, updateNode).fold(
            onSuccess = { modified ->
                if (modified > 0) answer.id = fileId
                else answer.message = "File not found."
            },
            onFailure = { e -> answer.message = "ProjectFile update failed: ${e.message}" }
        )
    }

    /**
     * 项目图片变更接口
     * @param token 用户标识符
     * @param diagramDto 包含项目图片变更信息的请求体
     * @return 返回报错信息
     */
    @PostMapping(path = ["/project/diagram"])
    fun projectDiagAdd(@RequestHeader("Authorization") token: String,
                    @RequestBody diagramDto: DiagramDto): ResponseEntity<Message> {
        val answer = Message()
        try {
            val userId = ObjectId(token)
            val projectId = diagramDto.projectId ?: throw IllegalArgumentException("Missing projectId")
            // 验证用户和项目归属
            val message = verifyProject(userId, projectId)
            if (message.isNotEmpty()) {
                answer.message = message
                return ResponseEntity.ok(answer)
            }
            handleAddDiagram(projectId, diagramDto, answer)
        } catch (e: IllegalArgumentException) {
            answer.message = "Invalid ID format: ${e.message}"
        }
        return ResponseEntity.ok(answer)
    }

    @DeleteMapping(path = ["/project/diagram"])
    fun projectDiagDel(@RequestHeader("Authorization") token: String,
                       @RequestBody diagramDto: DiagramDto): ResponseEntity<Message> {
        val answer = Message()
        try {
            val userId = ObjectId(token)
            val projectId = diagramDto.projectId ?: throw IllegalArgumentException("Missing projectId")
            // 验证用户和项目归属
            val message = verifyProject(userId, projectId)
            if (message.isNotEmpty()) {
                answer.message = message
                return ResponseEntity.ok(answer)
            }
            handleDeleteDiagram(projectId, diagramDto.diagramId, answer)
        } catch (e: IllegalArgumentException) {
            answer.message = "Invalid ID format: ${e.message}"
        }
        return ResponseEntity.ok(answer)
    }

    private fun handleAddDiagram(projectId: String, dto: DiagramDto, answer: Message) {
        val newDiagram = Diagram(
            id = dto.diagramId?: ObjectId().toString(),
            filePath = dto.filePath?:"",
            struPath = dto.struPath ?: "",
            viewType = dto.viewType ?: "",
            data = dto.data?:"",
            createdAt = dto.createdAt?.let { Instant.ofEpochMilli(it) } ?: Instant.now(),
        )

        ProjectDao(MongoManager.getCollection("Project")).addDiagramToProject(projectId, newDiagram).fold(
            onSuccess = { modified ->
                if (modified > 0) answer.id = newDiagram.id
                else answer.message = "未找到项目"
            },
            onFailure = { e -> answer.message = "图片添加失败: ${e.message}" }
        )
    }

    private fun handleDeleteDiagram(projectId: String, diagramId: String?, answer: Message) {
        if (diagramId.isNullOrEmpty()) {
            answer.message = "Diagram ID required for delete."
            return
        }
        ProjectDao(MongoManager.getCollection("Project")).deleteDiagramFromProject(projectId, diagramId).fold(
            onSuccess = { modified ->
                if (modified > 0) answer.id = diagramId
                else answer.message = "File not found."
            },
            onFailure = { e -> answer.message = "Diagram delete failed: ${e.message}" }
        )
    }

    /*/**
     * 自定义库文件变更接口
     * @param token 用户标识符
     * @param libraryFileDto 包含库文件变更信息的请求体
     * @return 返回报错信息
     */
    @PostMapping(path = ["/library/file"])
    fun libraryFile(@RequestHeader("Authorization") token: String,
                       @RequestBody libraryFileDto: LibraryFileDto): ResponseEntity<Message> {
        val answer = Message().apply {}
        // TODO: 后续可能实现自定义库文件
        return ResponseEntity.ok(answer)
    }*/

    /*/**
     * 自定义库文件获取接口
     * @param token 用户标识符
     * @param libraryId 库文件id
     * @return 返回指定库文件信息
     */
    @GetMapping(path = ["/library/get"])
    fun libraryGet(@RequestHeader("Authorization") token: String,
                   @RequestParam("libraryId") libraryId: String): ResponseEntity<LibraryFileDto> {
        val answer = LibraryFileDto().apply {}
        // TODO: 后续可能实现自定义库文件
        return ResponseEntity.ok(answer)
    }*/

    /*/**
     * 自定义库文件列表接口
     * @param token 用户标识符
     * @return 返回用户项目列表
     */
    @GetMapping(path = ["/library/list"])
    fun libraryList(@RequestHeader("Authorization") token: String): ResponseEntity<LibraryListDto> {
        val answer = LibraryListDto().apply {}
        // TODO: 后续可能实现自定义库文件
        return ResponseEntity.ok(answer)
    }*/
}