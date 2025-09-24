package org.wse.modelcopilot.db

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
    private fun migrateDiagramViewType() {
        val collection = MongoManager.database.getCollection("Project")
        val docs = collection.find().toList()
        val valid = setOf("GENERAL","STATE","ACTION","STRUCTURE","ALL")

        var migrated = 0
        for (doc in docs) {
            val diagrams = doc.getList("diagrams", org.bson.Document::class.java) ?: continue
            var changed = false
            val updated = mutableListOf<org.bson.Document>()
            for (d in diagrams) {
                val u = org.bson.Document(d)
                val orig = (u.getString("viewType") ?: "").trim()
                val normalized = orig.uppercase()
                val target = if (normalized in valid) normalized else "GENERAL"
                if (target != orig) {
                    u["viewType"] = target
                    changed = true
                }
                updated.add(u)
            }
            if (changed) {
                collection.updateOne(
                    com.mongodb.client.model.Filters.eq("_id", doc.getObjectId("_id")),
                    com.mongodb.client.model.Updates.set("diagrams", updated)
                )
                migrated++
            }
        }
    }
    
    /**
     * 执行所有迁移
     */
    fun runAllMigrations() {
        println("开始执行数据库迁移...")
        
        try {
            migrateDiagramViewType()
            println("所有迁移执行完成")
        } catch (e: Exception) {
            println("迁移过程中发生错误: ${e.message}")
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
