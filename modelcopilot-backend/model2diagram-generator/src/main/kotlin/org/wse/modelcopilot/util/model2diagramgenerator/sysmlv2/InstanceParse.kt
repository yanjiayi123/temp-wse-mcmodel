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
                                parseInnerDiagramLink(element, defaultInnerDiagram, defaultNodeMap)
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
                        parseInnerDiagramLink(instance, defaultInnerDiagram, defaultNodeMap)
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
                for (namespace in packageElement.ownedRelationship) {
                    for (element in namespace.ownedRelatedElement) {
                        parseInnerDiagramNode(element, innerDiagram, nodeMap)
                    }
                }
                for (namespace in packageElement.ownedRelationship) {
                    for (element in namespace.ownedRelatedElement) {
                        parseInnerDiagramLink(element, innerDiagram, nodeMap)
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
                (father as GeneralViewNotation).addBody(
                    transFeatureStereo(element.ownedRelatedElement[0]),
                    arrayListOf(element.ownedRelatedElement[0].declaredName.toString())
                )
            }

            if (element is EnumerationDefinitionImpl){
                val cur = GeneralViewNotation(mutableListOf(type) , element.declaredName)
                innerDiagram.elements.add(cur)
                nodeMap[element.declaredName] = cur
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
                innerDiagram.elements.add(cur)
                nodeMap[element.declaredName] = cur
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
                val cur = GeneralViewNotation(mutableListOf(type) , element.declaredName)
                if (father == null){
                    innerDiagram.elements.add(cur)
                    nodeMap[element.declaredName] = cur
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

        private fun parseInnerDiagramLink(element: Element, innerDiagram: InnerDiagram, nodeMap : MutableMap<String?, GeneralViewNotation>, father: CompositeGraphicalElement? = null) {
            if (element.declaredName != null && element !is Usage) {
                val cur = nodeMap[element.declaredName]
                if (father != null) {
                    cur?.let { Link(it,father, ExtremityType.SolidDiamond) }?.let { innerDiagram.elements.add(it) }
                }
                element.ownedRelationship.forEach {
                    parseInnerDiagramLink(it, innerDiagram, nodeMap,cur)
                }
                if (element is OwningMembership) {
                    element.relatedElement.forEach {
                        parseInnerDiagramLink(it, innerDiagram, nodeMap,cur)
                    }
                    element.ownedRelatedElement.forEach {
                        parseInnerDiagramLink(it, innerDiagram, nodeMap,cur)
                    }
                }
            }else if(element is Redefinition){
                val superClassName = element.redefinedFeature.declaredName
                nodeMap[superClassName]?.let { father?.let { it1 -> Link(it1, it, ExtremityType.TriangleWithLine) } }
                    ?.let { innerDiagram.elements.add(it) }
            }
            else if(element is Subsetting){
                val superClassName = element.subsettedFeature.declaredName
                nodeMap[superClassName]?.let { father?.let { it1 -> Link(it1, it, ExtremityType.Diamond) } }
                    ?.let { innerDiagram.elements.add(it) }
            }else if(element is FeatureTyping){
                val subClassName = element.owningRelatedElement?.declaredName
                val superClassName = element.type.declaredName
                nodeMap[subClassName]?.let { nodeMap[superClassName]?.let { it1 ->
                    Link(it,
                        it1, ExtremityType.TriangleWithTwoPoints)
                } }
                    ?.let { innerDiagram.elements.add(it) }
            }
            else if(element is Subclassification){
                val superClassName = element.superclassifier.declaredName
                nodeMap[superClassName]?.let { father?.let { it1 -> Link(it1, it, ExtremityType.Triangle) } }
                    ?.let { innerDiagram.elements.add(it) }
            }else if(element is Usage){
                val cur = nodeMap[element.declaredName]
                element.ownedRelationship.forEach {
                    parseInnerDiagramLink(it, innerDiagram, nodeMap,cur)
                }
            } else {
                element.ownedRelationship.forEach {
                    parseInnerDiagramLink(it, innerDiagram, nodeMap,father)
                }
                if (element is OwningMembership) {
                    element.relatedElement.forEach {
                        parseInnerDiagramLink(it, innerDiagram, nodeMap,father)
                    }
                    element.ownedRelatedElement.forEach {
                        parseInnerDiagramLink(it, innerDiagram, nodeMap,father)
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