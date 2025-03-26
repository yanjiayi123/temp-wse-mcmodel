package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Annotation
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Comment
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Documentation
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.ConnectionUsageImpl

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
                is SuccessionAsUsage -> return "successions"
                is AllocationUsage -> return "allocations"
                is InterfaceUsage -> return "interfaces"
                is ConnectionUsage -> return "connections"
                is ReferenceUsage -> {
                    if(element.direction !=null ){
                        return "directed features"
                    }
                    return "others"
                }
                is AnalysisCaseUsage -> return "analyses"
                is VerificationCaseUsage -> return "verifications"
                is IncludeUseCaseUsage -> return "include use cases"
                is ViewUsage -> return "views"
                is RenderingUsage -> return "rendering"
                is UseCaseUsage -> return "use cases"
                is Documentation -> return "docs"
                is EnumerationUsage -> return "enums"
                is AttributeUsage -> return "attributes"
                is PartUsage ->{
//                    if (element.isIndividual == true){
//                        return "individuals"
//                    }
                    return "parts"
                }
                is ItemUsage -> return "items"
                is PortUsage ->{
//                    if (element.isEnd == true){
//                        return "ends"
//                    }
                    return "ports"
                }
                is ExhibitStateUsage -> return "exhibit states"

                is TransitionUsage -> return "transitions"
                is CalculationUsage -> return "calcs"
                is SatisfyRequirementUsage -> return "satisfy requirements"
                is AssertConstraintUsage -> return "assert constraints"

                is RequirementUsage ->{
                    return "requirements"
                }
                is ConstraintUsage -> return "constraints"

                is StateUsage ->{
                    return "states"
                }
                is FlowConnectionUsage -> return "flows"

                is PerformActionUsage -> return "perform actions"
                is ActionUsage -> return "actions"

                is OccurrenceUsage ->{
//                    return if (element.isIndividual==true && element.portionKind == null){
//                        "individuals"
//                    } else if(element.portionKind==PortionKind.TIMESLICE){
//                        "timeslices"
//                    } else if(element.portionKind==PortionKind.SNAPSHOT){
//                        "snapshots"
//                    } else{
//                        "occurrences"
//                    }
                    return "occurrences"
                }

            }
            return "others"
        }

        fun transMembershipToCompartmentName(string: String): String {
            return when (string) {
                "ElementFilterMembership" -> "filters"
                "RequirementVerificationMembership" -> "verifies"
                "ObjectiveMembership" -> "objects"
                "SubjectMembership" -> "subjects"
                "StakeholderMembership" -> "stakeholders"
                "FramedConcernMembership" -> "frames"
                "ActorMembership" -> "actors"
                "MembershipExpose" -> "exposes"
                else -> string
            }
        }
    }
}