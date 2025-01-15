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
import org.wse.modelcopilot.util.model2diagramgenerator.notation.state.StateUse
import java.util.ArrayList

class InstanceParse {
    companion object {
        fun parseRoot(instance : Element, defaultPackageDiagram: PackageDiagram) : EntityImage {
            var packageDiagram = defaultPackageDiagram
            val nodeMap: MutableMap<String?, Node> = mutableMapOf()
            for (namespace in instance.ownedRelationship) {
                for (element in namespace.relatedElement) {
                    when (element) {
                        is PackageImpl -> packageDiagram = parsePackageImpl(element)
                        is PartDefinitionImpl -> parsePartDefinitionImpl(element, nodeMap, packageDiagram)
                        is PartUsageImpl -> parsePartUsageImpl(element, nodeMap, packageDiagram)
                        is EnumerationDefinitionImpl -> parseEnumerationDefinition(element, nodeMap, packageDiagram)
                        is StateDefinitionImpl -> parseStateDefinitionImpl(element, nodeMap, packageDiagram)
                        is StateUsageImpl -> parseStateUsageImpl(element, nodeMap, packageDiagram)
                        is AttributeDefinitionImpl -> parseAttributeDefinitionImpl(element, nodeMap, packageDiagram)
                    }
                }
            }
            return packageDiagram
        }

        fun parsePackageImpl(element : PackageImpl): PackageDiagram {
            val tmpPackageDiagram = PackageDiagram(element.declaredName!!)
            return parseRoot(element, tmpPackageDiagram) as PackageDiagram
        }

        fun parseAttributeDefinitionImpl(element: Element, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram) {
            val attributeDef = Def("attribute def",element.declaredName)
            val attributeDefNode = Node(attributeDef)
            nodeMap[element.declaredName] = attributeDefNode
            packageDiagram.addNode(attributeDefNode)
        }

        fun parseStateDefinitionImpl(element: Element, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram) {
            val stateDef = StateDef("state def",element.declaredName)
            val stateDefNode = Node(stateDef)
            nodeMap["def_" + element.declaredName] = stateDefNode
            packageDiagram.addNode(stateDefNode)
        }

        fun parseStateUsageImpl(element: Element, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram) {
            val stateDef = StateUse("state",element.declaredName)
            val stateUseNode = Node(stateDef)
            nodeMap["use_" + element.declaredName] = stateUseNode
            packageDiagram.addNode(stateUseNode)
            for (relationship in element.ownedRelationship){
                when (relationship){
                    is FeatureTypingImpl -> {
                        val endNode = nodeMap["def_" + relationship.type.declaredName]
                        packageDiagram.addLink(Link(stateUseNode, endNode!!, ExtremityType.DEFINITION))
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


        fun parseOwningMembershipImpl(relationship: Relationship, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram, partDefNode: Node) {
            for (relatedElement in relationship.ownedRelatedElement){
                when (relatedElement) {
                    is AttributeDefinitionImpl -> parseAttributeDefinitionImpl(relatedElement, packageDiagram, nodeMap, relationship.declaredName!!, partDefNode)
                    is EnumerationDefinition -> {
                        val enumNode = parseEnumerationDefinition(relatedElement, nodeMap, packageDiagram)
                        packageDiagram.addLink(Link(enumNode, partDefNode, ExtremityType.OWNED))
                    }
                }
            }
        }

        fun parseFeatureMembershipImpl(relationship: Relationship, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram, partDef: Def) {
            for (relatedElement in relationship.ownedRelatedElement){
                when (relatedElement) {
                    is AttributeUsageImpl -> parseAttributeUsageImpl(relatedElement,partDef) //todo 不只有 featureTyping
                    is PartUsageImpl -> parsePartUsageImpl(relatedElement, nodeMap, packageDiagram)
                }
            }
        }

        fun parsePartDefinitionImpl(element: Element, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram) {
            val partDef = Def("part def",element.declaredName)
            val partDefNode = Node(partDef)
            nodeMap["def_" + element.declaredName] = partDefNode
            packageDiagram.addNode(partDefNode)

            for (relationship in element.ownedRelationship) {
                when (relationship) {
                    is OwningMembershipImpl -> parseOwningMembershipImpl(relationship, nodeMap, packageDiagram, partDefNode)
                    is SubclassificationImpl -> parseSubclassificationImpl(relationship,nodeMap, partDefNode, packageDiagram)
                    is FeatureMembershipImpl -> parseFeatureMembershipImpl(relationship, nodeMap, packageDiagram, partDef)
                }
            }
        }

        fun parseAttributeDefinitionImpl(element: AttributeDefinitionImpl, packageDiagram: PackageDiagram,
                                         nodeMap : MutableMap<String?, Node>, attributeName : String, partDefNode : Node) : Node {
            val attributeDef = Def("attribute def",element.declaredName,arrayListOf(Body("", arrayListOf(""))))
            val attributeDefNode = Node(attributeDef)
            nodeMap[attributeName] = attributeDefNode
            packageDiagram.addNode(attributeDefNode)
            val link = Link(attributeDefNode,partDefNode, ExtremityType.OWNED)
            packageDiagram.addLink(link)
            return attributeDefNode
        }

        fun parseEnumerationDefinition(element : EnumerationDefinition, nodeMap : MutableMap<String?, Node>, packageDiagram: PackageDiagram): Node {
            val enumDef = Def("enum def",element.declaredName, arrayListOf(Body("", arrayListOf(""))))
            val enumDefNode = Node(enumDef)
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

        fun parseSubclassificationImpl(relationship: Relationship, nodeMap: MutableMap<String?, Node>, partDefNode: Node,packageDiagram: PackageDiagram){
            if ((relationship as Subclassification).superclassifier.declaredName != null) {
                val link =
                    nodeMap["def_" + (relationship as Subclassification).superclassifier.declaredName]?.let {
                        Link(partDefNode, it, ExtremityType.SUBCLASSIFICATION)
                    }
                link?.let { packageDiagram.addLink(it) }
            }
        }

        fun parseAttributeUsageImpl(relatedElement:Element, partDef:Def){
            if(relatedElement.ownedRelationship.isNotEmpty()) {
                val attributeType = (relatedElement.ownedRelationship[0] as FeatureTypingImpl).type.declaredName
                partDef.addBody("attributes", arrayListOf(relatedElement.declaredName!! + ": " + attributeType))
            } else{
                partDef.addBody("attributes", arrayListOf(relatedElement.declaredName!!))
            }
        }
        fun parsePartUsageImpl(relatedElement:Element,nodeMap: MutableMap<String?, Node>,packageDiagram: PackageDiagram){
            val use = Use("part", relatedElement.declaredName!!)
            val useNode = Node(use)
            nodeMap["use_" + relatedElement.declaredName] = useNode
            packageDiagram.addNode(useNode)
            for (useShip in relatedElement.ownedRelationship) {
                when(useShip) {
                    is FeatureTypingImpl -> {
                        use.setType(useShip.type.declaredName)
                        val endNode = nodeMap["def_" + useShip.type.declaredName]
                        packageDiagram.addLink(Link(useNode, endNode!!, ExtremityType.DEFINITION))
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
                        val partDefNode = nodeMap["def_" + use.getType()]
                        partDefNode?.let {
                            Link(useNode, it, ExtremityType.COMPOSITE, null, Text(string), null)
                        }?.let { packageDiagram.addLink(it) }
                    }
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