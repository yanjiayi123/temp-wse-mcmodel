package org.wse.modelcopilot.user.actions

import com.mongodb.client.model.Filters
import org.bson.types.ObjectId
import org.wse.modelcopilot.user.tables.User
import com.mongodb.client.MongoCollection

/**
 * 用户数据访问对象（DAO）
 * 提供对用户表的CRUD操作
 */
class UserDao(
    private val collection: MongoCollection<User>
) {
    /**
     * 添加新用户
     * @param user 要添加的用户对象
     * @return 包含生成id的用户对象或异常
     */
    fun addUser(user: User): Result<User> = try {
        // 消除id以使mongdb自动生成id
        val inserted = user.copy(id = null)
        collection.insertOne(inserted)
        Result.success(inserted.copy(id = inserted.id ?: ObjectId()))
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 根据ID查询用户
     * @param id 要查询的用户ID
     * @return 用户对象或null（当不存在时）
     */
    fun getUserById(id: String): Result<User?> = try {
        Result.success(collection.find(Filters.eq("_id", id)).first())
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 更新用户信息
     * @param user 要更新的用户对象（必须包含有效id）
     * @return 受影响的行数
     */
    fun updateUser(user: User): Result<Long> = try {
        val result = collection.replaceOne(Filters.eq("_id", user.id), user)
        Result.success(result.modifiedCount)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 删除指定用户
     * @param id 要删除的用户ID
     * @return 受影响的行数
     */
    fun deleteUser(id: String): Result<Long> = try {
        val result = collection.deleteOne(Filters.eq("_id", id))
        Result.success(result.deletedCount)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
