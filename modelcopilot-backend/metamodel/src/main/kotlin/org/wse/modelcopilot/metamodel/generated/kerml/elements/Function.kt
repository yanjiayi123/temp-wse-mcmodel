package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Function is automatically generated at 2025-02-18T21:49:09.393728
 *  More info can be conducted with https://www.omg.org/spec/KerML/20240201/Function
 */


interface Function : org.wse.modelcopilot.metamodel.generated.kerml.elements.Behavior {
    var expression : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Expression>
    var isModelLevelEvaluable : Boolean?
    var result : org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
}
