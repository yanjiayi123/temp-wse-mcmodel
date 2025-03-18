package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils

class ParseUtils {
    companion object {
        fun removeQuotation(string : String?) : String? {
            if(string == null) return null
            if(string[0] == '\'') return string.substring(1, string.length-1)
            return string
        }

        fun transClassNameToStereo(string: String) : MutableList<String>  {
            val result = mutableListOf<String>()
            when(string) {
                "EnumerationDefinition"  ->{
                    result.add("variation")
                    result.add("enum def")
                }
                else -> {
                    var string = string.lowercase()
                    if(string.contains("usage")){
                        result.add(string.replace("usage", ""))
                    }
                    else{
                        result.add(string.replace("definition", " def"))
                    }
                }
            }
            return result
        }

        fun transClassNameToCompartmentName(string: String) : String {
            return when(string) {
                "EnumerationUsage" -> "enums"
                "AttributeUsage" -> "attributes"
                "TransitionUsage" -> "transitions"
                "ExhibitStateUsage" -> "exhibit states"
                "RequirementUsage" -> "requirements"
                "ReferenceUsage" -> "references"
                "ControlNode" -> "actions"
                "DecisionNode" -> "actions"
                "ForLoopActionUsage" -> "actions"
                "IfActionUsage" -> "actions"
                "ForkNode" -> "actions"
                "JoinNode" -> "actions"
                "LoopActionUsage" -> "actions"
                "MergeNode" -> "actions"
                "SendActionUsage" -> "actions"
                "SuccessionAsUsage" -> "successions"
                else -> string.replace(Regex("(?<=.)([A-Z])"), " $1") // 在非首字母的大写字母前加空格
                    .replace(Regex("Usage$"), "") // 移除 "Usage" 结尾
                    .lowercase() // 转换为小写
            }
        }

        fun transMembershipToCompartmentName(string: String) : String {
            return when(string) {
                "FramedConcernMembership" -> "frames"
                "ActorMembership" -> "actors"
                "MembershipExpose" -> "exposes"
                else -> string
            }
        }
    }
}