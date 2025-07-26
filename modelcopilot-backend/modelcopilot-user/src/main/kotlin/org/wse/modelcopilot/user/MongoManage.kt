package org.wse.modelcopilot.user

import com.mongodb.ConnectionString
import com.mongodb.MongoClientSettings
import com.mongodb.client.MongoClients
import com.typesafe.config.ConfigFactory
import com.mongodb.client.MongoDatabase
import com.mongodb.client.MongoCollection
import com.mongodb.client.model.IndexOptions
import com.mongodb.client.model.Indexes
import org.bson.Document
import org.bson.codecs.configuration.CodecRegistries.fromProviders
import org.bson.codecs.configuration.CodecRegistries.fromRegistries
import org.bson.codecs.pojo.PojoCodecProvider
import org.wse.modelcopilot.user.tables.*

/**
 * 负责初始化数据库连接池和配置事务管理
 */
object MongoManager {
    private const val USER_COLLECTION = "User"
    private const val PROJECT_COLLECTION = "Project"
    private const val LIBRARY_COLLECTION = "Library"
    private const val FEEDBACK_COLLECTION = "Feedback"
    
    lateinit var database: MongoDatabase

    // 编解码器注册
    val codecRegistry = fromRegistries(
        MongoClientSettings.getDefaultCodecRegistry(),
        fromProviders(
            // 添加Kotlin数据类支持
            PojoCodecProvider.builder()
                .automatic(true)
                .register("org.wse.modelcopilot.user.tables")
                // 显式注册嵌套类
                .register(
                    User::class.java,
                    UserPreferences::class.java,
                    ProgrammingLanguagePreference::class.java,
                    ExtensionPreference::class.java
                )
                .build(),
        )
    )

    /**
     * 初始化数据库连接
     * 从application.conf加载配置
     */
    fun init() {
        val config = ConfigFactory.load()
        val settings = MongoClientSettings.builder()
            .applyConnectionString(ConnectionString(config.getString("mongodb.uri")))
            .codecRegistry(codecRegistry) // 添加编解码器配置
            .build()
        
        val client = MongoClients.create(settings)
        database = client.getDatabase(config.getString("mongodb.database"))

        initCollection(USER_COLLECTION) {
            // 用户名索引不可重复
            it.createIndex(Indexes.ascending("name"), IndexOptions().unique(true))
        }

        initCollection(PROJECT_COLLECTION) {
            // (userId, name) 具有唯一性(此特性不使用)
            /*it.createIndex(Indexes.compoundIndex(
                Indexes.ascending("userId"),
                Indexes.ascending("name")
            ), IndexOptions().unique(true))*/
        }

        initCollection(LIBRARY_COLLECTION) {
            // (userId, name) 具有唯一性
            it.createIndex(Indexes.compoundIndex(
                Indexes.ascending("userId"),
                Indexes.ascending("name")
            ), IndexOptions().unique(true))
        }

        initCollection(FEEDBACK_COLLECTION) {}
        
        // 执行数据库迁移
        runDatabaseMigration()
    }
    
    /**
     * 执行数据库迁移
     */
    private fun runDatabaseMigration() {
        try {
            // 检查是否需要迁移
            if (MongoMigration.needsMigration()) {
                println("检测到数据库需要迁移，开始执行...")
                MongoMigration.runAllMigrations()
            } else {
                println("数据库结构已是最新，无需迁移")
            }
        } catch (e: Exception) {
            println("数据库迁移过程中发生错误: ${e.message}")
            // 不抛出异常，避免影响应用启动
        }
    }

    private fun initCollection(collectionName: String, indexConfig: (MongoCollection<Document>) -> Unit) {
        if (!database.listCollectionNames().into(mutableListOf()).any { it == collectionName }) {
            try {
                database.createCollection(collectionName)
                println("Created collection: $collectionName")
                
                val collection = database.getCollection(collectionName)
                indexConfig(collection)
                println("Created indexes for $collectionName")
            } catch (e: Exception) {
                System.err.println("Failed to initialize $collectionName: ${e.message}")
            }
        }
    }

    inline fun <reified T> getCollection(collectionName: String): MongoCollection<T> {
        return database.getCollection(collectionName, T::class.java)
            .withCodecRegistry(codecRegistry)
    }
}

/*fun main() { // 便于测试
    MongoManager.init()
    val userDao = UserDao(MongoManager.getCollection<User>("User"))
    val temp2 = userDao.getUserLogin(name = "ZY2406202", pwd = "84f5ba89cecc6e866ac4a07cf622c77ea2c08bd72dad3a2f2799730ceda8260a")
}*/
