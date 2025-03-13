package org.wse.modelcopilot.user

import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.time.LocalDateTime

/**
 * 用户数据访问对象（DAO）
 * 提供对用户表的CRUD操作
 * 仅做示范
 */
class UserDao {
    /**
     * 添加新用户
     * @param user 要添加的用户对象（id会被忽略）
     * @return 包含生成id的用户对象或异常
     */
    fun addUser(user: User): Result<User> = transaction {
        return@transaction try {
            val entityId = UserTable.insertAndGetId {
                it[username] = user.username
                it[password] = user.password
                it[email] = user.email
            }
            
            Result.success(
                user.copy(
                    id = entityId,
                    createdAt = LocalDateTime.now()
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 根据ID查询用户
     * @param id 要查询的用户ID
     * @return 用户对象或null（当不存在时）
     */
    fun getUserById(id: Long): Result<User?> = transaction {
        return@transaction try {
            Result.success(
                UserTable.select { UserTable.id eq id }
                    .map { row ->
                        User(
                            id = row[UserTable.id],
                            username = row[UserTable.username],
                            password = row[UserTable.password],
                            email = row[UserTable.email],
                            createdAt = row[UserTable.createdAt]
                        )
                    }.firstOrNull()
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 更新用户信息
     * @param user 要更新的用户对象（必须包含有效id）
     * @return 受影响的行数
     */
    fun updateUser(user: User): Result<Int> = transaction {
        return@transaction try {
            val count = UserTable.update({ UserTable.id eq user.id }) {
                it[username] = user.username
                it[password] = user.password
                it[email] = user.email
            }
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 删除指定用户
     * @param id 要删除的用户ID
     * @return 受影响的行数
     */
    fun deleteUser(id: Long): Result<Int> = transaction {
        return@transaction try {
            val count = UserTable.deleteWhere { UserTable.id eq id }
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
