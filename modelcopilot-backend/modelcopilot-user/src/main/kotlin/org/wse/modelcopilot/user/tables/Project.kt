package org.wse.modelcopilot.user.tables

import org.bson.codecs.pojo.annotations.BsonId
import org.bson.types.ObjectId
import java.time.Instant

data class Diagram(
    val filePath: String,
    val struPath: String,
    val data: String,
    val createdAt: Instant = Instant.now()
)

data class ProjectFile(
    val filePath: String,
    val content: String,
    val size: Long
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
 * @property filesSize 项目总文件大小
 */
data class Project(
    @BsonId val id: ObjectId? = null,
    val userId: String,
    val name: String,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),
    val diagrams: List<Diagram> = emptyList(),
    val files: List<ProjectFile> = emptyList(),
    val filesSize: Long = 0L
)