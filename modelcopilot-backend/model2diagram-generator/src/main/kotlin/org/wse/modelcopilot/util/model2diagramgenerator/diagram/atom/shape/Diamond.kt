package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.shape

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint

/**
 * Diamond shape: Allows configuration by two diagonals and four vertices
 */

class Diamond(
    diagonal1: Double,
    diagonal2: Double,
) : Polygon() {
    init {
        if (diagonal1 <= 0 || diagonal2 <= 0) {
            throw IllegalArgumentException("Diagonals must be positive numbers.")
        }

        // 中心点为 (0, 0)，计算四个顶点
        val halfD1 = diagonal1 / 2
        val halfD2 = diagonal2 / 2

        addPoint(MCPoint(-halfD1, 0.0))  // 左顶点
        addPoint(MCPoint(halfD1, 0.0) )  // 右顶点
        addPoint(MCPoint(0.0, halfD2))   // 上顶点
        addPoint(MCPoint(0.0, -halfD2))  // 下顶点
        addPoint(MCPoint(-halfD1, 0.0))  // 左顶点

    }

    companion object {
        fun fromPoints(mcPoints: List<MCPoint>): Diamond {
            require(mcPoints.size == 4) { "A rhombus must have exactly 4 MCPoints." }

            // 计算对角线的长度
            val d1 = mcPoints[0].distanceTo(mcPoints[1])
            val d2 = mcPoints[2].distanceTo(mcPoints[3])

            return Diamond(d1, d2).apply {
                mcPoints.forEach { addPoint(MCPoint(it.x, it.y)) }
            }
        }
    }
}