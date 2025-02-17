package org.wse.modelcopilot.util.model2diagramgenerator.diagram

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.*
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.style.Style
import java.awt.Color

class BasicShapeTest {
    @Test
    fun test() {
        val filePath = "basicShape.svg"
        val figure = Figure()
        val circle = Circle(50.0)
        circle.startingPoint = MCPoint(10.0, 10.0)
        figure.addGraphicalElement(circle)

        val diamond = Diamond(20.0,20.0)
        diamond.style = Style(Color.ORANGE, Color.PINK)
        diamond.startingPoint = MCPoint(50.0, 10.0)
        figure.addGraphicalElement(diamond)

        val ellipse = Ellipse(20.0,20.0)
        ellipse.startingPoint = MCPoint(10.0, 50.0)
        figure.addGraphicalElement(ellipse)

        val isoscelesTriangle = IsoscelesTriangle(10.0, 10.0)
        isoscelesTriangle.startingPoint = MCPoint(50.0, 50.0)
        figure.addGraphicalElement(isoscelesTriangle)

        val polygon = Polygon()
        polygon.addPoint(MCPoint(10.0,0.0))
        polygon.addPoint(MCPoint(3.090169943749474, 9.510565162951535))
        polygon.addPoint(MCPoint(-8.090169943749473, 5.877852522924732))
        polygon.addPoint(MCPoint(-8.090169943749475, -5.87785252292473))
        polygon.addPoint(MCPoint(3.0901699437494723, -9.510565162951538))
        polygon.addPoint(MCPoint(10.0, 0.0))
        polygon.startingPoint = MCPoint(100.0, 10.0)
        figure.addGraphicalElement(polygon)

        val rectangle = Rectangle(20.0,20.0,10.0)
        rectangle.startingPoint = MCPoint(100.0, 50.0)
        figure.addGraphicalElement(rectangle)

        figure.draw()


        TestUtil.run(filePath, figure)
    }
}