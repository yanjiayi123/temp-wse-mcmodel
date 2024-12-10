package org.wse.modelcopilot.util.model2diagramgenerator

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
            val file = File("/Users/qingchen/WSE-ModelCopilot/modelcopilot-backend/model2diagram-generator/src/main/kotlin/org/wse/modelcopilot/util/model2diagramgenerator/pic/testForUse.svg")
            val os: OutputStream = BufferedOutputStream(FileOutputStream(file))

            val graphic = Graphic(FileFormatType.SVG, DiagramType.PART, os)
            ////////////////////////////def///////////////////////////
//            var startX = 0.0
//            var startY = 0.0
//            val drawable = buildClassDiagram()
//            graphic.draw(drawable)
//
//
//            startX = 20.0
//            startY = 20.0
//            var drawable2 = buildClassDiagram()
//            //println(drawable2.getPos(graphic).minX)
//            graphic.apply(UTranslate(startX,startY)).draw(drawable2)



            /////////////////comment//////////////////////////////
//            val drawableComment = buildComment()
//            graphic.draw(drawableComment)

            /////////////////////use//////////////////////
            val drawableUse = buildUse()
            graphic.draw(drawableUse)
            graphic.flush()
        }

        fun buildClassDiagram(): Drawable {
            val header = DefUseHeader("<<part def>>","ABC")
            val body = DefUseBody(arrayListOf("Attribute A;", "Attribute B;"))
            return Def(header,body)
        }

        private fun buildComment(): Drawable {
            val header = CommentHeader("<<comment>>","test_for_comment")
            val body = CommentBody(arrayListOf("this is a comment for testing"))
            return Comment(header, body)
        }

        private fun buildUse():Drawable {
            val header = DefUseHeader("<<part>>","ABC")
            val body = DefUseBody(arrayListOf("Attribute A;", "Attribute B;"))
            return Use(header,body)
        }
    }
}

