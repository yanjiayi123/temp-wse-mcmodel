package org.wse.modelcopilot.util.model2diagramgenerator

import net.sourceforge.plantuml.klimt.UTranslate
import net.sourceforge.plantuml.klimt.drawing.UGraphic
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.PartDef
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.PartDefBody
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.PartDefHeader
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

class Main {
    companion object {

        @JvmStatic
        fun main(args: Array<String>) {
            val file = File("/Users/qingchen/WSE-ModelCopilot/modelcopilot-backend/model2diagram-generator/src/main/kotlin/org/wse/modelcopilot/util/model2diagramgenerator/pic/test.svg")
            val os: OutputStream = BufferedOutputStream(FileOutputStream(file))
            var startX = 0.0
            var startY = 0.0
            var drawable = buildClassDiagram(startX, startY)
            var graphic = Graphic("SVG", "PART", os)
            graphic.draw(drawable)


            startX = 20.0
            startY = 20.0
            var drawable2 = buildClassDiagram(startX, startY)
            //println(drawable2.getPos(graphic).minX)
            graphic.apply(UTranslate(startX,startY)).draw(drawable2)
            graphic.flush()
        }

        fun buildClassDiagram(startX : Double, startY: Double): Drawable {
            var header = PartDefHeader("ABC")
            var body = PartDefBody(arrayListOf("Attribute A;", "Attribute B;"))
            return PartDef(header,body,startX,startY)
        }
    }
}

