package org.wse.modelcopilot.db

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
import org.wse.modelcopilot.db.tables.*
import org.slf4j.LoggerFactory

/**
 * 负责初始化数据库连接池和配置事务管理
 */
object MongoManager {
    private const val USER_COLLECTION = "User"
    private const val PROJECT_COLLECTION = "Project"
    private const val LIBRARY_COLLECTION = "Library"
    private const val FEEDBACK_COLLECTION = "Feedback"

    private val logger = LoggerFactory.getLogger(MongoMigration::class.java)
    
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

        initCollection(PROJECT_COLLECTION) {}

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
            MongoMigration.runAllMigrations()
        } catch (e: Exception) {
            logger.info("数据库迁移过程中发生错误: ${e.message}")
            // 不抛出异常，避免影响应用启动
        }
    }

    private fun initCollection(collectionName: String, indexConfig: (MongoCollection<Document>) -> Unit) {
        if (!database.listCollectionNames().into(mutableListOf()).any { it == collectionName }) {
            try {
                database.createCollection(collectionName)
                logger.info("Created collection: $collectionName")
                
                val collection = database.getCollection(collectionName)
                indexConfig(collection)
                logger.info("Created indexes for $collectionName")
            } catch (e: Exception) {
                logger.error("Failed to initialize $collectionName: ${e.message}")
            }
        }
    }

    inline fun <reified T> getCollection(collectionName: String): MongoCollection<T> {
        return database.getCollection(collectionName, T::class.java)
            .withCodecRegistry(codecRegistry)
    }
}
