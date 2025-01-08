package org.wse.modelcopilot.util.model2diagramgenerator

import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Subclassification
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
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.*
import java.io.*
import java.util.*


class Instance2Diagram {
    companion object {
        private fun internalTrans(instance : Element, graphic : Graphic) : EntityImage {
            val packageDiagram = PackageDiagram("Model Copilot")

            val nodeMap : MutableMap<String?, Node> = mutableMapOf()
            for (namespace in instance.ownedRelationship) {
                for (element in namespace.relatedElement) {
                    when (element) {
                        is PartDefinitionImpl -> {
                            val partDef = Def("pat def",element.declaredName, arrayListOf(Body("", arrayListOf(""))))
                            val partDefNode = Node(partDef, graphic.getStringBounder())
                            nodeMap[element.declaredName] = partDefNode
                            packageDiagram.addNode(partDefNode)
                            for (relationship in element.ownedRelationship) {
                                //
                                when (relationship) {
                                    is OwningMembershipImpl -> {
                                        for (relatedElement in relationship.ownedRelatedElement){
                                            when (relatedElement) {
                                                is AttributeDefinitionImpl ->{
                                                    val attributeDef = Def("attribute def",relatedElement.declaredName,arrayListOf(Body("", arrayListOf(""))))
                                                    val attributeDefNode = Node(attributeDef, graphic.getStringBounder())
                                                    nodeMap[relationship.declaredName] = attributeDefNode
                                                    packageDiagram.addNode(attributeDefNode)
                                                    val link = Link(attributeDefNode,partDefNode,ExtremityType.OWNED, graphic.getStringBounder())
                                                    packageDiagram.addLink(link)
                                                }
                                            }
                                        }
                                    }
                                    is SubclassificationImpl -> {
                                        if ((relationship as Subclassification).superclassifier.declaredName != null) {
                                            val link =
                                                nodeMap[(relationship as Subclassification).superclassifier.declaredName]?.let {
                                                    Link(
                                                        partDefNode, it, ExtremityType.SUBCLASSIFICATION, graphic.getStringBounder()
                                                    )
                                                }
                                            link?.let { packageDiagram.addLink(it) }
                                        }
                                    }
//                                    is EndFeatureMembershipImpl ->{
//                                        for (relatedElement in relationship.ownedRelatedElement){
//                                            if(relatedElement is AttributeUsageImpl) {
//                                                partDef.body(relatedElement.declaredName)
//                                            }
//                                        }
//                                    }
                                }

                            }
                        }
                        is PartUsageImpl->{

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
            val text = "package ModelCopilot{  \n" +
                    "    part def Universe{\n" +
                    "        attribute name : String;\n" +
                    "    }\n" +
                    "    \n" +
                    "    part def SystemUniverse :> Universe;\n" +
                    "    part def ModelUniverse :> Universe;\n" +
                    "    \n" +
                    "    part def Model;\n" +
                    "    part def ModelEnsemble{\n" +
                    "        part model : Model;\n" +
                    "    }\n" +
                    "    \n" +
                    "    part def Capability;\n" +
                    "    part def ApplicationCapability :> Capability;\n" +
                    "    part def AssessmentCapability :> Capability;\n" +
                    "    part def ModelHandlingCapability :> Capability;\n" +
                    "    \n" +
                    "    part def DecisionMaking :> ApplicationCapability;\n" +
                    "    part def Uncertainty :> AssessmentCapability;\n" +
                    "    \n" +
                    "}"

            trans(text)
            println(svg2Base64())
        }
    }
}