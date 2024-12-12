package org.wse.modelcopilot.handling.language.kotlin

import org.wse.modelcopilot.handling.language.Statements

class KotlinStatements : Statements {
    override fun publicAccessibleModifier(): String = "open"

    override fun interfaceKeyword(): String  = "interface"

    override fun classKeyword(): String = "class"

    override fun enumKeyword(): String = "enum class"

    override fun overrideKeyword() : String = "override"

    override fun dataClassKeyword(): String = "data class"

    override fun abstractKeyword(): String = "abstract"

    override fun packageKeyword(): String  = "package"

    override fun importKeyword(): String  = "import"

    override fun methodKeyword(): String  = "fun"

    override fun variableKeyword(isFinal: Boolean): String {
        return if (isFinal) "val" else "var"
    }

    override fun nullableToken(): String = "?"

    override fun constructorPropertySeparator(): String = ","

    override fun variableSeparatorInMethod(): String = ","

    override fun declareMethod(name: String, variables: List<String>, returnType: String?): String {
        return "${methodKeyword()} $name (${variables.joinToString(variableSeparatorInMethod())}) ${if (returnType == null) "" else ": $returnType"}"
    }

    override fun declareVariable(isFinal: Boolean, isOverride: Boolean, name: String, datatype: String, isNullable: Boolean): String {
        return "${if (isOverride) "${overrideKeyword()} " else ""}${variableKeyword(isFinal)} $name : $datatype${if (isNullable) nullableToken() else ""}"
    }

    override fun declareArgument(name: String, datatype: String, isNullable: Boolean): String {
        return "$name : $datatype${if (isNullable) nullableToken() else ""}"
    }

    override fun declareNullableType(typeAsString: String): String {
        return "$typeAsString ${nullableToken()}"
    }

    override fun primitiveString(): String  = "String"

    override fun primitiveInt(): String  = "Int"

    override fun primitiveLong(): String  = "Long"

    override fun primitiveFloat(): String  = "Float"

    override fun primitiveDouble(): String = "Double"

    override fun primitiveBoolean(): String = "Boolean"

    override fun primitiveNull(): String = "null"

    override fun datatypeMutableList(generic: String?): String {
        return "MutableList${if (generic == null) "" else "<$generic>"}"
    }

    override fun defaultMutableList(generic: String?): String {
        return "mutableListOf${if (generic == null) "" else "<$generic>"}()"
    }


    override fun singleCommentLineToken(): String  = "//"

    override fun blockCommentStartToken(): String = "/**"

    override fun blockCommentMiddleToken(): String =" * "

    override fun blockCommentEndToken(): String = " */"

    override fun statementEndToken(): String  = ""
}