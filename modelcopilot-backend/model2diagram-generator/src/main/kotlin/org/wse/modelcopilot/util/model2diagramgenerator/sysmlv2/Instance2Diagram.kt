package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.util.model2diagramgenerator.config.Config
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.Figure
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.PackageNotation
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.io.*
import java.nio.file.Files
import java.nio.file.Paths
import java.util.*

class Instance2Diagram {
    companion object {
        private fun trans(text : String,) {
            try {
                val resourcePath = Paths.get(Config.getOutputPath())

                // 创建文件
                if (!Files.exists(resourcePath)) {
                    Files.createFile(resourcePath)
                    println("File created at: $resourcePath")
                }

                val os = FileOutputStream(resourcePath.toFile())
                val figure = Figure()
                val sysMLV2CodeParser = SysMLV2CodeParser()
                val instance = sysMLV2CodeParser.parse(text) ?: return
                var packageDiagram = PackageNotation("Model Copilot")
                packageDiagram = InstanceParse.parseRoot(instance, packageDiagram) as PackageNotation
                figure.addGraphicalElement(packageDiagram)
                figure.draw()

                figure.flush(os)
            } catch (e: IOException) {
                println("Failed to create file: ${e.message}")
            }
        }

        /**
         * svg转换成Base64字符串
         */
        fun svg2Base64(svgFilePath: String): String {
            val inputStream = FileInputStream(svgFilePath)
            val byteArray = inputStream.readBytes()
            inputStream.close()
            return Base64.getEncoder().encodeToString(byteArray)
        }

        private fun svg2Base64(): String {
            val svgFilePath = Config.getOutputPath()
            val inputStream = FileInputStream(svgFilePath)
            val byteArray = inputStream.readBytes()
            inputStream.close()
            return Base64.getEncoder().encodeToString(byteArray)
        }

        @JvmStatic
        fun main(args: Array<String>) {
            val text = "package PictureTaking {\n" +
                    "\tpart def A {\n" +
                    "        attribute a;\n" +
                    "        part def B {\n" +
                    "            attribute b;\n" +
                    "            part def C {\n" +
                    "                attribute c;\n" +
                    "            }\n" +
                    "        }\n" +
                    "    }\n" +
                    "}"

            trans(text)
            println(svg2Base64())
        }
    }
}