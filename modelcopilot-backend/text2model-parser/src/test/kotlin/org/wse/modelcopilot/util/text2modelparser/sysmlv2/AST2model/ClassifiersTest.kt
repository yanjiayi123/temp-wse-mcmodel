package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Subclassification
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import java.nio.file.Files
import java.nio.file.Paths

class ClassifiersTest {
    @Test
    fun superclassTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Classifiers/superclass.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val partDefA = namespace!!.ownedRelationship[0].ownedRelatedElement[0]
        val partDefB = namespace.ownedRelationship[1].ownedRelatedElement[0]
        val subclassification = partDefB.ownedRelationship[0] as Subclassification
        assertSame(subclassification.superclassifier, partDefA)
    }

    @Test
    fun superclassErrorTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Classifiers/superclassError.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        assertThrows(ModelConstraintViolationException::class.java) {
            parser.parseSysml(text)
        }
    }
}