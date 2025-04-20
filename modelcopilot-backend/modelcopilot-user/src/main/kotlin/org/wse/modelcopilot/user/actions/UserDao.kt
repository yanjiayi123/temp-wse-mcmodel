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
        Result.success(collection.find(Filters.eq("_id", ObjectId(id))).first())
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 根据用户名和密码获取用户
     * @param name 用户名
     * @param pwd 密码
     * @return 用户对象或null（当凭证不匹配时）
     */
    fun getUserLogin(name: String, pwd: String): Result<User?> = try {
        val filter = Filters.and(
            Filters.eq("name", name),
            Filters.eq("pwd", pwd)
        )
        Result.success(collection.find(filter).first())
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 根据用户名和邮箱获取用户（密码未知时找回）
     * @param name 用户名
     * @param email 邮箱
     * @return 用户对象或null（当凭证不匹配时）
     */
    fun getUserByEmail(name: String, email: String): Result<User?> = try {
        val filter = Filters.and(
            Filters.eq("name", name),
            Filters.eq("email", email)
        )
        Result.success(collection.find(filter).first())
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * 更新用户信息
     * @param user 要更新的用户对象（必须包含有效id）
     * @return 受影响的行数
     */
    fun updateUser(user: User): Result<Long> = try {
        require(user.id != null) { "User ID cannot be null for update" }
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

    /**
     * 根据用户名获取用户
     * @param name 用户名
     * @return 用户对象或null（当不存在时）
     */
    fun getUserByName(name: String): Result<User?> = try {
        Result.success(collection.find(Filters.eq("name", name)).first())
    } catch (e: Exception) {
        Result.failure(e)
    }
}
