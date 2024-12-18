package org.wse.modelcopilot.handling.language


/**
 * define methods used to declare
 */
interface Statements {

    companion object{
        const val COMMENTS_JOIN_SEPARATOR = ";"
    }

    fun publicAccessibleModifier() : String

    fun packageKeyword() : String

    fun importKeyword() : String

    fun interfaceKeyword() : String

    fun classKeyword() : String

    fun overrideKeyword() : String

    fun enumKeyword() : String

    fun dataClassKeyword() : String

    fun abstractKeyword() : String

    fun methodKeyword() : String

    fun variableKeyword(isFinal: Boolean) : String

    fun nullableToken() : String?

    fun constructorPropertySeparator() : String?

    fun variableSeparatorInMethod() : String


    // declare
    fun keywordPlusName(keyword: String, name: String) : String = "$keyword $name"

    fun definePackage(path: String) : String = keywordPlusName(packageKeyword(), path)

    fun definePublicAccessibleModifier() : String = definePublicAccessibleModifier()

    fun declareInterface(name:  String) : String = keywordPlusName(interfaceKeyword(), name)

    fun declareClass(isPublicAccessibleModifier: Boolean, name: String) : String = "${if (isPublicAccessibleModifier) "${publicAccessibleModifier()} " else ""}${keywordPlusName(classKeyword(), name)}"

    fun declareEnum(name: String) : String = keywordPlusName(enumKeyword(), name)

    fun declareDataClass(name: String) : String = keywordPlusName(dataClassKeyword(), name)

    fun declareAbstractClass(classKeyword: String = classKeyword(), name: String) : String = keywordPlusName(abstractKeyword(), "$classKeyword $name")

    fun declareImport(path: String) : String = keywordPlusName(importKeyword(), path)

    fun declareMethod(name: String, variables: List<String>, returnType: String?) : String

    fun declareVariable(isFinal: Boolean, isOverride: Boolean, name: String, datatype: String, isNullable: Boolean = false) : String

    fun declareNullableType(typeAsString: String) : String

    fun declareArgument(name: String, datatype: String, isNullable: Boolean = false) : String

    // primitives

    fun primitiveString() : String

    fun primitiveInt() : String

    fun primitiveLong() : String

    fun primitiveFloat() : String

    fun primitiveDouble() : String

    fun primitiveBoolean() : String

    fun primitiveNull() : Any?


    // List
    fun datatypeMutableList(generic: String?): String

    fun defaultMutableList(generic: String?): String

    // comment
    fun singleCommentLineToken() : String

    fun blockCommentStartToken() : String

    fun blockCommentMiddleToken() : String

    fun blockCommentEndToken() : String

    // define a terminator token if the language needs
    fun statementEndToken() : String

}