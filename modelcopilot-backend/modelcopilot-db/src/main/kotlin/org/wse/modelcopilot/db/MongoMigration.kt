package org.wse.modelcopilot.db

import org.bson.Document
import org.slf4j.LoggerFactory

/**
 * 数据库迁移工具类，仅在处理数据库结构变更时使用，修改方法内容后即可运行时自动更新已有数据库
 */
object MongoMigration {
    private val logger = LoggerFactory.getLogger(MongoMigration::class.java)
    /**
     * 为现有的Diagram文档修改viewType字段类型
     */
    fun migrateDiagramViewType() {
        val collection = MongoManager.database.getCollection("Project")
        val valid = setOf("GENERAL","STATE","ACTION","STRUCTURE","ALL")
        // 进行简单的是否需要更新的检查
        val documents = collection.find().limit(5).toList()
        for (document in documents) {
            val diagrams = document.getList("diagrams", Document::class.java) ?: continue
            for (diagram in diagrams) {
                if (diagram.getString("viewType") in valid) {
                    return
                }
            }
        }
        // 开始更新
        val docs = collection.find().toList()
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
}
