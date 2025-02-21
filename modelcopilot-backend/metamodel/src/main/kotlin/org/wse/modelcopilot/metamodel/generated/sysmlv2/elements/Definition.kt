package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely Definition is automatically generated at 2025-02-21T14:15:47.257637
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/Definition
 */


interface Definition : org.wse.modelcopilot.metamodel.generated.kerml.elements.Classifier {
    var directedUsage : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage>
    var isVariation : Boolean?
    var ownedAction : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage>
    var ownedAllocation : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AllocationUsage>
    var ownedAnalysisCase : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AnalysisCaseUsage>
    var ownedAttribute : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AttributeUsage>
    var ownedCalculation : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.CalculationUsage>
    var ownedCase : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.CaseUsage>
    var ownedConcern : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConcernUsage>
    var ownedConnection : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConnectorAsUsage>
    var ownedConstraint : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConstraintUsage>
    var ownedEnumeration : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.EnumerationUsage>
    var ownedFlow : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FlowConnectionUsage>
    var ownedInterface : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.InterfaceUsage>
    var ownedItem : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ItemUsage>
    var ownedMetadata : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.MetadataUsage>
    var ownedOccurrence : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.OccurrenceUsage>
    var ownedPart : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PartUsage>
    var ownedPort : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PortUsage>
    var ownedReference : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ReferenceUsage>
    var ownedRendering : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RenderingUsage>
    var ownedRequirement : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RequirementUsage>
    var ownedState : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.StateUsage>
    var ownedTransition : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.TransitionUsage>
    var ownedUsage : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage>
    var ownedUseCase : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.UseCaseUsage>
    var ownedVerificationCase : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.VerificationCaseUsage>
    var ownedView : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewUsage>
    var ownedViewpoint : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewpointUsage>
    var usage : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage>
    var variant : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage>
    var variantMembership : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.VariantMembership>
}
