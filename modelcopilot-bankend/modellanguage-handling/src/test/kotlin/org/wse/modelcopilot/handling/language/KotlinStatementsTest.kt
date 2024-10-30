package org.wse.modelcopilot.handling.language

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.handling.language.kotlin.KotlinStatements

class KotlinStatementsTest {

    private val language = KotlinStatements()

    @Test
    fun testDeclareClass(){
        assertEquals("interface IFoo", language.declareInterface("IFoo"))
        assertEquals("class Foo", language.declareClass("Foo"))
        assertEquals("data class Bar", language.declareDataClass("Bar"))
        assertEquals("abstract class AFoo", language.declareAbstractClass(name ="AFoo"))
    }


    @Test
    fun testVariables(){
        assertEquals("val x : Int", language.declareVariable(true, "x", language.primitiveInt()))
        assertEquals("val y : Double", language.declareVariable(true, "y", language.primitiveDouble()))
        assertEquals("var z : Long", language.declareVariable(false, "z", language.primitiveLong()))
        assertEquals("var n : Int?", language.declareVariable(false, "n", language.primitiveInt(), true))
        assertEquals("var l : MutableList<Foo>()", language.declareVariable(false, "l", language.datatypeMutableList("Foo")))
    }
}