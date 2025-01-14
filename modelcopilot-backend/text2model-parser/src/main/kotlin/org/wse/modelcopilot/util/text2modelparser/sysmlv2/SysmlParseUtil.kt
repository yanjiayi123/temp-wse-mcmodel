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
            return when(str) {
                "entry" -> StateSubactionKind.ENTRY
                "do" -> StateSubactionKind.DO
                "exit" -> StateSubactionKind.EXIT
                else -> throw IllegalArgumentException()
            }
        }

        //TODO
        fun transitionFeatureKindFromStr(str: String): TransitionFeatureKind {
            return when(str) {
                "accept" -> TransitionFeatureKind.TRIGGER
                "if" -> TransitionFeatureKind.GUARD
                "do" -> TransitionFeatureKind.EFFECT
                else -> throw IllegalArgumentException()
            }
        }

        fun triggerKindFromStr(str: String): TriggerKind {
            return when(str) {
                "at" -> TriggerKind.AT
                "after" -> TriggerKind.AFTER
                "when" -> TriggerKind.WHEN
                else -> throw IllegalArgumentException()
            }
        }

        /**
         * Handling the superclass and subclass relationship in Subclassification
         * @param elementMap All elements indexed by name
         * @param list List of elements that need to be modified
         */
        fun parseSubclassification(elementMap: Map<String, Element>, list: List<Subclassification>, lineNumMap: Map<Element, Int>) {
            list.forEach{ subclassification ->
                subclassification.superclassifier.declaredName?.let { name ->
                    if (name in elementMap && elementMap[name] is Classifier) {
                        subclassification.superclassifier = elementMap[name] as Classifier
                    } else {
                        throw SemanticException("Use undefined superclass: '$name'", lineNumMap[subclassification])
                    }
                }
            }
        }

        /**
         * Handling the type property in FeatureTyping
         */
        fun parseFeatureTyping(elementMap: Map<String, Element>, list: List<FeatureTyping>, lineNumMap: Map<Element, Int>) {
            list.forEach { featureType ->
                featureType.type.declaredName?.let { name ->
                    if (name in elementMap && elementMap[name] is Type) {
                        featureType.type = elementMap[name] as Type
                    } else {
                        // typedBy 的对象不存在
                        throw SemanticException("Use undefined typed by: '$name'", lineNumMap[featureType])
                    }
                }
            }
        }

        /**
         * Handling feature chain
         */
        fun parseFeatureChain(elementMap: Map<String, Element>, list: List<Feature>, lineNumMap: Map<Element, Int>) {
            list.forEach { feature ->
                // 按顺序处理ownedRelationship中的FeatureChaining
                // 先获取所有FeatureChaining
                val featureChainingList = mutableListOf<FeatureChaining>()
                feature.ownedRelationship.forEach{
                    if (it is FeatureChaining) featureChainingList.add(it)
                }
                if (featureChainingList.size < 2) { // 数量检查
                    throw SemanticException("Feature ${feature.declaredName}'s feature chaining must have at least two elements", lineNumMap[feature])
                }

                // 处理第一个元素
                featureChainingList[0].chainingFeature.declaredName?.let { name ->
                    if (name in elementMap && elementMap[name] is Feature) {
                        featureChainingList[0].chainingFeature = elementMap[name] as Feature
                    } else {
                        throw SemanticException("Use undefined feature: '$name'", lineNumMap[feature])
                    }
                }
                // 处理后面的元素
                var parsedFeatureChain : String = featureChainingList[0].chainingFeature.declaredName!!
                var curFeature = featureChainingList[0].chainingFeature
                outer@ for (i in 1 until featureChainingList.size) {
                    parsedFeatureChain = parsedFeatureChain + '.' + featureChainingList[i].chainingFeature.declaredName
                    // 遍历上一个feature的所有membership
                    for (membership in curFeature.ownedRelationship) {
                        if (membership is Membership &&
                            membership.ownedRelatedElement.isNotEmpty() &&
                            membership.ownedRelatedElement[0].declaredName == featureChainingList[i].chainingFeature.declaredName) {
                            featureChainingList[i].chainingFeature = membership.ownedRelatedElement[0] as Feature
                            curFeature = featureChainingList[i].chainingFeature
                            continue@outer
                        }
                    }
                    throw SemanticException("Use undefined feature chain: '$parsedFeatureChain'", lineNumMap[feature])
                }
            }
        }

        /**
         * Handling the subsettedFeature property in Subsetting
         */
        fun parseSubsetting(elementMap: Map<String, Element>, list: List<Subsetting>, lineNumMap: Map<Element, Int>) {
            list.forEach { subsetting ->
                subsetting.subsettedFeature.declaredName?.let { name ->
                    if (name in elementMap && elementMap[name] is Feature) {
                        subsetting.subsettedFeature = elementMap[name] as Feature
                    } else {
                        throw SemanticException("Use undefined subsets: '$name'", lineNumMap[subsetting])
                    }
                }
            }
        }

        /**
         * Handling the referencedFeature property in ReferenceSubsetting
         */
        fun parseReferenceSubsetting(elementMap: Map<String, Element>, list: List<ReferenceSubsetting>, lineNumMap: Map<Element, Int>) {
            list.forEach { referenceSubsetting ->
                referenceSubsetting.referencedFeature.declaredName?.let { name ->
                    if (name in elementMap && elementMap[name] is Feature) {
                        referenceSubsetting.referencedFeature = elementMap[name] as Feature
                    } else {
                        throw SemanticException("Use undefined reference subsetting: '$name'", lineNumMap[referenceSubsetting])
                    }
                }
            }
        }

        /**
         * Handling the redefinedFeature property in Redefinition
         */
        fun parseRedefinition(elementMap: Map<String, Element>, list: List<Redefinition>, lineNumMap: Map<Element, Int>) {
            list.forEach { redefinition ->
                redefinition.redefinedFeature.declaredName?.let { name ->
                    if (name in elementMap && elementMap[name] is Feature) {
                        redefinition.redefinedFeature = elementMap[name] as Feature
                    } else {
                        throw SemanticException("Use undefined redefinition: '$name'", lineNumMap[redefinition])
                    }
                }
            }
        }
    }
}