package org.wse.modelcopilot.user.actions

import com.mongodb.client.model.Filters
import org.bson.types.ObjectId
import org.wse.modelcopilot.user.tables.Project
import com.mongodb.client.MongoCollection
import java.time.Instant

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
        collection.insertOne(inserted)
        Result.success(inserted.copy(id = inserted.id ?: ObjectId()))
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 根据ID获取项目
     * @param id 项目ID
     * @return 项目对象或null
     */
    fun getProjectById(id: String): Result<Project?> = try {
        Result.success(collection.find(Filters.eq("_id", ObjectId(id))).first())
    } catch (e: Exception) {
        Result.failure(e)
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
        Result.success(collection.find(Filters.eq("userId", userId)).toList())
    } catch (e: Exception) {
        Result.failure(e)
    }
} 