package org.wse.modelcopilot.util.model2diagramgenerator

import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.enum.DiagramType
import org.wse.modelcopilot.util.model2diagramgenerator.enum.FileFormatType
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Body
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Def
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Use
import org.wse.modelcopilot.util.model2diagramgenerator.notation.state.Element
import org.wse.modelcopilot.util.model2diagramgenerator.notation.state.EndCircle
import org.wse.modelcopilot.util.model2diagramgenerator.notation.state.Param
import org.wse.modelcopilot.util.model2diagramgenerator.notation.state.StartCircle
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

class Test {
    companion object {

        @JvmStatic
        fun main(args: Array<String>) {
            val file = File("/Users/qingchen/WSE-ModelCopilot/modelcopilot-backend/model2diagram-generator/src/main/kotlin/org/wse/modelcopilot/util/model2diagramgenerator/pic/test.svg")
            val os: OutputStream = BufferedOutputStream(FileOutputStream(file))
            var graphic = Graphic(FileFormatType.SVG, DiagramType.PART, os)

            graphic = graphic.apply(Position(50.0,20.0))
            val uncertaintyDef = Def("Uncertainty", arrayListOf(Body("", arrayListOf(""))))
            uncertaintyDef.draw(graphic.apply(Position(20.0,20.0)))

            val decisionMakingDef = Def("DecisionMaking", arrayListOf(Body("", arrayListOf(""))))
            decisionMakingDef.draw(graphic.apply(Position(200.0,20.0)))

            val assessmentCapabilityDef = Def("AssessmentCapability", arrayListOf(Body("", arrayListOf(""))))
            assessmentCapabilityDef.draw(graphic.apply(Position(20.0,200.0)))

            val applicationCapabilityDef = Def("ApplicationCapability", arrayListOf(Body("", arrayListOf(""))))
            applicationCapabilityDef.draw(graphic.apply(Position(200.0,200.0)))

            val modelHandlingCapabilityDef = Def("ModelHandlingCapability", arrayListOf(Body("", arrayListOf(""))))
            modelHandlingCapabilityDef.draw(graphic.apply(Position(400.0,200.0)))

            val capabilityDef = Def("Capability", arrayListOf(Body("", arrayListOf(""))))
            capabilityDef.draw(graphic.apply(Position(200.0,300.0)))

            val modelEnsembleDef = Def("ModelEnsemble", arrayListOf(Body("", arrayListOf(""))))
            modelEnsembleDef.draw(graphic.apply(Position(600.0,20.0)))

            val modelUse = Use("model:Model", arrayListOf(Body("", arrayListOf(""))))
            modelUse.draw(graphic.apply(Position(600.0,200.0)))

            val modelDef = Def("Model", arrayListOf(Body("", arrayListOf(""))))
            modelDef.draw(graphic.apply(Position(600.0,300.0)))

            val modelUniverseDef = Def("ModelUniverse", arrayListOf(Body("", arrayListOf(""))))
            modelUniverseDef.draw(graphic.apply(Position(800.0,20.0)))

            val systemUniverseDef = Def("SystemUniverse", arrayListOf(Body("", arrayListOf(""))))
            systemUniverseDef.draw(graphic.apply(Position(1000.0,20.0)))

            val universeDef = Def("Universe", arrayListOf(Body("attributes", arrayListOf("name:String"))))
            universeDef.draw(graphic.apply(Position(900.0,200.0)))


            graphic.flush()
        }
    }
}
