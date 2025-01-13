package org.wse.modelcopilot.util.model2diagramgenerator

import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Subclassification
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.OwningMembershipImpl
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.PartDefinitionImpl
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.SubclassificationImpl
import org.wse.modelcopilot.util.model2diagramgenerator.Instance2Diagram.Companion.trans
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.config.Config
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.PackageDiagram
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.StateUsageDiagram
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.enum.DiagramType
import org.wse.modelcopilot.util.model2diagramgenerator.enum.ExtremityType
import org.wse.modelcopilot.util.model2diagramgenerator.enum.FileFormatType
import org.wse.modelcopilot.util.model2diagramgenerator.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import org.wse.modelcopilot.util.model2diagramgenerator.notation.Node
import org.wse.modelcopilot.util.model2diagramgenerator.notation.PackageNotation
import org.wse.modelcopilot.util.model2diagramgenerator.notation.defAndUsage.CompartmentLine
import org.wse.modelcopilot.util.model2diagramgenerator.notation.link.Link
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.*
import org.wse.modelcopilot.util.model2diagramgenerator.notation.state.StartCircle
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.awt.Color
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream


class Main {
    companion object {

        @JvmStatic
        fun main(args: Array<String>) {
//            val file = File("/Users/qingchen/WSE-ModelCopilot/modelcopilot-backend/model2diagram-generator/src/main/kotlin/org/wse/modelcopilot/util/model2diagramgenerator/pic/testForPart.svg")
            val file = File("C:\\Users\\86135\\Desktop\\WSE-ModelCopilot\\modelcopilot-backend\\model2diagram-generator\\src\\main\\kotlin\\org\\wse\\modelcopilot\\util\\model2diagramgenerator\\pic\\test.svg")
//            val file = File(Config.getOutputPath())
            val os: OutputStream = BufferedOutputStream(FileOutputStream(file))
            //
            var graphic = Graphic(FileFormatType.SVG, DiagramType.PART, os)
            graphic = graphic.apply(Position(20.0,20.0))
//
//            val packageNotation = PackageNotation("package", true, true)
//            packageNotation.setBodyHeight(300.0)
//            packageNotation.setBodyWidth(300.0)
//            packageNotation.draw(graphic.apply(Position(0.0,0.0)))
//
//            var drawable = buildClassDiagram()
//            graphic.apply(Position(100.0,40.0)).draw(drawable)
//
//            var color = OColor(Color.ORANGE)
//            graphic = graphic.apply(color)
//            var compartmentLine = CompartmentLine(100.0)
//            compartmentLine.setTitle("attributes")
//            graphic.apply(Position(5.0, 40.0)).draw(compartmentLine)
//
//            var tmp = buildClassDiagram()
//            var node1 = Node(tmp, graphic.getStringBounder())
//            var node1Port = Point(40.0, 0.0)
//            var node2Port = Point(0.0, 0.0)
//            var link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.NONCOMPOSITE, graphic.getStringBounder())
//            graphic.apply(Position(5.0, 60.0)).draw(link)
//
//            link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.COMPOSITE)
//            graphic.apply(Position(5.0, 80.0)).draw(link)
//
//            link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.SUBCLASSIFICATION)
//            graphic.apply(Position(5.0, 100.0)).draw(link)
//
//            link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.DEFINITION)
//            graphic.apply(Position(5.0, 120.0)).draw(link)
//
//            link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.REF_SUBSETTING)
//            graphic.apply(Position(5.0, 140.0)).draw(link)
//
//            link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.REDEFINITION)
//            graphic.apply(Position(5.0, 160.0)).draw(link)
//
//            link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.UNOWNED)
//            graphic.apply(Position(5.0, 180.0)).draw(link)
//
//            link = Link(node1, node1, node1Port, node2Port, null, ExtremityType.OWNED)
//            graphic.apply(Position(5.0, 200.0)).draw(link)


//            graphic = graphic.apply(Position(50.0,20.0))

            val stateDiagram = StateUsageDiagram("VehicleStates")
            val stateDiagram2 = StateUsageDiagram("aaa")
            val node = Node(stateDiagram2, graphic.getStringBounder())
            stateDiagram.addNode(node)

            val offState = Use("state", "off", arrayListOf())
            val offStateNode = Node(offState, graphic.getStringBounder())
            val trans = Link(node, offStateNode, ExtremityType.SUBSETTING, graphic.getStringBounder(), Text("off"), null, null)
            stateDiagram.addNode(offStateNode)
            stateDiagram.addLink(trans)

            val startCircle2 = StartCircle()
            val startCircleNode2 = Node(startCircle2, graphic.getStringBounder())
            val trans2 = Link(startCircleNode2, node, ExtremityType.SUBSETTING, graphic.getStringBounder(), Text("hahaha"), null, null)
            stateDiagram.addNode(startCircleNode2)
            stateDiagram.addLink(trans2)

            stateDiagram.layout()
            stateDiagram.draw(graphic)


//            val packageDiagram = PackageDiagram("Model Copilot")
//
//
//            val uncertaintyDef = Def("partDef", "Uncertainty", arrayListOf(Body("", arrayListOf(""))))
//            val uncertaintyDefNode = Node(uncertaintyDef, graphic.getStringBounder())
//            packageDiagram.addNode(uncertaintyDefNode)
////
//            val decisionMakingDef = Def("partDef", "DecisionMaking", arrayListOf(Body("", arrayListOf(""))))
//            val decisionMakingDefNode = Node(decisionMakingDef, graphic.getStringBounder())
//            packageDiagram.addNode(decisionMakingDefNode)
//
//
//            val assessmentCapabilityDef = Def("AssessmentCapability", arrayListOf(Body("", arrayListOf(""))))
//            val assessmentCapabilityDefNode = Node(assessmentCapabilityDef, graphic.getStringBounder())
//            packageDiagram.addNode(assessmentCapabilityDefNode)
//
//
//            val applicationCapabilityDef = Def("ApplicationCapability", arrayListOf(Body("", arrayListOf(""))))
//            val applicationCapabilityDefNode = Node(applicationCapabilityDef, graphic.getStringBounder())
//            packageDiagram.addNode(applicationCapabilityDefNode)
//
//
//            val modelHandlingCapabilityDef = Def("ModelHandlingCapability", arrayListOf(Body("", arrayListOf(""))))
//            val modelHandlingCapabilityDefNode = Node(modelHandlingCapabilityDef, graphic.getStringBounder())
//            packageDiagram.addNode(modelHandlingCapabilityDefNode)
//
//
//            val capabilityDef = Def("Capability", arrayListOf(Body("", arrayListOf(""))))
//            val capabilityDefNode = Node(capabilityDef, graphic.getStringBounder())
//            packageDiagram.addNode(capabilityDefNode)
//
//
//            val modelEnsembleDef = Def("ModelEnsemble", arrayListOf(Body("", arrayListOf(""))))
//            val modelEnsembleDefNode = Node(modelEnsembleDef, graphic.getStringBounder())
//            packageDiagram.addNode(modelEnsembleDefNode)
//
//
//            val modelUse = Use("model:Model", arrayListOf(Body("", arrayListOf(""))))
//            val modelUseNode = Node(modelUse, graphic.getStringBounder())
//            packageDiagram.addNode(modelUseNode)
//
//
//            val modelDef = Def("Model", arrayListOf(Body("", arrayListOf(""))))
//            val modelDefNode = Node(modelDef, graphic.getStringBounder())
//            packageDiagram.addNode(modelDefNode)
//
//
//            val modelUniverseDef = Def("ModelUniverse", arrayListOf(Body("", arrayListOf(""))))
//            val modelUniverseDefNode = Node(modelUniverseDef, graphic.getStringBounder())
//            packageDiagram.addNode(modelUniverseDefNode)
//
//
//            val systemUniverseDef = Def("SystemUniverse", arrayListOf(Body("", arrayListOf(""))))
//            val systemUniverseDefNode = Node(systemUniverseDef, graphic.getStringBounder())
//            packageDiagram.addNode(systemUniverseDefNode)
//
//
//            val universeDef = Def("Universe", arrayListOf(Body("attributes", arrayListOf("name:String"))))
//            val universeDefNode = Node(universeDef, graphic.getStringBounder())
//            packageDiagram.addNode(universeDefNode)
//
//

//            val def = Def("partDef", "AAA", arrayListOf(Body("", arrayListOf(""))))
//            def.setSecondStereo("vasss")
//            val defNode = Node(def, graphic.getStringBounder())
//            packageDiagram.addNode(defNode)
//
//
//
//            val l1 = Link(uncertaintyDefNode, decisionMakingDefNode, ExtremityType.UNOWNED, graphic.getStringBounder(),
//                null,
//                Text("* ", FontConfiguration.default(10)),
//                null)
//
//            val l2 = Link(defNode, decisionMakingDefNode, ExtremityType.UNOWNED, graphic.getStringBounder())
//            val l2 = Link(decisionMakingDefNode, applicationCapabilityDefNode, ExtremityType.SUBCLASSIFICATION)
//            val l3 = Link(assessmentCapabilityDefNode, capabilityDefNode, ExtremityType.SUBCLASSIFICATION)
//            val l4 = Link(applicationCapabilityDefNode, capabilityDefNode, ExtremityType.SUBCLASSIFICATION)
//            val l5 = Link(modelHandlingCapabilityDefNode, capabilityDefNode, ExtremityType.SUBCLASSIFICATION)
//            val l6 = Link(modelUseNode, modelEnsembleDefNode, ExtremityType.COMPOSITE)
//            val l7 = Link(modelUseNode, modelDefNode, ExtremityType.DEFINITION)
//            val l8 = Link(modelUniverseDefNode, universeDefNode, ExtremityType.SUBCLASSIFICATION)
//            val l9 = Link(systemUniverseDefNode, universeDefNode, ExtremityType.SUBCLASSIFICATION)
//
//
//            packageDiagram.addLink(l1)
//            packageDiagram.addLink(l2)
//            packageDiagram.addLink(l3)
//            packageDiagram.addLink(l4)
//            packageDiagram.addLink(l5)
//            packageDiagram.addLink(l6)
//            packageDiagram.addLink(l7)
//            packageDiagram.addLink(l8)
//            packageDiagram.addLink(l9)
//
//            packageDiagram.draw(graphic)



//            val text = "part def Capability{\n" +
//                    " attribute def a;\n" +
//                    "};\n" +
//                    "    part def ApplicationCapability :> Capability;\n" +
//                    "    part def AssessmentCapability :> Capability;\n" +
//                    "    part def ModelHandlingCapability :> Capability;\n"



//            val text = "part def A{\n" +
//                    "                attribute b;\n" +
//                    "            }"
//
//            val sysMLV2CodeParser = SysMLV2CodeParser()
//            val a = sysMLV2CodeParser.parse(text)
//
//            if (a!=null) {
//                trans(a)
//            }

//            if (a != null) {
//                val nodeMap : MutableMap<String?, Node> = mutableMapOf()
//                for (namespace in a.ownedRelationship) {
//                    for(element in namespace.relatedElement){
//                        when (element) {
//                            is PartDefinitionImpl->{
//                                val partDef = Def(element.declaredName, arrayListOf(Body("", arrayListOf(""))))
//                                val partDefNode = Node(partDef, graphic.getStringBounder())
//                                nodeMap[element.declaredName] = partDefNode
//                                packageDiagram.addNode(partDefNode)
//                                for (relationship in element.ownedRelationship) {
//                                    when (relationship) {
//                                        is OwningMembershipImpl ->{
//
//                                        }
//                                        is SubclassificationImpl ->{
//                                            if ((relationship as Subclassification).superclassifier.declaredName != null) {
//                                                val link = nodeMap[(relationship as Subclassification).superclassifier.declaredName]?.let {
//                                                    Link(
//                                                        it,partDefNode,ExtremityType.SUBCLASSIFICATION)
//                                                }
//                                                link?.let { packageDiagram.addLink(it) }
//                                            }
//                                        }
//                                    }
//
//                                }
//                            }
//                            //todo: 目前仅有partDef与partUse
//                        }
//                    }
//                }
//            }
//            packageDiagram.draw(graphic)
            graphic.flush()
        }

        private fun buildClassDiagram(): EntityImage {
            return Comment("PartCommentTest",arrayListOf("attribute: A"))
        }
    }
}

