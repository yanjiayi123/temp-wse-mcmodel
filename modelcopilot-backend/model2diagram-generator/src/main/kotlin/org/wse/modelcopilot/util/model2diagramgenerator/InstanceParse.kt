package org.wse.modelcopilot.util.model2diagramgenerator


import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.util.model2diagramgenerator.notation.Node
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Def
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.*
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.PackageDiagram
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
                        is PackageImpl -> {
                            packageDiagram = parsePackageImpl(element)
                        }
                        else -> parseElement(element, defaultPackageDiagram)

//                        is PartDefinitionImpl -> parsePartDefinitionImpl(element, nodeMap, packageDiagram)
//                        is PartUsageImpl -> parsePartUsageImpl(element, nodeMap, packageDiagram)
//                        is EnumerationDefinitionImpl -> parseEnumerationDefinition(element, nodeMap, packageDiagram)
//                        is StateDefinitionImpl -> parseStateDefinitionImpl(element, nodeMap, packageDiagram)
//                        is StateUsageImpl -> parseStateUsageImpl(element, nodeMap, packageDiagram)
//                        is AttributeDefinitionImpl -> parseAttributeDefinitionImpl(element, nodeMap, packageDiagram)
                    }
                }
            }
            return packageDiagram
        }

        private fun transImpl2Stereo(element: Element) : String{
            when(element) {
                is StateUsageImpl -> return "states"
                is TransitionUsageImpl -> return "state transition"
                is AttributeUsageImpl -> return "attributes"
                else -> return "features"
            }
        }

        private fun parseElement(element: Element, defaultPackageDiagram: PackageDiagram, father : Node? = null) {
            var type = element::class.simpleName!!.substring(0, element::class.simpleName!!.length - 4)
            if(type.contains("Usage")) {
                type = type.replace("Usage", "")
            }
            if(type.contains("Definition")) {
                type = type.replace("Definition", " def")
            }

            if(element is FeatureMembership && element.ownedRelatedElement != null
                && element.ownedRelatedElement.isNotEmpty()
                && ! element.ownedRelatedElement[0].declaredName.isNullOrEmpty()) {
                (father?.image as Def).addBody("feature memberships", arrayListOf(element.ownedRelatedElement[0].declaredName.toString()))
            }

            if(element.declaredName != null && !(element is Usage)) {
                val cur = Def(type, element.declaredName)
                val curNode = Node(cur)
                defaultPackageDiagram.addNode(curNode)
                if (father != null) {
                    defaultPackageDiagram.addLink(Link(curNode, father, ExtremityType.OWNED))
                }
                element.ownedRelationship.forEach {
                    parseElement(it, defaultPackageDiagram, curNode)
                }
                if (element is OwningMembership) {
                    element.relatedElement.forEach {
                        parseElement(it, defaultPackageDiagram, curNode)
                    }
                    element.ownedRelatedElement.forEach {
                        parseElement(it, defaultPackageDiagram, curNode)
                    }
                }
            } else {
                element.ownedRelationship.forEach {
                    parseElement(it, defaultPackageDiagram, father)
                }
                if (element is OwningMembership) {
                    element.relatedElement.forEach {
                        parseElement(it, defaultPackageDiagram, father)
                    }
                    element.ownedRelatedElement.forEach {
                        parseElement(it, defaultPackageDiagram, father)
                    }
                }
            }
        }



        private fun parsePackageImpl(element : PackageImpl): PackageDiagram {
            val tmpPackageDiagram = PackageDiagram(element.declaredName!!)
            return parseRoot(element, tmpPackageDiagram) as PackageDiagram
        }

        private fun parseAttributeDefinitionImpl(element: Element, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram) {
            val attributeDef = Def("attribute def",element.declaredName)
            val attributeDefNode = Node(attributeDef)
            nodeMap[element.declaredName] = attributeDefNode
            packageDiagram.addNode(attributeDefNode)
        }

        private fun parseStateDefinitionImpl(element: Element, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram) {
            val stateDef = Def("state def",element.declaredName)
            val stateDefNode = Node(stateDef)
            nodeMap["def_" + element.declaredName] = stateDefNode
            packageDiagram.addNode(stateDefNode)

            for(relationship in element.ownedRelationship) {
                when (relationship) {
                    is StateSubactionMembershipImpl -> parseStateSubactionMembershipImpl(relationship, nodeMap, packageDiagram,stateDefNode)
                    is FeatureMembershipImpl -> parseFeatureMembershipImpl(relationship, nodeMap, packageDiagram, defNode = stateDefNode,stateDef = stateDef)
                }
            }
        }

        private fun parseStateUsageImpl(element: Element, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram,stateDefNode : Node?=null) {
            val stateUse = Use("state",element.declaredName)
            val stateUseNode = Node(stateUse)
            nodeMap["use_" + element.declaredName] = stateUseNode
            packageDiagram.addNode(stateUseNode)

            val link = stateDefNode?.let { Link(stateUseNode, it, ExtremityType.COMPOSITE) }
            link?.let { packageDiagram.addLink(it) }

            for (relationship in element.ownedRelationship) {
                when(relationship) {
                    is FeatureTypingImpl -> parseFeatureTypingImpl(relationship, nodeMap, packageDiagram,stateUseNode)
                    is StateSubactionMembershipImpl -> parseStateSubactionMembershipImpl(relationship, nodeMap, packageDiagram,stateUseNode)
                    is FeatureMembershipImpl ->{
                        parseFeatureMembershipImpl(relationship, nodeMap, packageDiagram)
                    }
                }
            }
        }


        private fun parseOwningMembershipImpl(relationship: Relationship, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram, partDefNode: Node?=null,stateDef: Def?=null,firstState : String ? = null) {
            for (relatedElement in relationship.ownedRelatedElement){
                when (relatedElement) {
                    is AttributeDefinitionImpl -> parseAttributeDefinitionImpl(relatedElement, packageDiagram, nodeMap, relationship.declaredName!!, partDefNode)
                    is EnumerationDefinition -> parseEnumerationDefinition(relatedElement, nodeMap, packageDiagram, partDefNode)
                    is SuccessionAsUsageImpl -> parseSuccessionAsUsageImpl(relatedElement,nodeMap,packageDiagram,stateDef,firstState)
                }
            }
        }

        fun parseFeatureMembershipImpl(relationship: Relationship, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram, defNode: Node?=null,stateDef : Def ?=null) {
            for (relatedElement in relationship.ownedRelatedElement){
                when (relatedElement) {
                    is AttributeUsageImpl -> parseAttributeUsageImpl(relatedElement, defNode?.image as Def) //todo 不只有 featureTyping
                    is PartUsageImpl -> parsePartUsageImpl(relatedElement, nodeMap, packageDiagram, defNode)
                    is SuccessionAsUsageImpl -> parseSuccessionAsUsageImpl(relatedElement,nodeMap,packageDiagram,stateDef,"")
                    is StateUsageImpl -> parseStateUsageImpl(relatedElement, nodeMap, packageDiagram,defNode)
                    is TransitionUsageImpl -> parseTransitionUsageImpl(relatedElement, nodeMap, packageDiagram,stateDef)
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
                    is SubclassificationImpl -> parseSubClassificationImpl(relationship,nodeMap, partDefNode, packageDiagram)
                    is FeatureMembershipImpl -> parseFeatureMembershipImpl(relationship, nodeMap, packageDiagram, partDefNode)
                }
            }
        }

        fun parseAttributeDefinitionImpl(element: AttributeDefinitionImpl, packageDiagram: PackageDiagram,
                                         nodeMap : MutableMap<String?, Node>, attributeName : String, partDefNode : Node?) : Node {
            val attributeDef = Def("attribute def",element.declaredName,arrayListOf(Body("", arrayListOf(""))))
            val attributeDefNode = Node(attributeDef)
            nodeMap[attributeName] = attributeDefNode
            packageDiagram.addNode(attributeDefNode)
            val link = partDefNode?.let { Link(attributeDefNode, it, ExtremityType.OWNED) }
            link?.let { packageDiagram.addLink(it) }
            return attributeDefNode
        }

        fun parseEnumerationDefinition(element : EnumerationDefinition, nodeMap : MutableMap<String?, Node>, packageDiagram: PackageDiagram, partDefNode: Node? = null) {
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

            partDefNode?.let { Link(enumDefNode, it, ExtremityType.OWNED) }?.let { packageDiagram.addLink(it) }
        }

        private fun parseSubClassificationImpl(relationship: Relationship, nodeMap: MutableMap<String?, Node>, partDefNode: Node, packageDiagram: PackageDiagram){
            if ((relationship as Subclassification).superclassifier.declaredName != null) {
                val link =
                    nodeMap["def_" + (relationship as Subclassification).superclassifier.declaredName]?.let {
                        Link(partDefNode, it, ExtremityType.SUBCLASSIFICATION)
                    }
                link?.let { packageDiagram.addLink(it) }
            }
        }

        private fun parseAttributeUsageImpl(relatedElement:Element, partDef:Def){
            if(relatedElement.ownedRelationship.isNotEmpty()) {
                val attributeType = (relatedElement.ownedRelationship[0] as FeatureTypingImpl).type.declaredName
                partDef.addBody("attributes", arrayListOf(relatedElement.declaredName!! + ": " + attributeType))
            } else {
                partDef.addBody("attributes", arrayListOf(relatedElement.declaredName!!))
            }
        }

        private fun parsePartUsageImpl(relatedElement:Element, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram, partDefNode: Node? = null){
            val use = Use("part", relatedElement.declaredName!!)
            val useNode = Node(use)
            nodeMap["use_" + relatedElement.declaredName] = useNode
            packageDiagram.addNode(useNode)

            for (relationship in relatedElement.ownedRelationship) {
                when(relationship) {
                    is FeatureTypingImpl -> parseFeatureTypingImpl(relationship, nodeMap, packageDiagram, useNode)
                    is OwningMembershipImpl -> {
                        //todo:1
                        val multiplicityRangeImpl = relationship.ownedRelatedElement[0] as MultiplicityRangeImpl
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
                            Link(useNode, it, ExtremityType.COMPOSITE,
                                null, Text(string), null
                            )
                        }?.let { packageDiagram.addLink(it) }
                    }
                }
            }
        }

        private fun parseFeatureTypingImpl(relationship: FeatureTypingImpl, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram, useNode: Node?=null) {
            if (useNode != null) {
                println(relationship.type.declaredName.toString())
                (useNode.image as Use).setType(relationship.type.declaredName.toString())
                val endNode = nodeMap["def_" + relationship.type.declaredName]
                packageDiagram.addLink(Link(useNode, endNode!!, ExtremityType.DEFINITION))
            }

        }

        private fun parseSuccessionAsUsageImpl(element: Element, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram,stateDef : Def?,firstState: String?){
            if (stateDef != null) {
                var fState = firstState
                var i = 0
                while (i + 1 < element.ownedRelationship.size) {
                    val secondState = parseEndFeatureMembershipImpl(element.ownedRelationship[i+1], nodeMap, packageDiagram)
                    if (fState == "") {
                        fState = "entry"
                    }
                    stateDef.addBody("successions", arrayListOf("first $fState then $secondState"))
                    i += 2
                }
            }
        }

        private fun parseEndFeatureMembershipImpl(relationship: Relationship, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram) : String?{
            for (relatedElement in relationship.ownedRelatedElement) {
                when (relatedElement) {
                    is ReferenceUsageImpl -> return parseReferenceUsageImpl(relatedElement, nodeMap, packageDiagram)
                }
            }
            return null
        }

        private fun  parseReferenceUsageImpl(relatedElement:Element, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram) : String?{
            for (relationship in relatedElement.ownedRelationship) {
                when (relationship) {
                    is ReferenceSubsettingImpl -> return parseReferenceSubsettingImpl(relationship, nodeMap, packageDiagram)
                    is FeatureTypingImpl -> parseFeatureTypingImpl(relationship, nodeMap, packageDiagram)
                }
            }
            return null
        }

        private fun parseReferenceSubsettingImpl(relationship: Relationship, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram) : String?{
            return (relationship as ReferenceSubsettingImpl).referencedFeature.declaredName
        }

        private fun parseTransitionUsageImpl(relatedElement:Element, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram,stateDef : Def?){
            if (relatedElement.declaredName != null){
                stateDef?.addBody("state transition", arrayListOf(relatedElement.declaredName!!))
            }
            var firstState = ""
            for (relationship in relatedElement.ownedRelationship) {
                when (relationship) {
                    is MembershipImpl -> {
                        if(relationship.memberElement.declaredName != null){
                            firstState = relationship.memberElement.declaredName!!
                        }
                    }
                    is TransitionFeatureMembershipImpl -> parseTransitionFeatureMembershipImpl(relationship, nodeMap, packageDiagram)
                    is OwningMembershipImpl -> parseOwningMembershipImpl(relationship, nodeMap, packageDiagram,stateDef=stateDef,firstState = firstState)
                }
            }
        }

        private fun parseTransitionFeatureMembershipImpl(relationship: Relationship, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram){
            for (relatedElement in relationship.ownedRelatedElement) {
                when (relatedElement) {
                    is AcceptActionUsageImpl -> parseAcceptActionUsageImpl(relatedElement, nodeMap, packageDiagram)
                }
            }
        }

        private fun parseAcceptActionUsageImpl(relatedElement:Element, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram){
            for (relationship in relatedElement.ownedRelationship) {
                when (relationship) {
                    is ParameterMembershipImpl -> parseParameterMembershipImpl(relationship, nodeMap, packageDiagram)
                }
            }
        }

        private fun parseParameterMembershipImpl(relationship: Relationship, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram){
            for (relatedElement in relationship.ownedRelatedElement) {
                when (relatedElement) {
                    is ReferenceUsageImpl -> parseReferenceUsageImpl(relationship, nodeMap, packageDiagram)
                }
            }
        }

        private fun parseStateSubactionMembershipImpl(relationship: Relationship, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram,stateDefNode : Node){
            val actionUse = Use("action",(relationship as StateSubactionMembership).kind?.name)
            val actionUseNode = Node(actionUse)
            nodeMap["def_" + (relationship as StateSubactionMembership).kind?.name] = actionUseNode
            packageDiagram.addNode(actionUseNode)

            val link = Link(actionUseNode,stateDefNode,ExtremityType.COMPOSITE)
            packageDiagram.addLink(link)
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

//    fun parseStateDefinitionImpl(element: Element, nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram): Pair<Node,Def>{
//        val stateDef = Def("state def",element.declaredName)
//        val stateDefNode = Node(stateDef)
//        nodeMap["def_" + element.declaredName] = stateDefNode
//        packageDiagram.addNode(stateDefNode)
//        return Pair(stateDefNode,stateDef)
//    }
//
//    fun parseStateUsageImpl(element: Element,nodeMap: MutableMap<String?, Node>, packageDiagram: PackageDiagram){
//        val stateUse = Use("state",element.declaredName)
//        val stateUseNode = Node(stateUse)
//        nodeMap["use_" + element.declaredName] = stateUseNode
//        packageDiagram.addNode(stateUseNode)
//        for (relationship in element.ownedRelationship) {
//            when(relationship) {
//                is FeatureTypingImpl -> {
//                    stateUse.setType(relationship.type.declaredName)
//                    val endNode = nodeMap["def_" + relationship.type.declaredName]
//                    packageDiagram.addLink(Link(stateUseNode, endNode!!, ExtremityType.DEFINITION))
//                }
//                is StateSubactionMembershipImpl ->{
//                    if (relationship.kind != null){
//                        stateUse.addBody("successions", arrayListOf(relationship.kind!!.name))
//                    }
//                }
//                is FeatureMembershipImpl ->{
//                    parseFeatureMembershipImpl(relationship, nodeMap, packageDiagram)
//                }
//            }
//        }
//    }
//
//    fun parseTransitionUsageImpl(){
//
//    }
}