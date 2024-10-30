package org.wse.modelcopilot.metamodel.generated.sysmlv2.converter

/**
 *  This converter namely AST2SysMLV2Converter is automatically generated at 2024-10-30T20:35:46.754777
 *  This provides a list of methods which are needed to implement for facilitating transformation from antlr4 AST to SysMLV2 model
 */


interface AST2SysMLV2Converter {
    

    fun node2CollectExpression (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.CollectExpression
    

    fun node2SelectExpression (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.SelectExpression
    

    fun node2FeatureReferenceExpression (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FeatureReferenceExpression
    

    fun node2MetadataAccessExpression (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.MetadataAccessExpression
    

    fun node2LiteralInteger (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.LiteralInteger
    

    fun node2OperatorExpression (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.OperatorExpression
    

    fun node2NullExpression (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.NullExpression
    

    fun node2LiteralBoolean (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.LiteralBoolean
    

    fun node2LiteralString (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.LiteralString
    

    fun node2LiteralRational (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.LiteralRational
    

    fun node2LiteralInfinity (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.LiteralInfinity
    

    fun node2InvocationExpression (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.InvocationExpression
    

    fun node2FeatureChainExpression (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FeatureChainExpression
    

    fun node2LiteralExpression (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.LiteralExpression
    

    fun node2FeatureValue (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FeatureValue
    

    fun node2Connector (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Connector
    

    fun node2BindingConnector (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.BindingConnector
    

    fun node2Succession (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Succession
    

    fun node2AssociationStructure (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AssociationStructure
    

    fun node2Association (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Association
    

    fun node2Structure (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Structure
    

    fun node2Class (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Class
    

    fun node2SuccessionItemFlow (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.SuccessionItemFlow
    

    fun node2ItemFlowEnd (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ItemFlowEnd
    

    fun node2ItemFeature (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ItemFeature
    

    fun node2ItemFlow (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ItemFlow
    

    fun node2Interaction (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Interaction
    

    fun node2Step (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Step
    

    fun node2ParameterMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ParameterMembership
    

    fun node2Behavior (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Behavior
    

    fun node2LibraryPackage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.LibraryPackage
    

    fun node2ElementFilterMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ElementFilterMembership
    

    fun node2Package (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Package
    

    fun node2DataType (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.DataType
    

    fun node2Expression (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Expression
    

    fun node2Predicate (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Predicate
    

    fun node2ReturnParameterMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ReturnParameterMembership
    

    fun node2Function (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Function
    

    fun node2BooleanExpression (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.BooleanExpression
    

    fun node2Invariant (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Invariant
    

    fun node2ResultExpressionMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ResultExpressionMembership
    

    fun node2Metaclass (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Metaclass
    

    fun node2MetadataFeature (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.MetadataFeature
    

    fun node2MultiplicityRange (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.MultiplicityRange
    

    fun node2Differencing (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Differencing
    

    fun node2FeatureDirectionKind (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FeatureDirectionKind
    

    fun node2Type (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Type
    

    fun node2FeatureMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FeatureMembership
    

    fun node2Disjoining (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Disjoining
    

    fun node2Multiplicity (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Multiplicity
    

    fun node2Conjugation (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Conjugation
    

    fun node2Specialization (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Specialization
    

    fun node2Intersecting (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Intersecting
    

    fun node2Unioning (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Unioning
    

    fun node2Classifier (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Classifier
    

    fun node2Subclassification (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Subclassification
    

    fun node2EndFeatureMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.EndFeatureMembership
    

    fun node2FeatureChaining (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FeatureChaining
    

    fun node2Feature (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature
    

    fun node2Subsetting (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Subsetting
    

    fun node2FeatureTyping (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FeatureTyping
    

    fun node2TypeFeaturing (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.TypeFeaturing
    

    fun node2ReferenceSubsetting (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ReferenceSubsetting
    

    fun node2Featuring (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Featuring
    

    fun node2Redefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Redefinition
    

    fun node2FeatureInverting (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FeatureInverting
    

    fun node2Element (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element
    

    fun node2Relationship (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Relationship
    

    fun node2Annotation (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Annotation
    

    fun node2AnnotatingElement (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AnnotatingElement
    

    fun node2Comment (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Comment
    

    fun node2TextualRepresentation (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.TextualRepresentation
    

    fun node2Documentation (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Documentation
    

    fun node2VisibilityKind (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.VisibilityKind
    

    fun node2Namespace (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Namespace
    

    fun node2Import (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Import
    

    fun node2Membership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Membership
    

    fun node2OwningMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.OwningMembership
    

    fun node2MembershipImport (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.MembershipImport
    

    fun node2NamespaceImport (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.NamespaceImport
    

    fun node2Dependency (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Dependency
    

    fun node2StateSubactionMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.StateSubactionMembership
    

    fun node2StateSubactionKind (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.StateSubactionKind
    

    fun node2TransitionFeatureKind (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.TransitionFeatureKind
    

    fun node2TransitionFeatureMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.TransitionFeatureMembership
    

    fun node2TransitionUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.TransitionUsage
    

    fun node2ExhibitStateUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ExhibitStateUsage
    

    fun node2StateUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.StateUsage
    

    fun node2StateDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.StateDefinition
    

    fun node2ConstraintUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConstraintUsage
    

    fun node2AssertConstraintUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AssertConstraintUsage
    

    fun node2ConstraintDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConstraintDefinition
    

    fun node2FlowConnectionUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FlowConnectionUsage
    

    fun node2FlowConnectionDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FlowConnectionDefinition
    

    fun node2ConnectorAsUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConnectorAsUsage
    

    fun node2SuccessionFlowConnectionUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.SuccessionFlowConnectionUsage
    

    fun node2ConnectionUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConnectionUsage
    

    fun node2BindingConnectorAsUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.BindingConnectorAsUsage
    

    fun node2SuccessionAsUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.SuccessionAsUsage
    

    fun node2ConnectionDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConnectionDefinition
    

    fun node2AllocationDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AllocationDefinition
    

    fun node2AllocationUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AllocationUsage
    

    fun node2AnalysisCaseUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AnalysisCaseUsage
    

    fun node2AnalysisCaseDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AnalysisCaseDefinition
    

    fun node2Usage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage
    

    fun node2ReferenceUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ReferenceUsage
    

    fun node2Definition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Definition
    

    fun node2VariantMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.VariantMembership
    

    fun node2LifeClass (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.LifeClass
    

    fun node2EventOccurrenceUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.EventOccurrenceUsage
    

    fun node2OccurrenceDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.OccurrenceDefinition
    

    fun node2OccurrenceUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.OccurrenceUsage
    

    fun node2PortionKind (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PortionKind
    

    fun node2CaseDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.CaseDefinition
    

    fun node2CaseUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.CaseUsage
    

    fun node2ObjectiveMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ObjectiveMembership
    

    fun node2UseCaseUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.UseCaseUsage
    

    fun node2UseCaseDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.UseCaseDefinition
    

    fun node2IncludeUseCaseUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.IncludeUseCaseUsage
    

    fun node2EnumerationDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.EnumerationDefinition
    

    fun node2EnumerationUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.EnumerationUsage
    

    fun node2ConjugatedPortDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConjugatedPortDefinition
    

    fun node2PortDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PortDefinition
    

    fun node2PortConjugation (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PortConjugation
    

    fun node2ConjugatedPortTyping (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConjugatedPortTyping
    

    fun node2PortUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PortUsage
    

    fun node2CalculationDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.CalculationDefinition
    

    fun node2CalculationUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.CalculationUsage
    

    fun node2PartDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PartDefinition
    

    fun node2PartUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PartUsage
    

    fun node2ConcernUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConcernUsage
    

    fun node2RequirementConstraintKind (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RequirementConstraintKind
    

    fun node2StakeholderMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.StakeholderMembership
    

    fun node2FramedConcernMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FramedConcernMembership
    

    fun node2SatisfyRequirementUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.SatisfyRequirementUsage
    

    fun node2RequirementUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RequirementUsage
    

    fun node2ActorMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActorMembership
    

    fun node2SubjectMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.SubjectMembership
    

    fun node2RequirementDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RequirementDefinition
    

    fun node2RequirementConstraintMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RequirementConstraintMembership
    

    fun node2ConcernDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConcernDefinition
    

    fun node2MetadataDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.MetadataDefinition
    

    fun node2MetadataUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.MetadataUsage
    

    fun node2RenderingDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RenderingDefinition
    

    fun node2MembershipExpose (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.MembershipExpose
    

    fun node2Expose (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Expose
    

    fun node2ViewpointDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewpointDefinition
    

    fun node2ViewRenderingMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewRenderingMembership
    

    fun node2ViewUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewUsage
    

    fun node2ViewpointUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewpointUsage
    

    fun node2RenderingUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RenderingUsage
    

    fun node2NamespaceExpose (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.NamespaceExpose
    

    fun node2ViewDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewDefinition
    

    fun node2ItemUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ItemUsage
    

    fun node2ItemDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ItemDefinition
    

    fun node2AttributeDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AttributeDefinition
    

    fun node2AttributeUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AttributeUsage
    

    fun node2VerificationCaseDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.VerificationCaseDefinition
    

    fun node2VerificationCaseUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.VerificationCaseUsage
    

    fun node2RequirementVerificationMembership (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RequirementVerificationMembership
    

    fun node2InterfaceUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.InterfaceUsage
    

    fun node2InterfaceDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.InterfaceDefinition
    

    fun node2AcceptActionUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AcceptActionUsage
    

    fun node2DecisionNode (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.DecisionNode
    

    fun node2TriggerInvocationExpression (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.TriggerInvocationExpression
    

    fun node2ControlNode (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ControlNode
    

    fun node2MergeNode (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.MergeNode
    

    fun node2WhileLoopActionUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.WhileLoopActionUsage
    

    fun node2ForLoopActionUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ForLoopActionUsage
    

    fun node2AssignmentActionUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AssignmentActionUsage
    

    fun node2ActionDefinition (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionDefinition
    

    fun node2SendActionUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.SendActionUsage
    

    fun node2PerformActionUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PerformActionUsage
    

    fun node2TriggerKind (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.TriggerKind
    

    fun node2ActionUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage
    

    fun node2ForkNode (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ForkNode
    

    fun node2IfActionUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.IfActionUsage
    

    fun node2LoopActionUsage (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.LoopActionUsage
    

    fun node2JoinNode (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.JoinNode
    

    fun node2Identified (node : org.antlr.v4.runtime.RuleContext) : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Identified
}
