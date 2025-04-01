package org.wse.modelcopilot.util.text2modelparser.base

import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Annotation
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Function
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.impl.*
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import java.util.*

/**
 * 负责element的创建和管理
 */
//TODO this class can be optimized
class ElementRegistry {
    lateinit var file : ModelCodeFile // 目前正在处理的文件
    private var curScope : Scope = Scope() // 当前所在作用域
    val globalSymbolTable = mutableMapOf<Element, Decl>() //保存所有注册的element和其对应的decl

    private val referenceAssignmentList = mutableListOf<ReferenceAssignment>() // 保存需要进行名称解析的元素 延迟处理
    val importList = mutableListOf<Import>() // 用于处理import 延迟处理

    var curNamespace: Namespace? = null // 当前所在的命名空间

    /**
     * 解析新文件时 初始化
     * @param file 新文件
     * @param scope 新文件的顶层作用域
     */
    fun init(scope: Scope, file: ModelCodeFile) {
        curScope = scope
        this.file = file
        globalSymbolTable.clear()
        referenceAssignmentList.clear()
        importList.clear()
    }

    /**
     * 进入新的命名空间
     */
    fun enterNamespace(namespace: Namespace) {
        curNamespace = namespace
        // 进入作用域
        curScope = globalSymbolTable[namespace]!!.ownedScope
        namespace.declaredName?.let { curScope.name = namespace.declaredName }
    }

    /**
     * 退出当前命名空间，返回上一层
     */
    fun exitNamespace(ctx: ParserRuleContext) {
        curNamespace = curNamespace!!.owningNamespace
        // 退出当前作用域
        curScope.createNameMap() // 离开作用域时为其建立索引
        curScope.owningDecl?.owningScope?.let {
            curScope = it
        } ?: throw ModelConstraintViolationException("Exited to a non-existent scope", ctx.start.line, file.name)
    }

    /**
     * 一个作用域访问完成时建立按名称的索引
     */
    fun createMapForScope() {
        curScope.createNameMap()
    }

    /// 添加一个ReferenceAssignment
    /// ctx未使用 可能会用于添加日志
    fun addReferenceAssignment(referenceAssignment: ReferenceAssignment, ctx: ParserRuleContext) {
        referenceAssignmentList.add(referenceAssignment)
    }

    /// 获取element对应的decl
    fun getDecl(element: Element): Decl? = globalSymbolTable[element]

    fun getReferenceAssignments(): List<ReferenceAssignment> = referenceAssignmentList

    private fun register(element: Element, ctx: ParserRuleContext) {
        element.elementId = UUID.randomUUID().toString()
        val decl = Decl(element = element, owningScope = curScope, file = file, lineNumber = ctx.start.line, columnNumber = ctx.start.charPositionInLine)
        curScope.addDecl(decl)
        globalSymbolTable[element] = decl

        element.owningNamespace = curNamespace
    }

    /// ---------------------------------
    /// 每个类型的注册函数 返回初始化好的对象
    fun registerAcceptActionUsage(ctx: ParserRuleContext) : AcceptActionUsage {
        val acceptActionUsage: AcceptActionUsage = AcceptActionUsageImpl(
            payloadParameter = ReferenceUsageImpl()
        )
        register(acceptActionUsage, ctx)
        return acceptActionUsage
    }

    fun registerActionDefinition(ctx: ParserRuleContext) : ActionDefinition {
        val actionDefinition: ActionDefinition = ActionDefinitionImpl()
        register(actionDefinition, ctx)
        return actionDefinition
    }

    fun registerActionUsage(ctx: ParserRuleContext) : ActionUsage {
        val actionUsage: ActionUsage = ActionUsageImpl()
        register(actionUsage, ctx)
        return actionUsage
    }

    fun registerActorMembership(ctx: ParserRuleContext) : ActorMembership {
        val actorMembership: ActorMembership = ActorMembershipImpl(
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedActorParameter = PartUsageImpl(),
            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            ownedMemberParameter = FeatureImpl(),
            owningType = TypeImpl(),
            type = TypeImpl()
        )
        register(actorMembership, ctx)
        return actorMembership
    }

    fun registerAllocationDefinition(ctx: ParserRuleContext) : AllocationDefinition {
        val allocationDefinition: AllocationDefinition = AllocationDefinitionImpl()
        register(allocationDefinition, ctx)
        return allocationDefinition
    }

    fun registerAllocationUsage(ctx: ParserRuleContext) : AllocationUsage {
        val allocationUsage: AllocationUsage = AllocationUsageImpl()
        register(allocationUsage, ctx)
        return allocationUsage
    }

    fun registerAnalysisCaseDefinition(ctx: ParserRuleContext) : AnalysisCaseDefinition {
        val analysisCaseDefinition: AnalysisCaseDefinition = AnalysisCaseDefinitionImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(analysisCaseDefinition, ctx)
        return analysisCaseDefinition
    }

    fun registerAnalysisCaseUsage(ctx: ParserRuleContext) : AnalysisCaseUsage {
        val analysisCaseUsage: AnalysisCaseUsage = AnalysisCaseUsageImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(analysisCaseUsage, ctx)
        return analysisCaseUsage
    }

    fun registerAnnotatingElement(ctx: ParserRuleContext) : AnnotatingElement {
        val annotatingElement: AnnotatingElement = AnnotatingElementImpl()
        register(annotatingElement, ctx)
        return annotatingElement
    }

    fun registerAnnotation(ctx: ParserRuleContext) : Annotation {
        val annotation: Annotation = AnnotationImpl(
            annotatedElement = ElementImpl(),
            annotatingElement = AnnotatingElementImpl()
        )
        register(annotation, ctx)
        return annotation
    }

    fun registerAssertConstraintUsage(ctx: ParserRuleContext) : AssertConstraintUsage {
        val assertConstraintUsage: AssertConstraintUsage = AssertConstraintUsageImpl(
            assertedConstraint = ConstraintUsageImpl(
                result = FeatureImpl()
            ),
            result = FeatureImpl()
        )
        register(assertConstraintUsage, ctx)
        return assertConstraintUsage
    }

    fun registerAssignmentActionUsage(ctx: ParserRuleContext) : AssignmentActionUsage {
        val assignmentActionUsage: AssignmentActionUsage = AssignmentActionUsageImpl(
            referent = FeatureImpl()
        )
        register(assignmentActionUsage, ctx)
        return assignmentActionUsage
    }

    fun registerAssociation(ctx: ParserRuleContext) : Association {
        val association: Association = AssociationImpl()
        register(association, ctx)
        return association
    }

    fun registerAssociationStructure(ctx: ParserRuleContext) : AssociationStructure {
        val associationStructure: AssociationStructure = AssociationStructureImpl()
        register(associationStructure, ctx)
        return associationStructure
    }

    fun registerAttributeDefinition(ctx: ParserRuleContext) : AttributeDefinition {
        val attributeDefinition: AttributeDefinition = AttributeDefinitionImpl()
        register(attributeDefinition, ctx)
        return attributeDefinition
    }

    fun registerAttributeUsage(ctx: ParserRuleContext) : AttributeUsage {
        val attributeUsage: AttributeUsage = AttributeUsageImpl()
        register(attributeUsage, ctx)
        return attributeUsage
    }

    fun registerBehavior(ctx: ParserRuleContext) : Behavior {
        val behavior: Behavior = BehaviorImpl()
        register(behavior, ctx)
        return behavior
    }

    fun registerBindingConnector(ctx: ParserRuleContext) : BindingConnector {
        val bindingConnector: BindingConnector = BindingConnectorImpl()
        register(bindingConnector, ctx)
        return bindingConnector
    }

    fun registerBindingConnectorAsUsage(ctx: ParserRuleContext) : BindingConnectorAsUsage {
        val bindingConnectorAsUsage: BindingConnectorAsUsage = BindingConnectorAsUsageImpl()
        register(bindingConnectorAsUsage, ctx)
        return bindingConnectorAsUsage
    }

    fun registerBooleanExpression(ctx: ParserRuleContext) : BooleanExpression {
        val booleanExpression: BooleanExpression = BooleanExpressionImpl(
            result = FeatureImpl()
        )
        register(booleanExpression, ctx)
        return booleanExpression
    }

    fun registerCalculationDefinition(ctx: ParserRuleContext) : CalculationDefinition {
        val calculationDefinition: CalculationDefinition = CalculationDefinitionImpl(
            result = FeatureImpl()
        )
        register(calculationDefinition, ctx)
        return calculationDefinition
    }

    fun registerCalculationUsage(ctx: ParserRuleContext) : CalculationUsage {
        val calculationUsage: CalculationUsage = CalculationUsageImpl(
            result = FeatureImpl()
        )
        register(calculationUsage, ctx)
        return calculationUsage
    }

    fun registerCaseDefinition(ctx: ParserRuleContext) : CaseDefinition {
        val caseDefinition: CaseDefinition = CaseDefinitionImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(caseDefinition, ctx)
        return caseDefinition
    }

    fun registerCaseUsage(ctx: ParserRuleContext) : CaseUsage {
        val caseUsage: CaseUsage = CaseUsageImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(caseUsage, ctx)
        return caseUsage
    }

    fun registerClass(ctx: ParserRuleContext) : Class {
        val classElement: Class = ClassImpl()
        register(classElement, ctx)
        return classElement
    }

    fun registerClassifier(ctx: ParserRuleContext) : Classifier {
        val classifier: Classifier = ClassifierImpl()
        register(classifier, ctx)
        return classifier
    }

    fun registerCollectExpression(ctx: ParserRuleContext) : CollectExpression {
        val collectExpression: CollectExpression = CollectExpressionImpl(
            result = FeatureImpl()
        )
        register(collectExpression, ctx)
        return collectExpression
    }

    fun registerComment(ctx: ParserRuleContext) : Comment {
        val comment: Comment = CommentImpl(
            body = ""
        )
        register(comment, ctx)
        return comment
    }

    fun registerConcernDefinition(ctx: ParserRuleContext) : ConcernDefinition {
        val concernDefinition: ConcernDefinition = ConcernDefinitionImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(concernDefinition, ctx)
        return concernDefinition
    }

    fun registerConcernUsage(ctx: ParserRuleContext) : ConcernUsage {
        val concernUsage: ConcernUsage = ConcernUsageImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(concernUsage, ctx)
        return concernUsage
    }

    fun registerConjugatedPortDefinition(ctx: ParserRuleContext) : ConjugatedPortDefinition {
        val conjugatedPortDefinition : ConjugatedPortDefinition = ConjugatedPortDefinitionImpl(
            originalPortDefinition = PortDefinitionImpl(),
            ownedPortConjugator = PortConjugationImpl(
                conjugatedType = TypeImpl(),
                originalPortDefinition = PortDefinitionImpl(),
                originalType = TypeImpl()
            )
        )
        register(conjugatedPortDefinition, ctx)
        return conjugatedPortDefinition
    }

    fun registerConjugatedPortTyping(ctx: ParserRuleContext) : ConjugatedPortTyping {
        val conjugatedPortTyping: ConjugatedPortTyping = ConjugatedPortTypingImpl(
            conjugatedPortDefinition = ConjugatedPortDefinitionImpl(
                originalPortDefinition = PortDefinitionImpl(),
                ownedPortConjugator = PortConjugationImpl(
                    conjugatedType = TypeImpl(),
                    originalPortDefinition = PortDefinitionImpl(),
                    originalType = TypeImpl()
                )
            ),
            general = TypeImpl(),
            portDefinition = PortDefinitionImpl(),
            specific = TypeImpl(),
            type = TypeImpl(),
            typedFeature = FeatureImpl()
        )
        register(conjugatedPortTyping, ctx)
        return conjugatedPortTyping
    }

    fun registerConjugation(ctx: ParserRuleContext) : Conjugation {
        val conjugation: Conjugation = ConjugationImpl(
            conjugatedType = TypeImpl(),
            originalType = TypeImpl()
        )
        register(conjugation, ctx)
        return conjugation
    }

    fun registerConnectionDefinition(ctx: ParserRuleContext) : ConnectionDefinition {
        val connectionDefinition: ConnectionDefinition = ConnectionDefinitionImpl()
        register(connectionDefinition, ctx)
        return connectionDefinition
    }

    fun registerConnectionUsage(ctx: ParserRuleContext) : ConnectionUsage {
        val connectionUsage: ConnectionUsage = ConnectionUsageImpl()
        register(connectionUsage, ctx)
        return connectionUsage
    }

    fun registerConnector(ctx: ParserRuleContext) : Connector {
        val connector: Connector = ConnectorImpl()
        register(connector, ctx)
        return connector
    }

    fun registerConnectorAsUsage(ctx: ParserRuleContext) : ConnectorAsUsage {
        val connectorAsUsage: ConnectorAsUsage = ConnectorAsUsageImpl()
        register(connectorAsUsage, ctx)
        return connectorAsUsage
    }

    fun registerConstraintDefinition(ctx: ParserRuleContext) : ConstraintDefinition {
        val constraintDefinition: ConstraintDefinition = ConstraintDefinitionImpl(
            result = FeatureImpl()
        )
        register(constraintDefinition, ctx)
        return constraintDefinition
    }

    fun registerConstraintUsage(ctx: ParserRuleContext) : ConstraintUsage {
        val constraintUsage: ConstraintUsage = ConstraintUsageImpl(
            result = FeatureImpl()
        )
        register(constraintUsage, ctx)
        return constraintUsage
    }

    fun registerControlNode(ctx: ParserRuleContext) : ControlNode {
        val controlNode: ControlNode = ControlNodeImpl()
        register(controlNode, ctx)
        return controlNode
    }

    fun registerDataType(ctx: ParserRuleContext) : DataType {
        val dataType: DataType = DataTypeImpl()
        register(dataType, ctx)
        return dataType
    }

    fun registerDecisionNode(ctx: ParserRuleContext) : DecisionNode {
        val decisionNode: DecisionNode = DecisionNodeImpl()
        register(decisionNode, ctx)
        return decisionNode
    }

    fun registerDefinition(ctx: ParserRuleContext) : Definition {
        val definition: Definition = DefinitionImpl()
        register(definition, ctx)
        return definition
    }

    fun registerDependency(ctx: ParserRuleContext) : Dependency {
        val dependency: Dependency = DependencyImpl()
        register(dependency, ctx)
        return dependency
    }

    fun registerDifferencing(ctx: ParserRuleContext) : Differencing {
        val differencing: Differencing = DifferencingImpl(
            differencingType = TypeImpl(),
            typeDifferenced = TypeImpl()
        )
        register(differencing, ctx)
        return differencing
    }

    fun registerDisjoining(ctx: ParserRuleContext) : Disjoining {
        val disjoining: Disjoining = DisjoiningImpl(
            disjoiningType = TypeImpl(),
            typeDisjoined = TypeImpl()
        )
        register(disjoining, ctx)
        return disjoining
    }

    fun registerDocumentation(ctx: ParserRuleContext) : Documentation {
        val documentation: Documentation = DocumentationImpl(
            body = "",
            documentedElement = ElementImpl()
        )
        register(documentation, ctx)
        return documentation
    }

    fun registerElement(ctx: ParserRuleContext) : Element {
        val element: Element = ElementImpl()
        register(element, ctx)
        return element
    }

    fun registerElementFilterMembership(ctx: ParserRuleContext) : ElementFilterMembership {
        val elementFilterMembership: ElementFilterMembership = ElementFilterMembershipImpl(
            condition = ExpressionImpl(
                result = FeatureImpl()
            ),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl()
        )
        register(elementFilterMembership, ctx)
        return elementFilterMembership
    }

    fun registerEndFeatureMembership(ctx: ParserRuleContext) : EndFeatureMembership {
        val endFeatureMembership: EndFeatureMembership = EndFeatureMembershipImpl(
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            owningType = TypeImpl(),
            type = TypeImpl()
        )
        register(endFeatureMembership, ctx)
        return endFeatureMembership
    }

    fun registerEnumerationDefinition(ctx: ParserRuleContext) : EnumerationDefinition {
        val enumerationDefinition: EnumerationDefinition = EnumerationDefinitionImpl()
        register(enumerationDefinition, ctx)
        return enumerationDefinition
    }

    fun registerEnumerationUsage(ctx: ParserRuleContext) : EnumerationUsage {
        val enumerationUsage: EnumerationUsage = EnumerationUsageImpl(
            enumerationDefinition = EnumerationDefinitionImpl()
        )
        register(enumerationUsage, ctx)
        return enumerationUsage
    }

    fun registerEventOccurrenceUsage(ctx: ParserRuleContext) : EventOccurrenceUsage {
        val eventOccurrenceUsage: EventOccurrenceUsage = EventOccurrenceUsageImpl(
            eventOccurrence = OccurrenceUsageImpl()
        )
        register(eventOccurrenceUsage, ctx)
        return eventOccurrenceUsage
    }

    fun registerExhibitStateUsage(ctx: ParserRuleContext) : ExhibitStateUsage {
        val exhibitStateUsage: ExhibitStateUsage = ExhibitStateUsageImpl(
            eventOccurrence = OccurrenceUsageImpl(),
            exhibitedState = StateUsageImpl(),
            performedAction = ActionUsageImpl()
        )
        register(exhibitStateUsage, ctx)
        return exhibitStateUsage
    }

    fun registerExpose(ctx: ParserRuleContext) : Expose {
        val expose: Expose = ExposeImpl(
            importOwningNamespace = NamespaceImpl(),
            importedElement = ElementImpl()
        )
        register(expose, ctx)
        return expose
    }

    fun registerExpression(ctx: ParserRuleContext) : Expression {
        val expression: Expression = ExpressionImpl(
            result = FeatureImpl()
        )
        register(expression, ctx)
        return expression
    }

    fun registerFeature(ctx: ParserRuleContext) : Feature {
        val feature: Feature = FeatureImpl()
        register(feature, ctx)
        return feature
    }

    fun registerFeatureChainExpression(ctx: ParserRuleContext) : FeatureChainExpression {
        val featureChainExpression: FeatureChainExpression = FeatureChainExpressionImpl(
            result = FeatureImpl(), //TODO
            targetFeature = FeatureImpl() //TODO
        )
        register(featureChainExpression, ctx)
        return featureChainExpression
    }

    fun registerFeatureChaining(ctx: ParserRuleContext) : FeatureChaining {
        val featureChaining: FeatureChaining = FeatureChainingImpl(
            chainingFeature = FeatureImpl(),
            featureChained = FeatureImpl()
        )
        register(featureChaining, ctx)
        return featureChaining
    }

    fun registerFeatureInverting(ctx: ParserRuleContext) : FeatureInverting {
        val featureInverting: FeatureInverting = FeatureInvertingImpl(
            featureInverted = FeatureImpl(),
            invertingFeature = FeatureImpl()
        )
        register(featureInverting, ctx)
        return featureInverting
    }

    fun registerFeatureMembership(ctx: ParserRuleContext) : FeatureMembership {
        val featureMembership: FeatureMembership = FeatureMembershipImpl(
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            owningType = TypeImpl(),
            type = TypeImpl()
        )
        register(featureMembership, ctx)
        return featureMembership
    }

    fun registerFeatureReferenceExpression(ctx: ParserRuleContext) : FeatureReferenceExpression {
        val featureReferenceExpression: FeatureReferenceExpression = FeatureReferenceExpressionImpl(
            referent = FeatureImpl(), //TODO
            result = FeatureImpl() //TODO
        )
        register(featureReferenceExpression, ctx)
        return featureReferenceExpression
    }

    fun registerFeatureTyping(ctx: ParserRuleContext) : FeatureTyping {
        val featureTyping: FeatureTyping = FeatureTypingImpl(
            general = TypeImpl(),
            specific = TypeImpl(),
            type = TypeImpl(),
            typedFeature = FeatureImpl()
        )
        register(featureTyping, ctx)
        return featureTyping
    }

    fun registerFeatureValue(ctx: ParserRuleContext) : FeatureValue {
        val featureValue: FeatureValue = FeatureValueImpl(
            featureWithValue = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl(),
            value = ExpressionImpl(
                result = FeatureImpl()
            )
        )
        register(featureValue, ctx)
        return featureValue
    }

    fun registerFeaturing(ctx: ParserRuleContext) : Featuring {
        val featuring: Featuring = FeaturingImpl(
            feature = FeatureImpl(),
            type = TypeImpl()
        )
        register(featuring, ctx)
        return featuring
    }

    fun registerFlowConnectionDefinition(ctx: ParserRuleContext) : FlowConnectionDefinition {
        val flowConnectionDefinition: FlowConnectionDefinition = FlowConnectionDefinitionImpl()
        register(flowConnectionDefinition, ctx)
        return flowConnectionDefinition
    }

    fun registerFlowConnectionUsage(ctx: ParserRuleContext) : FlowConnectionUsage {
        val flowConnectionUsage: FlowConnectionUsage = FlowConnectionUsageImpl()
        register(flowConnectionUsage, ctx)
        return flowConnectionUsage
    }

    fun registerForkNode(ctx: ParserRuleContext) : ForkNode {
        val forkNode: ForkNode = ForkNodeImpl()
        register(forkNode, ctx)
        return forkNode
    }

    fun registerForLoopActionUsage(ctx: ParserRuleContext) : ForLoopActionUsage {
        val forLoopActionUsage: ForLoopActionUsage = ForLoopActionUsageImpl(
            bodyAction = ActionUsageImpl(),
            loopVariable = ReferenceUsageImpl(),
            seqArgument = ExpressionImpl(
                result = FeatureImpl()
            )
        )
        register(forLoopActionUsage, ctx)
        return forLoopActionUsage
    }

    fun registerFramedConcernMembership(ctx: ParserRuleContext) : FramedConcernMembership {
        val framedConcernMembership: FramedConcernMembership = FramedConcernMembershipImpl(
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedConcern = ConcernUsageImpl(
                result = FeatureImpl(),
                subjectParameter = UsageImpl()
            ),
            ownedConstraint = ConstraintUsageImpl(
                result = FeatureImpl()
            ),
            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            owningType = TypeImpl(),
            referencedConcern = ConcernUsageImpl(
                result = FeatureImpl(),
                subjectParameter = UsageImpl()
            ),
            referencedConstraint = ConstraintUsageImpl(
                result = FeatureImpl()
            ),
            type = TypeImpl()
        )
        register(framedConcernMembership, ctx)
        return framedConcernMembership
    }

    fun registerFunction(ctx: ParserRuleContext) : Function {
        val function: Function = FunctionImpl(
            result = FeatureImpl()
        )
        register(function, ctx)
        return function
    }

    fun registerIfActionUsage(ctx: ParserRuleContext) : IfActionUsage {
        val ifActionUsage: IfActionUsage = IfActionUsageImpl(
            ifArgument = ExpressionImpl(
                result = FeatureImpl()
            ),
            thenAction = ActionUsageImpl()
        )
        register(ifActionUsage, ctx)
        return ifActionUsage
    }

    fun registerImport(ctx: ParserRuleContext) : Import {
        val import: Import = ImportImpl(
            importOwningNamespace = NamespaceImpl(),
            importedElement = ElementImpl()
        )
        register(import, ctx)
        return import
    }

    fun registerIncludeUseCaseUsage(ctx: ParserRuleContext) : IncludeUseCaseUsage {
        val includeUseCaseUsage: IncludeUseCaseUsage = IncludeUseCaseUsageImpl(
            eventOccurrence = OccurrenceUsageImpl(),
            performedAction = ActionUsageImpl(),
            result = FeatureImpl(),
            subjectParameter = UsageImpl(),
            useCaseIncluded = UseCaseUsageImpl(
                result = FeatureImpl(),
                subjectParameter = UsageImpl()
            )
        )
        register(includeUseCaseUsage, ctx)
        return includeUseCaseUsage
    }

    fun registerInteraction(ctx: ParserRuleContext) : Interaction {
        val interaction: Interaction = InteractionImpl()
        register(interaction, ctx)
        return interaction
    }

    fun registerInterfaceDefinition(ctx: ParserRuleContext) : InterfaceDefinition {
        val interfaceDefinition: InterfaceDefinition = InterfaceDefinitionImpl()
        register(interfaceDefinition, ctx)
        return interfaceDefinition
    }

    fun registerInterfaceUsage(ctx: ParserRuleContext) : InterfaceUsage {
        val interfaceUsage: InterfaceUsage = InterfaceUsageImpl()
        register(interfaceUsage, ctx)
        return interfaceUsage
    }

    fun registerIntersecting(ctx: ParserRuleContext) : Intersecting {
        val intersecting: Intersecting = IntersectingImpl(
            intersectingType = TypeImpl(),
            typeIntersected = TypeImpl()
        )
        register(intersecting, ctx)
        return intersecting
    }

    fun registerInvariant(ctx: ParserRuleContext) : Invariant {
        val invariant: Invariant = InvariantImpl(
            result = FeatureImpl()
        )
        register(invariant, ctx)
        return invariant
    }

    fun registerInvocationExpression(ctx: ParserRuleContext) : InvocationExpression {
        val invocationExpression: InvocationExpression = InvocationExpressionImpl(
            result = FeatureImpl()
        )
        register(invocationExpression, ctx)
        return invocationExpression
    }

    fun registerItemDefinition(ctx: ParserRuleContext) : ItemDefinition {
        val itemDefinition: ItemDefinition = ItemDefinitionImpl()
        register(itemDefinition, ctx)
        return itemDefinition
    }

    fun registerItemFeature(ctx: ParserRuleContext) : ItemFeature {
        val itemFeature: ItemFeature = ItemFeatureImpl()
        register(itemFeature, ctx)
        return itemFeature
    }

    fun registerItemFlow(ctx: ParserRuleContext) : ItemFlow {
        val itemFlow: ItemFlow = ItemFlowImpl()
        register(itemFlow, ctx)
        return itemFlow
    }

    fun registerItemFlowEnd(ctx: ParserRuleContext) : ItemFlowEnd {
        val itemFlowEnd: ItemFlowEnd = ItemFlowEndImpl()
        register(itemFlowEnd, ctx)
        return itemFlowEnd
    }

    fun registerItemUsage(ctx: ParserRuleContext) : ItemUsage {
        val itemUsage: ItemUsage = ItemUsageImpl()
        register(itemUsage, ctx)
        return itemUsage
    }

    fun registerJoinNode(ctx: ParserRuleContext) : JoinNode {
        val joinNode: JoinNode = JoinNodeImpl()
        register(joinNode, ctx)
        return joinNode
    }

    fun registerLibraryPackage(ctx: ParserRuleContext) : LibraryPackage {
        val libraryPackage: LibraryPackage = LibraryPackageImpl()
        register(libraryPackage, ctx)
        return libraryPackage
    }

    fun registerLifeClass(ctx: ParserRuleContext) : LifeClass {
        val lifeClass: LifeClass = LifeClassImpl()
        register(lifeClass, ctx)
        return lifeClass
    }

    fun registerLiteralBoolean(ctx: ParserRuleContext) : LiteralBoolean {
        val literalBoolean: LiteralBoolean = LiteralBooleanImpl(
            result = FeatureImpl()
        )
        register(literalBoolean, ctx)
        return literalBoolean
    }

    fun registerLiteralExpression(ctx: ParserRuleContext) : LiteralExpression {
        val literalExpression: LiteralExpression = LiteralExpressionImpl(
            result = FeatureImpl()
        )
        register(literalExpression, ctx)
        return literalExpression
    }

    fun registerLiteralInfinity(ctx: ParserRuleContext) : LiteralInfinity {
        val literalInfinity: LiteralInfinity = LiteralInfinityImpl(
            result = FeatureImpl()
        )
        register(literalInfinity, ctx)
        return literalInfinity
    }

    fun registerLiteralInteger(ctx: ParserRuleContext) : LiteralInteger {
        val literalInteger: LiteralInteger = LiteralIntegerImpl(
            result = FeatureImpl()
        )
        register(literalInteger, ctx)
        return literalInteger
    }

    fun registerLiteralRational(ctx: ParserRuleContext) : LiteralRational {
        val literalRational: LiteralRational = LiteralRationalImpl(
            result = FeatureImpl()
        )
        register(literalRational, ctx)
        return literalRational
    }

    fun registerLiteralString(ctx: ParserRuleContext) : LiteralString {
        val literalString: LiteralString = LiteralStringImpl(
            result = FeatureImpl()
        )
        register(literalString, ctx)
        return literalString
    }

    fun registerLoopActionUsage(ctx: ParserRuleContext) : LoopActionUsage {
        val loopActionUsage: LoopActionUsage = LoopActionUsageImpl(
            bodyAction = ActionUsageImpl()
        )
        register(loopActionUsage, ctx)
        return loopActionUsage
    }

    fun registerMembership(ctx: ParserRuleContext) : Membership {
        val membership: Membership = MembershipImpl(
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl()
        )
        register(membership, ctx)
        return membership
    }

    fun registerMembershipExpose(ctx: ParserRuleContext) : MembershipExpose {
        val membershipExpose: MembershipExpose = MembershipExposeImpl(
            importOwningNamespace = NamespaceImpl(),
            importedElement = ElementImpl(),
            importedMembership = MembershipImpl(
                memberElement = ElementImpl(),
                membershipOwningNamespace = NamespaceImpl()
            )
        )
        register(membershipExpose, ctx)
        return membershipExpose
    }

    fun registerMembershipImport(ctx: ParserRuleContext) : MembershipImport {
        val membershipImport: MembershipImport = MembershipImportImpl(
            importOwningNamespace = curNamespace!!,
            importedElement = ElementImpl(),
            importedMembership = MembershipImpl(
                memberElement = ElementImpl(),
                membershipOwningNamespace = NamespaceImpl()
            )
        )
        importList.add(membershipImport)
        register(membershipImport, ctx)
        return membershipImport
    }

    fun registerMergeNode(ctx: ParserRuleContext) : MergeNode {
        val mergeNode: MergeNode = MergeNodeImpl()
        register(mergeNode, ctx)
        return mergeNode
    }

    fun registerMetaclass(ctx: ParserRuleContext) : Metaclass {
        val metaclass: Metaclass = MetaclassImpl()
        register(metaclass, ctx)
        return metaclass
    }

    fun registerMetadataAccessExpression(ctx: ParserRuleContext) : MetadataAccessExpression {
        val metadataAccessExpression: MetadataAccessExpression = MetadataAccessExpressionImpl(
            referencedElement = ElementImpl(),
            result = FeatureImpl()
        )
        register(metadataAccessExpression, ctx)
        return metadataAccessExpression
    }

    fun registerMetadataDefinition(ctx: ParserRuleContext) : MetadataDefinition {
        val metadataDefinition: MetadataDefinition = MetadataDefinitionImpl()
        register(metadataDefinition, ctx)
        return metadataDefinition
    }

    fun registerMetadataFeature(ctx: ParserRuleContext) : MetadataFeature {
        val metadataFeature: MetadataFeature = MetadataFeatureImpl()
        register(metadataFeature, ctx)
        return metadataFeature
    }

    fun registerMetadataUsage(ctx: ParserRuleContext) : MetadataUsage {
        val metadataUsage: MetadataUsage = MetadataUsageImpl()
        register(metadataUsage, ctx)
        return metadataUsage
    }

    fun registerMultiplicity(ctx: ParserRuleContext) : Multiplicity {
        val multiplicity: Multiplicity = MultiplicityImpl()
        register(multiplicity, ctx)
        return multiplicity
    }

    fun registerMultiplicityRange(ctx: ParserRuleContext) : MultiplicityRange {
        val multiplicityRange: MultiplicityRange = MultiplicityRangeImpl(
            upperBound = ExpressionImpl(
                result = FeatureImpl()
            )
        )
        register(multiplicityRange, ctx)
        return multiplicityRange
    }

    fun registerNamespace(ctx: ParserRuleContext) : Namespace {
        val namespace: Namespace = NamespaceImpl()
        register(namespace, ctx)
        return namespace
    }

    fun registerNamespaceExpose(ctx: ParserRuleContext) : NamespaceExpose {
        val namespaceExpose: NamespaceExpose = NamespaceExposeImpl(
            importOwningNamespace = NamespaceImpl(),
            importedElement = ElementImpl(),
            importedNamespace = NamespaceImpl()
        )
        register(namespaceExpose, ctx)
        return namespaceExpose
    }

    fun registerNamespaceImport(ctx: ParserRuleContext) : NamespaceImport {
        val namespaceImport: NamespaceImport = NamespaceImportImpl(
            importOwningNamespace = curNamespace!!,
            importedElement = ElementImpl(),
            importedNamespace = NamespaceImpl()
        )
        importList.add(namespaceImport)
        register(namespaceImport, ctx)
        return namespaceImport
    }

    fun registerNullExpression(ctx: ParserRuleContext) : NullExpression {
        val nullExpression: NullExpression = NullExpressionImpl(
            result = FeatureImpl()
        )
        register(nullExpression, ctx)
        return nullExpression
    }

    fun registerObjectiveMembership(ctx: ParserRuleContext) : ObjectiveMembership {
        val objectiveMembership: ObjectiveMembership = ObjectiveMembershipImpl(
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            ownedObjectiveRequirement = RequirementUsageImpl(
                result = FeatureImpl(),
                subjectParameter = UsageImpl()
            ),
            owningType = TypeImpl(),
            type = TypeImpl()
        )
        register(objectiveMembership, ctx)
        return objectiveMembership
    }

    fun registerOccurrenceDefinition(ctx: ParserRuleContext) : OccurrenceDefinition {
        val occurrenceDefinition: OccurrenceDefinition = OccurrenceDefinitionImpl()
        register(occurrenceDefinition, ctx)
        return occurrenceDefinition
    }

    fun registerOccurrenceUsage(ctx: ParserRuleContext) : OccurrenceUsage {
        val occurrenceUsage: OccurrenceUsage = OccurrenceUsageImpl()
        register(occurrenceUsage, ctx)
        return occurrenceUsage
    }

    fun registerOperatorExpression(ctx: ParserRuleContext) : OperatorExpression {
        val operatorExpression: OperatorExpression = OperatorExpressionImpl(
            result = FeatureImpl() //TODO result
        )
        register(operatorExpression, ctx)
        return operatorExpression
    }

    fun registerOwningMembership(ctx: ParserRuleContext) : OwningMembership {
        val owningMembership: OwningMembership = OwningMembershipImpl(
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl()
        )
        register(owningMembership, ctx)
        return owningMembership
    }

    fun registerPackage(ctx: ParserRuleContext) : Package {
        val packageElement: Package = PackageImpl()
        register(packageElement, ctx)
        return packageElement
    }

    fun registerParameterMembership(ctx: ParserRuleContext) : ParameterMembership {
        val parameterMembership: ParameterMembership = ParameterMembershipImpl(
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            ownedMemberParameter = FeatureImpl(),
            owningType = TypeImpl(),
            type = TypeImpl()
        )
        register(parameterMembership, ctx)
        return parameterMembership
    }

    fun registerPartDefinition(ctx: ParserRuleContext) : PartDefinition {
        val partDefinition: PartDefinition = PartDefinitionImpl()
        register(partDefinition, ctx)
        return partDefinition
    }

    fun registerPartUsage(ctx: ParserRuleContext) : PartUsage {
        val partUsage: PartUsage = PartUsageImpl()
        register(partUsage, ctx)
        return partUsage
    }

    fun registerPerformActionUsage(ctx: ParserRuleContext) : PerformActionUsage {
        val performActionUsage: PerformActionUsage = PerformActionUsageImpl(
            eventOccurrence = OccurrenceUsageImpl(),
            performedAction = ActionUsageImpl()
        )
        register(performActionUsage, ctx)
        return performActionUsage
    }

    fun registerPortConjugation(ctx: ParserRuleContext) : PortConjugation {
        val portConjugation: PortConjugation = PortConjugationImpl(
            conjugatedPortDefinition = ConjugatedPortDefinitionImpl(
                originalPortDefinition = PortDefinitionImpl(),
                ownedPortConjugator = PortConjugationImpl(
                    conjugatedType = TypeImpl(),
                    originalPortDefinition = PortDefinitionImpl(),
                    originalType = TypeImpl()
                )
            ),
            conjugatedType = TypeImpl(),
            originalPortDefinition = PortDefinitionImpl(),
            originalType = TypeImpl()
        )
        register(portConjugation, ctx)
        return portConjugation
    }

    fun registerPortDefinition(ctx: ParserRuleContext) : PortDefinition {
        val portDefinition: PortDefinition = PortDefinitionImpl()
        register(portDefinition, ctx)
        return portDefinition
    }

    fun registerPortUsage(ctx: ParserRuleContext) : PortUsage {
        val portUsage: PortUsage = PortUsageImpl()
        register(portUsage, ctx)
        return portUsage
    }

    fun registerPredicate(ctx: ParserRuleContext) : Predicate {
        val predicate: Predicate = PredicateImpl(
            result = FeatureImpl()
        )
        register(predicate, ctx)
        return predicate
    }

    fun registerRedefinition(ctx: ParserRuleContext) : Redefinition {
        val redefinition: Redefinition = RedefinitionImpl(
            general = TypeImpl(),
            redefinedFeature = FeatureImpl(),
            redefiningFeature = FeatureImpl(),
            specific = TypeImpl(),
            subsettedFeature = FeatureImpl(),
            subsettingFeature = FeatureImpl()
        )
        register(redefinition, ctx)
        return redefinition
    }

    fun registerReferenceSubsetting(ctx: ParserRuleContext) : ReferenceSubsetting {
        val referenceSubsetting: ReferenceSubsetting = ReferenceSubsettingImpl(
            general = TypeImpl(),
            referencedFeature = FeatureImpl(),
            referencingFeature = FeatureImpl(),
            specific = TypeImpl(),
            subsettedFeature = FeatureImpl(),
            subsettingFeature = FeatureImpl()
        )
        register(referenceSubsetting, ctx)
        return referenceSubsetting
    }

    fun registerReferenceUsage(ctx: ParserRuleContext) : ReferenceUsage {
        val referenceUsage: ReferenceUsage = ReferenceUsageImpl()
        register(referenceUsage, ctx)
        return referenceUsage
    }

    fun registerRelationship(ctx: ParserRuleContext) : Relationship {
        val relationship: Relationship = RelationshipImpl()
        register(relationship, ctx)
        return relationship
    }

    fun registerRenderingDefinition(ctx: ParserRuleContext) : RenderingDefinition {
        val renderingDefinition: RenderingDefinition = RenderingDefinitionImpl()
        register(renderingDefinition, ctx)
        return renderingDefinition
    }

    fun registerRenderingUsage(ctx: ParserRuleContext) : RenderingUsage {
        val renderingUsage: RenderingUsage = RenderingUsageImpl()
        register(renderingUsage, ctx)
        return renderingUsage
    }

    fun registerRequirementConstraintMembership(ctx: ParserRuleContext) : RequirementConstraintMembership {
        val requirementConstraintMembership: RequirementConstraintMembership = RequirementConstraintMembershipImpl(
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedConstraint = ConstraintUsageImpl(
                result = FeatureImpl()
            ),
            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            owningType = TypeImpl(),
            referencedConstraint = ConstraintUsageImpl(
                result = FeatureImpl()
            ),
            type = TypeImpl()
        )
        register(requirementConstraintMembership, ctx)
        return requirementConstraintMembership
    }

    fun registerRequirementDefinition(ctx: ParserRuleContext) : RequirementDefinition {
        val requirementDefinition: RequirementDefinition = RequirementDefinitionImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(requirementDefinition, ctx)
        return requirementDefinition
    }

    fun registerRequirementUsage(ctx: ParserRuleContext) : RequirementUsage {
        val requirementUsage: RequirementUsage = RequirementUsageImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(requirementUsage, ctx)
        return requirementUsage
    }

    fun registerRequirementVerificationMembership(ctx: ParserRuleContext) : RequirementVerificationMembership {
        val requirementVerificationMembership: RequirementVerificationMembership = RequirementVerificationMembershipImpl(
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedConstraint = ConstraintUsageImpl(
                result = FeatureImpl()
            ),
            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            ownedRequirement = RequirementUsageImpl(
                result = FeatureImpl(),
                subjectParameter = UsageImpl()
            ),
            owningType = TypeImpl(),
            referencedConstraint = ConstraintUsageImpl(
                result = FeatureImpl()
            ),
            type = TypeImpl(),
            verifiedRequirement = RequirementUsageImpl(
                result = FeatureImpl(),
                subjectParameter = UsageImpl()
            )
        )
        register(requirementVerificationMembership, ctx)
        return requirementVerificationMembership
    }

    fun registerResultExpressionMembership(ctx: ParserRuleContext) : ResultExpressionMembership {
        val resultExpressionMembership: ResultExpressionMembership = ResultExpressionMembershipImpl(
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            ownedResultExpression = ExpressionImpl(
                result = FeatureImpl()
            ),
            owningType = TypeImpl(),
            type = TypeImpl()
        )
        register(resultExpressionMembership, ctx)
        return resultExpressionMembership
    }

    fun registerReturnParameterMembership(ctx: ParserRuleContext) : ReturnParameterMembership {
        val returnParameterMembership: ReturnParameterMembership = ReturnParameterMembershipImpl(
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            ownedMemberParameter = FeatureImpl(),
            owningType = TypeImpl(),
            type = TypeImpl()
        )
        register(returnParameterMembership, ctx)
        return returnParameterMembership
    }

    fun registerSatisfyRequirementUsage(ctx: ParserRuleContext) : SatisfyRequirementUsage {
        val satisfyRequirementUsage: SatisfyRequirementUsage = SatisfyRequirementUsageImpl(
            assertedConstraint = ConstraintUsageImpl(
                result = FeatureImpl()
            ),
            result = FeatureImpl(),
            satisfiedRequirement = RequirementUsageImpl(
                result = FeatureImpl(),
                subjectParameter = UsageImpl()
            ),
            satisfyingFeature = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(satisfyRequirementUsage, ctx)
        return satisfyRequirementUsage
    }

    fun registerSelectExpression(ctx: ParserRuleContext) : SelectExpression {
        val selectExpression: SelectExpression = SelectExpressionImpl(
            result = FeatureImpl()
        )
        register(selectExpression, ctx)
        return selectExpression
    }

    fun registerSendActionUsage(ctx: ParserRuleContext) : SendActionUsage {
        val sendActionUsage: SendActionUsage = SendActionUsageImpl(
            payloadArgument = ExpressionImpl(
                result = FeatureImpl()
            )
        )
        register(sendActionUsage, ctx)
        return sendActionUsage
    }

    fun registerSpecialization(ctx: ParserRuleContext) : Specialization {
        val specialization: Specialization = SpecializationImpl(
            general = TypeImpl(),
            specific = TypeImpl()
        )
        register(specialization, ctx)
        return specialization
    }

    fun registerStakeholderMembership(ctx: ParserRuleContext) : StakeholderMembership {
        val stakeholderMembership: StakeholderMembership = StakeholderMembershipImpl(
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),

            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            owningType = TypeImpl(),
            type = TypeImpl(),
            ownedMemberParameter = FeatureImpl(),
            ownedStakeholderParameter = PartUsageImpl()
        )
        register(stakeholderMembership, ctx)
        return stakeholderMembership
    }

    fun registerStateDefinition(ctx: ParserRuleContext) : StateDefinition {
        val stateDefinition: StateDefinition = StateDefinitionImpl()
        register(stateDefinition, ctx)
        return stateDefinition
    }

    fun registerStateSubactionMembership(ctx: ParserRuleContext) : StateSubactionMembership {
        val stateSubactionMembership: StateSubactionMembership = StateSubactionMembershipImpl(
            action = ActionUsageImpl(),
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            owningType = TypeImpl(),
            type = TypeImpl()
        )
        register(stateSubactionMembership, ctx)
        return stateSubactionMembership
    }

    fun registerStateUsage(ctx: ParserRuleContext) : StateUsage {
        val stateUsage: StateUsage = StateUsageImpl()
        register(stateUsage, ctx)
        return stateUsage
    }

    fun registerStep(ctx: ParserRuleContext) : Step {
        val step: Step = StepImpl()
        register(step, ctx)
        return step
    }

    fun registerStructure(ctx: ParserRuleContext) : Structure {
        val structure: Structure = StructureImpl()
        register(structure, ctx)
        return structure
    }

    fun registerSubclassification(ctx: ParserRuleContext) : Subclassification {
        val subclassification: Subclassification = SubclassificationImpl(
            general = TypeImpl(),
            specific = TypeImpl(),
            subclassifier = ClassifierImpl(),
            superclassifier = ClassifierImpl()
        )
        register(subclassification, ctx)
        return subclassification
    }

    fun registerSubjectMembership(ctx: ParserRuleContext) : SubjectMembership {
        val subjectMembership: SubjectMembership = SubjectMembershipImpl(
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            ownedMemberParameter = FeatureImpl(),
            ownedSubjectParameter = UsageImpl(),
            owningType = TypeImpl(),
            type = TypeImpl()
        )
        register(subjectMembership, ctx)
        return subjectMembership
    }

    fun registerSubsetting(ctx: ParserRuleContext) : Subsetting {
        val subsetting: Subsetting = SubsettingImpl(
            general = TypeImpl(),
            specific = TypeImpl(),
            subsettedFeature = FeatureImpl(),
            subsettingFeature = FeatureImpl()
        )
        register(subsetting, ctx)
        return subsetting
    }

    fun registerCrossSubsetting(ctx: ParserRuleContext) : CrossSubsetting {
        val crossSubsetting: CrossSubsetting = CrossSubsettingImpl(
            general = TypeImpl(),
            specific = TypeImpl(),
            crossedFeature = FeatureImpl(),
            crossingFeature = FeatureImpl(),
            subsettedFeature = FeatureImpl(),
            subsettingFeature = FeatureImpl(),
        )
        register(crossSubsetting, ctx)
        return crossSubsetting
    }

    fun registerSuccession(ctx: ParserRuleContext) : Succession {
        val succession: Succession = SuccessionImpl()
        register(succession, ctx)
        return succession
    }

    fun registerSuccessionAsUsage(ctx: ParserRuleContext) : SuccessionAsUsage {
        val successionAsUsage: SuccessionAsUsage = SuccessionAsUsageImpl()
        register(successionAsUsage, ctx)
        return successionAsUsage
    }

    fun registerSuccessionFlowConnectionUsage(ctx: ParserRuleContext) : SuccessionFlowConnectionUsage {
        val successionFlowConnectionUsage: SuccessionFlowConnectionUsage = SuccessionFlowConnectionUsageImpl()
        register(successionFlowConnectionUsage, ctx)
        return successionFlowConnectionUsage
    }

    fun registerSuccessionItemFlow(ctx: ParserRuleContext) : SuccessionItemFlow {
        val successionItemFlow: SuccessionItemFlow = SuccessionItemFlowImpl()
        register(successionItemFlow, ctx)
        return successionItemFlow
    }

    fun registerTextualRepresentation(ctx: ParserRuleContext) : TextualRepresentation {
        val textualRepresentation: TextualRepresentation = TextualRepresentationImpl(
            body = "",
            language = "",
            representedElement = ElementImpl()
        )
        register(textualRepresentation, ctx)
        return textualRepresentation
    }

    fun registerTransitionFeatureMembership(ctx: ParserRuleContext) : TransitionFeatureMembership {
        val transitionFeatureMembership: TransitionFeatureMembership = TransitionFeatureMembershipImpl(
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            owningType = TypeImpl(),
            transitionFeature = StepImpl(),
            type = TypeImpl()
        )
        register(transitionFeatureMembership, ctx)
        return transitionFeatureMembership
    }

    fun registerTransitionUsage(ctx: ParserRuleContext) : TransitionUsage {
        val transitionUsage: TransitionUsage = TransitionUsageImpl(
            source = ActionUsageImpl(),
            succession = SuccessionImpl(),
            target = ActionUsageImpl()
        )
        register(transitionUsage, ctx)
        return transitionUsage
    }

    fun registerTriggerInvocationExpression(ctx: ParserRuleContext) : TriggerInvocationExpression {
        val triggerInvocationExpression: TriggerInvocationExpression = TriggerInvocationExpressionImpl(
            result = FeatureImpl()
        )
        register(triggerInvocationExpression, ctx)
        return triggerInvocationExpression
    }

    fun registerType(ctx: ParserRuleContext) : Type {
        val type: Type = TypeImpl()
        register(type, ctx)
        return type
    }

    fun registerTypeFeaturing(ctx: ParserRuleContext) : TypeFeaturing {
        val typeFeaturing: TypeFeaturing = TypeFeaturingImpl(
            feature = FeatureImpl(),
            featureOfType = FeatureImpl(),
            featuringType = TypeImpl(),
            type = TypeImpl()
        )
        register(typeFeaturing, ctx)
        return typeFeaturing
    }

    fun registerUnioning(ctx: ParserRuleContext) : Unioning {
        val unioning: Unioning = UnioningImpl(
            typeUnioned = TypeImpl(),
            unioningType = TypeImpl()
        )
        register(unioning, ctx)
        return unioning
    }

    fun registerUsage(ctx: ParserRuleContext) : Usage {
        val usage: Usage = UsageImpl()
        register(usage, ctx)
        return usage
    }

    fun registerUseCaseDefinition(ctx: ParserRuleContext) : UseCaseDefinition {
        val useCaseDefinition: UseCaseDefinition = UseCaseDefinitionImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(useCaseDefinition, ctx)
        return useCaseDefinition
    }

    fun registerUseCaseUsage(ctx: ParserRuleContext) : UseCaseUsage {
        val useCaseUsage: UseCaseUsage = UseCaseUsageImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(useCaseUsage, ctx)
        return useCaseUsage
    }

    fun registerVariantMembership(ctx: ParserRuleContext) : VariantMembership {
        val variantMembership: VariantMembership = VariantMembershipImpl(
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl(),
            ownedVariantUsage = UsageImpl()
        )
        register(variantMembership, ctx)
        return variantMembership
    }

    fun registerVerificationCaseDefinition(ctx: ParserRuleContext) : VerificationCaseDefinition {
        val verificationCaseDefinition: VerificationCaseDefinition = VerificationCaseDefinitionImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(verificationCaseDefinition, ctx)
        return verificationCaseDefinition
    }

    fun registerVerificationCaseUsage(ctx: ParserRuleContext) : VerificationCaseUsage {
        val verificationCaseUsage: VerificationCaseUsage = VerificationCaseUsageImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(verificationCaseUsage, ctx)
        return verificationCaseUsage
    }

    fun registerViewDefinition(ctx: ParserRuleContext) : ViewDefinition {
        val viewDefinition: ViewDefinition = ViewDefinitionImpl()
        register(viewDefinition, ctx)
        return viewDefinition
    }

    fun registerViewpointDefinition(ctx: ParserRuleContext) : ViewpointDefinition {
        val viewpointDefinition: ViewpointDefinition = ViewpointDefinitionImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(viewpointDefinition, ctx)
        return viewpointDefinition
    }

    fun registerViewpointUsage(ctx: ParserRuleContext) : ViewpointUsage {
        val viewpointUsage: ViewpointUsage = ViewpointUsageImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(viewpointUsage, ctx)
        return viewpointUsage
    }

    fun registerViewRenderingMembership(ctx: ParserRuleContext) : ViewRenderingMembership {
        val viewRenderingMembership: ViewRenderingMembership = ViewRenderingMembershipImpl(
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            ownedRendering = RenderingUsageImpl(),
            owningType = TypeImpl(),
            referencedRendering = RenderingUsageImpl(),
            type = TypeImpl()
        )
        register(viewRenderingMembership, ctx)
        return viewRenderingMembership
    }

    fun registerViewUsage(ctx: ParserRuleContext) : ViewUsage {
        val viewUsage: ViewUsage = ViewUsageImpl()
        register(viewUsage, ctx)
        return viewUsage
    }

    fun registerWhileLoopActionUsage(ctx: ParserRuleContext) : WhileLoopActionUsage {
        val whileLoopActionUsage: WhileLoopActionUsage = WhileLoopActionUsageImpl(
            bodyAction = ActionUsageImpl(),
            whileArgument = ExpressionImpl(
                result = FeatureImpl()
            )
        )
        register(whileLoopActionUsage, ctx)
        return whileLoopActionUsage
    }

    fun registerTerminateActionUsage(ctx: ParserRuleContext): TerminateActionUsage {
        val terminateActionUsage: TerminateActionUsage = TerminateActionUsageImpl()
        register(terminateActionUsage, ctx)
        return terminateActionUsage
    }
}