package org.wse.modelcopilot.util.model2diagramgenerator

import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.PartDef
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

class Main {
    companion object {

        @JvmStatic
        fun main(args: Array<String>) {
            val file = File("C:\\Users\\86135\\Desktop\\WSE-ModelCopilot\\modelcopilot-backend\\model2diagram-generator\\src\\main\\kotlin\\org\\wse\\modelcopilot\\util\\model2diagramgenerator\\pic\\test.svg")
            val os: OutputStream = BufferedOutputStream(FileOutputStream(file))
            var graphic = Graphic("SVG", "PART", os)
            var drawable = buildClassDiagram()
            graphic.drawAll(drawable)
        }

        fun buildClassDiagram(): Drawable {
            return PartDef()
        }
    }
}

