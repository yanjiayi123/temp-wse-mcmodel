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
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.InnerDiagram
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.PackageNotation

class InstanceParse {
    companion object {
        private val innerDiagram = InnerDiagram()
        private val nodeMap : MutableMap<String?, GeneralViewNotation> = mutableMapOf()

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
//                defaultPackageDiagram.elements.add(cur)
                innerDiagram.elements.add(cur)
                nodeMap[element.declaredName] = cur
                if (father != null) {
//                    innerDiagram.elements.add(cur)
                    innerDiagram.elements.add(Link(father,cur,ExtremityType.COMPOSITE))
//                    father.innerDiagram.add(cur)
//                    father.innerDiagram.add(Link(father,cur,OwnedExtremity(0.0)))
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
                nodeMap[superClassName]?.let { father?.let { it1 -> Link(it, it1,ExtremityType.COMPOSITE) } }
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


        private fun parsePackageImpl(element: PackageImpl): PackageNotation {
            val tmpPackageDiagram = PackageNotation(element.declaredName!!)
            val packageNotation : PackageNotation = parseRoot(element, tmpPackageDiagram) as PackageNotation
            packageNotation.setInnerDiagram(innerDiagram)
            return packageNotation
        }

        private fun transFeatureStereo(element: Element) : String {
            return when(element){
                is AttributeUsageImpl -> "attributes"
                is PerformActionUsageImpl -> "actions"
                else -> "feature memberships"
            }
        }
    }
}