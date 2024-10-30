package org.wse.modelcopilot.handling

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.handling.output.Line
import org.wse.modelcopilot.handling.output.Lines

class LinesTest {

    @Test
    fun testPureBlock(){
        val lines = Lines()

        val content = listOf("first line", "second line", "third line")

        lines.block {
            content.forEachIndexed { index, s ->
                lines.add(Line(s, index))
            }
        }

        assertEquals(1+3+1, lines.size())
        lines.subLines(1, 4).forEachIndexed { index, line ->
            assertEquals(index + 1, line.indentation)
        }

        assertEquals("{${System.lineSeparator()}" +
                "    first line${System.lineSeparator()}" +
                "        second line${System.lineSeparator()}" +
                "            third line${System.lineSeparator()}" +
                "}${System.lineSeparator()}", lines.toString())
    }


    @Test
    fun testClassBlock(){
        val lines = Lines()

        val content = listOf("var x : String,", "var y : Int,", "var z : Double")

        lines.add(Line("class foo"))
        lines.block(startToken = "(", endToken = ")") {
            content.forEach{ s ->
                lines.add(Line(s))
            }
        }

        assertEquals(1+3+1, lines.size())
        lines.subLines(1, 4).forEach {  line ->
            assertEquals( 1, line.indentation)
        }

        assertEquals("class foo (${System.lineSeparator()}" +
                "    var x : String,${System.lineSeparator()}" +
                "    var y : Int,${System.lineSeparator()}" +
                "    var z : Double${System.lineSeparator()}" +
                ")${System.lineSeparator()}", lines.toString())
    }
}