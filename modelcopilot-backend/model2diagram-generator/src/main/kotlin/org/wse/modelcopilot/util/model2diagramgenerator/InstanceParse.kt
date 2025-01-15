package org.wse.modelcopilot.util.model2diagramgenerator


import org.wse.modelcopilot.util.model2diagramgenerator.notation.Node
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Def
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.EnumerationDefinition
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Relationship
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Subclassification
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.*
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.PackageDiagram
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.enum.ExtremityType
import org.wse.modelcopilot.util.model2diagramgenerator.notation.link.Link
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Body
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Text
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Use
import org.wse.modelcopilot.util.model2diagramgenerator.notation.state.StateDef
import java.util.ArrayList

class InstanceParse() {
    fun parsePartDefinitionImpl(element: Element, graphic : Graphic, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram): Pair<Node,Def> {
        val partDef = Def("part def",element.declaredName)
        val partDefNode = Node(partDef, graphic.getStringBounder())
        nodeMap["def_" + element.declaredName] = partDefNode
        packageDiagram.addNode(partDefNode)
        return Pair(partDefNode,partDef)
    }

    fun parseAttributeDefinitionImpl(element: AttributeDefinitionImpl,
                                             graphic: Graphic,
                                             packageDiagram: PackageDiagram,
                                             nodeMap : MutableMap<String?, Node>,
                                             attributeName : String?,
                                             partDefNode : Node?) : Node {
        val attributeDef = Def("attribute def",element.declaredName,arrayListOf(Body("", arrayListOf(""))))
        val attributeDefNode = Node(attributeDef, graphic.getStringBounder())
        nodeMap[attributeName] = attributeDefNode
        packageDiagram.addNode(attributeDefNode)
        if (partDefNode != null) {
            val link = Link(attributeDefNode,partDefNode, ExtremityType.OWNED, graphic.getStringBounder())
            packageDiagram.addLink(link)
        }
        return attributeDefNode
    }

    fun parseEnumerationDefinition(element : EnumerationDefinition, graphic: Graphic, packageDiagram: PackageDiagram, nodeMap : MutableMap<String?, Node>): Node {
        val enumDef = Def("enum def",element.declaredName, arrayListOf(Body("", arrayListOf(""))))
        val enumDefNode = Node(enumDef, graphic.getStringBounder())
        nodeMap["enum_" + element.declaredName] = enumDefNode
        packageDiagram.addNode(enumDefNode)

        val enumUsageList = mutableListOf<EnumerationUsageImpl>()
        for (relationship in element.ownedRelationship) {
            when (relationship) {
                is VariantMembershipImpl -> {
                    enumUsageList.addAll(relationship.ownedRelatedElement as MutableList<EnumerationUsageImpl>)
                }
            }
        }

        if (enumUsageList.isNotEmpty()) {
            val tmpList : ArrayList<String> = arrayListOf()
            enumUsageList.forEach { o->tmpList.add(o.declaredName!!)}
            enumDef.addBody("enums", tmpList)
        }
        return enumDefNode
    }

    fun parseSubclassificationImpl(relationship: Relationship,graphic: Graphic, nodeMap: MutableMap<String?, Node>, partDefNode: Node,packageDiagram: PackageDiagram){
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

    fun parseFeatureMembershipImpl(relationship: Relationship,graphic : Graphic,nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram){
        for (relatedElement in relationship.ownedRelatedElement){
            when (relatedElement){
                is StateUsageImpl ->{
                    parseStateUsageImpl(relatedElement, graphic, nodeMap, packageDiagram)
                }
                is TransitionUsageImpl ->{

                }
            }
        }
        }
    fun parseAttributeUsageImpl(relatedElement:Element,partDef:Def){
        if(relatedElement.ownedRelationship.isNotEmpty()) {
            val attributeType = (relatedElement.ownedRelationship[0] as FeatureTypingImpl).type.declaredName
            partDef.addBody("attributes", arrayListOf(relatedElement.declaredName!! + ": " + attributeType))
        } else{
            partDef.addBody("attributes", arrayListOf(relatedElement.declaredName!!))
        }
    }
    fun parsePartUsageImpl(relatedElement:Element,graphic: Graphic,nodeMap: MutableMap<String?, Node>,packageDiagram: PackageDiagram,partDefNode: Node?=null){
        val use = Use("part", relatedElement.declaredName!!)
        val useNode = Node(use, graphic.getStringBounder())
        nodeMap["use_" + relatedElement.declaredName] = useNode
        packageDiagram.addNode(useNode)
        for (useShip in relatedElement.ownedRelationship) {
            when(useShip) {
                is FeatureTypingImpl -> {
                    use.setType(useShip.type.declaredName)
                    val endNode = nodeMap["def_" + useShip.type.declaredName]
                    packageDiagram.addLink(Link(useNode, endNode!!, ExtremityType.DEFINITION,graphic.getStringBounder()))
                }
                is OwningMembershipImpl -> {
                    val multiplicityRangeImpl = useShip.ownedRelatedElement[0] as MultiplicityRangeImpl
                    val lowerBound = multiplicityRangeImpl.lowerBound
                    val upperBound = multiplicityRangeImpl.upperBound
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
                    partDefNode?.let {
                        Link(useNode, it, ExtremityType.COMPOSITE, graphic.getStringBounder(),
                            null, Text(string), null
                        )
                    }?.let { packageDiagram.addLink(it) }
                }
            }
        }
    }

    //todo: 考虑一种简洁的方法实现，目前传参过多
//    fun parseFeatureTypingImpl(element: Element,useShip:Relationship, graphic : Graphic, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram,use: Use){
//        use.setType(useShip.type.declaredName)
//        val defNode = nodeMap["def_" + element.declaredName]
//        if (defNode != null) {
//            packageDiagram.addLink(Link(useNode, defNode!!, ExtremityType.DEFINITION,graphic.getStringBounder()))
//        }
//
//    }

    fun parseStateDefinitionImpl(element: Element, graphic : Graphic, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram): Pair<Node,Def>{
        val stateDef = Def("state def",element.declaredName)
        val stateDefNode = Node(stateDef, graphic.getStringBounder())
        nodeMap["def_" + element.declaredName] = stateDefNode
        packageDiagram.addNode(stateDefNode)
        return Pair(stateDefNode,stateDef)
    }

    fun parseStateUsageImpl(element: Element,graphic : Graphic,nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram){
        val stateUse = Use("state",element.declaredName)
        val stateUseNode = Node(stateUse, graphic.getStringBounder())
        nodeMap["use_" + element.declaredName] = stateUseNode
        packageDiagram.addNode(stateUseNode)
        for (relationship in element.ownedRelationship) {
            when(relationship) {
                is FeatureTypingImpl -> {
                    stateUse.setType(relationship.type.declaredName)
                    val endNode = nodeMap["def_" + relationship.type.declaredName]
                    packageDiagram.addLink(Link(stateUseNode, endNode!!, ExtremityType.DEFINITION,graphic.getStringBounder()))
                }
                is StateSubactionMembershipImpl ->{
                    if (relationship.kind != null){
                        stateUse.addBody("successions", arrayListOf(relationship.kind!!.name))
                    }
                }
                is FeatureMembershipImpl ->{
                    parseFeatureMembershipImpl(relationship, graphic, nodeMap, packageDiagram)
                }
            }
        }
    }

    fun parseTransitionUsageImpl(){

    }
}