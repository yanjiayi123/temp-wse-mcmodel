package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.link.extremity

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.CompositeGraphicalElement

/**
 * Represents an abstract extremity of a link
 */
abstract class Extremity(var angle: Double) : CompositeGraphicalElement() {

    /**
     * Rounds the given angle to the nearest cardinal direction (0, 90, 180, 270 degrees).
     */
    fun manageRound(): Double {
        val deg = angle * 180.0 / Math.PI
        if (isCloseTo(0.0, deg)) return 0.0
        if (isCloseTo(90.0, deg)) return 90.0 * Math.PI / 180.0
        if (isCloseTo(180.0, deg)) return 180.0 * Math.PI / 180.0
        if (isCloseTo(270.0, deg)) return 270.0 * Math.PI / 180.0
        return if (isCloseTo(360.0, deg)) 0.0 else angle
    }

    /**
     * Checks if a variable is close to a given value within a small tolerance.
     */
    private fun isCloseTo(value: Double, variable: Double): Boolean {
        return Math.abs(value - variable) < 0.05
    }
}