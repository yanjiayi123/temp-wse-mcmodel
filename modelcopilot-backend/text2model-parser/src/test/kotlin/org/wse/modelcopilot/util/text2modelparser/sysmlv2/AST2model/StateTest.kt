package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ExhibitStateUsage
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PartDefinition
import org.wse.modelcopilot.metamodel.generated.kerml.elements.ReferenceSubsetting
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.StateDefinition
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import java.nio.file.Files
import java.nio.file.Paths

class StateTest {
    @Test
    fun stateDefTest(){
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/State/stateDef.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val stateDefinition = namespace!!.ownedRelationship[0].ownedRelatedElement[0]
        assertTrue(stateDefinition is StateDefinition)
        stateDefinition as StateDefinition
        assertEquals("VehicleStates", stateDefinition.declaredName)
//        assertEquals(true, stateDefinition.isParallel)
    }

    @Test
    fun exhibitStateUsageTest(){
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/State/exhibitStateUsage.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val partDefinition = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as PartDefinition
        assertEquals("Vehicle", partDefinition.declaredName)
        var exhibitStateUsage = partDefinition.ownedRelationship[0].ownedRelatedElement[0] as ExhibitStateUsage
        assertEquals("operatingState", exhibitStateUsage.declaredName)
        exhibitStateUsage = partDefinition.ownedRelationship[1].ownedRelatedElement[0] as ExhibitStateUsage
        val referenceSubsetting = exhibitStateUsage.ownedRelationship[0] as ReferenceSubsetting
        assertEquals("monitoring", referenceSubsetting.referencedFeature.declaredName)
    }
}