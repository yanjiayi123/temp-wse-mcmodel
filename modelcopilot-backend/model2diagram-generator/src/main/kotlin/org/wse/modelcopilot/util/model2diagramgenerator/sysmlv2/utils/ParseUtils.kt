package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Documentation
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*

class ParseUtils {
    companion object {
        fun removeQuotation(string: String?): String? {
            if (string == null) return null
            if (string[0] == '\'') return string.substring(1, string.length - 1)
            return string
        }

        fun transClassNameToStereo(string: String): MutableList<String> {
            val result = mutableListOf<String>()
            when (string) {
                "EnumerationDefinition" -> {
                    result.add("variation")
                    result.add("enum def")
                }

                else -> {
                    var string = string.lowercase()
                    if (string.contains("usage")) {
                        result.add(string.replace("usage", ""))
                    } else {
                        result.add(string.replace("definition", " def"))
                    }
                }
            }
            return result
        }

        fun transElement2CompartmentName(element: Element): String {
            when (element) {
                is ReferenceUsage -> {
                    if(element.direction !=null ){
                        return "directed features"
                    }
                    return "others"
                }
                is AnalysisCaseUsage -> return "analyses"
                is VerificationCaseUsage -> return "verifications"
                is IncludeUseCaseUsage -> return "includes"
                is ViewUsage -> return "views"
                is RenderingUsage -> return "renderings"
                is UseCaseUsage -> return "use cases"
                is InterfaceUsage -> return "interfaces"
                is Documentation -> return "docs"
                is EnumerationUsage -> return "enums"
                is AttributeUsage -> return "attributes"
                is PartUsage ->{
                    val prefix = if (element.isIndividual == true) "individual " else ""

                    return prefix+"parts"
                }
                is ItemUsage -> return "items"
                is PortUsage ->{
                    if (element.isEnd == true){
                        return "ends"
                    }
                    return "ports"
                }
                is ExhibitStateUsage -> return "exhibit states"
                is SuccessionAsUsage -> return "successions"
                is TransitionUsage -> return "transitions"
                is CalculationUsage -> return "calcs"
                is SatisfyRequirementUsage -> return "satisfies"
                is AssertConstraintUsage -> return "asserts"

                is RequirementUsage ->{

                    return "requirements"
                }


                is ConstraintUsage -> return "constraints"

                is StateUsage ->{
                    return "states"
                }
                is PerformActionUsage -> return "perform actions"
                is ActionUsage -> return "actions"

                is OccurrenceUsage ->{
                    return if (element.isIndividual==true && element.portionKind == null){
                        "individual occurrences"
                    } else if(element.portionKind==PortionKind.TIMESLICE){
                        "timeslices"
                    } else if(element.portionKind==PortionKind.SNAPSHOT){
                        "snapshots"
                    } else{
                        "occurrences"
                    }
                }

            }
            return "others"
        }

        fun transMembershipToCompartmentName(string: String): String {
            return when (string) {
                "FramedConcernMembership" -> "frames"
                "ActorMembership" -> "actors"
                "MembershipExpose" -> "exposes"
                else -> string
            }
        }
    }
}