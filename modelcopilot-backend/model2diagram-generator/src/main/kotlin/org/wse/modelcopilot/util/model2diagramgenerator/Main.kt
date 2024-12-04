package org.wse.modelcopilot.util.model2diagramgenerator

import net.sourceforge.plantuml.klimt.UTranslate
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
            var drawable = buildClassDiagram()
            var graphic = Graphic("SVG", "PART", os)
            graphic.draw(drawable)

            var drawable2 = buildClassDiagram()
            graphic.apply(UTranslate(20.0,20.0)).draw(drawable2)
            graphic.flush()


        }

        fun buildClassDiagram(): Drawable {
            var header = PartDefHeader("ABC")
            var body = PartDefBody(arrayListOf("Attribute A;", "Attribute B;"))
            return PartDef(header,body)
        }
    }
}

