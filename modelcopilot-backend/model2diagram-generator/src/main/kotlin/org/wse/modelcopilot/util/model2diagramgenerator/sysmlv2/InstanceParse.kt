package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureMembership
import org.wse.modelcopilot.metamodel.generated.kerml.elements.OwningMembership
import org.wse.modelcopilot.metamodel.generated.kerml.elements.impl.PackageImpl
import org.wse.modelcopilot.metamodel.generated.kerml.elements.impl.SubclassificationImpl
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.AttributeUsageImpl
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.EnumerationDefinitionImpl
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.PerformActionUsageImpl
import org.wse.modelcopilot.util.diagrambase.diagram.enum.ExtremityType
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.notation.link.Link
import org.wse.modelcopilot.util.diagrambase.diagram.notation.InnerDiagram
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.PackageNotation

/**
 * The `InstanceParse` class is responsible for parsing SysML v2 model elements
 * and transforming them into a graphical diagram representation.
 */
class InstanceParse {
    companion object {
        private val innerDiagram = InnerDiagram()
        private val nodeMap : MutableMap<String?, GeneralViewNotation> = mutableMapOf()

        /**
         * Parses the root element and generates a composite graphical representation.
         * @param instance The root element to parse.
         * @param defaultPackageDiagram The default package diagram.
         * @return A composite graphical element representing the parsed diagram.
         */
        fun parseRoot(instance: Element, defaultPackageDiagram: PackageNotation): CompositeGraphicalElement {
            var packageDiagram = defaultPackageDiagram

            for (namespace in instance.ownedRelationship) {
                for (element in namespace.ownedRelatedElement) {
                    when (element) {
                        is PackageImpl -> {
                            packageDiagram = parsePackageImpl(element)
                        }
                        else -> parseElement(element, defaultPackageDiagram)
                    }
                }
            }
            return packageDiagram
        }

        /**
         * Recursively parses a model element and constructs its graphical representation.
         * @param element The element to be parsed.
         * @param defaultPackageDiagram The default package diagram.
         * @param father The parent graphical element (if any).
         */
        private fun parseElement(element: Element, defaultPackageDiagram: PackageNotation, father: CompositeGraphicalElement? = null) {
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
                if (father != null) {
                    innerDiagram.elements.add(Link(father,cur,ExtremityType.SolidDiamond))
                }
                element.ownedRelationship.forEach {
                    parseElement(it, defaultPackageDiagram, cur)
                }
                if (element is OwningMembership) {
                    element.relatedElement.forEach {
                        parseElement(it, defaultPackageDiagram, cur)
                    }
                    element.ownedRelatedElement.forEach {
                        parseElement(it, defaultPackageDiagram, cur)
                    }
                }
            } else if(element is SubclassificationImpl){
                val superClassName = element.superclassifier.declaredName
                nodeMap[superClassName]?.let { father?.let { it1 -> Link(it, it1,ExtremityType.SolidDiamond) } }
                    ?.let { innerDiagram.elements.add(it) }
            }
            else {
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

        /**
         * Parses a package implementation and returns a corresponding package notation.
         * @param element The package element to be parsed.
         * @return A `PackageNotation` representing the parsed package.
         */
        private fun parsePackageImpl(element: PackageImpl): PackageNotation {
            val tmpPackageDiagram = PackageNotation(element.declaredName!!)
            val packageNotation : PackageNotation = parseRoot(element, tmpPackageDiagram) as PackageNotation
            packageNotation.setInnerDiagram(innerDiagram)
            return packageNotation
        }

        /**
         * Converts an element into its corresponding stereotype.
         * @param element The element whose stereotype needs to be determined.
         * @return The stereotype as a string.
         */
        private fun transFeatureStereo(element: Element) : String {
            return when(element){
                is AttributeUsageImpl -> "attributes"
                is PerformActionUsageImpl -> "actions"
                else -> "feature memberships"
            }
        }
    }
}