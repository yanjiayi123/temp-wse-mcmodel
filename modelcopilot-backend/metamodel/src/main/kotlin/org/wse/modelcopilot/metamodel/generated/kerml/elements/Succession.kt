package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Succession is automatically generated at 2025-02-18T19:08:49.448691
 *  More info can be conducted with https://www.omg.org/spec/KerML/20230201/Succession
 */


interface Succession : Connector {
    var effectStep : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Step>
    var guardExpression : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Expression>
    var transitionStep : org.wse.modelcopilot.metamodel.generated.kerml.elements.Step?
    var triggerStep : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Step>
}
