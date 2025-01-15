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
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.EnumerationDefinition
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.*
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Text
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Use
import org.wse.modelcopilot.util.model2diagramgenerator.notation.state.StateDef
import org.wse.modelcopilot.util.model2diagramgenerator.notation.state.StateUse
import java.io.*
import java.util.*


class Instance2Diagram {
    companion object {
        private fun internalTrans(instance : Element, graphic : Graphic, packageDiagram: PackageDiagram) : EntityImage {
            var tmpPackageDiagram = packageDiagram
            val nodeMap: MutableMap<String?, Node> = mutableMapOf()
            val instanceParse = InstanceParse()
            for (namespace in instance.ownedRelationship) {
                for (element in namespace.relatedElement) {
                    when (element) {
                        is PackageImpl -> tmpPackageDiagram = parsePackageImpl(element, graphic)
                        is PartDefinitionImpl -> {
                            val partDefPair = instanceParse.parsePartDefinitionImpl(element, graphic, nodeMap, packageDiagram)
                            val partDef = partDefPair.second
                            val partDefNode = partDefPair.first
                            for (relationship in element.ownedRelationship) {
                                when (relationship) {
                                    is OwningMembershipImpl -> {
                                        for (relatedElement in relationship.ownedRelatedElement){
                                            when (relatedElement) {
                                                is AttributeDefinitionImpl ->
                                                    instanceParse.parseAttributeDefinitionImpl(relatedElement, graphic, packageDiagram, nodeMap, relationship.declaredName!!, partDefNode)
                                                is EnumerationDefinition -> {
                                                    val enumNode = instanceParse.parseEnumerationDefinition(relatedElement, graphic, packageDiagram, nodeMap)
                                                    packageDiagram.addLink(Link(enumNode, partDefNode, ExtremityType.OWNED,graphic.getStringBounder()))
                                                }
                                            }
                                        }
                                    }
                                    is SubclassificationImpl -> {
                                        instanceParse.parseSubclassificationImpl(relationship, graphic,nodeMap, partDefNode, packageDiagram)
                                    }
                                    is FeatureMembershipImpl ->{
                                        for (relatedElement in relationship.ownedRelatedElement){
                                            when (relatedElement) {
                                                is AttributeUsageImpl->{
                                                    //todo 不只有 featureTyping
                                                    instanceParse.parseAttributeUsageImpl(relatedElement,partDef)
                                                }
                                                is PartUsageImpl ->{
                                                    instanceParse.parsePartUsageImpl(relatedElement, graphic, nodeMap, packageDiagram)
                                                }
                                            }
                                        }
                                    }

                                }

                            }
                        }
                        is PartUsageImpl->{
                            instanceParse.parsePartUsageImpl(element, graphic, nodeMap, packageDiagram)
                        }
                        is EnumerationDefinitionImpl -> instanceParse.parseEnumerationDefinition(element, graphic, packageDiagram, nodeMap)
                        is StateDefinitionImpl ->{
                            val stateDef = StateDef("state def",element.declaredName)
                            val stateDefNode = Node(stateDef, graphic.getStringBounder())
                            nodeMap["def_" + element.declaredName] = stateDefNode
                            packageDiagram.addNode(stateDefNode)
                        }
                        is StateUsageImpl ->{
                            val stateDef = StateUse("state",element.declaredName)
                            val stateUseNode = Node(stateDef, graphic.getStringBounder())
                            nodeMap["use_" + element.declaredName] = stateUseNode
                            packageDiagram.addNode(stateUseNode)
                            for (relationship in element.ownedRelationship){
                                when (relationship){
                                    is FeatureTypingImpl -> {
                                        val endNode = nodeMap["def_" + relationship.type.declaredName]
                                        packageDiagram.addLink(Link(stateUseNode, endNode!!, ExtremityType.DEFINITION,graphic.getStringBounder()))
                                    }
                                    is StateSubactionMembershipImpl ->{
                                        when (relationship.kind?.name){
                                             "ENTRY" ->{

                                            }
                                        }
                                    }
                                }
                            }
                        }
                        is AttributeDefinitionImpl ->{
                            val attributeDef = Def("attribute def",element.declaredName)
                            val attributeDefNode = Node(attributeDef, graphic.getStringBounder())
                            nodeMap[element.declaredName] = attributeDefNode
                            packageDiagram.addNode(attributeDefNode)
                        }
                    }
                }
            }
            return tmpPackageDiagram
        }



        private fun parsePackageImpl(element : PackageImpl, graphic: Graphic): PackageDiagram {
            val tmpPackageDiagram = PackageDiagram(element.declaredName!!)
            return internalTrans(element, graphic, tmpPackageDiagram) as PackageDiagram
        }



        fun trans(text : String) {
            val file = File(Config.getOutputPath())
            val os: OutputStream = BufferedOutputStream(FileOutputStream(file))
            var graphic = Graphic(FileFormatType.SVG, DiagramType.PART, os)
            graphic = graphic.apply(Position(20.0,20.0))

            val sysMLV2CodeParser = SysMLV2CodeParser()
            val instance = sysMLV2CodeParser.parse(text) ?: return

            var packageDiagram = PackageDiagram("Model Copilot")
            packageDiagram = internalTrans(instance, graphic, packageDiagram) as PackageDiagram
            packageDiagram.draw(graphic)

            graphic.flush()
        }

        fun trans(instance: Element) {
            val file = File(Config.getOutputPath())
            val os: OutputStream = BufferedOutputStream(FileOutputStream(file))
            var graphic = Graphic(FileFormatType.SVG, DiagramType.PART, os)
            graphic = graphic.apply(Position(20.0,20.0))

            val packageDiagram = PackageDiagram("Model Copilot")
            internalTrans(instance, graphic, packageDiagram)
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
//                    "    attribute def VehicleStartSignal;\n" +
//                    "\tattribute def VehicleOnSignal;\n" +
//                    "\tattribute def VehicleOffSignal;\n" +
//                    "\t\n" +
//                    "    state def VehicleStates;\n" +
//                    "    state vehicleStates : VehicleStates {\n" +
//                    "\t\tentry; then off;\n" +
//                    "\t\t\n" +
//                    "\t\tstate off;\n" +
//                    "\t\taccept VehicleStartSignal \n" +
//                    "\t\t\tthen starting;\n" +
//                    "\t\t\t\n" +
//                    "\t\tstate starting;\n" +
//                    "\t\taccept VehicleOnSignal\n" +
//                    "\t\t\tthen on;\n" +
//                    "\t\t\t\n" +
//                    "\t\tstate on;\n" +
//                    "\t\taccept VehicleOffSignal\n" +
//                    "\t\t\tthen off;\n" +
//                    "\t}\n" +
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