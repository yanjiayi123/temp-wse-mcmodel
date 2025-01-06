package org.wse.modelcopilot.util.model2diagramgenerator.change

class Position(x: Double, y: Double) : Change {
    var x : Double
    var y : Double

    init {
        this.x = x
        this.y = y
    }

    companion object {
        fun none() : Position {
            return Position(0.0, 0.0)
        }

        fun x(x : Double) : Position {
            return Position(x, 0.0)
        }

        fun y(y : Double) : Position {
            return Position(0.0, y)
        }
    }

    fun add(o: Position) : Position {
        return Position(x + o.x, y+ o.y)
    }

}