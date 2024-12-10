package org.wse.modelcopilot.util.model2diagramgenerator

import net.sourceforge.plantuml.klimt.UTranslate
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Ellipse
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.enum.DiagramType
import org.wse.modelcopilot.util.model2diagramgenerator.enum.FileFormatType
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.*
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

class Main {
    companion object {

        @JvmStatic
        fun main(args: Array<String>) {
//            C:\Users\86135\Desktop\WSE-ModelCopilot\modelcopilot-backend\model2diagram-generator\src\main\kotlin\org\wse\modelcopilot\util\model2diagramgenerator\pic\\test
            val file = File("C:\\Users\\86135\\Desktop\\WSE-ModelCopilot\\modelcopilot-backend\\model2diagram-generator\\src\\main\\kotlin\\org\\wse\\modelcopilot\\util\\model2diagramgenerator\\pic\\test.svg")
            val os: OutputStream = BufferedOutputStream(FileOutputStream(file))
            var startX = 0.0
            var startY = 0.0
            var drawable = buildClassDiagram()
            var graphic = Graphic(FileFormatType.SVG, DiagramType.PART, os)
//            graphic.draw(drawable)

            var e1 = Ellipse(5.0,5.0,0.0,0.0)

            graphic.apply(Position(5.0,5.0)).draw(e1)
            graphic.apply(Position(20.0,20.0))
            graphic.draw(e1)


//            startX = 20.0
//            startY = 20.0
//            var drawable2 = buildClassDiagram()
            //println(drawable2.getPos(graphic).minX)
//            graphic.apply(Position(startX,startY)).draw(drawable2)
            graphic.flush()
        }

        fun buildClassDiagram(): Drawable {
            var header = DefUseHeader("PartDef","ABC")
            var body = DefUseBody(arrayListOf("1"))
            return Def(header,body)
        }
    }
}

