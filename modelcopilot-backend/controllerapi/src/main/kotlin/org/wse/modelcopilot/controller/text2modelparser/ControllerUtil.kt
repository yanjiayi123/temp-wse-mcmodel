package org.wse.modelcopilot.controller.text2modelparser

import org.wse.modelcopilot.controller.text2modelparser.dto.SysMLV2ModelDto
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*

class ControllerUtil private constructor() {
    companion object {
        /**
         * Recursively construct a structure tree for json use from model instance.
         * @param element model instance element
         * @param father father node in json tree
         */
        fun constructJsonTree(path: String, element: Element, father: SysMLV2ModelDto) {
            val type = element::class.simpleName!!.substring(0, element::class.simpleName!!.length - 4)

            if (JSON_TYPES.contains(type) && element.declaredName != null) {
                val curNode = SysMLV2ModelDto(path, element.declaredName!!, type)
                father.children.add(curNode)
                element.ownedRelationship.forEach {
                    constructJsonTree(path, it, curNode)
                }
                if (element is OwningMembership) {
                    element.relatedElement.forEach {
                        constructJsonTree(path, it, curNode)
                    }
                    element.ownedRelatedElement.forEach {
                        constructJsonTree(path, it, curNode)
                    }
                }
            } else {
                element.ownedRelationship.forEach {
                    constructJsonTree(path, it, father)
                }
                if (element is OwningMembership) {
                    element.relatedElement.forEach {
                        constructJsonTree(path, it, father)
                    }
                    element.ownedRelatedElement.forEach {
                        constructJsonTree(path, it, father)
                    }
                }
            }
        }

        // The type of nodes displayed in the json tree
        private val JSON_TYPES = hashSetOf(
            "Namespace",
            "PartDefinition",
            "PartUsage",
            "AttributeDefinition",
            "AttributeUsage",
            "EnumerationDefinition",
            "EnumerationUsage",
            "Package"
        )

    }
}