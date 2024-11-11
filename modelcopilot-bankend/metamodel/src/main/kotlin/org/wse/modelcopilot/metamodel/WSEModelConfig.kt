package org.wse.modelcopilot.metamodel

class WSEModelConfig {

    companion object{

        var generatedMetamodelPath = "org.wse.modelcopilot.metamodel.generated"

        var sysmlv2ElementsPath = "$generatedMetamodelPath.sysmlv2.elements"

        var sysmlv2ConverterPath = "$generatedMetamodelPath.sysmlv2.converter"

        var ast2SysMLV2ModelConverterName = "AST2SysMLV2Converter"
    }

}