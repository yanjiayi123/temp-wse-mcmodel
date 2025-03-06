package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.PackageNotation
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.io.*
import java.nio.file.Files
import java.nio.file.Paths

/**
 * The `Instance2Diagram` class is responsible for converting SysML v2 model text
 * into a graphical representation and saving it as an SVG image.
 */
class Instance2Diagram {
    companion object {
        const val OUTPUT_PATH = "target/pic"
        /**
         * Translates SysML v2 model text into a diagram and saves it as an SVG file.
         * @param text The SysML v2 model in text format.
         * @param filePath The output file name for the generated SVG.
         */
        private fun trans(text : String,filePath : String) {
            val targetDir = File(OUTPUT_PATH)
            targetDir.mkdirs()
            try {
                val resourcePath = Paths.get("$OUTPUT_PATH/$filePath")
                // 创建文件
                if (!Files.exists(resourcePath)) {
                    Files.createFile(resourcePath)
                    println("File created at: $resourcePath")
                }
                val sysMLV2CodeParser = SysMLV2CodeParser()
                val instance = sysMLV2CodeParser.parse(text) ?: return
//                var packageDiagram = PackageNotation("Model Copilot")
//                packageDiagram = InstanceParse.parseDiagram(instance, packageDiagram) as PackageNotation
//                ImageGenerator().generateSvg(packageDiagram,resourcePath.toFile())
            } catch (e: IOException) {
                println("Failed to create file: ${e.message}")
            }
        }

        /**
         * svg转换成Base64字符串
         */
//        fun svg2Base64(svgFilePath: String): String {
//            val inputStream = FileInputStream(svgFilePath)
//            val byteArray = inputStream.readBytes()
//            inputStream.close()
//            return Base64.getEncoder().encodeToString(byteArray)
//        }
//
//        private fun svg2Base64(): String {
//            val svgFilePath = Config.getOutputPath()
//            val inputStream = FileInputStream(svgFilePath)
//            val byteArray = inputStream.readBytes()
//            inputStream.close()
//            return Base64.getEncoder().encodeToString(byteArray)
//        }

        /**
         * Main method for testing the SysML v2 text-to-diagram conversion.
         * Parses a sample SysML v2 model and generates an SVG diagram.
         */
        @JvmStatic
        fun main(args: Array<String>) {
            val text = "package ModelCopilot{\n" +
                    "    state def open;\n" +
                    "    action act;\n" +
                    "\t\n" +
                    "\tstate def S {\n" +
                    "        state def B;\n" +
                    "\t\tdo action A;\n" +
                    "\t\t\t\n" +
                    "\t\texit act;\n" +
                    "\t}\n" +
                    "}"

            trans(text,"transTest.svg")
        }
    }
}