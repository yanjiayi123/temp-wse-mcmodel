package org.wse.modelcopilot.user.actions

import com.mongodb.client.model.Filters
import org.bson.types.ObjectId
import org.wse.modelcopilot.user.tables.Project
import com.mongodb.client.MongoCollection
import java.time.Instant
import com.mongodb.client.model.Updates
import com.mongodb.client.model.UpdateOptions
import org.wse.modelcopilot.user.tables.ProjectNode
import org.wse.modelcopilot.user.tables.Diagram

class ProjectDao(
    private val collection: MongoCollection<Project>
) {
    /**
     * 添加新项目
     * @param project 要添加的项目对象
     * @return 包含生成id的项目对象
     */
    fun addProject(project: Project): Result<Project> = try {
        val inserted = project.copy(id = null, createdAt = Instant.now(), updatedAt = Instant.now())
        val id = collection.insertOne(inserted).insertedId?.asObjectId()?.value
        Result.success(inserted.copy(id = id))
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 根据ID获取项目
     * @param id 项目ID
     * @return 项目对象或null
     */
    fun getProjectById(id: String): Result<Project?> = try {
        val project = collection.find(Filters.eq("_id", ObjectId(id))).first()
        // 处理缺失字段的兼容性
        project?.let { handleMissingFields(it) }
        Result.success(project)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * 处理项目数据中缺失的字段，确保向后兼容
     * @param project 项目对象
     * @return 处理后的项目对象
     */
    private fun handleMissingFields(project: Project): Project {
        val updatedDiagrams = project.diagrams.map { diagram ->
            // 如果viewType为null，设置为默认值
            if (diagram.viewType == null) {
                diagram.copy(viewType = "")
            } else {
                diagram
            }
        }.toMutableList()
        
        return project.copy(diagrams = updatedDiagrams)
    }

    /**
     * 更新项目信息
     * @param project 要更新的项目对象（必须包含有效id）
     * @return 受影响的行数
     */
    fun updateProject(project: Project): Result<Long> = try {
        require(project.id != null) { "Project ID cannot be null for update" }
        val updated = project.copy(updatedAt = Instant.now())
        val result = collection.replaceOne(Filters.eq("_id", project.id), updated)
        Result.success(result.modifiedCount)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 根据ID删除项目
     * @param id 要删除的项目ID
     * @return 受影响的行数
     */
    fun deleteProject(id: String): Result<Long> = try {
        val result = collection.deleteOne(Filters.eq("_id", ObjectId(id)))
        Result.success(result.deletedCount)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 根据用户ID获取所有项目
     * @param userId 用户ID
     * @return 项目列表（可能为空）
     */
    fun getProjectsByUser(userId: String): Result<List<Project>> = try {
        val projects = collection.find(Filters.eq("userId", userId)).toList()
        // 处理缺失字段的兼容性
        val processedProjects = projects.map { handleMissingFields(it) }
        Result.success(processedProjects)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 添加文件到项目
     * @param projectId 项目ID
     * @param file 要添加的文件节点
     */
    fun addFileToProject(projectId: String, file: ProjectNode): Result<Long> = try {
        val result = collection.updateOne(
            Filters.eq("_id", ObjectId(projectId)),
            Updates.combine(
                Updates.push("files", file.copy()),
                Updates.set("updatedAt", Instant.now())
            )
        )
        Result.success(result.modifiedCount)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 更新项目中的文件
     * @param projectId 项目ID
     * @param fileId 文件ID
     * @param update 要更新的字段
     */
    fun updateFileInProject(projectId: String, fileId: String, update: ProjectNode): Result<Long> = try {
        val updates = listOfNotNull(
            update.type.let { Updates.set("files.\$[elem].type", it) },
            Updates.set("files.\$[elem].parents", update.parents),
            Updates.set("files.\$[elem].children", update.children),
            Updates.set("files.\$[elem].filePath", update.filePath),
            Updates.set("files.\$[elem].content", update.content),
            Updates.set("files.\$[elem].language", update.language),
            Updates.set("files.\$[elem].version", update.version),
            Updates.set("files.\$[elem].extensions", update.extensions)
        ).toMutableList()
        
        updates.add(Updates.set("updatedAt", Instant.now()))
        
        val result = collection.updateOne(
            Filters.and(
                Filters.eq("_id", ObjectId(projectId)),
                Filters.eq("files._id", fileId)
            ),
            Updates.combine(updates),
            UpdateOptions().arrayFilters(
                listOf(Filters.eq("elem._id", fileId))
            )
        )
        Result.success(result.modifiedCount)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 从项目中删除文件
     * @param projectId 项目ID
     * @param fileId 要删除的文件ID
     */
    fun deleteFileFromProject(projectId: String, fileId: String): Result<Long> = try {
        val result = collection.updateOne(
            Filters.eq("_id", ObjectId(projectId)),
            Updates.combine(
                Updates.pull("files", Filters.eq("_id", fileId)),
                Updates.set("updatedAt", Instant.now())
            )
        )
        Result.success(result.modifiedCount)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 添加图片到项目
     * @param projectId 项目ID
     * @param diagram 要添加的图片对象
     */
    fun addDiagramToProject(projectId: String, diagram: Diagram): Result<Long> = try {
        val result = collection.updateOne(
            Filters.eq("_id", ObjectId(projectId)),
            Updates.combine(
                Updates.push("diagrams", diagram.copy()),
                Updates.set("updatedAt", Instant.now())
            )
        )
        Result.success(result.modifiedCount)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 从项目中删除图片
     * @param projectId 项目ID
     * @param diagramId 要删除的图片ID
     */
    fun deleteDiagramFromProject(projectId: String, diagramId: String): Result<Long> = try {
        val result = collection.updateOne(
            Filters.eq("_id", ObjectId(projectId)),
            Updates.combine(
                Updates.pull("diagrams", Filters.eq("_id", diagramId)),
                Updates.set("updatedAt", Instant.now())
            )
        )
        Result.success(result.modifiedCount)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 重命名项目
     * @param projectId 项目ID
     * @param newName 新的项目名称
     * @return 受影响的行数
     */
    fun renameProject(projectId: String, newName: String): Result<Long> = try {
        val result = collection.updateOne(
            Filters.eq("_id", ObjectId(projectId)),
            Updates.combine(
                Updates.set("name", newName),
                Updates.set("updatedAt", Instant.now())
            )
        )
        Result.success(result.modifiedCount)
    } catch (e: Exception) {
        Result.failure(e)
    }
} 