package org.wse.modelcopilot.handling.handlers

import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import org.wse.modelcopilot.handling.WSEGenerationType
import org.wse.modelcopilot.metamodel.WSEModelConfig
import org.wse.modelcopilot.handling.output.Line
import org.wse.modelcopilot.handling.output.Lines
import org.wse.modelcopilot.handling.language.kotlin.KotlinStatements
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths
import java.time.LocalDateTime

/**
 * handler for KerML and its extension, eg, SysML V2
 */
object KerMLExSchemaHandler {

    private const val KERML_METAMODEL_JSON = "schema/KerML.json"

    private const val KERML_METAMODEL_COMMENT_PREFIX = "https://www.omg.org/spec/KerML/20240201/"
    /**
     * path where a SysML v2 schema with json format is located
     */
    private const val SYSMLV2_METAMODEL_JSON = "schema/SysML.json"

    private const val SYSMLV2_METAMODEL_COMMENT_PREFIX = "https://www.omg.org/spec/SysML/20240201/"


    private const val KERML_METAMODEL_JSON_DEF_PATH = "\$defs"

    private const val KERML_METAMODEL_REF_PREFIX = "#/$KERML_METAMODEL_JSON_DEF_PATH/"

    private const val KERML_METAMODEL_JSON_MODEL_ELEMENT_PROPERTIES_PATH = "properties"

    private const val KERML_METAMODEL_JSON_MODEL_ELEMENT_ANY_OF = "anyOf"

    private const val MODEL_ELEMENT_ID_PATH = "\$id"


    private const val MODEL_ELEMENT_CLASS_FILE_SUFFIX = ".kt"

    private const val MODEL_ELEMENT_PROPERTY_TYPE_PATH = "type"
    private const val MODEL_ELEMENT_PROPERTY_REF_PATH = "\$ref"
    private const val MODEL_ELEMENT_PROPERTY_ARRAY_ITEMS_PATH = "items"
    private const val MODEL_ELEMENT_PROPERTY_ONEOF_PATH = "oneOf"
    private const val MODEL_ELEMENT_PROPERTY_COMMENT_PATH = "\$comment"

    private const val MODEL_ELEMENT_PROPERTY_TYPE_ARRAY_VALUE = "array"
    private const val MODEL_ELEMENT_PROPERTY_TYPE_OBJECT_VALUE = "object"
    private const val MODEL_ELEMENT_PROPERTY_TYPE_ENUM_VALUE = "enum"

    private const val MODEL_ELEMENT_PROPERTY_TYPE_STRING_VALUE = "string"
    private const val MODEL_ELEMENT_PROPERTY_TYPE_BOOLEAN_VALUE = "boolean"
    private const val MODEL_ELEMENT_PROPERTY_TYPE_INTEGER_VALUE = "integer"
    private const val MODEL_ELEMENT_PROPERTY_TYPE_NUMBER_VALUE = "number"
    private const val MODEL_ELEMENT_PROPERTY_TYPE_NULL_VALUE = "null"

    private const val REQUIRED_AST_NODE_ANTLR4 = "org.antlr.v4.runtime.RuleContext"

    private val builder = GsonBuilder().create()

    private val language = KotlinStatements()

    private val skippedModelElements = listOf("Identified")

    /**
     * generate metamodel elements to [dirToSave]
     */
    fun generate(
        dirToSave: String,
        fileSuffix: String = MODEL_ELEMENT_CLASS_FILE_SUFFIX,
        genType: WSEGenerationType = WSEGenerationType.GENERATE_SYSMLV2_METAMODEL) {

        when(genType){
            WSEGenerationType.GENERATE_KERML_METAMODEL -> generateKerML(dirToSave, fileSuffix)
            WSEGenerationType.GENERATE_SYSMLV2_METAMODEL -> generateSysML(dirToSave, fileSuffix, false)
            WSEGenerationType.GENERATE_KERML_SYSMLV2_METAMODEL -> generateSysML(dirToSave, fileSuffix, true)
            WSEGenerationType.GENERATE_AST_TO_MODEL_CONVERTOR -> generateSysMLV2Converter(dirToSave, fileSuffix)
        }

    }

    fun generateKerML(dirToSave: String, fileSuffix: String) : Pair<String, List<String>>{
        val customizedNullableProperties = mutableMapOf("Feature" to mutableListOf("featureTarget"))
        return generateMetamodel(dirToSave, fileSuffix, WSEModelConfig.kermlElementsPath, KERML_METAMODEL_JSON, KERML_METAMODEL_COMMENT_PREFIX,null, customizedNullableProperties)
    }

    fun generateSysML(dirToSave: String, fileSuffix: String, needKerML: Boolean){
        val ancestorModels = if (needKerML) mutableMapOf(generateKerML(dirToSave, fileSuffix)) else null

        val customizedNullableProperties = mutableMapOf(
            "Feature" to mutableListOf("featureTarget"),
            "PortConjugation" to mutableListOf("conjugatedPortDefinition")
        )
        generateMetamodel(dirToSave, fileSuffix, WSEModelConfig.sysmlv2ElementsPath, SYSMLV2_METAMODEL_JSON, SYSMLV2_METAMODEL_COMMENT_PREFIX,ancestorModels, customizedNullableProperties)
    }

    private fun generateMetamodel(dirToSave: String, fileSuffix: String, packageInfo: String, jsonfilePathInfo: String, commentPrefix : String, ancestorModels: MutableMap<String, List<String>>?,customizedNullableProperties: MutableMap<String, MutableList<String>>?): Pair<String, List<String>>{

        validatePackageInfo(packageInfo)
        removeFilesIfExists(dirToSave, packageInfo)

        val jsonSchema = loadModelWithJsonSchema(jsonfilePathInfo)
        return packageInfo to generate(jsonSchema, packageInfo, dirToSave, fileSuffix, commentPrefix, ancestorModels,customizedNullableProperties)
    }

    fun generateSysMLV2Converter(dirToSave: String, fileSuffix: String){
        val packageInfo = WSEModelConfig.sysmlv2ConverterPath

        validatePackageInfo(packageInfo)
        removeFilesIfExists(dirToSave, packageInfo)

        val jsonSchema = loadModelWithJsonSchema(SYSMLV2_METAMODEL_JSON)

        generateConverterHandler(jsonSchema, packageInfo, dirToSave, fileSuffix,WSEModelConfig.ast2SysMLV2ModelConverterName)
    }

    private fun loadModelWithJsonSchema(path: String) : JsonObject{
        val jsonSchemaAsString = (this::class.java.classLoader.getResourceAsStream(path)
            ?: throw IllegalStateException("Cannot find SysML V2 schema with the given path $path")).bufferedReader()
            .use { it.readText() }

        return loadJsonSchema(jsonSchemaAsString)
    }


    /**
     * the handler to generate templates of converter for supporting
     * construction of model instances based on parsed textual model
     */
    fun generateConverterHandler(
        schemaObject: JsonObject,
        packageInfo: String,
        dirToSave: String,
        fileSuffix: String,
        converterName : String
    ) {

        val dirToSaveClass = getDirToSaveClass(dirToSave, packageInfo)
        val lines = Lines(dirToSave = dirToSaveClass, fileName = converterName, fileSuffix = fileSuffix)


        // package
        lines.add(Line(language.definePackage(packageInfo)))

        // imports
//        lines.addEmptyLine()
//        lines.add(Line(language.declareImport(REQUIRED_AST_NODE_ANTLR4)))
//        lines.add(Line(language.declareImport("${WSEModelConfig.sysmlv2ElementsPath}.*")))

        // add comments
        lines.addEmptyLine()
        lines.addLinesWithStartToken(
            startTokenAtBegin = language.blockCommentStartToken(),
            startTokenInMiddle = language.blockCommentMiddleToken(),
            startTokenAtEnd = language.blockCommentEndToken(),
            lines = listOf(
                "This converter namely $converterName is automatically generated at ${LocalDateTime.now()}",
                "This provides a list of methods which are needed to implement for facilitating transformation from antlr4 AST to SysMLV2 model"
            )
        )

        // add interface
        lines.addEmptyLine()
        lines.add(Line(language.declareInterface(converterName)))

        lines.block {

            val nodeDataType = REQUIRED_AST_NODE_ANTLR4.split(".").last()

            schemaObject
                .get(KERML_METAMODEL_JSON_DEF_PATH)
                .asJsonObject
                .entrySet()
                .forEach { e ->
                    // add fun
                    lines.addEmptyLine()
                    lines.add(Line(language.declareMethod(
                        name = "node2${e.key}",
                        variables = listOf(language.declareArgument(name = "node", datatype = REQUIRED_AST_NODE_ANTLR4)),
                        returnType = "${WSEModelConfig.sysmlv2ElementsPath}.${e.key}",
                    )))
                }
        }


        lines.writeToFile()
    }


    private fun removeFilesIfExists(path: String, packageInfo: String) {
        val dirToSaveClass = getDirToSaveClass(path, packageInfo)

        val dir = Paths.get(dirToSaveClass)
        if (Files.exists(dir))
            dir.toFile().deleteRecursively()
    }

    fun loadJsonSchema(jsonSchema: String): JsonObject {
        return builder.fromJson(jsonSchema, JsonObject::class.java)
    }

    /**
     * generate metamodel elements based on
     * given specification
     *
     * @param schemaObject the specification specified with JSON
     * @param packageInfo the package info of the generated model element
     * @param dirToSave where to save
     * @param fileSuffix the suffix of the generated scripts
     * @return elements have been created in this generation
     */
    fun generate(
        schemaObject: JsonObject,
        packageInfo: String,
        dirToSave: String,
        fileSuffix: String,
        commentPrefix: String,
        ancestorModels: MutableMap<String, List<String>>?,
        customizedNullableProperties: MutableMap<String, MutableList<String>>?
    ) : List<String>{

        val createdElements = mutableListOf<String>()

        val mapOfHierarchy = mutableMapOf<String, List<String>>()
        val fieldsMap = mutableMapOf<String, MutableList<String>>()

        extractHierarchyAndFieldsOfSchema(schemaObject, mapOfHierarchy, fieldsMap, commentPrefix, ancestorModels)

        schemaObject
            .get(KERML_METAMODEL_JSON_DEF_PATH)
            .asJsonObject
            .entrySet()
            .filterNot { skippedModelElements.contains(it.key) || existsInAncestorModels(it.key, ancestorModels) }
            .forEach { e ->

                val forceNullableProperties = getForceNullableProperties(e.key, mapOfHierarchy, customizedNullableProperties)
                val needImpl = createModelElementClass(
                    e.key,
                    e.value as JsonObject,
                    dirToSave,
                    packageInfo,
                    fileSuffix,
                    mapOfHierarchy,
                    fieldsMap,
                    forceNullableProperties,
                    commentPrefix,
                    ancestorModels,
                )
                if (needImpl){
                    createModelElementClassImpl(
                        e.key,
                        e.value as JsonObject,
                        dirToSave,
                        "${packageInfo}.impl",
                        packageInfo,
                        forceNullableProperties,
                        fileSuffix,
                        commentPrefix,
                        ancestorModels
                    )
                }
                createdElements.add(e.key)
            }

        return createdElements
    }

    private fun getForceNullableProperties(element: String, mapOfHierarchy: MutableMap<String, List<String>>, customizedNullableProperties: MutableMap<String, MutableList<String>>?) : MutableList<String>?{
        if (customizedNullableProperties == null) return null

        return customizedNullableProperties.firstNotNullOfOrNull {
            if (element == it.key || isChildOf(element, it.key, mapOfHierarchy))
                it.value
            else
                null
        }
    }

    fun validatePackageInfo(packageInfo: String): Boolean {
        //TODO need a regex to validate specified packageInfo
        return true
    }

    fun handlePackageInfoAsFilePath(packageInfo: String): String {
        return packageInfo.replace('.', File.separatorChar)
    }

    fun getDirToSaveClass(dirToSave: String, packageInfo: String): String {
        return "$dirToSave${if (dirToSave.endsWith(File.separatorChar)) "" else File.separatorChar}${
            handlePackageInfoAsFilePath(
                packageInfo
            )
        }"
    }

    /**
     * extract hierarchy in the specification,
     * we only extract the model elements which have children
     * @return a map from the element and its children
     */
    private fun extractHierarchyAndFieldsOfSchema(schemaObject: JsonObject, mapOfHierarchy: MutableMap<String, List<String>>, fieldsMap: MutableMap<String, MutableList<String>>, commentPrefix: String, ancestorModels: MutableMap<String, List<String>>?){

        schemaObject
            .get(KERML_METAMODEL_JSON_DEF_PATH)
            .asJsonObject
            .entrySet()
            .forEach { e ->
                extractHierarchyOfElementAndOwnFields(e.key, e.value as JsonObject, mapOfHierarchy, fieldsMap, commentPrefix, ancestorModels)
            }

    }

    private fun extractHierarchyOfElementAndOwnFields(elementName: String, modelElement: JsonObject, mapOfHierarchy: MutableMap<String, List<String>>, fieldsMap: MutableMap<String, MutableList<String>>, commentPrefix : String, ancestorModels: MutableMap<String, List<String>>?){
        val list = extractChildren(modelElement, commentPrefix, ancestorModels)
        if (!list.isNullOrEmpty()) {
            mapOfHierarchy[elementName] = list
        }
        if (!isEnumClass(modelElement)){
            val fields = getProperties(modelElement)
            fields?.entrySet()?.filter { !skippedProperty(it.key) }?.map { it.key }?.run {
                if (isNotEmpty()){
                    fieldsMap[elementName] = this.toMutableList()
                }
            }
        }

    }

    private fun extractChildren(modelElement: JsonObject, commentPrefix : String, ancestorModels: MutableMap<String, List<String>>?) : List<String>?{
        if (!modelElement.has(KERML_METAMODEL_JSON_MODEL_ELEMENT_ANY_OF)) return null
        return modelElement.getAsJsonArray(KERML_METAMODEL_JSON_MODEL_ELEMENT_ANY_OF)
            .filter { it is JsonObject && isPropertyRefObject(it as JsonObject)  }
            .map { parseRef(it as JsonObject, null, commentPrefix, ancestorModels) }.toList()
    }


    /**
     * @return own fields in the constructor of this model element
     */
    private fun createModelElementClass(
        className: String,
        modelElement: JsonObject,
        dirToSave: String,
        packageInfo: String,
        fileSuffix: String,
        mapOfHierarchy: MutableMap<String, List<String>>,
        fieldsMap: MutableMap<String, MutableList<String>>,
        forceNullableProperties: MutableList<String>?,
        commentPrefix: String,
        ancestorModels: MutableMap<String, List<String>>?
    ) : Boolean{

        val dirToSaveClass = getDirToSaveClass(dirToSave, packageInfo)
        val lines = Lines(dirToSave = dirToSaveClass, fileName = className, fileSuffix = fileSuffix)

        // package
        lines.add(Line(language.definePackage(packageInfo)))

        // imports


        // add comments
        lines.addEmptyLine()
        lines.addLinesWithStartToken(
            startTokenAtBegin = language.blockCommentStartToken(),
            startTokenInMiddle = language.blockCommentMiddleToken(),
            startTokenAtEnd = language.blockCommentEndToken(),
            lines = listOf(
                "This class namely $className is automatically generated at ${LocalDateTime.now()}",
                "More info can be conducted with ${getModelElementID(modelElement)}"
            )
        )

        // data class
        // add
        lines.addEmptyLine()
        val isEnum = isEnumClass(modelElement)


        if (isEnum){
            lines.add(Line(language.declareEnum(className)))
            lines.block("{", "}") {
                listItemsOfEnum(lines, modelElement)
            }
        }else{
            val fieldsInParents = fieldsMap.filter { getParents(className, mapOfHierarchy).contains(it.key) }
            lines.add(Line(language.declareInterface(className)))
            if (fieldsInParents.isNotEmpty())
                lines.append(": ${fieldsInParents.keys.joinToString(", ") { dataTypeWithPackage(it, determinePackageInfo(it, packageInfo, ancestorModels)) }}")
            val fieldsSchema = getProperties(modelElement)
            lines.block("{", "}", lineSeparatorAtLast = mapOfHierarchy[className].isNullOrEmpty()) {
                if (fieldsSchema != null) {
                    createModelElementProperty(
                        fieldsSchema,
                        fieldsInParents,
                        lines,
                        isInConstructor = false,
                        isOverride = false,
                        skipInheritFromParents = true,
                        packageInfo,
                        forceNullableProperties,
                        false,
                        commentPrefix,
                        ancestorModels
                    )
                }
            }

        }


        lines.writeToFile()

        return !isEnum

    }

    private fun existsInAncestorModels(elementName: String, ancestorModels: MutableMap<String, List<String>>?) : Boolean{
        if (ancestorModels == null) return false

        return ancestorModels.any { it.value.contains(elementName) }
    }

    private fun determinePackageInfo(elementName: String, packageInfo: String?, ancestorModels: MutableMap<String, List<String>>?): String?{
        if (ancestorModels == null) return packageInfo

        if (packageInfo == null) return null


        return ancestorModels.firstNotNullOfOrNull {
            if (it.value.contains(elementName)) it.key else null
        }?:packageInfo
    }


    /**
     * @return own fields in the constructor of this model element
     */
    private fun createModelElementClassImpl(
        className: String,
        modelElement: JsonObject,
        dirToSave: String,
        packageInfo: String,
        importPackageInfo: String,
        forceNullableProperties: MutableList<String>?,
        fileSuffix: String,
        commentPrefix: String,
        ancestorModels: MutableMap<String, List<String>>?
    ) {

        val dirToSaveClass = getDirToSaveClass(dirToSave, packageInfo)
        val lines = Lines(dirToSave = dirToSaveClass, fileName = className, fileSuffix = fileSuffix)

        // package
        lines.add(Line(language.definePackage(packageInfo)))

        // imports


        // add comments
        lines.addEmptyLine()
        lines.addLinesWithStartToken(
            startTokenAtBegin = language.blockCommentStartToken(),
            startTokenInMiddle = language.blockCommentMiddleToken(),
            startTokenAtEnd = language.blockCommentEndToken(),
            lines = listOf(
                "This class namely ${className}Impl is automatically generated at ${LocalDateTime.now()}",
                "More info can be conducted with ${getModelElementID(modelElement)}"
            )
        )

        // data class
        // add
        lines.addEmptyLine()
        lines.add(Line(language.declareClass(false,"${className}Impl")))

        val fieldsSchema = getProperties(modelElement)
        lines.block("(", ")") {
            if (fieldsSchema != null) {
                createModelElementProperty(
                    fieldsSchema,
                    emptyMap(),
                    lines,
                    isInConstructor = true,
                    isOverride = true,
                    skipInheritFromParents = false,
                    importPackageInfo,
                    forceNullableProperties,
                    true,
                    commentPrefix,
                    ancestorModels
                )
            }
        }
        lines.append(": ${dataTypeWithPackage(className, determinePackageInfo(className, importPackageInfo, ancestorModels))}")



        lines.writeToFile()


    }

    private fun getRoot(mapOfHierarchy: MutableMap<String, List<String>>) : Set<String>{
        val traversed = mutableListOf<String>()
        val root = mutableListOf<String>()
        for (element in mapOfHierarchy.keys){
            root.addAll(getRoot(element, traversed, mapOfHierarchy))
        }
        return root.toSet()
    }

    private fun getRoot(modelElement: String, traversed: MutableList<String>, mapOfHierarchy: MutableMap<String, List<String>>): List<String>{
        traversed.add(modelElement)
        val parent = getParents(modelElement, mapOfHierarchy)
        if (parent.isNotEmpty()) {
            return parent.filter { !traversed.contains(it) }.flatMap { getRoot(it, traversed, mapOfHierarchy) }
        }
        return mutableListOf(modelElement)
    }

    private fun getParents(modelElement: String, mapOfHierarchy: MutableMap<String, List<String>>) : Set<String>{
        return mapOfHierarchy.filter { it.value.contains(modelElement) }.keys
    }

    private fun isChildOf(child: String, target: String, mapOfHierarchy: MutableMap<String, List<String>>): Boolean{
        val ps = getParents(child, mapOfHierarchy)
        if (ps.isNullOrEmpty()) return false

        return ps.contains(target) || ps.any { p->
            isChildOf(p, target, mapOfHierarchy)
        }
    }

    /**
     * @return a list of info (field name to whether the field inherits from its parents) of field
     * eg, (foo, true) represents a field namely foo inherited from its parents
     */

    private fun createModelElementProperty(
        fieldsSchema: JsonObject,
        fieldsInParents: Map<String, List<String>>,
        lines: Lines,
        isInConstructor: Boolean,
        isOverride: Boolean,
        skipInheritFromParents: Boolean,
        packageInfo: String?,
        forceNullableProperties: MutableList<String>?,
        addDefaultValue: Boolean,
        commentPrefix: String,
        ancestorModels: MutableMap<String, List<String>>?
    ) {
        fieldsSchema
            .entrySet()
            .filter { !skippedProperty(it.key) }
            .filter { p->
                if (skipInheritFromParents)
                    !fieldsInParents.any { it.value.contains(p.key) }
                else true
            }
            .apply {
                forEach { p ->
                    val appendToken = if (isInConstructor) {
                        if (p == last()) null else language.constructorPropertySeparator()
                    }else
                        null
                    val inheritFromParent = fieldsInParents.any { it.value.contains(p.key) }
                    val forceNullable = forceNullableProperties?.contains(p.key) == true
                    addProperty(
                        p.key,
                        p.value as JsonObject,
                        inheritFromParent,
                        isOverride,
                        lines,
                        appendToken,
                        packageInfo,
                        forceNullable,
                        addDefaultValue,
                        commentPrefix,
                        ancestorModels
                    )
                }
            }
    }

    private fun listItemsOfEnum(lines: Lines, enumObject: JsonObject){
        lines.add(Line(enumObject.get(MODEL_ELEMENT_PROPERTY_TYPE_ENUM_VALUE).asJsonArray.joinToString(", ") { it.asString.uppercase() }))
    }

    private fun getProperties(modelElement: JsonObject) : JsonObject?{
        if (modelElement.has(KERML_METAMODEL_JSON_MODEL_ELEMENT_PROPERTIES_PATH))
            return modelElement.get(KERML_METAMODEL_JSON_MODEL_ELEMENT_PROPERTIES_PATH).asJsonObject
        if (modelElement.has(KERML_METAMODEL_JSON_MODEL_ELEMENT_ANY_OF)){
            val ownProperties = modelElement.get(KERML_METAMODEL_JSON_MODEL_ELEMENT_ANY_OF).asJsonArray.firstOrNull { it is JsonObject && it.has(
                KERML_METAMODEL_JSON_MODEL_ELEMENT_PROPERTIES_PATH) }
            if (ownProperties == null) return null
            return getProperties(ownProperties as JsonObject)
        }
        throw IllegalArgumentException("cannot handle properties of the model elements")
    }

    private fun getModelElementID(modelElement: JsonObject) : String{
        if (modelElement.has(MODEL_ELEMENT_ID_PATH)) return modelElement.get(MODEL_ELEMENT_ID_PATH).asString
        return "NOT FOUND"
    }

    private fun handleRequiredTokenInJson(propertyName: String): String {
        if (propertyName.isBlank())
            throw IllegalArgumentException("Property name cannot be blank")
        if (propertyName.startsWith("@"))
            return propertyName.drop(1)
        return propertyName
    }

    private fun skippedProperty(propertyName: String): Boolean = propertyName.contains("@")

    private fun addProperty(
        propertyName: String,
        property: JsonObject,
        inheritFromParent: Boolean,
        isOverride: Boolean,
        lines: Lines,
        appendToken: String? = null,
        packageInfo: String?,
        forceNullable: Boolean,
        haveDefaultValue: Boolean,
        commentPrefix: String,
        ancestorModels: MutableMap<String, List<String>>?
    ) {
        val datatypeAndIsNullable = parseType(property, packageInfo,forceNullable, false, commentPrefix, ancestorModels)!!

        lines.add(
            Line(
                if (inheritFromParent){
                    language.declareArgument(
                        name = handleRequiredTokenInJson(propertyName),
                        datatype =  datatypeAndIsNullable.first,
                        isNullable = datatypeAndIsNullable.second
                    )
                }else{
                    language.declareVariable(
                        isFinal = false,
                        isOverride = isOverride,
                        name = handleRequiredTokenInJson(propertyName),
                        datatype = datatypeAndIsNullable.first,
                        isNullable = datatypeAndIsNullable.second
                    )
                }

            ).apply {
                if (haveDefaultValue){
                    val default = parseType(property, packageInfo,forceNullable, true, commentPrefix, ancestorModels)
                    if (default != null)
                        append(" = ${default.first}")
                }

                if (appendToken != null)
                    append(appendToken)
            }
        )
    }


    private fun parseType(
        property: JsonObject,
        packageInfo: String?,
        forceNullable: Boolean,
        showDefaultValue: Boolean,
        commentPrefix: String,
        ancestorModels: MutableMap<String, List<String>>?
    ): Pair<String, Boolean>? {

        var propertyToPerform = property

        val isNullable = if (hasOneOf(property)){
            val candidates = getCandidatesOfOneOf(propertyToPerform)
            if (candidates.size == 2)
                propertyToPerform = candidates.first { !isPrimitiveNull(it) }
            getCandidatesOfOneOf(property).any { isPrimitiveNull(it) }
        }else forceNullable

        if (isNullable && showDefaultValue)
            return language.primitiveNull() to isNullable

        if (showDefaultValue){
            return if (isArray(propertyToPerform))
                parseArray(propertyToPerform, packageInfo, true, commentPrefix, ancestorModels) to isNullable
            else
                null
        }

        val dataType = when{
            isPropertyRefObject(propertyToPerform) -> parseRef(propertyToPerform, packageInfo, commentPrefix, ancestorModels)
            isArray(propertyToPerform) -> parseArray(propertyToPerform, packageInfo, false, commentPrefix, ancestorModels)
            isPrimitiveString(propertyToPerform) -> language.primitiveString()
            isPrimitiveBoolean(propertyToPerform) -> language.primitiveBoolean()
            isPrimitiveInteger(propertyToPerform) -> language.primitiveInt()
            isPrimitiveNumber(propertyToPerform) -> language.primitiveDouble()
            else -> throw IllegalStateException("Unknown property $propertyToPerform")
        }

        return dataType to isNullable
    }

    private fun parseArray(arrayObject: JsonObject, packageInfo: String?, showDefaultValue: Boolean, commentPrefix: String, ancestorModels: MutableMap<String, List<String>>?) : String{
        val genericItem = arrayObject.get(MODEL_ELEMENT_PROPERTY_ARRAY_ITEMS_PATH) as JsonObject
        val genericTypeAndNullable = parseType(genericItem, packageInfo,false, false, commentPrefix, ancestorModels)!!

        val genericTypeAsString = if (genericTypeAndNullable.second)
            language.declareNullableType(genericTypeAndNullable.first)
        else
            genericTypeAndNullable.first

        if (showDefaultValue)
            return language.defaultMutableList(null)
        return language.datatypeMutableList(genericTypeAsString)
    }

    private fun getCandidatesOfOneOf(property: JsonObject) : List<JsonObject>{
        return property.get(MODEL_ELEMENT_PROPERTY_ONEOF_PATH).asJsonArray.map { it.asJsonObject }
    }

    private fun hasOneOf(property: JsonObject): Boolean {
        return property.has(MODEL_ELEMENT_PROPERTY_ONEOF_PATH)
    }
    private fun dataTypeWithPackage(type: String, packageInfo: String?): String{
        return "${packageInfo?.run { "$packageInfo." }?:""}$type"
    }

    private fun parseRef(propertyRefObject: JsonObject, packageInfo: String?, commentPrefix : String, ancestorModels: MutableMap<String, List<String>>?) : String{

        if (propertyRefObject.has(MODEL_ELEMENT_PROPERTY_COMMENT_PATH)) {
            val commentString = propertyRefObject.get(MODEL_ELEMENT_PROPERTY_COMMENT_PATH).asString
            if (commentString.startsWith(commentPrefix)){
                val typeInComment = commentString.removePrefix(commentPrefix)
                return dataTypeWithPackage(typeInComment, determinePackageInfo(typeInComment, packageInfo, ancestorModels))
            }

        }


        val refString = propertyRefObject.get(MODEL_ELEMENT_PROPERTY_REF_PATH).asString
        if (refString.startsWith(KERML_METAMODEL_REF_PREFIX)){
            val typeInRef = refString.removePrefix(KERML_METAMODEL_REF_PREFIX)
            return dataTypeWithPackage( typeInRef, determinePackageInfo(typeInRef, packageInfo, ancestorModels))
        }


        throw IllegalArgumentException("Undefined reference")
    }

    private fun isPropertyRefObject(property: JsonObject) : Boolean{
        return property.has(MODEL_ELEMENT_PROPERTY_REF_PATH)
    }

    private fun isEnumClass(modelElement: JsonObject) : Boolean{
        return modelElement.has(MODEL_ELEMENT_PROPERTY_TYPE_ENUM_VALUE)
    }

    private fun isArray(property: JsonObject): Boolean {
        return property.has(MODEL_ELEMENT_PROPERTY_TYPE_PATH)
                && property.get(MODEL_ELEMENT_PROPERTY_TYPE_PATH).asString == MODEL_ELEMENT_PROPERTY_TYPE_ARRAY_VALUE
                && property.has(MODEL_ELEMENT_PROPERTY_ARRAY_ITEMS_PATH)
    }

    private fun isPrimitiveString(property: JsonObject): Boolean = isPrimitive(property, MODEL_ELEMENT_PROPERTY_TYPE_STRING_VALUE)

    private fun isPrimitiveInteger(property: JsonObject): Boolean = isPrimitive(property, MODEL_ELEMENT_PROPERTY_TYPE_INTEGER_VALUE)

    private fun isPrimitiveNumber(property: JsonObject): Boolean = isPrimitive(property, MODEL_ELEMENT_PROPERTY_TYPE_NUMBER_VALUE)


    private fun isPrimitiveBoolean(property: JsonObject): Boolean = isPrimitive(property, MODEL_ELEMENT_PROPERTY_TYPE_BOOLEAN_VALUE)

    private fun isPrimitiveNull(property: JsonObject): Boolean = isPrimitive(property, MODEL_ELEMENT_PROPERTY_TYPE_NULL_VALUE)



    private fun isPrimitive(property: JsonObject, primitive: String): Boolean {
        return property.has(MODEL_ELEMENT_PROPERTY_TYPE_PATH)
                && property.get(MODEL_ELEMENT_PROPERTY_TYPE_PATH).asString == primitive
    }

}