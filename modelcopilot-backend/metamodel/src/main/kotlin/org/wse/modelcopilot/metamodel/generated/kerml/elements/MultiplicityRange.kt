package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely MultiplicityRange is automatically generated at 2025-02-18T21:49:09.408718
 *  More info can be conducted with https://www.omg.org/spec/KerML/20240201/MultiplicityRange
 */


interface MultiplicityRange : org.wse.modelcopilot.metamodel.generated.kerml.elements.Multiplicity {
    var bound : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Expression>
    var lowerBound : org.wse.modelcopilot.metamodel.generated.kerml.elements.Expression?
    var upperBound : org.wse.modelcopilot.metamodel.generated.kerml.elements.Expression
}
