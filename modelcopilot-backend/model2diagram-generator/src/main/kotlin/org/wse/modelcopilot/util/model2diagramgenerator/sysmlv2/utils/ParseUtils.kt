package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils

class ParseUtils {
    companion object {
        fun removeQuotation(string : String?) : String? {
            if(string == null) return null
            if(string[0] == '\'') return string.substring(1, string.length-1)
            return string
        }

        fun transClassNameToStereo(string: String) : String {
            when(string) {

                else -> {
                    var string = string.lowercase()
                    if(string.contains("usage")) return string.replace("usage", "")
                    else return string.replace("definition", " def")
                }
            }
        }
    }
}