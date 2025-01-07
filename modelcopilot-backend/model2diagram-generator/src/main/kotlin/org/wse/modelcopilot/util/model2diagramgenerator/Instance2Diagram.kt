package org.wse.modelcopilot.util.model2diagramgenerator

import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Subclassification
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.OwningMembershipImpl
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.PartDefinitionImpl
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.SubclassificationImpl
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.config.Config
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.PackageDiagram
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.enum.DiagramType
import org.wse.modelcopilot.util.model2diagramgenerator.enum.ExtremityType
import org.wse.modelcopilot.util.model2diagramgenerator.enum.FileFormatType
import org.wse.modelcopilot.util.model2diagramgenerator.notation.Node
import org.wse.modelcopilot.util.model2diagramgenerator.notation.link.Link
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Body
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Def
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element
import java.io.*
import java.util.*


class Instance2Diagram {
    companion object {
        private fun internalTrans(instance : Element, graphic : Graphic) : EntityImage {
            var packageDiagram = PackageDiagram("Model Copilot")

            val nodeMap : MutableMap<String?, Node> = mutableMapOf()
            for (namespace in instance.ownedRelationship) {
                for (element in namespace.relatedElement) {
                    when (element) {
                        is PartDefinitionImpl -> {
                            val partDef = Def(element.declaredName, arrayListOf(Body("", arrayListOf(""))))
                            val partDefNode = Node(partDef, graphic.getStringBounder())
                            nodeMap[element.declaredName] = partDefNode
                            packageDiagram.addNode(partDefNode)
                            for (relationship in element.ownedRelationship) {
                                when (relationship) {
                                    is OwningMembershipImpl -> {

                                    }
                                    is SubclassificationImpl -> {
                                        if ((relationship as Subclassification).superclassifier.declaredName != null) {
                                            val link =
                                                nodeMap[(relationship as Subclassification).superclassifier.declaredName]?.let {
                                                    Link(
                                                        partDefNode, it, ExtremityType.SUBCLASSIFICATION
                                                    )
                                                }
                                            link?.let { packageDiagram.addLink(it) }
                                        }
                                    }
                                }

                            }
                        }
                        //todo: 目前仅有partDef与partUse
                    }
                }
            }
            return packageDiagram
        }

        fun trans(text : String) {
            val file = File(Config.getOutputPath())
            val os: OutputStream = BufferedOutputStream(FileOutputStream(file))
            var graphic = Graphic(FileFormatType.SVG, DiagramType.PART, os)
            graphic = graphic.apply(Position(20.0,20.0))

            val sysMLV2CodeParser = SysMLV2CodeParser()
            val instance = sysMLV2CodeParser.parse(text) ?: return

            val packageDiagram = internalTrans(instance, graphic)
            packageDiagram.draw(graphic)

            graphic.flush()
        }

        fun trans(instance: Element) {
            val file = File(Config.getOutputPath())
            val os: OutputStream = BufferedOutputStream(FileOutputStream(file))
            var graphic = Graphic(FileFormatType.SVG, DiagramType.PART, os)
            graphic = graphic.apply(Position(20.0,20.0))

            val packageDiagram = internalTrans(instance, graphic)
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
            val text = "part def Universe;\n"+
                    "    part def SystemUniverse :> Universe;\n" +
                    "    part def ModelUniverse :> Universe;\n" +
                    "    part def Capability;\n" +
                    "    part def ApplicationCapability :> Capability;\n" +
                    "    part def AssessmentCapability :> Capability;\n" +
                    "    part def ModelHandlingCapability :> Capability;\n" +
                    "    part def DecisionMaking :> ApplicationCapability;\n" +
                    "    part def Uncertainty :> AssessmentCapability;"

            trans(text)
            println(svg2Base64())
        }
    }
}