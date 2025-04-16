package org.wse.modelcopilot.util.diagrambase.diagram.atom.line

import org.wse.modelcopilot.util.diagrambase.diagram.atom.AtomicGraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.CubicCurve

/**
 * Represents a curve composed of a list of cubic curves.
 *
 * @param cubicList the list of cubic curves defining the curve.
 */
class Curve(var cubicList: MutableList<CubicCurve>) : AtomicGraphicalElement() {
    override fun build() {}
}