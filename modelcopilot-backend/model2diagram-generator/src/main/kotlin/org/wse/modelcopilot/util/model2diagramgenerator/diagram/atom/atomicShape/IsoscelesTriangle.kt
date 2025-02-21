package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint

/**
 * An isosceles triangle defined by its base and height.
 *
 * @param base the length of the base of the triangle (must be positive).
 * @param height the height of the triangle, measured from the base to the apex (must be positive).
 * @throws IllegalArgumentException if base or height is non-positive.
 */
class IsoscelesTriangle(
    base: Double,
    height: Double
) : Polygon() {

    /**
     * Initializes the triangle by calculating its vertices from the base and height.
     */
    init {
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