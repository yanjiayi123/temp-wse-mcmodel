package org.wse.modelcopilot.user

import com.mongodb.client.model.Filters
import com.mongodb.client.model.Updates
import org.bson.Document
import org.slf4j.LoggerFactory

/**
 * 数据库迁移工具类
 * 用于处理数据库结构变更，如新增字段等
 */
object MongoMigration {
    private val logger = LoggerFactory.getLogger(MongoMigration::class.java)
    /**
     * 为现有的Diagram文档添加viewType字段
     * 如果viewType字段不存在，则设置为默认值
     */
    fun migrateDiagramViewType() {
        val collection = MongoManager.database.getCollection("Project")

        // 查找所有包含diagrams数组的文档
        val documents = collection.find().toList()
        
        var migratedCount = 0
        
        for (document in documents) {
            val diagrams = document.getList("diagrams", Document::class.java) ?: continue
            
            var needsUpdate = false
            val updatedDiagrams = mutableListOf<Document>()
            
            for (diagram in diagrams) {
                val updatedDiagram = Document(diagram)
                
                // 检查是否缺少viewType字段
                if (!updatedDiagram.containsKey("viewType")) {
                    updatedDiagram["viewType"] = "" // 设置默认值
                    needsUpdate = true
                }
                
                updatedDiagrams.add(updatedDiagram)
            }
            
            // 如果有需要更新的diagram，则更新整个文档
            if (needsUpdate) {
                collection.updateOne(
                    Filters.eq("_id", document.getObjectId("_id")),
                    Updates.set("diagrams", updatedDiagrams)
                )
                migratedCount++
            }
        }
        logger.info("迁移完成：更新了 $migratedCount 个项目的diagram数据")
    }
    
    /**
     * 执行所有迁移
     */
    fun runAllMigrations() {
        logger.info("开始执行数据库迁移...")
        
        try {
            migrateDiagramViewType()
            logger.info("所有迁移执行完成")
        } catch (e: Exception) {
            logger.error("迁移过程中发生错误: ${e.message}")
            e.printStackTrace()
        }
    }
    
    /**
     * 检查数据库是否需要迁移
     * @return 是否需要迁移
     */
    fun needsMigration(): Boolean {
        val collection = MongoManager.database.getCollection("Project")
        val documents = collection.find().limit(10).toList() // 只检查前10个文档
        
        for (document in documents) {
            val diagrams = document.getList("diagrams", Document::class.java) ?: continue
            
            for (diagram in diagrams) {
                if (!diagram.containsKey("viewType")) {
                    return true
                }
            }
        }
        
        return false
    }
}
