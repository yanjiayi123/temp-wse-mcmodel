package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.line

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.AtomicGraphicalElement
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.CubicCurve

/**
 * Represents a curve composed of a list of cubic curves.
 *
 * @param cubicList the list of cubic curves defining the curve.
 */
class Curve(var cubicList: List<CubicCurve>) : AtomicGraphicalElement()