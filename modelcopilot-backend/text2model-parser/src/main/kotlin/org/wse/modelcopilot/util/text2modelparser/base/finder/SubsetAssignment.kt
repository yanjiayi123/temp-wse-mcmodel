package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Subsetting
import org.wse.modelcopilot.util.text2modelparser.base.Decl

//TODO 未实现
class SubsetAssignment (
    decl: Decl,
    subsettedFeatureName: String? = null,
    subsettingFeatureName: String? = null,
    targetScopeName: String? = null
):ReferenceAssignment(decl, "", "", Feature::class, targetScopeName) {
    override fun setProperty(symbolTable: Map<Element, Decl>, referenceAssignmentList: List<ReferenceAssignment>) {

    }
}