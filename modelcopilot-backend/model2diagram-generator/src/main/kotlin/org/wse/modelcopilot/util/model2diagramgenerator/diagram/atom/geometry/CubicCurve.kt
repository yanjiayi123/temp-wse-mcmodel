package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry

/**
 * A cubic curve defined by a start point, end point, and two control points.
 *
 * @param p1 the starting point of the curve.
 * @param ctrl1 the first control point.
 * @param ctrl2 the second control point.
 * @param p2 the end point of the curve.
 */
class CubicCurve(
    var p1: MCPoint,
    var ctrl1: MCPoint,
    var ctrl2: MCPoint,
    var p2: MCPoint
)