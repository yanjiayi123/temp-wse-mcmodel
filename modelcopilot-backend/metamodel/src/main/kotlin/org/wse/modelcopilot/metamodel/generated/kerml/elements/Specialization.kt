package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Specialization is automatically generated at 2025-02-18T19:08:49.439633
 *  More info can be conducted with https://www.omg.org/spec/KerML/20230201/Specialization
 */


interface Specialization : Relationship {
    var general : org.wse.modelcopilot.metamodel.generated.kerml.elements.Type
    var owningType : org.wse.modelcopilot.metamodel.generated.kerml.elements.Type?
    var specific : org.wse.modelcopilot.metamodel.generated.kerml.elements.Type
}
