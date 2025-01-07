package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.util.text2modelparser.exceptions.SemanticException

class SysmlParseUtil private constructor() {
    companion object {
        fun visibilityFromStr(str: String): VisibilityKind{
            return when(str){
                "public" -> VisibilityKind.PUBLIC
                "private" -> VisibilityKind.PRIVATE
                "protected" -> VisibilityKind.PROTECTED
                else -> throw IllegalArgumentException()
            }
        }

        fun featureDirectionFromStr(str:String): FeatureDirectionKind{
            return when(str){
                "in" -> FeatureDirectionKind.IN
                "out" ->FeatureDirectionKind.OUT
                "inout" ->FeatureDirectionKind.INOUT
                else -> throw IllegalArgumentException()
            }
        }

        fun portionKindFromStr(str: String): PortionKind {
            return when(str){
                "snapshot" -> PortionKind.SNAPSHOT
                "timeslice" -> PortionKind.TIMESLICE
                else -> throw IllegalArgumentException()
            }
        }

        fun stateSubactionKindFromStr(str: String): StateSubactionKind {
            return when(str){
                "entry" -> StateSubactionKind.ENTRY
                "do" -> StateSubactionKind.DO
                "exit" -> StateSubactionKind.EXIT
                else -> throw IllegalArgumentException()
            }
        }

        /**
         * Handling the superclass and subclass relationship in Subclassification
         * @param elements All elements in the sysml code to be parsed
         */
        fun parseSubclassification(elements: List<Element>) {
            //TODO 应该在每个元素可访问的区间中搜索而不是所有元素中
            //TODO 用map
            elements.forEach { subclassification ->
                if (subclassification is Subclassification) {
                    // check superclassifier
                    subclassification.superclassifier.declaredName?.let { superclassName ->
                        val superclass = elements.find { it.declaredName == superclassName }
                        if (superclass is Classifier) {
                            // find successful
                            subclassification.superclassifier = superclass
                        } else {
                            // not find
                            throw SemanticException("Use undefined superclass: '$superclassName'")
                        }
                    }

                    //TODO subclassifier
                }
            }
        }

        /**
         * Recursively construct a structure tree for json use from model instance.
         * @param element model instance element
         * @param father father node in json tree
         */
        fun constructJsonTree(path: String, element: Element, father: SysmlDto) {
            val type = element::class.simpleName!!.substring(0 , element::class.simpleName!!.length - 4)

            if (JSON_TYPES.contains(type)) {
                if (element.declaredName != null) {
                    val curNode = SysmlDto(path, element.declaredName!!, type, father)
                    father.children.add(curNode)
                    element.ownedRelationship.forEach {
                        constructJsonTree(path, it, curNode)
                    }
                    if (element is OwningMembership) {
                        element.relatedElement.forEach {
                            constructJsonTree(path, it, curNode)
                        }
                    }
                }
            }
            element.ownedRelationship.forEach {
                constructJsonTree(path, it, father)
            }
            if (element is OwningMembership) {
                element.relatedElement.forEach {
                    constructJsonTree(path, it, father)
                }
            }
        }

        // The type of nodes displayed in the json tree
        private val JSON_TYPES = hashSetOf("Namespace", "PartDefinition", "PartUsage")
    }
}