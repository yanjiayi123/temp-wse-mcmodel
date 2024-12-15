package org.wse.modelcopilot.util.model2diagramgenerator.atom

import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import kotlin.math.PI

class Ellipse(width: Double, height: Double, start: Double, extend: Double, fill : Boolean) : Shape {
    var width : Double
    var height : Double
    var start : Double
    var extend : Double
    var fill : Boolean

    init {
        this.width = width
        this.height = height
        this.start = start
        this.extend = extend
        this.fill = fill
    }

    constructor(width: Double, height: Double, start: Double, extend: Double) :
            this(width, height, start, extend, true)

    constructor(width: Double, height: Double) :
            this(width, height, 0.0, 0.0, true)

    constructor(width: Double, height: Double, fill: Boolean) :
            this(width, height, 0.0, 0.0, fill)

    fun rotate(angle: Double) : Point {
        // todo 圆的转动目前有问题，之后需要修改
        val point = Point(-0.5, height/2 - 0.5)
        return point.rotate(angle)
    }

    fun getMyWidth() : Double {
        return width
    }
    fun getMyHeight() : Double {
        return height
    }
    fun getMyStart() : Double {
        return start
    }
    fun getMyExtend() : Double {
        return extend
    }
}