package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely MultiplicityRange is automatically generated at 2024-12-12T10:08:45.802575
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/MultiplicityRange
 */


interface MultiplicityRange : Multiplicity {
    var bound : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Expression>
    var lowerBound : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Expression?
    var upperBound : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Expression
}
