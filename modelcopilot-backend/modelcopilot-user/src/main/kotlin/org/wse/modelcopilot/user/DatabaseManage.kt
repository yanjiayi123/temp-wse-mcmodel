package org.wse.modelcopilot.user

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.DatabaseConfig
import org.jetbrains.exposed.sql.transactions.TransactionManager
import org.jetbrains.exposed.sql.vendors.MysqlDialect
import java.sql.Connection
import com.typesafe.config.ConfigFactory

/**
 * 数据库连接工厂对象
 * 负责初始化数据库连接池和配置事务管理
 */
object DatabaseManage {
    /**
     * 初始化数据库连接
     * 从application.conf加载配置并创建Hikari连接池
     */
    fun init() {
        // 加载配置文件
        val config = ConfigFactory.load()
        // 解析数据库连接配置
        val url = config.getString("database.url")
        val driver = config.getString("database.driver")
        val user = config.getString("database.user")
        val password = config.getString("database.password")
        
        // 配置Hikari连接池
        val hikariConfig = HikariConfig().apply {
            jdbcUrl = url
            driverClassName = driver
            username = user
            this.password = password
            maximumPoolSize = config.getInt("database.hikari.maximumPoolSize")
            idleTimeout = config.getLong("database.hikari.idleTimeout")
        }
        
        // 创建数据源并连接数据库（通过 databaseConfig 配置方言）
        Database.connect(
            datasource = HikariDataSource(hikariConfig),
            databaseConfig = DatabaseConfig {
                explicitDialect = MysqlDialect()
            }
        )
        // 设置默认事务隔离级别为可重复读
        TransactionManager.manager.defaultIsolationLevel = Connection.TRANSACTION_REPEATABLE_READ
    }
}
