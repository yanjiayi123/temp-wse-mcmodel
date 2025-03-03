package org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry

/**
 * Represents dimensions with width and height, and supports addition of dimensions.
 *
 * @param width The width of the dimension (default is 0.0).
 * @param height The height of the dimension (default is 0.0).
 */
class Dimension(var width: Double = 0.0, var height: Double = 0.0) {

    companion object {
        /** A dimension with zero width and height. */
        val ZERO = Dimension()
    }

    /**
     * Adds the specified width and height to the current dimensions.
     */
    fun add(width: Double, height: Double): Dimension {
        return Dimension(this.width + width, this.height + height)
    }
}