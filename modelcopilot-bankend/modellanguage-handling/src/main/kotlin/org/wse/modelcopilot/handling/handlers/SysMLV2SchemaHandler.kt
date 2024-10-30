package org.wse.modelcopilot.handling.handlers

import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import org.wse.modelcopilot.metamodel.WSEModelConfig
import org.wse.modelcopilot.handling.output.Line
import org.wse.modelcopilot.handling.output.Lines
import org.wse.modelcopilot.handling.language.kotlin.KotlinStatements
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths
import java.time.LocalDateTime

object SysMLV2SchemaHandler {

    /**
     * path where a SysML v2 schema with json format is located
     */
    private const val SYSMLV2_METAMODEL_JSON = "schema/SysML.json"

    private const val SYSMLV2_METAMODEL_JSON_DEF_PATH = "\$defs"

    private const val SYSMLV2_METAMODEL_REF_PREFIX = "#/$SYSMLV2_METAMODEL_JSON_DEF_PATH/"

    private const val SYSMLV2_METAMODEL_JSON_MODEL_ELEMENT_PROPERTIES_PATH = "properties"

    private const val MODEL_ELEMENT_ID_PATH = "\$id"


    private const val MODEL_ELEMENT_CLASS_FILE_SUFFIX = ".kt"

    private const val MODEL_ELEMENT_PROPERTY_TYPE_PATH = "type"
    private const val MODEL_ELEMENT_PROPERTY_REF_PATH = "\$ref"
    private const val MODEL_ELEMENT_PROPERTY_ARRAY_ITEMS_PATH = "items"
    private const val MODEL_ELEMENT_PROPERTY_ONEOF_PATH = "oneOf"

    private const val MODEL_ELEMENT_PROPERTY_TYPE_ARRAY_VALUE = "array"
    private const val MODEL_ELEMENT_PROPERTY_TYPE_OBJECT_VALUE = "object"

    private const val MODEL_ELEMENT_PROPERTY_TYPE_STRING_VALUE = "string"
    private const val MODEL_ELEMENT_PROPERTY_TYPE_BOOLEAN_VALUE = "boolean"
    private const val MODEL_ELEMENT_PROPERTY_TYPE_INTEGER_VALUE = "integer"
    private const val MODEL_ELEMENT_PROPERTY_TYPE_NUMBER_VALUE = "number"
    private const val MODEL_ELEMENT_PROPERTY_TYPE_NULL_VALUE = "null"


    private val builder = GsonBuilder().create()

    private val language = KotlinStatements()


    fun generateModelElementClasses(dirToSave: String, fileSuffix: String = MODEL_ELEMENT_CLASS_FILE_SUFFIX) {
        val packageInfo = WSEModelConfig.sysmlv2ElementsPath
        validatePackageInfo(packageInfo)

        removeFilesIfExists(dirToSave, packageInfo)

        val jsonSchemaAsString = (this::class.java.classLoader.getResourceAsStream(SYSMLV2_METAMODEL_JSON)
            ?: throw IllegalStateException("Cannot find SysML V2 schema with the given path $SYSMLV2_METAMODEL_JSON")).bufferedReader()
            .use { it.readText() }

        val jsonSchema = loadSysMLV2JsonSchema(jsonSchemaAsString)

        generateModelElementClasses(jsonSchema, packageInfo, dirToSave, fileSuffix)
    }


    private fun removeFilesIfExists(path: String, packageInfo: String) {
        val dirToSaveClass = getDirToSaveClass(path, packageInfo)

        val dir = Paths.get(dirToSaveClass)
        if (Files.exists(dir))
            dir.toFile().deleteRecursively()
    }

    fun loadSysMLV2JsonSchema(jsonSchema: String): JsonObject {
        return builder.fromJson(jsonSchema, JsonObject::class.java)
    }

    fun generateModelElementClasses(
        schemaObject: JsonObject,
        packageInfo: String,
        dirToSave: String,
        fileSuffix: String
    ) {


        schemaObject
            .get(SYSMLV2_METAMODEL_JSON_DEF_PATH)
            .asJsonObject
            .entrySet()
            .forEach { e ->
                createModelElementClass(e.key, e.value as JsonObject, dirToSave, packageInfo, fileSuffix)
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

    private fun createModelElementClass(
        className: String,
        modelElement: JsonObject,
        dirToSave: String,
        packageInfo: String,
        fileSuffix: String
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
                "This class namely $className is automatically generated at ${LocalDateTime.now()}",
                "More info can be conducted with ${getModelElementID(modelElement)}"
            )
        )

        // data class
        // add
        lines.addEmptyLine()
        lines.add(Line(language.declareClass(className)))

        lines.block("(", ")") {
            if (modelElement.has(SYSMLV2_METAMODEL_JSON_MODEL_ELEMENT_PROPERTIES_PATH)) {
                modelElement.get(SYSMLV2_METAMODEL_JSON_MODEL_ELEMENT_PROPERTIES_PATH)
                    .asJsonObject
                    .entrySet()
                    .filter { !skippedProperty(it.key) }
                    .apply {
                        forEach { p ->
                            val appendToken = if (p == last()) null else language.constructorPropertySeparator()
                            addProperty(p.key, p.value as JsonObject, lines, appendToken)
                        }
                    }
            }

        }

        lines.writeToFile()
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

    private fun addProperty(propertyName: String, property: JsonObject, lines: Lines, appendToken: String? = null) {
        val datatypeAndIsNullable = parseType(property)
        lines.add(
            Line(
                language.declareVariable(
                    isFinal = false,
                    name = handleRequiredTokenInJson(propertyName),
                    datatype = datatypeAndIsNullable.first,
                    isNullable = datatypeAndIsNullable.second
                )
            ).apply {
                if (appendToken != null)
                    append(appendToken)
            }
        )
    }

    private fun parseType(property: JsonObject): Pair<String, Boolean> {

        var propertyToPerform = property

        val isNullable = if (hasOneOf(property)){
            val candidates = getCandidatesOfOneOf(propertyToPerform)
            if (candidates.size == 2)
                propertyToPerform = candidates.first { !isPrimitiveNull(it) }
            getCandidatesOfOneOf(property).any { isPrimitiveNull(it) }
        }else false

        val dataType = when{
            isPropertyRefObject(propertyToPerform) -> parseRef(propertyToPerform)
            isArray(propertyToPerform) -> parseArray(propertyToPerform)
            isPrimitiveString(propertyToPerform) -> language.primitiveString()
            isPrimitiveBoolean(propertyToPerform) -> language.primitiveBoolean()
            isPrimitiveInteger(propertyToPerform) -> language.primitiveInt()
            isPrimitiveNumber(propertyToPerform) -> language.primitiveDouble()
            else -> throw IllegalStateException("Unknown property $propertyToPerform")
        }

        return dataType to isNullable
    }

    private fun parseArray(arrayObject: JsonObject) : String{
        val genericItem = arrayObject.get(MODEL_ELEMENT_PROPERTY_ARRAY_ITEMS_PATH) as JsonObject
        val genericTypeAndNullable = parseType(genericItem)

        val genericTypeAsString = if (genericTypeAndNullable.second)
            language.declareNullableType(genericTypeAndNullable.first)
        else
            genericTypeAndNullable.first

        return language.datatypeMutableList(genericTypeAsString)
    }

    private fun getCandidatesOfOneOf(property: JsonObject) : List<JsonObject>{
        return property.get(MODEL_ELEMENT_PROPERTY_ONEOF_PATH).asJsonArray.map { it.asJsonObject }
    }

    private fun hasOneOf(property: JsonObject): Boolean {
        return property.has(MODEL_ELEMENT_PROPERTY_ONEOF_PATH)
    }

    private fun parseRef(propertyRefObject: JsonObject) : String{
        val refString = propertyRefObject.get(MODEL_ELEMENT_PROPERTY_REF_PATH).asString
        if (refString.startsWith(SYSMLV2_METAMODEL_REF_PREFIX))
            return refString.removePrefix(SYSMLV2_METAMODEL_REF_PREFIX)

        throw IllegalArgumentException("Undefined reference")
    }

    private fun isPropertyRefObject(property: JsonObject) : Boolean{
        return property.has(MODEL_ELEMENT_PROPERTY_REF_PATH)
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