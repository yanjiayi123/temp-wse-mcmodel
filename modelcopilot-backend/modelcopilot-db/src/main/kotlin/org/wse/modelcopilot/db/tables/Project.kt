package org.wse.modelcopilot.db.tables

import org.bson.codecs.pojo.annotations.BsonId
import org.bson.codecs.pojo.annotations.BsonProperty
import org.bson.types.ObjectId
import java.time.Instant

// 界面显示语言
enum class ViewType { ALL, ACTION, STATE, STRUCTURE, GENERAL }

data class Diagram(
    @BsonId @BsonProperty("_id")
    val id: String,
    val filePath: String = "",
    val struPath: String = "",
    val viewType: ViewType = ViewType.GENERAL,
    val data: String = "",
    val createdAt: Instant = Instant.now(),
)

data class ProjectNode(
    @BsonId @BsonProperty("_id")
    val id: String,
    val type: String = "file", // type or folder
    val parents: MutableList<String> = mutableListOf(),
    val children: MutableList<String> = mutableListOf(),
    val filePath: String = "",
    val content: String = "",
    val language: String = "",
    val version: String = "",
    val extensions: MutableList<ExtensionPreference> = mutableListOf(),
)

/**
 * 项目数据类
 * @property id 项目唯一标识
 * @property userId 项目所属用户
 * @property name 项目名
 * @property createdAt 项目创建时间
 * @property updatedAt 项目更新时间
 * @property diagrams 历史图片
 * @property files 项目文件
 */
data class Project(
    @BsonId @BsonProperty("_id")
    val id: ObjectId = ObjectId(), // 数据库自行分配
    val userId: String,
    val name: String,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),
    val diagrams: MutableList<Diagram> = mutableListOf(),
    val files: MutableList<ProjectNode> = mutableListOf(),
)