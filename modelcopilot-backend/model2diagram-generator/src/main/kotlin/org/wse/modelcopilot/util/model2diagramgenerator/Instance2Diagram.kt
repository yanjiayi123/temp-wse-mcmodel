package org.wse.modelcopilot.util.model2diagramgenerator

import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.config.Config
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.PackageDiagram
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.enum.DiagramType
import org.wse.modelcopilot.util.model2diagramgenerator.enum.FileFormatType
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.io.*
import java.util.*


class Instance2Diagram {
    companion object {
        fun trans(text : String) {
            val file = File(Config.getOutputPath())
            val os: OutputStream = BufferedOutputStream(FileOutputStream(file))
            var graphic = Graphic(FileFormatType.SVG, DiagramType.PART, os)
            graphic = graphic.apply(Position(20.0,20.0))

            val sysMLV2CodeParser = SysMLV2CodeParser()
            val instance = sysMLV2CodeParser.parse(text) ?: return

            var packageDiagram = PackageDiagram("Model Copilot")
            packageDiagram = InstanceParse.parseRoot(instance, packageDiagram) as PackageDiagram
            packageDiagram.draw(graphic)

            graphic.flush()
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

        fun svg2Base64(): String {
            val svgFilePath = Config.getOutputPath()
            val inputStream = FileInputStream(svgFilePath)
            val byteArray = inputStream.readBytes()
            inputStream.close()
            return Base64.getEncoder().encodeToString(byteArray)
        }

        @JvmStatic
        fun main(args: Array<String>) {
//            val text = "package ModelCopilot{\n" +
//                    "\tattribute def VehicleStartSignal;\n" +
//                    "\tattribute def VehicleOnSignal;\n" +
//                    "\tattribute def VehicleOffSignal;\n" +
//                    "\t\n" +
//                    "    state def VehicleStates {\n" +
//                    "        entry; then off;\n" +
//                    "        \n" +
//                    "        state off;\n" +
//                    "        \n" +
//                    "        transition off_to_starting\n" +
//                    "            first off\n" +
//                    "            accept VehicleStartSignal\n" +
//                    "            then starting;\n" +
//                    "        \n" +
//                    "        state starting;\n" +
//                    "        \n" +
//                    "        transition starting_to_on\n" +
//                    "            first starting\n" +
//                    "            accept VehicleOnSignal\n" +
//                    "            then on;\n" +
//                    "        \n" +
//                    "        state on;\n" +
//                    "        \n" +
//                    "        transition on_to_off\n" +
//                    "            first on\n" +
//                    "            accept VehicleOffSignal\n" +
//                    "            then off;\n" +
//                    "    }\n" +
//                    "}"

            val text = "package ModelCopilot{\n" +
                    "\n" +
                    "    part def Universe;\n" +
                    "\n" +
                    "    enum def ModelType{\n" +
                    "        Modelica;\n" +
                    "        SysML;\n" +
                    "        UML;\n" +
                    "    }\n" +
                    "\n" +
                    "    part def Model{\n" +
                    "        attribute type : ModelType;\n" +
                    "    }\n" +
                    "\n" +
                    "\n" +
                    "    part def ModelEnsemble{\n" +
                    "        part models : Model[1..*];\n" +
                    "    }\n" +
                    "\n" +
                    "    part def ModelUniverse :> Universe{\n" +
                    "        part modelEnsemble : ModelEnsemble[1..*];\n" +
                    "    }\n" +
                    "\n" +
                    "    part def Capability;\n" +
                    "    part def ApplicationCapability :> Capability;\n" +
                    "    part def AssessmentCapability :> Capability;\n" +
                    "    part def ModelHandlingCapability :> Capability;\n" +
                    "\n" +
                    "    part def DecisionMaking :> ApplicationCapability;\n" +
                    "    part def Uncertainty :> AssessmentCapability;\n" +
                    "\n" +
                    "}"

            trans(text)
            println(svg2Base64())
        }
    }
}