package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Succession is automatically generated at 2025-02-21T14:15:47.204441
 *  More info can be conducted with https://www.omg.org/spec/KerML/20240201/Succession
 */


interface Succession : org.wse.modelcopilot.metamodel.generated.kerml.elements.Connector {
    var effectStep : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Step>
    var guardExpression : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Expression>
    var transitionStep : org.wse.modelcopilot.metamodel.generated.kerml.elements.Step?
    var triggerStep : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Step>
}
