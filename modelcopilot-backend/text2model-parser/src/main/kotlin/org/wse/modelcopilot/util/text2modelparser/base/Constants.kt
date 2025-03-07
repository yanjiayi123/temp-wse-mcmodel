package org.wse.modelcopilot.util.text2modelparser.base

/// SysMLV2库根目录 访问资源时对应src/main/resources/sysmlv2
const val SYSMLV2_LIBRARY_RESOURCES_PATH = "sysmlv2"

/// 系统库中保存索引的json文件的名称
const val LIBRARY_JSON_FILE_NAME = ".meta.json"

/// 系统库中保存索引的json文件的索引属性名
const val LIBRARY_JSON_INDEX_PROPERTY = "index"

const val NAMESPACE_OPERATOR = "::"

enum class CodeFileType {
    KERML, SYSMLV2
}

// 所有系统库
val ALL_LIBRARIES : Set<String> = setOf("Base", "ScalarValues",
    "Collections", "VectorValues",
    "BaseFunctions",
    "BooleanFunctions",
    "CollectionFunctions",
    "ComplexFunctions",
    "ControlFunctions",
    "DataFunctions",
    "IntegerFunctions",
    "NaturalFunctions",
    "NumericalFunctions",
    "OccurrenceFunctions",
    "RationalFunctions",
    "RealFunctions",
    "ScalarFunctions",
    "SequenceFunctions",
    "StringFunctions",
    "TrigFunctions",
    "VectorFunctions",
    "Clocks",
    "ControlPerformances",
    "FeatureReferencingPerformances",
    "KerML",
    "Links",
    "Metaobjects",
    "Objects",
    "Observation",
    "Occurrences",
    "Performances",
    "SpatialFrames",
    "StatePerformances",
    "Transfers",
    "TransitionPerformances",
    "Triggers"
)

// 目前支持的系统库
//TODO 删除
val SUPPORTED_LIBRARIES : Set<String> = setOf("Base", "ScalarValues")