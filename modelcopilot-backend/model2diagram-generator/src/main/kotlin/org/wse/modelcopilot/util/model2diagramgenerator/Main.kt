package org.wse.modelcopilot.util.model2diagramgenerator

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Ellipse
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Line
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.enum.DiagramType
import org.wse.modelcopilot.util.model2diagramgenerator.enum.ExtremityType
import org.wse.modelcopilot.util.model2diagramgenerator.enum.FileFormatType
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import org.wse.modelcopilot.util.model2diagramgenerator.notation.Node
import org.wse.modelcopilot.util.model2diagramgenerator.notation.defAndUsage.CompartmentLine
import org.wse.modelcopilot.util.model2diagramgenerator.notation.link.Link
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.*
import java.awt.Color
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

class Main {
    companion object {

        @JvmStatic
        fun main(args: Array<String>) {
//            C:\Users\86135\Desktop\WSE-ModelCopilot\modelcopilot-backend\model2diagram-generator\src\main\kotlin\org\wse\modelcopilot\util\model2diagramgenerator\pic\\test
            val file = File("/Users/qingchen/WSE-ModelCopilot/modelcopilot-backend/model2diagram-generator/src/main/kotlin/org/wse/modelcopilot/util/model2diagramgenerator/pic/testForPartComment.svg")
//            val file = File("C:\\Users\\86135\\Desktop\\WSE-ModelCopilot\\modelcopilot-backend\\model2diagram-generator\\src\\main\\kotlin\\org\\wse\\modelcopilot\\util\\model2diagramgenerator\\pic\\test.svg")
            val os: OutputStream = BufferedOutputStream(FileOutputStream(file))
            var graphic = Graphic(FileFormatType.SVG, DiagramType.PART, os)
            var drawable = buildClassDiagram()
            graphic.apply(Position(20.0,20.0)).draw(drawable)
//            var e1 = Ellipse(5.0,5.0,0.0,0.0)
//
//            var l1 = Line(20.0 , 0.0)
//
//            var color = OColor(Color.ORANGE)
//            graphic = graphic.apply(color)
//
//            graphic.apply(Position(5.0,5.0)).draw(e1)
//            graphic.apply(Position(5.0,20.0)).draw(l1)
//
//            var compartmentLine = CompartmentLine(60.0)
//            compartmentLine.setTitle("attributes")
//
//            graphic.apply(Position(5.0, 40.0)).draw(compartmentLine)

//            var tmp = buildClassDiagram()
//            var node1 = Node(tmp)
//            var node1Port = Point(40.0, 10.0)
//            var node2Port = Point(0.0, 0.0)
//            var link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.NONCOMPOSITE)
//            graphic.apply(Position(5.0, 60.0)).draw(link)
//
//            link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.COMPOSITE)
//            graphic.apply(Position(5.0, 80.0)).draw(link)
//
//            link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.SUBCLASSIFICATION)
//            graphic.apply(Position(5.0, 100.0)).draw(link)

//            startX = 20.0
//            startY = 20.0
//            var drawable2 = buildClassDiagram()
            //println(drawable2.getPos(graphic).minX)
//            graphic.apply(Position(startX,startY)).draw(drawable2)
            graphic.flush()
        }

        private fun buildClassDiagram(): withDimension {
            return Comment("PartCommentTest",arrayListOf("attribute: A"))
        }
    }
}

