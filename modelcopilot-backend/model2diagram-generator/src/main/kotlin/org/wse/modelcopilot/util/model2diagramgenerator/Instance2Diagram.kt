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
import java.io.*
import java.util.*
import kotlin.streams.toList


class Instance2Diagram {
    companion object {
        private fun internalTrans(instance : Element, graphic : Graphic, packageDiagram: PackageDiagram) : EntityImage {
            var tmpPackageDiagram = packageDiagram
            val nodeMap: MutableMap<String?, Node> = mutableMapOf()
            for (namespace in instance.ownedRelationship) {
                for (element in namespace.relatedElement) {
                    when (element) {
                        is PackageImpl -> tmpPackageDiagram = parsePackageImpl(element, graphic)
                        is PartDefinitionImpl -> {
                            val partDef = Def("part def",element.declaredName)
                            val partDefNode = Node(partDef, graphic.getStringBounder())
                            nodeMap["def_" + element.declaredName] = partDefNode
                            packageDiagram.addNode(partDefNode)
                            for (relationship in element.ownedRelationship) {
                                //
                                when (relationship) {
                                    is OwningMembershipImpl -> {
                                        for (relatedElement in relationship.ownedRelatedElement){
                                            when (relatedElement) {
                                                is AttributeDefinitionImpl ->
                                                    parseAttributeDefinitionImpl(relatedElement, graphic, packageDiagram, nodeMap, relationship.declaredName!!, partDefNode)
                                                is AttributeDefinitionImpl ->{
                                                    val attributeDef = Def("attribute def",relatedElement.declaredName)
                                                    val attributeDefNode = Node(attributeDef, graphic.getStringBounder())
                                                    nodeMap[relationship.declaredName] = attributeDefNode
                                                    packageDiagram.addNode(attributeDefNode)
                                                    val link = Link(attributeDefNode,partDefNode,ExtremityType.OWNED, graphic.getStringBounder())
                                                    packageDiagram.addLink(link)
                                                }
                                                is EnumerationDefinition -> {
                                                    val enumNode = parseEnumerationDefinition(relatedElement, graphic, packageDiagram, nodeMap)
                                                    packageDiagram.addLink(Link(enumNode, partDefNode, ExtremityType.OWNED,graphic.getStringBounder()))
                                                }
                                            }
                                        }
                                    }
                                    is SubclassificationImpl -> {
                                        if ((relationship as Subclassification).superclassifier.declaredName != null) {
                                            val link =
                                                nodeMap["def_" + (relationship as Subclassification).superclassifier.declaredName]?.let {
                                                    Link(
                                                        partDefNode, it, ExtremityType.SUBCLASSIFICATION, graphic.getStringBounder()
                                                    )
                                                }
                                            link?.let { packageDiagram.addLink(it) }
                                        }
                                    }
                                    is FeatureMembershipImpl ->{
                                        for (relatedElement in relationship.ownedRelatedElement){
                                            if(relatedElement is AttributeUsageImpl) {
                                                //todo 不只有 featureTyping
                                                if(relatedElement.ownedRelationship.isNotEmpty()) {
                                                    val attributeType = (relatedElement.ownedRelationship[0] as FeatureTypingImpl).type.declaredName
                                                    partDef.addBody("attributes", arrayListOf(relatedElement.declaredName!! + ": " + attributeType))
                                                } else{
                                                    partDef.addBody("attributes", arrayListOf(relatedElement.declaredName!!))
                                                }
                                            }
                                            if(relatedElement is PartUsageImpl) {
                                                val use = Use("part", relatedElement.declaredName!!, arrayListOf(Body("", arrayListOf(""))))
                                                val useNode = Node(use, graphic.getStringBounder())
                                                nodeMap["use_" + relatedElement.declaredName] = useNode
                                                packageDiagram.addNode(useNode)
                                                for (useShip in relatedElement.ownedRelationship) {
                                                    when(useShip) {
                                                        is FeatureTypingImpl -> {
                                                            var endNode = nodeMap["def_" + useShip.type.declaredName]
                                                            packageDiagram.addLink(Link(useNode, endNode!!, ExtremityType.DEFINITION,graphic.getStringBounder()))
                                                        }
                                                        is OwningMembershipImpl -> {
                                                            var multiplicityRangeImpl = useShip.ownedRelatedElement[0] as MultiplicityRangeImpl
                                                            var lowerBound = multiplicityRangeImpl.lowerBound
                                                            var upperBound = multiplicityRangeImpl.upperBound
                                                            var string = ""
                                                            when(upperBound) {
                                                                is LiteralIntegerImpl -> {
                                                                    string += upperBound.value
                                                                }
                                                                is LiteralInfinityImpl -> {
                                                                    string += "*"
                                                                }
                                                            }
                                                            if(lowerBound != null) {
                                                                string += ".."
                                                                when(lowerBound) {
                                                                    is LiteralIntegerImpl -> {
                                                                        string += lowerBound.value
                                                                    }
                                                                    is LiteralInfinityImpl -> {
                                                                        string += "*"
                                                                    }
                                                                }
                                                            }
                                                            packageDiagram.addLink(Link(useNode, partDefNode, ExtremityType.COMPOSITE, graphic.getStringBounder(),
                                                                null, Text(string), null
                                                            ))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                            }
                        }
                        is PartUsageImpl->{

                        }
                        is EnumerationDefinitionImpl -> parseEnumerationDefinition(element, graphic, packageDiagram, nodeMap)
                    }
                }
            }
            return tmpPackageDiagram
        }

        private fun parseAttributeDefinitionImpl(element: AttributeDefinitionImpl,
                                                 graphic: Graphic,
                                                 packageDiagram: PackageDiagram,
                                                 nodeMap : MutableMap<String?, Node>,
                                                 attributeName : String,
                                                 partDefNode : Node) : Node {
            val attributeDef = Def("attribute def",element.declaredName,arrayListOf(Body("", arrayListOf(""))))
            val attributeDefNode = Node(attributeDef, graphic.getStringBounder())
            nodeMap[attributeName] = attributeDefNode
            packageDiagram.addNode(attributeDefNode)
            val link = Link(attributeDefNode,partDefNode,ExtremityType.OWNED, graphic.getStringBounder())
            packageDiagram.addLink(link)
            return attributeDefNode
        }

        private fun parsePackageImpl(element : PackageImpl, graphic: Graphic): PackageDiagram {
            val tmpPackageDiagram = PackageDiagram(element.declaredName!!)
            return internalTrans(element, graphic, tmpPackageDiagram) as PackageDiagram
        }

        private fun parseEnumerationDefinition(element : EnumerationDefinition, graphic: Graphic
                                       , packageDiagram: PackageDiagram, nodeMap : MutableMap<String?, Node>)
        : Node {
            val enumDef = Def("enum def",element.declaredName, arrayListOf(Body("", arrayListOf(""))))
            val enumDefNode = Node(enumDef, graphic.getStringBounder())
            nodeMap["enum_" + element.declaredName] = enumDefNode
            packageDiagram.addNode(enumDefNode)

            var enumUsageList = mutableListOf<EnumerationUsageImpl>()
            for (relationship in element.ownedRelationship) {
                when (relationship) {
                    is VariantMembershipImpl -> {
                        enumUsageList.addAll(relationship.ownedRelatedElement as MutableList<EnumerationUsageImpl>)
                    }
                }
            }

            if (!enumUsageList.isEmpty()) {
                var tmpList : ArrayList<String> = arrayListOf()
                enumUsageList.forEach { o->tmpList.add(o.declaredName!!)}
                enumDef.addBody("enums", tmpList)
            }
            return enumDefNode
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
            val text = "package ModelCopilot{  \n" +
                    "    \n" +
                    "    part def Universe;\n" +
                    "    \n" +
                    "    part def SystemUniverse :> Universe;\n" +
                    "    part def ModelUniverse :> Universe;\n" +
                    "\n" +
                    "    part def Model{\n" +
                    "        enum def A {\n" +
                    "            Modelica;\n" +
                    "            SysML;\n" +
                    "            UML;\n" +
                    "        }        \n" +
                    "    }\n" +
                    "    \n" +
                    "    part def ModelEnsemble{\n" +
                    "        part model : Model [1..*];\n" +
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