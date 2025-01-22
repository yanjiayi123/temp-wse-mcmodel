package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.shape

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint

class IsoscelesTriangle(base: Double,
                        height: Double) : Polygon() {
    init {
        if (base <= 0 || height <= 0) {
            throw IllegalArgumentException("Base and height must be positive numbers.")
        }

        // 底边中点为原点
        val halfBase = base / 2
        addPoint(MCPoint(-halfBase, 0.0)) // 底边左端点
        addPoint(MCPoint(halfBase, 0.0))  // 底边右端点
        addPoint(MCPoint(0.0, height))    // 顶点
        addPoint(MCPoint(-halfBase, 0.0)) // 底边左端点

    }
}