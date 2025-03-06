package org.wse.modelcopilot.metamodel

class WSEModelConfig {

    companion object{

        /**
         * where elements are generated
         */
        var generatedMetamodelPath = "org.wse.modelcopilot.metamodel.generated"

        /**
         * kerml
         */
        var kermlElementsPath = "$generatedMetamodelPath.kerml.elements"

        /**
         * sysml v2
         */
        var sysmlv2ElementsPath = "$generatedMetamodelPath.sysmlv2.elements"

        /**
         * converter for sysmlv2
         */
        var sysmlv2ConverterPath = "$generatedMetamodelPath.sysmlv2.converter"

        /**
         * class name for sysml v2 converter
         */
        var ast2SysMLV2ModelConverterName = "AST2SysMLV2Converter"
    }

}