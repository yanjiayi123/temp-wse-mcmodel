package org.wse.modelcopilot.util.model2diagramgenerator.notation.link

import org.wse.modelcopilot.util.model2diagramgenerator.Drawable

interface Extremity : Drawable {
    fun manageround(angle: Double): Double {
        val deg = angle * 180.0 / Math.PI
        if (isCloseTo(0.0, deg)) return 0.0
        if (isCloseTo(90.0, deg)) return 90.0 * Math.PI / 180.0
        if (isCloseTo(180.0, deg)) return 180.0 * Math.PI / 180.0
        if (isCloseTo(270.0, deg)) return 270.0 * Math.PI / 180.0
        return if (isCloseTo(360.0, deg)) 0.0 else angle
    }

    private fun isCloseTo(value: Double, variable: Double): Boolean {
        return if (Math.abs(value - variable) < 0.05) true else false
    }
}