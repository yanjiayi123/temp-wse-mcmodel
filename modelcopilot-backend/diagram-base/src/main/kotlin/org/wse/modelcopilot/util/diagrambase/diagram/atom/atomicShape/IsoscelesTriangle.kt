package org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape

import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint

/**
 * An isosceles triangle defined by its base and height.
 *
 * @param base the length of the base of the triangle (must be positive).
 * @param height the height of the triangle, measured from the base to the apex (must be positive).
 * @throws IllegalArgumentException if base or height is non-positive.
 */
class IsoscelesTriangle(
    val base: Double,
    val height: Double
) : Polygon() {

    init {
        build()
    }

    /**
     * Builds the isosceles triangle by calculating its vertices based on the base and height.
     *
     * The triangle is constructed by adding points for the left base, right base, and apex,
     * and then closing the shape by returning to the left base point.
     *
     * @throws IllegalArgumentException if base or height is non-positive.
     */
    override fun build() {
        if (base <= 0 || height <= 0) {
            throw IllegalArgumentException("Base and height must be positive numbers.")
        }

        val halfBase = base / 2
        addPoint(MCPoint(-halfBase, 0.0)) // Left base point
        addPoint(MCPoint(halfBase, 0.0))  // Right base point
        addPoint(MCPoint(0.0, height))    // Apex
        addPoint(MCPoint(-halfBase, 0.0)) // Close the shape
    }
}