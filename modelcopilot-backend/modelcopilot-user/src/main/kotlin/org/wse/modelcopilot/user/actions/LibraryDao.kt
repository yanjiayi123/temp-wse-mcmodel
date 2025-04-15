package org.wse.modelcopilot.user.actions

import com.mongodb.client.model.Filters
import org.bson.types.ObjectId
import org.wse.modelcopilot.user.tables.Library
import com.mongodb.client.MongoCollection

class LibraryDao(
    private val collection: MongoCollection<Library>
) {
    /**
     * 添加库文件
     * @param library 要添加的库文件对象
     * @return 包含生成id的库文件对象
     */
    fun addLibrary(library: Library): Result<Library> = try {
        val inserted = library.copy(id = null)
        collection.insertOne(inserted)
        Result.success(inserted.copy(id = inserted.id ?: ObjectId()))
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 根据ID删除库文件
     * @param id 要删除的库文件ID
     * @return 受影响的行数
     */
    fun deleteLibrary(id: String): Result<Long> = try {
        val result = collection.deleteOne(Filters.eq("_id", ObjectId(id)))
        Result.success(result.deletedCount)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 更新库文件
     * @param library 要更新的库文件对象（必须包含有效id）
     * @return 受影响的行数
     */
    fun updateLibrary(library: Library): Result<Long> = try {
        require(library.id != null) { "Library ID cannot be null for update" }
        val result = collection.replaceOne(Filters.eq("_id", library.id), library)
        Result.success(result.modifiedCount)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 根据用户ID获取所有库文件
     * @param userId 用户ID
     * @return 库文件列表（可能为空）
     */
    fun getLibrariesByUser(userId: String): Result<List<Library>> = try {
        Result.success(collection.find(Filters.eq("userId", userId)).toList())
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 根据ID获取库文件
     * @param id 库文件ID
     * @return 库文件对象或null
     */
    fun getLibraryById(id: String): Result<Library?> = try {
        Result.success(collection.find(Filters.eq("_id", ObjectId(id))).first())
    } catch (e: Exception) {
        Result.failure(e)
    }
} 