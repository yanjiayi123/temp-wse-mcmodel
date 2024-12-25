package org.wse.modelcopilot.util.model2diagramgenerator

import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.config.Config
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.PackageDiagram
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.enum.DiagramType
import org.wse.modelcopilot.util.model2diagramgenerator.enum.ExtremityType
import org.wse.modelcopilot.util.model2diagramgenerator.enum.FileFormatType
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import org.wse.modelcopilot.util.model2diagramgenerator.notation.Node
import org.wse.modelcopilot.util.model2diagramgenerator.notation.PackageNotation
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
//            val file = File("/Users/qingchen/WSE-ModelCopilot/modelcopilot-backend/model2diagram-generator/src/main/kotlin/org/wse/modelcopilot/util/model2diagramgenerator/pic/testForPart.svg")
//            val file = File("C:\\Users\\86135\\Desktop\\WSE-ModelCopilot\\modelcopilot-backend\\model2diagram-generator\\src\\main\\kotlin\\org\\wse\\modelcopilot\\util\\model2diagramgenerator\\pic\\test.svg")
            val file = File(Config.getOutputPath())
            val os: OutputStream = BufferedOutputStream(FileOutputStream(file))
            //
            var graphic = Graphic(FileFormatType.SVG, DiagramType.PART, os)
            graphic = graphic.apply(Position(2.0,2.0))
//
//            val packageNotation = PackageNotation("package", true, true)
//            packageNotation.setBodyHeight(300.0)
//            packageNotation.setBodyWidth(300.0)
//            packageNotation.draw(graphic.apply(Position(0.0,0.0)))
//
//            var drawable = buildClassDiagram()
//            graphic.apply(Position(100.0,40.0)).draw(drawable)
//
//            var color = OColor(Color.ORANGE)
//            graphic = graphic.apply(color)
//            var compartmentLine = CompartmentLine(100.0)
//            compartmentLine.setTitle("attributes")
//            graphic.apply(Position(5.0, 40.0)).draw(compartmentLine)
//
//            var tmp = buildClassDiagram()
//            var node1 = Node(tmp, graphic.getStringBounder())
//            var node1Port = Point(40.0, 0.0)
//            var node2Port = Point(0.0, 0.0)
//            var link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.NONCOMPOSITE)
//            graphic.apply(Position(5.0, 60.0)).draw(link)
//
//            link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.COMPOSITE)
//            graphic.apply(Position(5.0, 80.0)).draw(link)
//
//            link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.SUBCLASSIFICATION)
//            graphic.apply(Position(5.0, 100.0)).draw(link)
//
//            link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.DEFINITION)
//            graphic.apply(Position(5.0, 120.0)).draw(link)
//
//            link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.REF_SUBSETTING)
//            graphic.apply(Position(5.0, 140.0)).draw(link)
//
//            link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.REDEFINITION)
//            graphic.apply(Position(5.0, 160.0)).draw(link)
//
//            link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.UNOWNED)
//            graphic.apply(Position(5.0, 180.0)).draw(link)
//
//            link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.OWNED)
//            graphic.apply(Position(5.0, 200.0)).draw(link)

            graphic = graphic.apply(Position(50.0,50.0))
            val partDet = Def("ccc", arrayListOf(Body("attributes", arrayListOf("attribute:A"))))
            val part = Use("bbb", arrayListOf(Body("attributes", arrayListOf("attribute:B"))))
            val n2 = Node(partDet, graphic.getStringBounder())
            val n1 = Node(part, graphic.getStringBounder())

            val linkk = Link(n1, n2, ExtremityType.DEFINITION)
            val packageDiagram = PackageDiagram("aaa")
            packageDiagram.addNode(n2)
            packageDiagram.addNode(n1)
            packageDiagram.addLink(linkk)
            packageDiagram.draw(graphic)

            graphic.flush()
        }

        private fun buildClassDiagram(): EntityImage {
            return Comment("PartCommentTest",arrayListOf("attribute: A"))
        }
    }
}

