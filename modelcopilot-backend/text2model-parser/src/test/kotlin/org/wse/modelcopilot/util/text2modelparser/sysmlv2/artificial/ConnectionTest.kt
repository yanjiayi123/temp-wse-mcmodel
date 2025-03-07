package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.ConnectionUsageContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.PackageBodyContext
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class ConnectionTest {
    @Test
    fun connectionDefTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/connection/connectionDef.txt")

        val connectionDefNode = parser!!.connectionDefinition()
        assertEquals("abstract", connectionDefNode.occurrenceDefinitionPrefix().text)
        assertEquals("myConnection{}", connectionDefNode.definition().text)
    }

    @Test
    fun connectionUsageTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/connection/connectionUsage.txt")

        val packageBodyNode = parser!!.packageBody()
        val connectionUsageList = getElementFromPackageBody(packageBodyNode)
        assertEquals(3, connectionUsageList.size)
        var connectionUsageNode = connectionUsageList[0]
        assertEquals("ref", connectionUsageNode.occurrenceUsagePrefix().text)
        assertEquals("testConnection", connectionUsageNode.usageDeclaration().text)
        assertEquals("endAtoendB", connectionUsageNode.connectorPart().text)
        assertEquals("{}", connectionUsageNode.usageBody().text)
        var connectorPartNode = connectionUsageNode.connectorPart()
        assertEquals("endAtoendB", connectorPartNode.binaryConnectorPart().text)
        val biConnectorPart = connectorPartNode.binaryConnectorPart()
        assertEquals(2, biConnectorPart.connectorEndMember().size)
        assertEquals("endA", biConnectorPart.connectorEndMember()[0].text)
        assertEquals("endB", biConnectorPart.connectorEndMember()[1].text)

        connectionUsageNode = connectionUsageList[1]
        assertEquals("connectendAtoendB;", connectionUsageNode.text)

        connectionUsageNode = connectionUsageList[2]
        connectorPartNode = connectionUsageNode.connectorPart()
        val naryConnectorPart = connectorPartNode.naryConnectorPart()
        assertEquals(4, naryConnectorPart.connectorEndMember().size)
        assertEquals("endA", naryConnectorPart.connectorEndMember()[0].text)
        assertEquals("endB", naryConnectorPart.connectorEndMember()[1].text)
        assertEquals("endC", naryConnectorPart.connectorEndMember()[2].text)
        assertEquals("endD", naryConnectorPart.connectorEndMember()[3].text)
    }

    @Test
    fun successionTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/connection/succession.txt")
        val successionNode = parser!!.successionAsUsage()
        assertEquals("abstractref", successionNode.usagePrefix().text)
        assertEquals("successionTest", successionNode.usageDeclaration().text)
        assertEquals(2, successionNode.connectorEndMember().size)
        assertEquals("endA", successionNode.connectorEndMember()[0].text)
        assertEquals("endB", successionNode.connectorEndMember()[1].text)
    }

    @Test
    fun bindingTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/connection/binding.txt")
        val bindingConnectorNode = parser!!.bindingConnectorAsUsage()
        assertEquals("abstractref", bindingConnectorNode.usagePrefix().text)
        assertEquals("bindingTest", bindingConnectorNode.usageDeclaration().text)
        assertEquals(2, bindingConnectorNode.connectorEndMember().size)
        assertEquals("endA", bindingConnectorNode.connectorEndMember()[0].text)
        assertEquals("endB", bindingConnectorNode.connectorEndMember()[1].text)
    }

    @Test
    fun connectorTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/connection/connector.txt")
        val connectorEndMemberNode = parser!!.connectorEndMember()
        assertNotNull(connectorEndMemberNode.connectorEnd())
        val connectorEndNode = connectorEndMemberNode.connectorEnd()
        assertEquals("[0..1]", connectorEndNode.ownedMultiplicity().text)
    }

    private fun getElementFromPackageBody(packageBody: PackageBodyContext):
            List<ConnectionUsageContext> {
        val ret = ArrayList<ConnectionUsageContext>()
        val packageMemberList = packageBody.packageMember()
        for (packageMemberNode in packageMemberList) {
            ret.add(packageMemberNode.usageElement()
                .occurrenceUsageElement()
                .structureUsageElement()
                .connectionUsage())
        }
        return ret
    }

    @Test
    fun messageTest(){
        val parser = TestUtil.getParser("SysMLv2/artificial/connection/message.txt")

        val root = parser!!.rootNamespace()
        val message = root.packageBodyElement(0).packageMember().definitionElement().partDefinition().definition().definitionBody().definitionBodyItem(3).occurrenceUsageMember().occurrenceUsageElement().structureUsageElement().message()

        assertEquals("ControlSignal", message.messageDeclaration().itemFeatureMember().itemFeature().payloadFeature().ownedFeatureTyping().qualifiedName().text)
        assertEquals("controller", message.messageDeclaration().messageEventMember(0).messageEvent().ownedReferenceSubsetting().qualifiedName().text)
        assertEquals("engine", message.messageDeclaration().messageEventMember(1).messageEvent().ownedReferenceSubsetting().qualifiedName().text)

    }

    @Test
    fun streamingFlowTest(){
        val parser = TestUtil.getParser("SysMLv2/artificial/connection/streamingFlow.txt")

        val root = parser!!.rootNamespace()
        var flowConnectionUsageNode = root.packageBodyElement(0).packageMember().definitionElement().partDefinition().definition().definitionBody().definitionBodyItem(2).occurrenceUsageMember().occurrenceUsageElement().structureUsageElement().flowConnectionUsage()

        assertEquals("fuelFlow", flowConnectionUsageNode.flowConnectionDeclaration().usageDeclaration().featureDeclaration().identification().text)
        assertEquals("flowingFuel:Fuel", flowConnectionUsageNode.flowConnectionDeclaration().itemFeatureMember().text)
        assertEquals("fuelTank", flowConnectionUsageNode.flowConnectionDeclaration().flowEndMember(0).flowEnd().flowEndSubsetting().qualifiedName().text)
        assertEquals("fuelOut", flowConnectionUsageNode.flowConnectionDeclaration().flowEndMember(0).flowEnd().flowFeatureMember().flowFeature().flowRedefinition().qualifiedName().text)
        assertEquals("engine", flowConnectionUsageNode.flowConnectionDeclaration().flowEndMember(1).flowEnd().flowEndSubsetting().qualifiedName().text)
        assertEquals("fuelIn", flowConnectionUsageNode.flowConnectionDeclaration().flowEndMember(1).flowEnd().flowFeatureMember().flowFeature().flowRedefinition().qualifiedName().text)

        flowConnectionUsageNode = root.packageBodyElement(0).packageMember().definitionElement().partDefinition().definition().definitionBody().definitionBodyItem(3).occurrenceUsageMember().occurrenceUsageElement().structureUsageElement().flowConnectionUsage()

        assertEquals("fuelTank.fuelOut", flowConnectionUsageNode.flowConnectionDeclaration().flowEndMember(0).text)
        assertEquals("engine.fuelIn", flowConnectionUsageNode.flowConnectionDeclaration().flowEndMember(1).text)

    }

    @Test
    fun successionFlowTest(){
        val parser = TestUtil.getParser("SysMLv2/artificial/connection/successionFlow.txt")

        val root = parser!!.rootNamespace()
        val successionFlowConnectionUsageNode = root.packageBodyElement(0).packageMember().definitionElement().actionDefinition().actionBody().actionBodyItem(2).structureUsageMember().structureUsageElement().successionFlowConnectionUsage()

        assertEquals("focus.image", successionFlowConnectionUsageNode.flowConnectionDeclaration().flowEndMember(0).text)
        assertEquals("shoot.image", successionFlowConnectionUsageNode.flowConnectionDeclaration().flowEndMember(1).text)

    }
}