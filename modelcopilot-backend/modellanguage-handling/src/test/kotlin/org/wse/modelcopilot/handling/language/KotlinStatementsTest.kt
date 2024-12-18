package org.wse.modelcopilot.handling.language

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.handling.language.kotlin.KotlinStatements

class KotlinStatementsTest {

    private val language = KotlinStatements()

    @Test
    fun testDeclareClass(){
        assertEquals("interface IFoo", language.declareInterface("IFoo"))
        assertEquals("class Foo", language.declareClass(false,"Foo"))
        assertEquals("open class Foo", language.declareClass(true,"Foo"))
        assertEquals("data class Bar", language.declareDataClass("Bar"))
        assertEquals("abstract class AFoo", language.declareAbstractClass(name ="AFoo"))
    }


    @Test
    fun testVariables(){
        assertEquals("val x : Int", language.declareVariable(true, false,"x", language.primitiveInt()))
        assertEquals("val y : Double", language.declareVariable(true, false,"y", language.primitiveDouble()))
        assertEquals("var z : Long", language.declareVariable(false, false,"z", language.primitiveLong()))
        assertEquals("var n : Int?", language.declareVariable(false, false,"n", language.primitiveInt(), true))
        assertEquals("var l : MutableList<Foo>", language.declareVariable(false, false,"l", language.datatypeMutableList("Foo")))
    }
}