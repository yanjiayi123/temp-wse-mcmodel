package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.RuleContext
import org.wse.modelcopilot.metamodel.generated.sysmlv2.converter.AST2SysMLV2Converter
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Annotation
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Function
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.PackageBodyElementContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.PackageMemberContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.RootContext
import java.lang.reflect.Member

class SysMLV2Converter : AST2SysMLV2Converter {
    override fun node2CollectExpression(node: RuleContext): CollectExpression {
        TODO("Not yet implemented")
    }

    override fun node2SelectExpression(node: RuleContext): SelectExpression {
        TODO("Not yet implemented")
    }

    override fun node2FeatureReferenceExpression(node: RuleContext): FeatureReferenceExpression {
        TODO("Not yet implemented")
    }

    override fun node2MetadataAccessExpression(node: RuleContext): MetadataAccessExpression {
        TODO("Not yet implemented")
    }

    override fun node2LiteralInteger(node: RuleContext): LiteralInteger {
        TODO("Not yet implemented")
    }

    override fun node2OperatorExpression(node: RuleContext): OperatorExpression {
        TODO("Not yet implemented")
    }

    override fun node2NullExpression(node: RuleContext): NullExpression {
        TODO("Not yet implemented")
    }

    override fun node2LiteralBoolean(node: RuleContext): LiteralBoolean {
        TODO("Not yet implemented")
    }

    override fun node2LiteralString(node: RuleContext): LiteralString {
        TODO("Not yet implemented")
    }

    override fun node2LiteralRational(node: RuleContext): LiteralRational {
        TODO("Not yet implemented")
    }

    override fun node2LiteralInfinity(node: RuleContext): LiteralInfinity {
        TODO("Not yet implemented")
    }

    override fun node2InvocationExpression(node: RuleContext): InvocationExpression {
        TODO("Not yet implemented")
    }

    override fun node2FeatureChainExpression(node: RuleContext): FeatureChainExpression {
        TODO("Not yet implemented")
    }

    override fun node2LiteralExpression(node: RuleContext): LiteralExpression {
        TODO("Not yet implemented")
    }

    override fun node2FeatureValue(node: RuleContext): FeatureValue {
        TODO("Not yet implemented")
    }

    override fun node2Connector(node: RuleContext): Connector {
        TODO("Not yet implemented")
    }

    override fun node2BindingConnector(node: RuleContext): BindingConnector {
        TODO("Not yet implemented")
    }

    override fun node2Succession(node: RuleContext): Succession {
        TODO("Not yet implemented")
    }

    override fun node2AssociationStructure(node: RuleContext): AssociationStructure {
        TODO("Not yet implemented")
    }

    override fun node2Association(node: RuleContext): Association {
        TODO("Not yet implemented")
    }

    override fun node2Structure(node: RuleContext): Structure {
        TODO("Not yet implemented")
    }

    override fun node2Class(node: RuleContext): Class {
        TODO("Not yet implemented")
    }

    override fun node2SuccessionItemFlow(node: RuleContext): SuccessionItemFlow {
        TODO("Not yet implemented")
    }

    override fun node2ItemFlowEnd(node: RuleContext): ItemFlowEnd {
        TODO("Not yet implemented")
    }

    override fun node2ItemFeature(node: RuleContext): ItemFeature {
        TODO("Not yet implemented")
    }

    override fun node2ItemFlow(node: RuleContext): ItemFlow {
        TODO("Not yet implemented")
    }

    override fun node2Interaction(node: RuleContext): Interaction {
        TODO("Not yet implemented")
    }

    override fun node2Step(node: RuleContext): Step {
        TODO("Not yet implemented")
    }

    override fun node2ParameterMembership(node: RuleContext): ParameterMembership {
        TODO("Not yet implemented")
    }

    override fun node2Behavior(node: RuleContext): Behavior {
        TODO("Not yet implemented")
    }

    override fun node2LibraryPackage(node: RuleContext): LibraryPackage {
        TODO("Not yet implemented")
    }

    override fun node2ElementFilterMembership(node: RuleContext): ElementFilterMembership {
        TODO("Not yet implemented")
    }

    override fun node2Package(node: RuleContext): Package {
        TODO("Not yet implemented")
    }

    override fun node2DataType(node: RuleContext): DataType {
        TODO("Not yet implemented")
    }

    override fun node2Expression(node: RuleContext): Expression {
        TODO("Not yet implemented")
    }

    override fun node2Predicate(node: RuleContext): Predicate {
        TODO("Not yet implemented")
    }

    override fun node2ReturnParameterMembership(node: RuleContext): ReturnParameterMembership {
        TODO("Not yet implemented")
    }

    override fun node2Function(node: RuleContext): Function {
        TODO("Not yet implemented")
    }

    override fun node2BooleanExpression(node: RuleContext): BooleanExpression {
        TODO("Not yet implemented")
    }

    override fun node2Invariant(node: RuleContext): Invariant {
        TODO("Not yet implemented")
    }

    override fun node2ResultExpressionMembership(node: RuleContext): ResultExpressionMembership {
        TODO("Not yet implemented")
    }

    override fun node2Metaclass(node: RuleContext): Metaclass {
        TODO("Not yet implemented")
    }

    override fun node2MetadataFeature(node: RuleContext): MetadataFeature {
        TODO("Not yet implemented")
    }

    override fun node2MultiplicityRange(node: RuleContext): MultiplicityRange {
        TODO("Not yet implemented")
    }

    override fun node2Differencing(node: RuleContext): Differencing {
        TODO("Not yet implemented")
    }

    override fun node2FeatureDirectionKind(node: RuleContext): FeatureDirectionKind {
        TODO("Not yet implemented")
    }

    override fun node2Type(node: RuleContext): Type {
        TODO("Not yet implemented")
    }

    override fun node2FeatureMembership(node: RuleContext): FeatureMembership {
        TODO("Not yet implemented")
    }

    override fun node2Disjoining(node: RuleContext): Disjoining {
        TODO("Not yet implemented")
    }

    override fun node2Multiplicity(node: RuleContext): Multiplicity {
        TODO("Not yet implemented")
    }

    override fun node2Conjugation(node: RuleContext): Conjugation {
        TODO("Not yet implemented")
    }

    override fun node2Specialization(node: RuleContext): Specialization {
        TODO("Not yet implemented")
    }

    override fun node2Intersecting(node: RuleContext): Intersecting {
        TODO("Not yet implemented")
    }

    override fun node2Unioning(node: RuleContext): Unioning {
        TODO("Not yet implemented")
    }

    override fun node2Classifier(node: RuleContext): Classifier {
        TODO("Not yet implemented")
    }

    override fun node2Subclassification(node: RuleContext): Subclassification {
        TODO("Not yet implemented")
    }

    override fun node2EndFeatureMembership(node: RuleContext): EndFeatureMembership {
        TODO("Not yet implemented")
    }

    override fun node2FeatureChaining(node: RuleContext): FeatureChaining {
        TODO("Not yet implemented")
    }

    override fun node2Feature(node: RuleContext): Feature {
        TODO("Not yet implemented")
    }

    override fun node2Subsetting(node: RuleContext): Subsetting {
        TODO("Not yet implemented")
    }

    override fun node2FeatureTyping(node: RuleContext): FeatureTyping {
        TODO("Not yet implemented")
    }

    override fun node2TypeFeaturing(node: RuleContext): TypeFeaturing {
        TODO("Not yet implemented")
    }

    override fun node2ReferenceSubsetting(node: RuleContext): ReferenceSubsetting {
        TODO("Not yet implemented")
    }

    override fun node2Featuring(node: RuleContext): Featuring {
        TODO("Not yet implemented")
    }

    override fun node2Redefinition(node: RuleContext): Redefinition {
        TODO("Not yet implemented")
    }

    override fun node2FeatureInverting(node: RuleContext): FeatureInverting {
        TODO("Not yet implemented")
    }

    override fun node2Element(node: RuleContext): Element {
        TODO("Not yet implemented")
    }

    override fun node2Relationship(node: RuleContext): Relationship {
        TODO("Not yet implemented")
    }

    override fun node2Annotation(node: RuleContext): Annotation {
        TODO("Not yet implemented")
    }

    override fun node2AnnotatingElement(node: RuleContext): AnnotatingElement {
        TODO("Not yet implemented")
    }

    override fun node2Comment(node: RuleContext): Comment {
        TODO("Not yet implemented")
    }

    override fun node2TextualRepresentation(node: RuleContext): TextualRepresentation {
        TODO("Not yet implemented")
    }

    override fun node2Documentation(node: RuleContext): Documentation {
        TODO("Not yet implemented")
    }

    override fun node2VisibilityKind(node: RuleContext): VisibilityKind {
        TODO("Not yet implemented")
    }

    override fun node2Namespace(node: RuleContext): Namespace {
        val rootNamespace = Namespace()
        if (node is RootContext) {
            val namespaceNode = node.rootNamespace()
            namespaceNode.children.forEach{ packageBodyElement ->
                if (packageBodyElement is PackageBodyElementContext) {
                    packageBodyElement.children.forEach{ packageMember ->
                        if (packageMember is PackageMemberContext) {
                            node2OwningMembership(packageMember)
                        }
                    }
                }
            }
        }

        return rootNamespace
    }

    override fun node2Import(node: RuleContext): Import {
        TODO("Not yet implemented")
    }

    override fun node2Membership(node: RuleContext): Membership {
        TODO("Not yet implemented")
    }

    override fun node2OwningMembership(node: RuleContext): OwningMembership {
        TODO("Not yet implemented")
    }

    override fun node2MembershipImport(node: RuleContext): MembershipImport {
        TODO("Not yet implemented")
    }

    override fun node2NamespaceImport(node: RuleContext): NamespaceImport {
        TODO("Not yet implemented")
    }

    override fun node2Dependency(node: RuleContext): Dependency {
        TODO("Not yet implemented")
    }

    override fun node2StateSubactionMembership(node: RuleContext): StateSubactionMembership {
        TODO("Not yet implemented")
    }

    override fun node2StateSubactionKind(node: RuleContext): StateSubactionKind {
        TODO("Not yet implemented")
    }

    override fun node2TransitionFeatureKind(node: RuleContext): TransitionFeatureKind {
        TODO("Not yet implemented")
    }

    override fun node2TransitionFeatureMembership(node: RuleContext): TransitionFeatureMembership {
        TODO("Not yet implemented")
    }

    override fun node2TransitionUsage(node: RuleContext): TransitionUsage {
        TODO("Not yet implemented")
    }

    override fun node2ExhibitStateUsage(node: RuleContext): ExhibitStateUsage {
        TODO("Not yet implemented")
    }

    override fun node2StateUsage(node: RuleContext): StateUsage {
        TODO("Not yet implemented")
    }

    override fun node2StateDefinition(node: RuleContext): StateDefinition {
        TODO("Not yet implemented")
    }

    override fun node2ConstraintUsage(node: RuleContext): ConstraintUsage {
        TODO("Not yet implemented")
    }

    override fun node2AssertConstraintUsage(node: RuleContext): AssertConstraintUsage {
        TODO("Not yet implemented")
    }

    override fun node2ConstraintDefinition(node: RuleContext): ConstraintDefinition {
        TODO("Not yet implemented")
    }

    override fun node2FlowConnectionUsage(node: RuleContext): FlowConnectionUsage {
        TODO("Not yet implemented")
    }

    override fun node2FlowConnectionDefinition(node: RuleContext): FlowConnectionDefinition {
        TODO("Not yet implemented")
    }

    override fun node2ConnectorAsUsage(node: RuleContext): ConnectorAsUsage {
        TODO("Not yet implemented")
    }

    override fun node2SuccessionFlowConnectionUsage(node: RuleContext): SuccessionFlowConnectionUsage {
        TODO("Not yet implemented")
    }

    override fun node2ConnectionUsage(node: RuleContext): ConnectionUsage {
        TODO("Not yet implemented")
    }

    override fun node2BindingConnectorAsUsage(node: RuleContext): BindingConnectorAsUsage {
        TODO("Not yet implemented")
    }

    override fun node2SuccessionAsUsage(node: RuleContext): SuccessionAsUsage {
        TODO("Not yet implemented")
    }

    override fun node2ConnectionDefinition(node: RuleContext): ConnectionDefinition {
        TODO("Not yet implemented")
    }

    override fun node2AllocationDefinition(node: RuleContext): AllocationDefinition {
        TODO("Not yet implemented")
    }

    override fun node2AllocationUsage(node: RuleContext): AllocationUsage {
        TODO("Not yet implemented")
    }

    override fun node2AnalysisCaseUsage(node: RuleContext): AnalysisCaseUsage {
        TODO("Not yet implemented")
    }

    override fun node2AnalysisCaseDefinition(node: RuleContext): AnalysisCaseDefinition {
        TODO("Not yet implemented")
    }

    override fun node2Usage(node: RuleContext): Usage {
        TODO("Not yet implemented")
    }

    override fun node2ReferenceUsage(node: RuleContext): ReferenceUsage {
        TODO("Not yet implemented")
    }

    override fun node2Definition(node: RuleContext): Definition {
        TODO("Not yet implemented")
    }

    override fun node2VariantMembership(node: RuleContext): VariantMembership {
        TODO("Not yet implemented")
    }

    override fun node2LifeClass(node: RuleContext): LifeClass {
        TODO("Not yet implemented")
    }

    override fun node2EventOccurrenceUsage(node: RuleContext): EventOccurrenceUsage {
        TODO("Not yet implemented")
    }

    override fun node2OccurrenceDefinition(node: RuleContext): OccurrenceDefinition {
        TODO("Not yet implemented")
    }

    override fun node2OccurrenceUsage(node: RuleContext): OccurrenceUsage {
        TODO("Not yet implemented")
    }

    override fun node2PortionKind(node: RuleContext): PortionKind {
        TODO("Not yet implemented")
    }

    override fun node2CaseDefinition(node: RuleContext): CaseDefinition {
        TODO("Not yet implemented")
    }

    override fun node2CaseUsage(node: RuleContext): CaseUsage {
        TODO("Not yet implemented")
    }

    override fun node2ObjectiveMembership(node: RuleContext): ObjectiveMembership {
        TODO("Not yet implemented")
    }

    override fun node2UseCaseUsage(node: RuleContext): UseCaseUsage {
        TODO("Not yet implemented")
    }

    override fun node2UseCaseDefinition(node: RuleContext): UseCaseDefinition {
        TODO("Not yet implemented")
    }

    override fun node2IncludeUseCaseUsage(node: RuleContext): IncludeUseCaseUsage {
        TODO("Not yet implemented")
    }

    override fun node2EnumerationDefinition(node: RuleContext): EnumerationDefinition {
        TODO("Not yet implemented")
    }

    override fun node2EnumerationUsage(node: RuleContext): EnumerationUsage {
        TODO("Not yet implemented")
    }

    override fun node2ConjugatedPortDefinition(node: RuleContext): ConjugatedPortDefinition {
        TODO("Not yet implemented")
    }

    override fun node2PortDefinition(node: RuleContext): PortDefinition {
        TODO("Not yet implemented")
    }

    override fun node2PortConjugation(node: RuleContext): PortConjugation {
        TODO("Not yet implemented")
    }

    override fun node2ConjugatedPortTyping(node: RuleContext): ConjugatedPortTyping {
        TODO("Not yet implemented")
    }

    override fun node2PortUsage(node: RuleContext): PortUsage {
        TODO("Not yet implemented")
    }

    override fun node2CalculationDefinition(node: RuleContext): CalculationDefinition {
        TODO("Not yet implemented")
    }

    override fun node2CalculationUsage(node: RuleContext): CalculationUsage {
        TODO("Not yet implemented")
    }

    override fun node2PartDefinition(node: RuleContext): PartDefinition {
        TODO("Not yet implemented")
    }

    override fun node2PartUsage(node: RuleContext): PartUsage {
        TODO("Not yet implemented")
    }

    override fun node2ConcernUsage(node: RuleContext): ConcernUsage {
        TODO("Not yet implemented")
    }

    override fun node2RequirementConstraintKind(node: RuleContext): RequirementConstraintKind {
        TODO("Not yet implemented")
    }

    override fun node2StakeholderMembership(node: RuleContext): StakeholderMembership {
        TODO("Not yet implemented")
    }

    override fun node2FramedConcernMembership(node: RuleContext): FramedConcernMembership {
        TODO("Not yet implemented")
    }

    override fun node2SatisfyRequirementUsage(node: RuleContext): SatisfyRequirementUsage {
        TODO("Not yet implemented")
    }

    override fun node2RequirementUsage(node: RuleContext): RequirementUsage {
        TODO("Not yet implemented")
    }

    override fun node2ActorMembership(node: RuleContext): ActorMembership {
        TODO("Not yet implemented")
    }

    override fun node2SubjectMembership(node: RuleContext): SubjectMembership {
        TODO("Not yet implemented")
    }

    override fun node2RequirementDefinition(node: RuleContext): RequirementDefinition {
        TODO("Not yet implemented")
    }

    override fun node2RequirementConstraintMembership(node: RuleContext): RequirementConstraintMembership {
        TODO("Not yet implemented")
    }

    override fun node2ConcernDefinition(node: RuleContext): ConcernDefinition {
        TODO("Not yet implemented")
    }

    override fun node2MetadataDefinition(node: RuleContext): MetadataDefinition {
        TODO("Not yet implemented")
    }

    override fun node2MetadataUsage(node: RuleContext): MetadataUsage {
        TODO("Not yet implemented")
    }

    override fun node2RenderingDefinition(node: RuleContext): RenderingDefinition {
        TODO("Not yet implemented")
    }

    override fun node2MembershipExpose(node: RuleContext): MembershipExpose {
        TODO("Not yet implemented")
    }

    override fun node2Expose(node: RuleContext): Expose {
        TODO("Not yet implemented")
    }

    override fun node2ViewpointDefinition(node: RuleContext): ViewpointDefinition {
        TODO("Not yet implemented")
    }

    override fun node2ViewRenderingMembership(node: RuleContext): ViewRenderingMembership {
        TODO("Not yet implemented")
    }

    override fun node2ViewUsage(node: RuleContext): ViewUsage {
        TODO("Not yet implemented")
    }

    override fun node2ViewpointUsage(node: RuleContext): ViewpointUsage {
        TODO("Not yet implemented")
    }

    override fun node2RenderingUsage(node: RuleContext): RenderingUsage {
        TODO("Not yet implemented")
    }

    override fun node2NamespaceExpose(node: RuleContext): NamespaceExpose {
        TODO("Not yet implemented")
    }

    override fun node2ViewDefinition(node: RuleContext): ViewDefinition {
        TODO("Not yet implemented")
    }

    override fun node2ItemUsage(node: RuleContext): ItemUsage {
        TODO("Not yet implemented")
    }

    override fun node2ItemDefinition(node: RuleContext): ItemDefinition {
        TODO("Not yet implemented")
    }

    override fun node2AttributeDefinition(node: RuleContext): AttributeDefinition {
        TODO("Not yet implemented")
    }

    override fun node2AttributeUsage(node: RuleContext): AttributeUsage {
        TODO("Not yet implemented")
    }

    override fun node2VerificationCaseDefinition(node: RuleContext): VerificationCaseDefinition {
        TODO("Not yet implemented")
    }

    override fun node2VerificationCaseUsage(node: RuleContext): VerificationCaseUsage {
        TODO("Not yet implemented")
    }

    override fun node2RequirementVerificationMembership(node: RuleContext): RequirementVerificationMembership {
        TODO("Not yet implemented")
    }

    override fun node2InterfaceUsage(node: RuleContext): InterfaceUsage {
        TODO("Not yet implemented")
    }

    override fun node2InterfaceDefinition(node: RuleContext): InterfaceDefinition {
        TODO("Not yet implemented")
    }

    override fun node2AcceptActionUsage(node: RuleContext): AcceptActionUsage {
        TODO("Not yet implemented")
    }

    override fun node2DecisionNode(node: RuleContext): DecisionNode {
        TODO("Not yet implemented")
    }

    override fun node2TriggerInvocationExpression(node: RuleContext): TriggerInvocationExpression {
        TODO("Not yet implemented")
    }

    override fun node2ControlNode(node: RuleContext): ControlNode {
        TODO("Not yet implemented")
    }

    override fun node2MergeNode(node: RuleContext): MergeNode {
        TODO("Not yet implemented")
    }

    override fun node2WhileLoopActionUsage(node: RuleContext): WhileLoopActionUsage {
        TODO("Not yet implemented")
    }

    override fun node2ForLoopActionUsage(node: RuleContext): ForLoopActionUsage {
        TODO("Not yet implemented")
    }

    override fun node2AssignmentActionUsage(node: RuleContext): AssignmentActionUsage {
        TODO("Not yet implemented")
    }

    override fun node2ActionDefinition(node: RuleContext): ActionDefinition {
        TODO("Not yet implemented")
    }

    override fun node2SendActionUsage(node: RuleContext): SendActionUsage {
        TODO("Not yet implemented")
    }

    override fun node2PerformActionUsage(node: RuleContext): PerformActionUsage {
        TODO("Not yet implemented")
    }

    override fun node2TriggerKind(node: RuleContext): TriggerKind {
        TODO("Not yet implemented")
    }

    override fun node2ActionUsage(node: RuleContext): ActionUsage {
        TODO("Not yet implemented")
    }

    override fun node2ForkNode(node: RuleContext): ForkNode {
        TODO("Not yet implemented")
    }

    override fun node2IfActionUsage(node: RuleContext): IfActionUsage {
        TODO("Not yet implemented")
    }

    override fun node2LoopActionUsage(node: RuleContext): LoopActionUsage {
        TODO("Not yet implemented")
    }

    override fun node2JoinNode(node: RuleContext): JoinNode {
        TODO("Not yet implemented")
    }

    override fun node2Identified(node: RuleContext): Identified {
        TODO("Not yet implemented")
    }

}