package org.wse.modelcopilot.util.diagrambase.diagram.notation.link.extremity

import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Polygon

/**
 * Represents an arrow-shaped extremity composed of two diagonal lines.
 *
 * The arrow is oriented at a specific angle and consists of upper/lower wing lines
 * converging at the endpoint. The shape resembles a classic arrowhead.
 *
 * @property angle The orientation angle of the arrow in radians.
 */
class ArrowExtremity(angle: Double) : Extremity(angle) {
    private var lineUp = Polygon() // Upper diagonal line of the arrow
    private var lineDown = Polygon() // Lower diagonal line of the arrow
    private val xWing = 12 // Horizontal length of the arrow wings
    private val yAperture = 5 // Vertical distance between wing endpoints

    init {
        build()
    }

    /**
     * Constructs the arrow shape by creating two diagonal lines and rotating them.
     */
    override fun build() {
        val angle = manageRound()

        // Create upper wing line
        lineUp.addPoint(-xWing.toDouble(), yAperture.toDouble()) // Left upper point
        lineUp.addPoint(0.0, 0.0) // Converge at origin

        // Create lower wing line
        lineDown.addPoint(-xWing.toDouble(), -yAperture.toDouble()) // Left lower point
        lineDown.addPoint(0.0, 0.0) // Converge at origin

        // Rotate both lines to match target angle
        lineUp.rotate(Math.PI - angle)
        lineDown.rotate(Math.PI - angle)

        // Add elements to parent collection
        elements.add(lineUp)
        elements.add(lineDown)
    }
}