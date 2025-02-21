package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely Usage is automatically generated at 2025-02-21T14:15:47.289342
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/Usage
 */


interface Usage : org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature {
    var definition : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Classifier>
    var directedUsage : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage>
    var isReference : Boolean?
    var isVariation : Boolean?
    var nestedAction : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage>
    var nestedAllocation : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AllocationUsage>
    var nestedAnalysisCase : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AnalysisCaseUsage>
    var nestedAttribute : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AttributeUsage>
    var nestedCalculation : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.CalculationUsage>
    var nestedCase : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.CaseUsage>
    var nestedConcern : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConcernUsage>
    var nestedConnection : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConnectorAsUsage>
    var nestedConstraint : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConstraintUsage>
    var nestedEnumeration : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.EnumerationUsage>
    var nestedFlow : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FlowConnectionUsage>
    var nestedInterface : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.InterfaceUsage>
    var nestedItem : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ItemUsage>
    var nestedMetadata : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.MetadataUsage>
    var nestedOccurrence : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.OccurrenceUsage>
    var nestedPart : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PartUsage>
    var nestedPort : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PortUsage>
    var nestedReference : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ReferenceUsage>
    var nestedRendering : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RenderingUsage>
    var nestedRequirement : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RequirementUsage>
    var nestedState : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.StateUsage>
    var nestedTransition : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.TransitionUsage>
    var nestedUsage : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage>
    var nestedUseCase : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.UseCaseUsage>
    var nestedVerificationCase : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.VerificationCaseUsage>
    var nestedView : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewUsage>
    var nestedViewpoint : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewpointUsage>
    var owningDefinition : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Definition?
    var owningUsage : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage?
    var usage : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage>
    var variant : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage>
    var variantMembership : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.VariantMembership>
}
