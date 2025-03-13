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
    }
}