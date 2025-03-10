package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.impl.LibraryPackageImpl
import org.wse.modelcopilot.metamodel.generated.kerml.elements.impl.NamespaceImpl
import org.wse.modelcopilot.metamodel.generated.kerml.elements.impl.PackageImpl
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.*
import org.wse.modelcopilot.util.diagrambase.diagram.enum.ExtremityType
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.notation.InnerDiagram
import org.wse.modelcopilot.util.diagrambase.diagram.notation.link.Link

/**
 * Utility class for parsing SysMLv2 model instances into a diagram notation representation.
 */
class InstanceParse {
    companion object{
        /**
         * Parses a given SysMLv2 model instance into a list of package notations.
         *
         * @param instance The root SysMLv2 element to be parsed.
         * @return A mutable list of pairs where the first value is the package name and the second value is the package notation.
         */
        fun parseInstance(instance : Element) : MutableList<Pair<String, PackageNotation>>{
            val packageNotationList : MutableList<Pair<String, PackageNotation>> = mutableListOf()
            val defaultInnerDiagram = InnerDiagram()
            val defaultNodeMap : MutableMap<String?, GeneralViewNotation> = mutableMapOf()
            val defaultLinkMap : MutableMap<String?, Int> = mutableMapOf()
            if(instance is NamespaceImpl){
                for(relationship in instance.ownedRelationship){
                    for(element in relationship.ownedRelatedElement){
                        when(element) {
                            is PackageImpl, is LibraryPackageImpl -> {
                                if (element.declaredName != null){
                                    val packageNotation =  parsePackage(element)
                                    val pair  = Pair(element.declaredName!!,packageNotation)
                                    packageNotationList.add(pair)
                                }
                                else{
                                    throw IllegalArgumentException("element.declaredName is null, cannot create PackageNotation")
                                }
                            }
                            else -> {
                                parseInnerDiagramNode(element, defaultInnerDiagram, defaultNodeMap)
                            }
                        }
                    }
                }
                for(relationship in instance.ownedRelationship){
                    for(element in relationship.ownedRelatedElement){
                        when(element) {
                            !is PackageImpl, !is LibraryPackageImpl -> {
                                parseInnerDiagramLink(element, defaultInnerDiagram, defaultNodeMap,defaultLinkMap)
                            }
                        }
                    }
                }
            }else{
                when(instance) {
                    is PackageImpl, is LibraryPackageImpl-> {
                        if (instance.declaredName != null){
                            val packageNotation =  parsePackage(instance)
                            val pair  = Pair(instance.declaredName!!,packageNotation)
                            packageNotationList.add(pair)
                        }
                        else{
                            throw IllegalArgumentException("element.declaredName is null, cannot create PackageNotation")
                        }
                    }
                    else -> {
                        parseInnerDiagramNode(instance, defaultInnerDiagram, defaultNodeMap)
                        parseInnerDiagramLink(instance, defaultInnerDiagram, defaultNodeMap,defaultLinkMap)
                    }
                }
            }

            if(defaultInnerDiagram.elements.size != 0){
                val packageNotation = PackageNotation()
                packageNotation.setInnerDiagram(defaultInnerDiagram)
                val pair  = Pair("",packageNotation)
                packageNotationList.add(pair)
            }
            return packageNotationList
        }

        /**
         * Parses a package element and generates its diagram notation.
         *
         * @param packageElement The package element to be parsed.
         * @return The generated package notation.
         */
        private fun parsePackage(packageElement: Element) : PackageNotation {
            if (packageElement.declaredName != null){
                val packageNotation = PackageNotation(packageElement.declaredName!!)
                val innerDiagram = InnerDiagram()
                val nodeMap : MutableMap<String?, GeneralViewNotation> = mutableMapOf()
                val linkMap : MutableMap<String?, Int> = mutableMapOf()
                for (namespace in packageElement.ownedRelationship) {
                    for (element in namespace.ownedRelatedElement) {
                        parseInnerDiagramNode(element, innerDiagram, nodeMap)
                    }
                }
                for (namespace in packageElement.ownedRelationship) {
                    for (element in namespace.ownedRelatedElement) {
                        parseInnerDiagramLink(element, innerDiagram, nodeMap,linkMap)
                    }
                }
                packageNotation.setInnerDiagram(innerDiagram)
                return packageNotation
            }
            else{
                throw IllegalArgumentException("element.declaredName is null, cannot create PackageNotation")
            }
        }

        /**
         * Parses an element into an inner diagram structure, handling various SysMLv2 element types.
         *
         * @param element The element to be parsed.
         * @param innerDiagram The diagram structure where elements will be added.
         * @param nodeMap A map to keep track of parsed nodes.
         * @param father The parent graphical element, if applicable.
         */
        private fun parseInnerDiagramNode(element: Element, innerDiagram: InnerDiagram, nodeMap : MutableMap<String?, GeneralViewNotation>, father: CompositeGraphicalElement? = null) {
            var type = element::class.simpleName!!.substring(0, element::class.simpleName!!.length - 4)
            if (type.contains("Usage")) {
                type = type.replace("Usage", "")
            }
            if (type.contains("Definition")) {
                type = type.replace("Definition", " def")
            }

            if (element is FeatureMembership
                && element.ownedRelatedElement.isNotEmpty() && !element.ownedRelatedElement[0].declaredName.isNullOrEmpty()
            ) {
                if (element.ownedRelatedElement[0] !is Usage){
                    (father as GeneralViewNotation).addBody(
                        transFeatureStereo(element.ownedRelatedElement[0]),
                        arrayListOf(element.ownedRelatedElement[0].declaredName.toString())
                    )
                }
            }

            if (element is EnumerationDefinitionImpl){
                val cur = GeneralViewNotation(mutableListOf(type) , element.declaredName)
                if (nodeMap[element.declaredName] == null){
                    innerDiagram.elements.add(cur)
                    nodeMap[element.declaredName] = cur
                }
                element.ownedRelationship.forEach { relationship ->
                    relationship.ownedRelatedElement.forEach{
                        if(it.declaredName != null){
                            cur.addBody("enums",
                                arrayListOf(it.declaredName.toString()))
                        }
                    }
                }
            }
            else if (element.declaredName != null && element !is Usage) {
                val cur = GeneralViewNotation(mutableListOf(type) , element.declaredName)
                if (nodeMap[element.declaredName] == null){
                    innerDiagram.elements.add(cur)
                    nodeMap[element.declaredName] = cur
                }
                element.ownedRelationship.forEach {
                    parseInnerDiagramNode(it, innerDiagram, nodeMap,cur)
                }
                if (element is OwningMembership) {
                    element.relatedElement.forEach {
                        parseInnerDiagramNode(it, innerDiagram, nodeMap,cur)
                    }
                    element.ownedRelatedElement.forEach {
                        parseInnerDiagramNode(it, innerDiagram, nodeMap,cur)
                    }
                }
            }else if(element is Usage){
                //todo:添加type与数量信息 在存放nodemap时索引字段示例：part cyl : Cylinder[4..6];对应cyl[4..6]，part redefines cyl[4];对应cyl[4]
                val elementName = getUsageAllName(element)
                val cur = GeneralViewNotation(mutableListOf(type) , elementName)
                if (nodeMap[elementName] == null){
                    innerDiagram.elements.add(cur)
                    nodeMap[elementName] = cur
                }
                element.ownedRelationship.forEach {
                    parseInnerDiagramNode(it, innerDiagram, nodeMap,cur)
                }
            } else {
                element.ownedRelationship.forEach {
                    parseInnerDiagramNode(it, innerDiagram, nodeMap,father)
                }
                if (element is OwningMembership) {
                    element.relatedElement.forEach {
                        parseInnerDiagramNode(it, innerDiagram, nodeMap,father)
                    }
                    element.ownedRelatedElement.forEach {
                        parseInnerDiagramNode(it, innerDiagram, nodeMap,father)
                    }
                }
            }
        }

        private fun getUsageAllName(element: Element) : String? {
            if(element.declaredName == null) {
                return null
            }
            val usageType = parseUsageType(element as Usage)
            val usageBounder = parseUsageBounder(element)
            var elementName = element.declaredName
            if(usageType != "") {
                elementName += ": $usageType"

            }
            if(usageBounder !=""){
                elementName += "[$usageBounder]"
            }
            return elementName!!
        }

        private fun parseUsageBounder(element: Usage): String {
            for(subElement in element.ownedElement) {
                if(subElement is MultiplicityRange) {
                    return parseMultiplicityRange(subElement)
                }
            }
            return ""
        }

        private fun parseMultiplicityRange(element: MultiplicityRange) : String {
            val lowerBound = when(element.lowerBound) {
                null -> null
                else -> parseLiteral(element.lowerBound as LiteralExpression)
            }
            val upperBound = when(element.upperBound) {
                null -> null
                else -> parseLiteral(element.upperBound as LiteralExpression)
            }

            if(lowerBound == null && upperBound == null) {
                return ""
            } else if(lowerBound != null && upperBound != null) {
                return upperBound + ".." + lowerBound
            } else{
                if(upperBound!=null) {
                    return upperBound
                } else {
                    return lowerBound!!
                }
            }
        }

        private fun parseLiteral(element: LiteralExpression) : String {
            when(element) {
                is LiteralInfinity -> return "*"
                is LiteralInteger -> return element.value.toString()
                else -> return ""
            }
        }

        private fun parseUsageType(element: Usage): String {
            for(subElement in element.ownedRelationship) {
                if(subElement is FeatureTyping) {
                    return parseFeatureTyping(subElement)
                }
            }
            return ""
        }

        private fun parseFeatureTyping(element: FeatureTyping) : String {
            return element.general.declaredName.toString()
        }

        private fun parseInnerDiagramLink(element: Element, innerDiagram: InnerDiagram, nodeMap : MutableMap<String?, GeneralViewNotation>,linkMap : MutableMap<String?, Int>, father: CompositeGraphicalElement? = null) {
            if (element.declaredName != null && element !is Usage) {
                val cur = nodeMap[element.declaredName]
                if (father != null) {
                    if (linkMap[(father as GeneralViewNotation).name + "SolidDiamond" + element.declaredName] == null){
                        cur?.let { Link(it,father, ExtremityType.SolidDiamond) }?.let { innerDiagram.elements.add(it) }
                        linkMap[(father as GeneralViewNotation).name + "SolidDiamond" + element.declaredName] = 1
                    }
                }
                element.ownedRelationship.forEach {
                    parseInnerDiagramLink(it, innerDiagram, nodeMap,linkMap,cur)
                }
                if (element is OwningMembership) {
                    element.relatedElement.forEach {
                        parseInnerDiagramLink(it, innerDiagram, nodeMap,linkMap,cur)
                    }
                    element.ownedRelatedElement.forEach {
                        parseInnerDiagramLink(it, innerDiagram, nodeMap,linkMap,cur)
                    }
                }
            }else if(element is Redefinition){
                //todo:所有subClassName和superClassName别忘了加上数量信息后缀（未提及不加）
                val subClassName = getUsageAllName(element.owningRelatedElement!!)
                val superClassName = getUsageAllName(element.redefinedFeature)
                if (linkMap[subClassName + "TriangleWithLine" + superClassName] == null){
                    nodeMap[subClassName]?.let { nodeMap[superClassName]?.let { it1 ->
                        Link(it,
                            it1, ExtremityType.TriangleWithLine)
                    } }
                        ?.let { innerDiagram.elements.add(it) }
                    linkMap[subClassName + "TriangleWithLine" + superClassName] = 1
                }
            }
            else if(element is Subsetting){
                //todo:这里的superClassName可不考虑数量后缀
                val subClassName = getUsageAllName(element.owningRelatedElement!!)
                val superClassName = getUsageAllName(element.subsettedFeature)
                if (linkMap[subClassName + "Diamond" + superClassName] == null){
                    nodeMap[subClassName]?.let { nodeMap[superClassName]?.let { it1 ->
                        Link(it,
                            it1, ExtremityType.Diamond)
                    } }
                        ?.let { innerDiagram.elements.add(it) }
                    linkMap[subClassName + "Diamond" + superClassName] = 1
                }
            }else if(element is FeatureTyping){
                val subClassName = getUsageAllName( element.owningRelatedElement!!)
                val superClassName = element.type.declaredName
                if (linkMap[subClassName + "TriangleWithTwoPoints" + superClassName] == null){
                    nodeMap[subClassName]?.let { nodeMap[superClassName]?.let { it1 ->
                        Link(it,
                            it1, ExtremityType.TriangleWithTwoPoints)
                    } }
                        ?.let { innerDiagram.elements.add(it) }
                    linkMap[subClassName + "TriangleWithTwoPoints" + superClassName] = 1
                }
            }
            else if(element is Subclassification){
                val superClassName = element.superclassifier.declaredName
                if (father != null){
                    if(linkMap[(father as GeneralViewNotation).name + "Triangle" + element.declaredName] == null){
                        nodeMap[superClassName]?.let { father?.let { it1 -> Link(it1, it, ExtremityType.Triangle) } }
                            ?.let { innerDiagram.elements.add(it) }
                        linkMap[(father as GeneralViewNotation).name + "Triangle" + element.declaredName] = 1
                    }
                }
            }else if(element is Usage){
                val cur = nodeMap[getUsageAllName(element)]
                if (father != null){
                    if(linkMap[(father as GeneralViewNotation).name + "SolidDiamond" + element.declaredName] == null){
                        cur?.let { Link(it,father,ExtremityType.SolidDiamond) }?.let { innerDiagram.elements.add(it) }
                        linkMap[(father as GeneralViewNotation).name + "SolidDiamond" + element.declaredName] = 1
                    }
                }
                element.ownedRelationship.forEach {
                    parseInnerDiagramLink(it, innerDiagram, nodeMap,linkMap,cur)
                }
            } else {
                element.ownedRelationship.forEach {
                    parseInnerDiagramLink(it, innerDiagram, nodeMap,linkMap,father)
                }
                if (element is OwningMembership) {
                    element.relatedElement.forEach {
                        parseInnerDiagramLink(it, innerDiagram, nodeMap,linkMap,father)
                    }
                    element.ownedRelatedElement.forEach {
                        parseInnerDiagramLink(it, innerDiagram, nodeMap,linkMap,father)
                    }
                }
            }
        }

        /**
         * Translates feature stereotype elements into corresponding string labels.
         *
         * @param element The feature element.
         * @return The string representation of the feature stereotype.
         */
        private fun transFeatureStereo(element: Element) : String {
            return when (element) {
                is AttributeUsageImpl -> "attributes"
                is PerformActionUsageImpl -> "actions"
                is TransitionUsageImpl -> "transitions"
                is StateUsageImpl -> "states"
                is PartUsageImpl -> "parts"
                is ExhibitStateUsageImpl -> "exhibit states"
                else -> "feature memberships"
            }
        }
    }
}