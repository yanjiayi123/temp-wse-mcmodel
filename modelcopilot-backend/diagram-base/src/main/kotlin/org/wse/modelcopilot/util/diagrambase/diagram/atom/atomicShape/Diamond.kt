package org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape

import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint

/**
 * A diamond shape defined by two diagonals and centered at the origin.
 *
 * @param diagonal1 the length of the first diagonal (must be positive).
 * @param diagonal2 the length of the second diagonal (must be positive).
 * @throws IllegalArgumentException if either diagonal is non-positive.
 */
class Diamond(
    val diagonal1: Double,
    val diagonal2: Double,
) : Polygon() {

    init {
        build()
    }

    /**
     * Builds the diamond shape by calculating its vertices based on the diagonals.
     *
     * The diamond is constructed by adding points for the left, top, right, and bottom vertices,
     * and then closing the shape by returning to the left vertex.
     *
     * @throws IllegalArgumentException if either diagonal is non-positive.
     */
    override fun build() {
        if (diagonal1 <= 0 || diagonal2 <= 0) {
            throw IllegalArgumentException("Diagonals must be positive numbers.")
        }

        val halfD1 = diagonal1 / 2
        val halfD2 = diagonal2 / 2

        addPoint(MCPoint(-halfD1, 0.0))  // Left vertex
        addPoint(MCPoint(0.0, halfD2))   // Top vertex
        addPoint(MCPoint(halfD1, 0.0))   // Right vertex
        addPoint(MCPoint(0.0, -halfD2))  // Bottom vertex
        addPoint(MCPoint(-halfD1, 0.0))  // Close the shape
    }
}