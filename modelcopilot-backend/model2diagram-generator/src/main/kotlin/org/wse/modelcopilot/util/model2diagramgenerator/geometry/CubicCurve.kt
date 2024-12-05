package org.wse.modelcopilot.util.model2diagramgenerator.geometry

class CubicCurve(p1 : Point, ctrl1 : Point, ctrl2 : Point, p2 : Point) {
    var p1 : Point
    var ctrl1 : Point
    var ctrl2 : Point
    var p2 : Point

    init {
        this.p1 = p1
        this.ctrl1 = ctrl1
        this.ctrl2 = ctrl2
        this.p2 = p2
    }

    constructor (x1: Double, y1: Double, ctrlx1: Double, ctrly1: Double, ctrlx2: Double, ctrly2: Double, x2: Double, y2: Double) :
            this(Point(x1, y1), Point(ctrlx1, ctrly1), Point(ctrlx2, ctrly2), Point(x2, y2))
}