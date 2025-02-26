package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureMembership
import org.wse.modelcopilot.metamodel.generated.kerml.elements.OwningMembership
import org.wse.modelcopilot.metamodel.generated.kerml.elements.impl.PackageImpl
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.*
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.CompositeGraphicalElement
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.PackageNotation

class InstanceParse {
    companion object {
        fun parseRoot(instance: Element, defaultPackageDiagram: PackageNotation): CompositeGraphicalElement {
            var packageDiagram = defaultPackageDiagram

            for (namespace in instance.ownedRelationship) {
                for (element in namespace.relatedElement) {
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
            val stereo = transImpl2Stereo(element)
            if (type.contains("Usage")) {
                type = stereo + type.replace("Usage", "")
            }
            if (type.contains("Definition")) {
                type = stereo + type.replace("Definition", " def")
            }

            if (element is FeatureMembership
                && element.ownedRelatedElement.isNotEmpty() && !element.ownedRelatedElement[0].declaredName.isNullOrEmpty()
            ) {
                (father as GeneralViewNotation).addBody(
                    "feature memberships",
                    arrayListOf(element.ownedRelatedElement[0].declaredName.toString())
                )
            }

            if (element.declaredName != null && element !is Usage) {
                val cur = GeneralViewNotation(mutableListOf(type) , element.declaredName)
                defaultPackageDiagram.elements.add(cur)
                if (father != null) {
                    //todo:addLink
                    //defaultPackageDiagram.elements.add(Link(cur, father, ExtremityType.OWNED))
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


        private fun parsePackageImpl(element: PackageImpl): PackageNotation {
            val tmpPackageDiagram = PackageNotation(element.declaredName!!)
            return parseRoot(element, tmpPackageDiagram) as PackageNotation
        }

        private fun transImpl2Stereo(element: Element) : String{
            return when(element) {
                is ActionUsageImpl -> "action"
                is PartUsageImpl -> "part"
                is PartDefinitionImpl -> "part"
                is StateUsageImpl -> "states"
                is TransitionUsageImpl -> "state transition"
                is AttributeUsageImpl -> "attributes"
                else -> ""
            }
        }
    }
}