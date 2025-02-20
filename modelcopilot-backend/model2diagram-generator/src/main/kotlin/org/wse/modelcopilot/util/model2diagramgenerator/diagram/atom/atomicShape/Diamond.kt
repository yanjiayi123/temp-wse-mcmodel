package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint

/**
 * Represents a diamond shape defined by two diagonals and four vertices.
 *
 * The diamond is centered at the origin (0, 0) and is constructed using the lengths of its two diagonals.
 * The diagonals must be positive numbers; otherwise, an [IllegalArgumentException] is thrown.
 *
 * @param diagonal1 the length of the first diagonal (must be positive).
 * @param diagonal2 the length of the second diagonal (must be positive).
 * @throws IllegalArgumentException if either diagonal is non-positive.
 */
class Diamond(
    diagonal1: Double,
    diagonal2: Double,
) : Polygon() {

    /**
     * Initializes the diamond shape by calculating its vertices based on the given diagonals.
     *
     * The diamond is constructed with four vertices:
     * - Left vertex: (-halfD1, 0.0)
     * - Top vertex: (0.0, halfD2)
     * - Right vertex: (halfD1, 0.0)
     * - Bottom vertex: (0.0, -halfD2)
     * The left vertex is added again to close the shape.
     */
    init {
        if (diagonal1 <= 0 || diagonal2 <= 0) {
            throw IllegalArgumentException("Diagonals must be positive numbers.")
        }

        // Calculate half lengths of the diagonals
        val halfD1 = diagonal1 / 2
        val halfD2 = diagonal2 / 2

        // Add vertices to define the diamond shape
        addPoint(MCPoint(-halfD1, 0.0))  // Left vertex
        addPoint(MCPoint(0.0, halfD2))   // Top vertex
        addPoint(MCPoint(halfD1, 0.0))   // Right vertex
        addPoint(MCPoint(0.0, -halfD2))  // Bottom vertex
        addPoint(MCPoint(-halfD1, 0.0))  // Left vertex (to close the shape)
    }
}