package org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry

/**
 * Represents dimensions with width and height, and supports addition of dimensions.
 *
 * @param width the width of the dimension (default is 0.0).
 * @param height the height of the dimension (default is 0.0).
 */
class Dimension(var width: Double = 0.0, var height: Double = 0.0) {

    companion object {
        val ZERO = Dimension()

    }

    /**
     * Adds the specified width and height to the current dimensions and returns a new Dimension.
     */
    fun add(width: Double, height: Double): Dimension {
        return Dimension(this.width + width, this.height + height)
    }
}