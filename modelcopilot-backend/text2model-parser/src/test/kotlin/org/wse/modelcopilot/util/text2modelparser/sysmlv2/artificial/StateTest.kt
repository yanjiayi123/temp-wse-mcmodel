package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class StateTest {
    @Test
    fun stateDefTest(){
        val parser = TestUtil.getParser("SysMLv2/artificial/state/stateDef.sysml")

        val root = parser!!.rootNamespace()

        // 获取stateDefinition
        val stateDefNode = root.packageBodyElement(0).packageMember().definitionElement().stateDefinition()
        assertEquals("Exercising", stateDefNode.definitionDeclaration().identification().text)

        // 获取stateBodyItems
        val stateBodyItems = stateDefNode.stateDefBody().stateBodyPart().stateBodyItem()

        assertEquals("warmup", stateBodyItems[0].entryActionMember().stateActionUsage().performedActionUsage().performActionUsageDeclaration().usageDeclaration().featureDeclaration().identification().text)
        assertEquals("exercise", stateBodyItems[1].doActionMember().stateActionUsage().performedActionUsage().performActionUsageDeclaration().usageDeclaration().featureDeclaration().identification().text)
        assertEquals("cooldown", stateBodyItems[2].exitActionMember().stateActionUsage().performedActionUsage().performActionUsageDeclaration().usageDeclaration().featureDeclaration().identification().text)
    }

    @Test
    fun stateUsageTest(){
        val parser = TestUtil.getParser("SysMLv2/artificial/state/stateUsage.sysml")

        val root = parser!!.rootNamespace()

        // 获取stateDefinition
        val stateDefNode = root.packageBodyElement(0).packageMember().definitionElement().stateDefinition()

        assertEquals("VehicleStates", stateDefNode.definitionDeclaration().identification().text)

        // 获取stateBodyItems
        val stateBodyItems = stateDefNode.stateDefBody().stateBodyPart().stateBodyItem()

        assertEquals("OperationalStates", stateBodyItems[0].behaviorUsageMember().behaviorUsageElement().stateUsage().actionUsageDeclaration().usageDeclaration().featureDeclaration().identification().text)
        assertEquals("HealhStates", stateBodyItems[1].behaviorUsageMember().behaviorUsageElement().stateUsage().actionUsageDeclaration().usageDeclaration().featureDeclaration().identification().text)

    }

    @Test
    fun transitionUsageTest(){
        val parser = TestUtil.getParser("SysMLv2/artificial/state/transitionUsage.sysml")

        val root = parser!!.rootNamespace()

        // 获取stateDefinition
        val stateDefNode1 = root.packageBodyElement(0).packageMember().definitionElement().stateDefinition()
        val stateDefNode2 = root.packageBodyElement(3).packageMember().definitionElement().stateDefinition()
        val stateDefNode3 = root.packageBodyElement(4).packageMember().definitionElement().stateDefinition()

        assertEquals("OnOff1", stateDefNode1.definitionDeclaration().identification().text)
        assertEquals("OnOff4", stateDefNode2.definitionDeclaration().identification().text)
        assertEquals("OnOff5", stateDefNode3.definitionDeclaration().identification().text)

        // Test for OnOff1
        // 获取stateBodyItems
        var stateBodyItems = stateDefNode1.stateDefBody().stateBodyPart().stateBodyItem()

        assertEquals("init", stateBodyItems[1].transitionUsageMember().transitionUsage().transitionSourceMember().qualifiedName().text)
        assertEquals("off", stateBodyItems[1].transitionUsageMember().transitionUsage().transitionSuccessionMember().transitionSuccession().connectorEndMember().connectorEnd().ownedReferenceSubsetting().qualifiedName().text)
        assertEquals("off_on", stateBodyItems[4].transitionUsageMember().transitionUsage().usageDeclaration().featureDeclaration().identification().text)
        assertEquals("on_off", stateBodyItems[5].transitionUsageMember().transitionUsage().usageDeclaration().featureDeclaration().identification().text)

        // Test for OnOff4
        // 获取stateBodyItems
        stateBodyItems = stateDefNode2.stateDefBody().stateBodyPart().stateBodyItem()

        assertEquals("off_on", stateBodyItems[8].transitionUsageMember().transitionUsage().usageDeclaration().featureDeclaration().identification().text)
        assertEquals("TurnOn", stateBodyItems[8].transitionUsageMember().transitionUsage().triggerActionMember().triggerAction().acceptParameterPart().payloadParameterMember().text)
        assertEquals("commPort", stateBodyItems[8].transitionUsageMember().transitionUsage().triggerActionMember().triggerAction().acceptParameterPart().nodeParameterMember().text)
        assertEquals("isEnabled", stateBodyItems[8].transitionUsageMember().transitionUsage().guardExpressionMember().ownedExpression().text)
        assertEquals("powerUp", stateBodyItems[8].transitionUsageMember().transitionUsage().effectBehaviorMember().effectBehaviorUsage().performedActionUsage().performActionUsageDeclaration().usageDeclaration().featureDeclaration().identification().text)

        // Test for OnOff5
        // 获取stateBodyItems
        stateBodyItems = stateDefNode3.stateDefBody().stateBodyPart().stateBodyItem()

        assertEquals("on", stateBodyItems[1].targetTransitionUsageMember(0).targetTransitionUsage().transitionSuccessionMember().transitionSuccession().connectorEndMember().connectorEnd().ownedReferenceSubsetting().qualifiedName().text)
    }

    @Test
    fun exhibitStateUsageTest(){
        val parser = TestUtil.getParser("SysMLv2/artificial/state/exhibitStateUsage.sysml")

        val root = parser!!.rootNamespace()

        // 获取definitionBodyItem
        val definitionBodyItems = root.packageBodyElement(0).packageMember().definitionElement().partDefinition().definition().definitionBody().definitionBodyItem()

        assertEquals("operatingState", definitionBodyItems[0].occurrenceUsageMember().occurrenceUsageElement().behaviorUsageElement().exhibitStateUsage().usageDeclaration().featureDeclaration().identification().text)
        assertEquals("monitoringState", definitionBodyItems[1].occurrenceUsageMember().occurrenceUsageElement().behaviorUsageElement().exhibitStateUsage().usageDeclaration().featureDeclaration().identification().text)
        assertEquals("VehicleStates::monitoring", definitionBodyItems[2].occurrenceUsageMember().occurrenceUsageElement().behaviorUsageElement().exhibitStateUsage().ownedReferenceSubsetting().qualifiedName().text)
        assertEquals("Vehicle::monitoringState", definitionBodyItems[2].occurrenceUsageMember().occurrenceUsageElement().behaviorUsageElement().exhibitStateUsage().featureSpecializationPart().featureSpecialization(0).subsettings().subsets().ownedSubsetting().qualifiedName().text)
    }

}