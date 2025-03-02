package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureMembership
import org.wse.modelcopilot.metamodel.generated.kerml.elements.OwningMembership
import org.wse.modelcopilot.metamodel.generated.kerml.elements.impl.PackageImpl
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.*
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.notation.PackageNotation
import org.wse.modelcopilot.util.diagrambase.diagram.notation.link.Link
import org.wse.modelcopilot.util.diagrambase.diagram.notation.link.extremity.Extremity
import org.wse.modelcopilot.util.diagrambase.diagram.notation.link.extremity.OwnedExtremity

class InstanceParse {
    companion object {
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
                    "feature memberships",
                    arrayListOf(element.ownedRelatedElement[0].declaredName.toString())
                )
            }

            if (element.declaredName != null && element !is Usage) {
                val cur = GeneralViewNotation(mutableListOf(type) , element.declaredName)
                defaultPackageDiagram.elements.add(cur)
                if (father != null) {
                    father.innerDiagram.add(cur)
                    father.innerDiagram.add(Link(OwnedExtremity(0.0)))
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
    }
}