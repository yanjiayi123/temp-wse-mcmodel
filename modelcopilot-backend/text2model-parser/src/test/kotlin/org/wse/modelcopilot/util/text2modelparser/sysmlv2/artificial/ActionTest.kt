package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class ActionTest {
    @Test
    fun actionDefTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/action/actionDef.sysml")

        val root = parser!!.rootNamespace()
        val actionDefNode = root.packageBodyElement(0).packageMember().definitionElement().actionDefinition()
        assertEquals("TakePicture", actionDefNode.definitionDeclaration().identification().text)
    }

    @Test
    fun actionUsageTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/action/actionUsage.sysml")

        val root = parser!!.rootNamespace()
        var actionDefNode =
            root.packageBodyElement(0).packageMember().definitionElement().package_().packageBody().packageMember(0)
                .definitionElement().actionDefinition()
        var actionUsageNode =
            root.packageBodyElement(0).packageMember().definitionElement().package_().packageBody().packageMember(1)
                .usageElement().occurrenceUsageElement().behaviorUsageElement().actionUsage()

        // Test Action Definition
        assertEquals("A", actionDefNode.definitionDeclaration().identification().text)
        assertEquals("x",
            actionDefNode.actionBody().actionBodyItem(0).nonOccurrenceUsageMember().nonOccurrenceUsageElement()
                .defaultReferenceUsage().usage().usageDeclaration().text
        )

        // Test Action Usage
        assertEquals("a:A", actionUsageNode.actionUsageDeclaration().text)
        assertEquals("start", actionUsageNode.actionBody().actionBodyItem(0).initialNodeMember().qualifiedName().text)
        assertEquals("x",
            actionUsageNode.actionBody().actionBodyItem(2).nonOccurrenceUsageMember().nonOccurrenceUsageElement()
                .bindingConnectorAsUsage().connectorEndMember(0).text
        )
        assertEquals("b.y",
            actionUsageNode.actionBody().actionBodyItem(2).nonOccurrenceUsageMember().nonOccurrenceUsageElement()
                .bindingConnectorAsUsage().connectorEndMember(1).text
        )

        // Test Send, Accept, Assignment Action Usage
        actionUsageNode =
            root.packageBodyElement(0).packageMember().definitionElement().package_().packageBody().packageMember(2)
                .usageElement().occurrenceUsageElement().behaviorUsageElement().actionUsage()

        assertEquals("S()",
            actionUsageNode.actionBody().actionBodyItem(0).actionNodeMember().actionNode().sendNode()
                .sendNodeDeclaration().nodeParameterMember(0).text
        )
        assertEquals("b",
            actionUsageNode.actionBody().actionBodyItem(0).actionNodeMember().actionNode().sendNode()
                .sendNodeDeclaration().nodeParameterMember(1).text
        )
        assertEquals("b.f",
            actionUsageNode.actionBody().actionBodyItem(1).actionNodeMember().actionNode().acceptNode()
                .acceptNodeDeclaration().acceptParameterPart().payloadParameterMember().payloadParameter()
                .triggerValuePart().triggerFeatureValue().triggerExpression().argumentExpressionMember().text
        )

        val targetSuccessionMembers = actionUsageNode.actionBody().actionBodyItem(2).targetSuccessionMember()
        assertEquals("true",
            targetSuccessionMembers[0].actionTargetSuccession().guardedTargetSuccession().guardExpressionMember()
                .ownedExpression().text
        )
        assertEquals("m",
            targetSuccessionMembers[0].actionTargetSuccession().guardedTargetSuccession()
                .transitionSuccessionMember().text
        )
        assertEquals("done",
            targetSuccessionMembers[1].actionTargetSuccession().defaultTargetSuccession()
                .transitionSuccessionMember().text
        )

        actionDefNode =
            root.packageBodyElement(0).packageMember().definitionElement().package_().packageBody().packageMember(3)
                .definitionElement().actionDefinition()
        assertEquals("RecordNames", actionDefNode.definitionDeclaration().identification().text)
        assertEquals("entries.name",
            actionDefNode.actionBody().actionBodyItem(2).actionNodeMember().actionNode().assignmentNode()
                .assignmentNodeDeclaration().nodeParameterMember().text
        )


    }

    @Test
    fun performActionUsageTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/action/performActionUsage.sysml")

        val root = parser!!.rootNamespace()
        var performActionUsageNode =
            root.packageBodyElement(0).packageMember().definitionElement().partDefinition().definition()
                .definitionBody().definitionBodyItem(0).occurrenceUsageMember().occurrenceUsageElement()
                .behaviorUsageElement().performActionUsage()

        assertEquals("powerVehicle",
            performActionUsageNode.performActionUsageDeclaration().usageDeclaration().featureDeclaration()
                .identification().text
        )
        assertEquals("VehicleActions::providePower",
            performActionUsageNode.performActionUsageDeclaration().usageDeclaration().featureDeclaration()
                .featureSpecializationPart().featureSpecialization(0).references().ownedReferenceSubsetting().text
        )

        performActionUsageNode =
            root.packageBodyElement(0).packageMember().definitionElement().partDefinition().definition()
                .definitionBody().definitionBodyItem(1).occurrenceUsageMember().occurrenceUsageElement()
                .behaviorUsageElement().performActionUsage()

        assertEquals("moveVehicle",
            performActionUsageNode.performActionUsageDeclaration().usageDeclaration().featureDeclaration()
                .identification().text
        )
    }

    @Test
    fun controlNodesTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/action/controlNodes.sysml")

        val root = parser!!.rootNamespace()
        val actionDefNode = root.packageBodyElement(0).packageMember().definitionElement().actionDefinition()

        assertEquals("ControlNodeTest", actionDefNode.definitionDeclaration().identification().text)

        // Get Control Nodes
        val forkNode =
            actionDefNode.actionBody().actionBodyItem(0).actionNodeMember().actionNode().controlNode().forkNode()
        val joinNode =
            actionDefNode.actionBody().actionBodyItem(7).actionNodeMember().actionNode().controlNode().joinNode()
        val decisionNode =
            actionDefNode.actionBody().actionBodyItem(9).actionNodeMember().actionNode().controlNode().decisionNode()
        val mergeNode =
            actionDefNode.actionBody().actionBodyItem(16).actionNodeMember().actionNode().controlNode().mergeNode()

        assertEquals("fork1", forkNode.usageDeclaration().featureDeclaration().identification().text)
        assertEquals("join1", joinNode.usageDeclaration().featureDeclaration().identification().text)
        assertEquals("decision1", decisionNode.usageDeclaration().featureDeclaration().identification().text)
        assertEquals("merge1", mergeNode.usageDeclaration().featureDeclaration().identification().text)
    }

    @Test
    fun structuredControlTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/action/structuredControl.sysml")

        val root = parser!!.rootNamespace()
        val actionUsageNode =
            root.packageBodyElement(0).packageMember().usageElement().occurrenceUsageElement().behaviorUsageElement()
                .actionUsage()

        // Test If, Loop Action Usage
        val ifNode = actionUsageNode.actionBody().actionBodyItem(2).actionNodeMember().actionNode().ifNode()
        val whileLoopNode =
            actionUsageNode.actionBody().actionBodyItem(4).actionNodeMember().actionNode().whileLoopNode()
        val forLoopNode = actionUsageNode.actionBody().actionBodyItem(7).actionNodeMember().actionNode().forLoopNode()

        assertEquals("i<0", ifNode.expressionParameterMember().ownedExpression().text)
        assertEquals("i>0", whileLoopNode.expressionParameterMember(0).ownedExpression().text)
        assertEquals("n",
            forLoopNode.forVariableDeclarationMember().forVariableDeclaration().usageDeclaration().featureDeclaration()
                .identification().text
        )

    }
}