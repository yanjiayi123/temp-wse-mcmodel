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
         * Handling feature chain
         */
        fun parseFeatureChain(feature: Feature, decl: Decl) {
            // 按顺序处理ownedRelationship中的FeatureChaining
            // 先获取所有FeatureChaining
            val featureChainingList = mutableListOf<FeatureChaining>()
            feature.ownedRelationship.forEach{
                if (it is FeatureChaining) featureChainingList.add(it)
            }
            if (featureChainingList.size < 2) { // 数量检查
                throw SemanticException("Feature ${feature.declaredName}'s feature chaining must have at least two elements", decl.lineNumber)
            }

            //处理第一个元素
            val name = featureChainingList[0].chainingFeature.declaredName
            if (name != null) {
                val results = decl.scope.lookup(name).mapNotNull { it as? Feature }
                if (results.isNotEmpty()) {
                    featureChainingList[0].chainingFeature = results.first()
                } else {
                    throw SemanticException("Use undefined feature: '$name'", decl.lineNumber)
                }
            }

            //处理后面的元素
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
                throw SemanticException("Use undefined feature chain: '$parsedFeatureChain'", decl.lineNumber)
            }
        }


    }
}