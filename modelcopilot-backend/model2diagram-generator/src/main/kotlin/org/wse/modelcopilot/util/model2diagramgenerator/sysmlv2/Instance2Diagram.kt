package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.util.model2diagramgenerator.config.Config
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.Figure
import org.wse.modelcopilot.util.diagrambase.diagram.notation.PackageNotation
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.io.*
import java.nio.file.Files
import java.nio.file.Paths
import java.util.*

class Instance2Diagram {
    companion object {
        private const val OUTPUT_PATH = "target/pic"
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

        @JvmStatic
        fun main(args: Array<String>) {
            val text = "package PictureTaking {\n" +
                    "\tpart def A {\n" +
                    "        attribute a;\n" +
                    "    }\n" +
                    "}"
//            val text = "part def A {\n" +
//                    "    part def b{\n" +
//                    "        attribute A;\n" +
//                    "    }\n" +
//                    "    part def c;\n" +
//                    "}"

//            val text = "package ModelCopilot{\n" +
//                    "\n" +
//                    "    part def Universe;\n" +
//                    "\n" +
//                    "    enum def ModelType{\n" +
//                    "        Modelica;\n" +
//                    "        SysML;\n" +
//                    "        UML;\n" +
//                    "    }\n" +
//                    "\n" +
//                    "    part def Model{\n" +
//                    "        attribute type : ModelType;\n" +
//                    "    }\n" +
//                    "\n" +
//                    "\n" +
//                    "    part def ModelEnsemble{\n" +
//                    "        part models : Model[1..*];\n" +
//                    "    }\n" +
//                    "\n" +
//                    "    part def ModelUniverse :> Universe{\n" +
//                    "        part modelEnsemble : ModelEnsemble[1..*];\n" +
//                    "    }\n" +
//                    "\n" +
//                    "    part def Capability;\n" +
//                    "    part def ApplicationCapability :> Capability;\n" +
//                    "    part def AssessmentCapability :> Capability;\n" +
//                    "    part def ModelHandlingCapability :> Capability;\n" +
//                    "\n" +
//                    "    part def DecisionMaking :> ApplicationCapability;\n" +
//                    "    part def Uncertainty :> AssessmentCapability;\n" +
//                    "\n" +
//                    "}"

            trans(text,"transTest.svg")
            //println(svg2Base64())
        }
    }
}