package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Annotation
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Function
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.impl.*
import org.wse.modelcopilot.util.text2modelparser.exceptions.SemanticException

/**
 * 负责Sysml element的创建和管理
 */
class SysmlRegistry {
    val rootScope : Scope = Scope()
    var fileName : String = ""
    private var curScope : Scope = rootScope
    private val globalSymbolTable = mutableMapOf<Element, Decl>()

    private val referenceAssignmentList = mutableListOf<ReferenceAssignment<*>>() // 用于设置引用对象
    val importList = mutableListOf<Import>()

    var curNamespace: Namespace? = null

    fun enterNamespace(namespace: Namespace) {
        curNamespace = namespace
        enterScope(namespace.declaredName)
    }

    fun exitNamespace() {
        curNamespace = curNamespace!!.owningNamespace
        exitingScope()
    }

    // 进入新作用域
    fun enterScope(name: String? = null) {
        val newScope = Scope(curScope)
        curScope.children.add(newScope)
        name?.let { newScope.name = name }
        curScope = newScope
    }

    // 退出当前作用域
    fun exitingScope() {
        createMapForScope() // 离开作用域时为其建立索引
        curScope.parent?.let {
            curScope = it
        } ?: throw SemanticException("Exited to a non-existent scope")
    }

    fun createMapForScope() {
        curScope.createNameMap()
    }

    fun addReferenceAssignment(referenceAssignment: ReferenceAssignment<*>) {
        referenceAssignment.decl = getDecl(referenceAssignment.element)
        referenceAssignmentList.add(referenceAssignment)
    }

    fun processReference() {
        referenceAssignmentList.forEach { referenceAssignment ->
            referenceAssignment.setProperty()
        }
    }

    fun getDecl(element: Element): Decl? = globalSymbolTable[element]

    fun getReferenceAssignments(): List<ReferenceAssignment<*>> = referenceAssignmentList

    private fun register(element: Element, ctx: ParserRuleContext? = null) {
        val decl = Decl(element = element, scope = curScope, fileName = fileName, lineNumber = ctx?.start?.line)
        curScope.addSymbol(element, decl)
        globalSymbolTable[element] = decl

        element.owningNamespace = curNamespace
    }

    //---------------------------------
    fun registerAcceptActionUsage() : AcceptActionUsage {
        val acceptActionUsage: AcceptActionUsage = AcceptActionUsageImpl(
            payloadParameter = ReferenceUsageImpl()
        )
        register(acceptActionUsage)
        return acceptActionUsage
    }

    fun registerActionDefinition() : ActionDefinition {
        val actionDefinition: ActionDefinition = ActionDefinitionImpl()
        register(actionDefinition)
        return actionDefinition
    }

    fun registerActionUsage() : ActionUsage {
        val actionUsage: ActionUsage = ActionUsageImpl()
        register(actionUsage)
        return actionUsage
    }

    fun registerActorMembership() : ActorMembership {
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
        register(actorMembership)
        return actorMembership
    }

    fun registerAllocationDefinition() : AllocationDefinition {
        val allocationDefinition: AllocationDefinition = AllocationDefinitionImpl()
        register(allocationDefinition)
        return allocationDefinition
    }

    fun registerAllocationUsage() : AllocationUsage {
        val allocationUsage: AllocationUsage = AllocationUsageImpl()
        register(allocationUsage)
        return allocationUsage
    }

    fun registerAnalysisCaseDefinition() : AnalysisCaseDefinition {
        val analysisCaseDefinition: AnalysisCaseDefinition = AnalysisCaseDefinitionImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(analysisCaseDefinition)
        return analysisCaseDefinition
    }

    fun registerAnalysisCaseUsage() : AnalysisCaseUsage {
        val analysisCaseUsage: AnalysisCaseUsage = AnalysisCaseUsageImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(analysisCaseUsage)
        return analysisCaseUsage
    }

    fun registerAnnotatingElement() : AnnotatingElement {
        val annotatingElement: AnnotatingElement = AnnotatingElementImpl()
        register(annotatingElement)
        return annotatingElement
    }

    fun registerAnnotation() : Annotation {
        val annotation: Annotation = AnnotationImpl(
            annotatedElement = ElementImpl(),
            annotatingElement = AnnotatingElementImpl()
        )
        register(annotation)
        return annotation
    }

    fun registerAssertConstraintUsage() : AssertConstraintUsage {
        val assertConstraintUsage: AssertConstraintUsage = AssertConstraintUsageImpl(
            assertedConstraint = TODO(),
            result = TODO()
        )
        register(assertConstraintUsage)
        return assertConstraintUsage
    }

    fun registerAssignmentActionUsage() : AssignmentActionUsage {
        val assignmentActionUsage: AssignmentActionUsage = AssignmentActionUsageImpl(
            referent = FeatureImpl()
        )
        register(assignmentActionUsage)
        return assignmentActionUsage
    }

    fun registerAssociation() : Association {
        val association: Association = AssociationImpl()
        register(association)
        return association
    }

    fun registerAssociationStructure() : AssociationStructure {
        val associationStructure: AssociationStructure = AssociationStructureImpl()
        register(associationStructure)
        return associationStructure
    }

    fun registerAttributeDefinition() : AttributeDefinition {
        val attributeDefinition: AttributeDefinition = AttributeDefinitionImpl()
        register(attributeDefinition)
        return attributeDefinition
    }

    fun registerAttributeUsage() : AttributeUsage {
        val attributeUsage: AttributeUsage = AttributeUsageImpl()
        register(attributeUsage)
        return attributeUsage
    }

    fun registerBehavior() : Behavior {
        val behavior: Behavior = BehaviorImpl()
        register(behavior)
        return behavior
    }

    fun registerBindingConnector() : BindingConnector {
        val bindingConnector: BindingConnector = BindingConnectorImpl()
        register(bindingConnector)
        return bindingConnector
    }

    fun registerBindingConnectorAsUsage() : BindingConnectorAsUsage {
        val bindingConnectorAsUsage: BindingConnectorAsUsage = BindingConnectorAsUsageImpl()
        register(bindingConnectorAsUsage)
        return bindingConnectorAsUsage
    }

    fun registerBooleanExpression() : BooleanExpression {
        val booleanExpression: BooleanExpression = BooleanExpressionImpl(
            result = TODO()
        )
        register(booleanExpression)
        return booleanExpression
    }

    fun registerCalculationDefinition() : CalculationDefinition {
        val calculationDefinition: CalculationDefinition = CalculationDefinitionImpl(
            result = FeatureImpl()
        )
        register(calculationDefinition)
        return calculationDefinition
    }

    fun registerCalculationUsage() : CalculationUsage {
        val calculationUsage: CalculationUsage = CalculationUsageImpl(
            result = FeatureImpl()
        )
        register(calculationUsage)
        return calculationUsage
    }

    fun registerCaseDefinition() : CaseDefinition {
        val caseDefinition: CaseDefinition = CaseDefinitionImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(caseDefinition)
        return caseDefinition
    }

    fun registerCaseUsage() : CaseUsage {
        val caseUsage: CaseUsage = CaseUsageImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(caseUsage)
        return caseUsage
    }

    fun registerClass() : Class {
        val classElement: Class = ClassImpl()
        register(classElement)
        return classElement
    }

    fun registerClassifier() : Classifier {
        val classifier: Classifier = ClassifierImpl()
        register(classifier)
        return classifier
    }

    fun registerCollectExpression() : CollectExpression {
        val collectExpression: CollectExpression = CollectExpressionImpl(
            result = TODO()
        )
        register(collectExpression)
        return collectExpression
    }

    fun registerComment() : Comment {
        val comment: Comment = CommentImpl(
            body = ""
        )
        register(comment)
        return comment
    }

    fun registerConcernDefinition() : ConcernDefinition {
        val concernDefinition: ConcernDefinition = ConcernDefinitionImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(concernDefinition)
        return concernDefinition
    }

    fun registerConcernUsage() : ConcernUsage {
        val concernUsage: ConcernUsage = ConcernUsageImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(concernUsage)
        return concernUsage
    }

    fun registerConjugatedPortDefinition() : ConjugatedPortDefinition {
        lateinit var conjugatedPortDefinition: ConjugatedPortDefinition 
        conjugatedPortDefinition.originalPortDefinition=PortDefinitionImpl()
        conjugatedPortDefinition.ownedPortConjugator=PortConjugationImpl(
            conjugatedPortDefinition = conjugatedPortDefinition,
            conjugatedType = TypeImpl(),
            originalPortDefinition = PortDefinitionImpl(),
            originalType = TypeImpl()
        )
        register(conjugatedPortDefinition)
        return conjugatedPortDefinition
    }

    fun registerConjugatedPortTyping() : ConjugatedPortTyping {
        val conjugatedPortTyping: ConjugatedPortTyping = ConjugatedPortTypingImpl(
            conjugatedPortDefinition = TODO(),
            general = TODO(),
            portDefinition = TODO(),
            specific = TODO(),
            type = TODO(),
            typedFeature = TODO()
        )
        register(conjugatedPortTyping)
        return conjugatedPortTyping
    }

    fun registerConjugation() : Conjugation {
        val conjugation: Conjugation = ConjugationImpl(
            conjugatedType = TODO(),
            originalType = TODO()
        )
        register(conjugation)
        return conjugation
    }

    fun registerConnectionDefinition() : ConnectionDefinition {
        val connectionDefinition: ConnectionDefinition = ConnectionDefinitionImpl()
        register(connectionDefinition)
        return connectionDefinition
    }

    fun registerConnectionUsage() : ConnectionUsage {
        val connectionUsage: ConnectionUsage = ConnectionUsageImpl()
        register(connectionUsage)
        return connectionUsage
    }

    fun registerConnector() : Connector {
        val connector: Connector = ConnectorImpl()
        register(connector)
        return connector
    }

    fun registerConnectorAsUsage() : ConnectorAsUsage {
        val connectorAsUsage: ConnectorAsUsage = ConnectorAsUsageImpl()
        register(connectorAsUsage)
        return connectorAsUsage
    }

    fun registerConstraintDefinition() : ConstraintDefinition {
        val constraintDefinition: ConstraintDefinition = ConstraintDefinitionImpl(
            result = FeatureImpl()
        )
        register(constraintDefinition)
        return constraintDefinition
    }

    fun registerConstraintUsage() : ConstraintUsage {
        val constraintUsage: ConstraintUsage = ConstraintUsageImpl(
            result = FeatureImpl()
        )
        register(constraintUsage)
        return constraintUsage
    }

    fun registerControlNode() : ControlNode {
        val controlNode: ControlNode = ControlNodeImpl()
        register(controlNode)
        return controlNode
    }

    fun registerDataType() : DataType {
        val dataType: DataType = DataTypeImpl()
        register(dataType)
        return dataType
    }

    fun registerDecisionNode() : DecisionNode {
        val decisionNode: DecisionNode = DecisionNodeImpl()
        register(decisionNode)
        return decisionNode
    }

    fun registerDefinition() : Definition {
        val definition: Definition = DefinitionImpl()
        register(definition)
        return definition
    }

    fun registerDependency() : Dependency {
        val dependency: Dependency = DependencyImpl()
        register(dependency)
        return dependency
    }

    fun registerDifferencing() : Differencing {
        val differencing: Differencing = DifferencingImpl(
            differencingType = TODO(),
            typeDifferenced = TODO()
        )
        register(differencing)
        return differencing
    }

    fun registerDisjoining() : Disjoining {
        val disjoining: Disjoining = DisjoiningImpl(
            disjoiningType = TODO(),
            typeDisjoined = TODO()
        )
        register(disjoining)
        return disjoining
    }

    fun registerDocumentation() : Documentation {
        val documentation: Documentation = DocumentationImpl(
            body = "",
            documentedElement = ElementImpl()
        )
        register(documentation)
        return documentation
    }

    fun registerElement() : Element {
        val element: Element = ElementImpl()
        register(element)
        return element
    }

    fun registerElementFilterMembership() : ElementFilterMembership {
        val elementFilterMembership: ElementFilterMembership = ElementFilterMembershipImpl(
            condition = ExpressionImpl(
                result = FeatureImpl()
            ),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl()
        )
        register(elementFilterMembership)
        return elementFilterMembership
    }

    fun registerEndFeatureMembership() : EndFeatureMembership {
        val endFeatureMembership: EndFeatureMembership = EndFeatureMembershipImpl(
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            owningType = TypeImpl(),
            type = TypeImpl()
        )
        register(endFeatureMembership)
        return endFeatureMembership
    }

    fun registerEnumerationDefinition() : EnumerationDefinition {
        val enumerationDefinition: EnumerationDefinition = EnumerationDefinitionImpl()
        register(enumerationDefinition)
        return enumerationDefinition
    }

    fun registerEnumerationUsage() : EnumerationUsage {
        val enumerationUsage: EnumerationUsage = EnumerationUsageImpl(
            enumerationDefinition = EnumerationDefinitionImpl()
        )
        register(enumerationUsage)
        return enumerationUsage
    }

    fun registerEventOccurrenceUsage() : EventOccurrenceUsage {
        val eventOccurrenceUsage: EventOccurrenceUsage = EventOccurrenceUsageImpl(
            eventOccurrence = OccurrenceUsageImpl()
        )
        register(eventOccurrenceUsage)
        return eventOccurrenceUsage
    }

    fun registerExhibitStateUsage() : ExhibitStateUsage {
        val exhibitStateUsage: ExhibitStateUsage = ExhibitStateUsageImpl(
            eventOccurrence = OccurrenceUsageImpl(),
            exhibitedState = StateUsageImpl(),
            performedAction = ActionUsageImpl()
        )
        register(exhibitStateUsage)
        return exhibitStateUsage
    }

    fun registerExpose() : Expose {
        val expose: Expose = ExposeImpl(
            importOwningNamespace = NamespaceImpl(),
            importedElement = ElementImpl()
        )
        register(expose)
        return expose
    }

    fun registerExpression() : Expression {
        val expression: Expression = ExpressionImpl(
            result = FeatureImpl()
        )
        register(expression)
        return expression
    }

    fun registerFeature(ctx: ParserRuleContext? = null) : Feature {
        val feature: Feature = FeatureImpl()
        register(feature, ctx)
        return feature
    }

    fun registerFeatureChainExpression() : FeatureChainExpression {
        val featureChainExpression: FeatureChainExpression = FeatureChainExpressionImpl(
            result = FeatureImpl(), //TODO
            targetFeature = FeatureImpl() //TODO
        )
        register(featureChainExpression)
        return featureChainExpression
    }

    fun registerFeatureChaining() : FeatureChaining {
        val featureChaining: FeatureChaining = FeatureChainingImpl(
            chainingFeature = FeatureImpl(),
            featureChained = FeatureImpl()
        )
        register(featureChaining)
        return featureChaining
    }

    fun registerFeatureInverting() : FeatureInverting {
        val featureInverting: FeatureInverting = FeatureInvertingImpl(
            featureInverted = TODO(),
            invertingFeature = TODO()
        )
        register(featureInverting)
        return featureInverting
    }

    fun registerFeatureMembership() : FeatureMembership {
        val featureMembership: FeatureMembership = FeatureMembershipImpl(
            feature = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl(),
            ownedMemberFeature = FeatureImpl(),
            owningType = TypeImpl(),
            type = TypeImpl()
        )
        register(featureMembership)
        return featureMembership
    }

    fun registerFeatureReferenceExpression() : FeatureReferenceExpression {
        val featureReferenceExpression: FeatureReferenceExpression = FeatureReferenceExpressionImpl(
            referent = FeatureImpl(), //TODO
            result = FeatureImpl() //TODO
        )
        register(featureReferenceExpression)
        return featureReferenceExpression
    }

    fun registerFeatureTyping(ctx: ParserRuleContext? = null) : FeatureTyping {
        val featureTyping: FeatureTyping = FeatureTypingImpl(
            general = TypeImpl(),
            specific = TypeImpl(),
            type = TypeImpl(),
            typedFeature = FeatureImpl()
        )
        register(featureTyping, ctx)
        return featureTyping
    }

    fun registerFeatureValue() : FeatureValue {
        val featureValue: FeatureValue = FeatureValueImpl(
            featureWithValue = FeatureImpl(),
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl(),
            value = ExpressionImpl(
                result = FeatureImpl()
            )
        )
        register(featureValue)
        return featureValue
    }

    fun registerFeaturing() : Featuring {
        val featuring: Featuring = FeaturingImpl(
            feature = TODO(),
            type = TODO()
        )
        register(featuring)
        return featuring
    }

    fun registerFlowConnectionDefinition() : FlowConnectionDefinition {
        val flowConnectionDefinition: FlowConnectionDefinition = FlowConnectionDefinitionImpl()
        register(flowConnectionDefinition)
        return flowConnectionDefinition
    }

    fun registerFlowConnectionUsage() : FlowConnectionUsage {
        val flowConnectionUsage: FlowConnectionUsage = FlowConnectionUsageImpl()
        register(flowConnectionUsage)
        return flowConnectionUsage
    }

    fun registerForkNode() : ForkNode {
        val forkNode: ForkNode = ForkNodeImpl()
        register(forkNode)
        return forkNode
    }

    fun registerForLoopActionUsage() : ForLoopActionUsage {
        val forLoopActionUsage: ForLoopActionUsage = ForLoopActionUsageImpl(
            bodyAction = ActionUsageImpl(),
            loopVariable = ReferenceUsageImpl(),
            seqArgument = ExpressionImpl(
                result = FeatureImpl()
            )
        )
        register(forLoopActionUsage)
        return forLoopActionUsage
    }

    fun registerFramedConcernMembership() : FramedConcernMembership {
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
        register(framedConcernMembership)
        return framedConcernMembership
    }

    fun registerFunction() : Function {
        val function: Function = FunctionImpl(
            result = TODO()
        )
        register(function)
        return function
    }

    fun registerIfActionUsage() : IfActionUsage {
        val ifActionUsage: IfActionUsage = IfActionUsageImpl(
            ifArgument = ExpressionImpl(
                result = FeatureImpl()
            ),
            thenAction = ActionUsageImpl()
        )
        register(ifActionUsage)
        return ifActionUsage
    }

    fun registerImport() : Import {
        val import: Import = ImportImpl(
            importOwningNamespace = TODO(),
            importedElement = TODO()
        )
        register(import)
        return import
    }

    fun registerIncludeUseCaseUsage() : IncludeUseCaseUsage {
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
        register(includeUseCaseUsage)
        return includeUseCaseUsage
    }

    fun registerInteraction() : Interaction {
        val interaction: Interaction = InteractionImpl()
        register(interaction)
        return interaction
    }

    fun registerInterfaceDefinition() : InterfaceDefinition {
        val interfaceDefinition: InterfaceDefinition = InterfaceDefinitionImpl()
        register(interfaceDefinition)
        return interfaceDefinition
    }

    fun registerInterfaceUsage() : InterfaceUsage {
        val interfaceUsage: InterfaceUsage = InterfaceUsageImpl()
        register(interfaceUsage)
        return interfaceUsage
    }

    fun registerIntersecting() : Intersecting {
        val intersecting: Intersecting = IntersectingImpl(
            intersectingType = TODO(),
            typeIntersected = TODO()
        )
        register(intersecting)
        return intersecting
    }

    fun registerInvariant() : Invariant {
        val invariant: Invariant = InvariantImpl(
            result = TODO()
        )
        register(invariant)
        return invariant
    }

    fun registerInvocationExpression() : InvocationExpression {
        val invocationExpression: InvocationExpression = InvocationExpressionImpl(
            result = FeatureImpl() //TODO
        )
        register(invocationExpression)
        return invocationExpression
    }

    fun registerItemDefinition() : ItemDefinition {
        val itemDefinition: ItemDefinition = ItemDefinitionImpl()
        register(itemDefinition)
        return itemDefinition
    }

    fun registerItemFeature() : ItemFeature {
        val itemFeature: ItemFeature = ItemFeatureImpl()
        register(itemFeature)
        return itemFeature
    }

    fun registerItemFlow() : ItemFlow {
        val itemFlow: ItemFlow = ItemFlowImpl()
        register(itemFlow)
        return itemFlow
    }

    fun registerItemFlowEnd() : ItemFlowEnd {
        val itemFlowEnd: ItemFlowEnd = ItemFlowEndImpl()
        register(itemFlowEnd)
        return itemFlowEnd
    }

    fun registerItemUsage() : ItemUsage {
        val itemUsage: ItemUsage = ItemUsageImpl()
        register(itemUsage)
        return itemUsage
    }

    fun registerJoinNode() : JoinNode {
        val joinNode: JoinNode = JoinNodeImpl()
        register(joinNode)
        return joinNode
    }

    fun registerLibraryPackage() : LibraryPackage {
        val libraryPackage: LibraryPackage = LibraryPackageImpl()
        register(libraryPackage)
        return libraryPackage
    }

    fun registerLifeClass() : LifeClass {
        val lifeClass: LifeClass = LifeClassImpl()
        register(lifeClass)
        return lifeClass
    }

    fun registerLiteralBoolean() : LiteralBoolean {
        val literalBoolean: LiteralBoolean = LiteralBooleanImpl(
            result = FeatureImpl()
        )
        register(literalBoolean)
        return literalBoolean
    }

    fun registerLiteralExpression() : LiteralExpression {
        val literalExpression: LiteralExpression = LiteralExpressionImpl(
            result = FeatureImpl()
        )
        register(literalExpression)
        return literalExpression
    }

    fun registerLiteralInfinity() : LiteralInfinity {
        val literalInfinity: LiteralInfinity = LiteralInfinityImpl(
            result = FeatureImpl()
        )
        register(literalInfinity)
        return literalInfinity
    }

    fun registerLiteralInteger() : LiteralInteger {
        val literalInteger: LiteralInteger = LiteralIntegerImpl(
            result = FeatureImpl()
        )
        register(literalInteger)
        return literalInteger
    }

    fun registerLiteralRational() : LiteralRational {
        val literalRational: LiteralRational = LiteralRationalImpl(
            result = FeatureImpl()
        )
        register(literalRational)
        return literalRational
    }

    fun registerLiteralString() : LiteralString {
        val literalString: LiteralString = LiteralStringImpl(
            result = FeatureImpl()
        )
        register(literalString)
        return literalString
    }

    fun registerLoopActionUsage() : LoopActionUsage {
        val loopActionUsage: LoopActionUsage = LoopActionUsageImpl(
            bodyAction = TODO()
        )
        register(loopActionUsage)
        return loopActionUsage
    }

    fun registerMembership() : Membership {
        val membership: Membership = MembershipImpl(
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl()
        )
        register(membership)
        return membership
    }

    fun registerMembershipExpose() : MembershipExpose {
        val membershipExpose: MembershipExpose = MembershipExposeImpl(
            importOwningNamespace = NamespaceImpl(),
            importedElement = ElementImpl(),
            importedMembership = MembershipImpl(
                memberElement = ElementImpl(),
                membershipOwningNamespace = NamespaceImpl()
            )
        )
        register(membershipExpose)
        return membershipExpose
    }

    fun registerMembershipImport() : MembershipImport {
        if (curNamespace == null) {
            throw SemanticException("curNamespace is null")
        }
        val membershipImport: MembershipImport = MembershipImportImpl(
            importOwningNamespace = curNamespace!!,
            importedElement = ElementImpl(),
            importedMembership = MembershipImpl(
                memberElement = ElementImpl(),
                membershipOwningNamespace = NamespaceImpl()
            )
        )
        importList.add(membershipImport)
        register(membershipImport)
        return membershipImport
    }

    fun registerMergeNode() : MergeNode {
        val mergeNode: MergeNode = MergeNodeImpl()
        register(mergeNode)
        return mergeNode
    }

    fun registerMetaclass() : Metaclass {
        val metaclass: Metaclass = MetaclassImpl()
        register(metaclass)
        return metaclass
    }

    fun registerMetadataAccessExpression() : MetadataAccessExpression {
        val metadataAccessExpression: MetadataAccessExpression = MetadataAccessExpressionImpl(
            referencedElement = TODO(),
            result = TODO()
        )
        register(metadataAccessExpression)
        return metadataAccessExpression
    }

    fun registerMetadataDefinition() : MetadataDefinition {
        val metadataDefinition: MetadataDefinition = MetadataDefinitionImpl()
        register(metadataDefinition)
        return metadataDefinition
    }

    fun registerMetadataFeature() : MetadataFeature {
        val metadataFeature: MetadataFeature = MetadataFeatureImpl()
        register(metadataFeature)
        return metadataFeature
    }

    fun registerMetadataUsage() : MetadataUsage {
        val metadataUsage: MetadataUsage = MetadataUsageImpl()
        register(metadataUsage)
        return metadataUsage
    }

    fun registerMultiplicity() : Multiplicity {
        val multiplicity: Multiplicity = MultiplicityImpl()
        register(multiplicity)
        return multiplicity
    }

    fun registerMultiplicityRange() : MultiplicityRange {
        val multiplicityRange: MultiplicityRange = MultiplicityRangeImpl(
            upperBound = ExpressionImpl(
                result = FeatureImpl()
            )
        )
        register(multiplicityRange)
        return multiplicityRange
    }

    fun registerNamespace() : Namespace {
        val namespace: Namespace = NamespaceImpl()
        register(namespace)
        return namespace
    }

    fun registerNamespaceExpose() : NamespaceExpose {
        val namespaceExpose: NamespaceExpose = NamespaceExposeImpl(
            importOwningNamespace = NamespaceImpl(),
            importedElement = ElementImpl(),
            importedNamespace = NamespaceImpl()
        )
        register(namespaceExpose)
        return namespaceExpose
    }

    fun registerNamespaceImport() : NamespaceImport {
        if (curNamespace == null) {
            throw SemanticException("curNamespace is null")
        }
        val namespaceImport: NamespaceImport = NamespaceImportImpl(
            importOwningNamespace = curNamespace!!,
            importedElement = ElementImpl(),
            importedNamespace = NamespaceImpl()
        )
        importList.add(namespaceImport)
        register(namespaceImport)
        return namespaceImport
    }

    fun registerNullExpression() : NullExpression {
        val nullExpression: NullExpression = NullExpressionImpl(
            result = TODO()
        )
        register(nullExpression)
        return nullExpression
    }

    fun registerObjectiveMembership() : ObjectiveMembership {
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
        register(objectiveMembership)
        return objectiveMembership
    }

    fun registerOccurrenceDefinition() : OccurrenceDefinition {
        val occurrenceDefinition: OccurrenceDefinition = OccurrenceDefinitionImpl()
        register(occurrenceDefinition)
        return occurrenceDefinition
    }

    fun registerOccurrenceUsage() : OccurrenceUsage {
        val occurrenceUsage: OccurrenceUsage = OccurrenceUsageImpl()
        register(occurrenceUsage)
        return occurrenceUsage
    }

    fun registerOperatorExpression() : OperatorExpression {
        val operatorExpression: OperatorExpression = OperatorExpressionImpl(
            result = FeatureImpl() //TODO result
        )
        register(operatorExpression)
        return operatorExpression
    }

    fun registerOwningMembership() : OwningMembership {
        val owningMembership: OwningMembership = OwningMembershipImpl(
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl()
        )
        register(owningMembership)
        return owningMembership
    }

    fun registerPackage() : Package {
        val packageElement: Package = PackageImpl()
        register(packageElement)
        return packageElement
    }

    fun registerParameterMembership() : ParameterMembership {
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
        register(parameterMembership)
        return parameterMembership
    }

    fun registerPartDefinition(ctx: ParserRuleContext? = null) : PartDefinition {
        val partDefinition: PartDefinition = PartDefinitionImpl()
        register(partDefinition, ctx)
        return partDefinition
    }

    fun registerPartUsage() : PartUsage {
        val partUsage: PartUsage = PartUsageImpl()
        register(partUsage)
        return partUsage
    }

    fun registerPerformActionUsage() : PerformActionUsage {
        val performActionUsage: PerformActionUsage = PerformActionUsageImpl(
            eventOccurrence = OccurrenceUsageImpl(),
            performedAction = ActionUsageImpl()
        )
        register(performActionUsage)
        return performActionUsage
    }

    fun registerPortConjugation() : PortConjugation {
        val portConjugation: PortConjugation = PortConjugationImpl(
            conjugatedPortDefinition = TODO(),
            conjugatedType = TODO(),
            originalPortDefinition = TODO(),
            originalType = TODO()
        )
        register(portConjugation)
        return portConjugation
    }

    fun registerPortDefinition() : PortDefinition {
        val portDefinition: PortDefinition = PortDefinitionImpl()
        register(portDefinition)
        return portDefinition
    }

    fun registerPortUsage() : PortUsage {
        val portUsage: PortUsage = PortUsageImpl()
        register(portUsage)
        return portUsage
    }

    fun registerPredicate() : Predicate {
        val predicate: Predicate = PredicateImpl(
            result = TODO()
        )
        register(predicate)
        return predicate
    }

    fun registerRedefinition(ctx: ParserRuleContext? = null) : Redefinition {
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

    fun registerReferenceSubsetting(ctx: ParserRuleContext? = null) : ReferenceSubsetting {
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

    fun registerReferenceUsage() : ReferenceUsage {
        val referenceUsage: ReferenceUsage = ReferenceUsageImpl()
        register(referenceUsage)
        return referenceUsage
    }

    fun registerRelationship() : Relationship {
        val relationship: Relationship = RelationshipImpl()
        register(relationship)
        return relationship
    }

    fun registerRenderingDefinition() : RenderingDefinition {
        val renderingDefinition: RenderingDefinition = RenderingDefinitionImpl()
        register(renderingDefinition)
        return renderingDefinition
    }

    fun registerRenderingUsage() : RenderingUsage {
        val renderingUsage: RenderingUsage = RenderingUsageImpl()
        register(renderingUsage)
        return renderingUsage
    }

    fun registerRequirementConstraintMembership() : RequirementConstraintMembership {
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
        register(requirementConstraintMembership)
        return requirementConstraintMembership
    }

    fun registerRequirementDefinition() : RequirementDefinition {
        val requirementDefinition: RequirementDefinition = RequirementDefinitionImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(requirementDefinition)
        return requirementDefinition
    }

    fun registerRequirementUsage() : RequirementUsage {
        val requirementUsage: RequirementUsage = RequirementUsageImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(requirementUsage)
        return requirementUsage
    }

    fun registerRequirementVerificationMembership() : RequirementVerificationMembership {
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
        register(requirementVerificationMembership)
        return requirementVerificationMembership
    }

    fun registerResultExpressionMembership() : ResultExpressionMembership {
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
        register(resultExpressionMembership)
        return resultExpressionMembership
    }

    fun registerReturnParameterMembership() : ReturnParameterMembership {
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
        register(returnParameterMembership)
        return returnParameterMembership
    }

    fun registerSatisfyRequirementUsage() : SatisfyRequirementUsage {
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
        register(satisfyRequirementUsage)
        return satisfyRequirementUsage
    }

    fun registerSelectExpression() : SelectExpression {
        val selectExpression: SelectExpression = SelectExpressionImpl(
            result = TODO()
        )
        register(selectExpression)
        return selectExpression
    }

    fun registerSendActionUsage() : SendActionUsage {
        val sendActionUsage: SendActionUsage = SendActionUsageImpl(
            payloadArgument = ExpressionImpl(
                result = FeatureImpl()
            )
        )
        register(sendActionUsage)
        return sendActionUsage
    }

    fun registerSpecialization() : Specialization {
        val specialization: Specialization = SpecializationImpl(
            general = TODO(),
            specific = TODO()
        )
        register(specialization)
        return specialization
    }

    fun registerStakeholderMembership() : StakeholderMembership {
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
        register(stakeholderMembership)
        return stakeholderMembership
    }

    fun registerStateDefinition() : StateDefinition {
        val stateDefinition: StateDefinition = StateDefinitionImpl()
        register(stateDefinition)
        return stateDefinition
    }

    fun registerStateSubactionMembership() : StateSubactionMembership {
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
        register(stateSubactionMembership)
        return stateSubactionMembership
    }

    fun registerStateUsage() : StateUsage {
        val stateUsage: StateUsage = StateUsageImpl()
        register(stateUsage)
        return stateUsage
    }

    fun registerStep() : Step {
        val step: Step = StepImpl()
        register(step)
        return step
    }

    fun registerStructure() : Structure {
        val structure: Structure = StructureImpl()
        register(structure)
        return structure
    }

    fun registerSubclassification(ctx: ParserRuleContext? = null) : Subclassification {
        val subclassification: Subclassification = SubclassificationImpl(
            general = TypeImpl(),
            specific = TypeImpl(),
            subclassifier = ClassifierImpl(),
            superclassifier = ClassifierImpl()
        )
        register(subclassification, ctx)
        return subclassification
    }

    fun registerSubjectMembership() : SubjectMembership {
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
        register(subjectMembership)
        return subjectMembership
    }

    fun registerSubsetting(ctx: ParserRuleContext? = null) : Subsetting {
        val subsetting: Subsetting = SubsettingImpl(
            general = TypeImpl(),
            specific = TypeImpl(),
            subsettedFeature = FeatureImpl(),
            subsettingFeature = FeatureImpl()
        )
        register(subsetting, ctx)
        return subsetting
    }

    fun registerSuccession() : Succession {
        val succession: Succession = SuccessionImpl()
        register(succession)
        return succession
    }

    fun registerSuccessionAsUsage() : SuccessionAsUsage {
        val successionAsUsage: SuccessionAsUsage = SuccessionAsUsageImpl()
        register(successionAsUsage)
        return successionAsUsage
    }

    fun registerSuccessionFlowConnectionUsage() : SuccessionFlowConnectionUsage {
        val successionFlowConnectionUsage: SuccessionFlowConnectionUsage = SuccessionFlowConnectionUsageImpl()
        register(successionFlowConnectionUsage)
        return successionFlowConnectionUsage
    }

    fun registerSuccessionItemFlow() : SuccessionItemFlow {
        val successionItemFlow: SuccessionItemFlow = SuccessionItemFlowImpl()
        register(successionItemFlow)
        return successionItemFlow
    }

    fun registerTextualRepresentation() : TextualRepresentation {
        val textualRepresentation: TextualRepresentation = TextualRepresentationImpl(
            body = "",
            language = "",
            representedElement = ElementImpl()
        )
        register(textualRepresentation)
        return textualRepresentation
    }

    fun registerTransitionFeatureMembership() : TransitionFeatureMembership {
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
        register(transitionFeatureMembership)
        return transitionFeatureMembership
    }

    fun registerTransitionUsage() : TransitionUsage {
        val transitionUsage: TransitionUsage = TransitionUsageImpl(
            source = ActionUsageImpl(),
            succession = SuccessionImpl(),
            target = ActionUsageImpl()
        )
        register(transitionUsage)
        return transitionUsage
    }

    fun registerTriggerInvocationExpression() : TriggerInvocationExpression {
        val triggerInvocationExpression: TriggerInvocationExpression = TriggerInvocationExpressionImpl(
            result = FeatureImpl()
        )
        register(triggerInvocationExpression)
        return triggerInvocationExpression
    }

    fun registerType() : Type {
        val type: Type = TypeImpl()
        register(type)
        return type
    }

    fun registerTypeFeaturing() : TypeFeaturing {
        val typeFeaturing: TypeFeaturing = TypeFeaturingImpl(
            feature = TODO(),
            featureOfType = TODO(),
            featuringType = TODO(),
            type = TODO()
        )
        register(typeFeaturing)
        return typeFeaturing
    }

    fun registerUnioning() : Unioning {
        val unioning: Unioning = UnioningImpl(
            typeUnioned = TODO(),
            unioningType = TODO()
        )
        register(unioning)
        return unioning
    }

    fun registerUsage() : Usage {
        val usage: Usage = UsageImpl()
        register(usage)
        return usage
    }

    fun registerUseCaseDefinition() : UseCaseDefinition {
        val useCaseDefinition: UseCaseDefinition = UseCaseDefinitionImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(useCaseDefinition)
        return useCaseDefinition
    }

    fun registerUseCaseUsage() : UseCaseUsage {
        val useCaseUsage: UseCaseUsage = UseCaseUsageImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(useCaseUsage)
        return useCaseUsage
    }

    fun registerVariantMembership() : VariantMembership {
        val variantMembership: VariantMembership = VariantMembershipImpl(
            memberElement = ElementImpl(),
            membershipOwningNamespace = NamespaceImpl(),
            ownedMemberElement = ElementImpl(),
            ownedVariantUsage = UsageImpl()
        )
        register(variantMembership)
        return variantMembership
    }

    fun registerVerificationCaseDefinition() : VerificationCaseDefinition {
        val verificationCaseDefinition: VerificationCaseDefinition = VerificationCaseDefinitionImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(verificationCaseDefinition)
        return verificationCaseDefinition
    }

    fun registerVerificationCaseUsage() : VerificationCaseUsage {
        val verificationCaseUsage: VerificationCaseUsage = VerificationCaseUsageImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(verificationCaseUsage)
        return verificationCaseUsage
    }

    fun registerViewDefinition() : ViewDefinition {
        val viewDefinition: ViewDefinition = ViewDefinitionImpl()
        register(viewDefinition)
        return viewDefinition
    }

    fun registerViewpointDefinition() : ViewpointDefinition {
        val viewpointDefinition: ViewpointDefinition = ViewpointDefinitionImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(viewpointDefinition)
        return viewpointDefinition
    }

    fun registerViewpointUsage() : ViewpointUsage {
        val viewpointUsage: ViewpointUsage = ViewpointUsageImpl(
            result = FeatureImpl(),
            subjectParameter = UsageImpl()
        )
        register(viewpointUsage)
        return viewpointUsage
    }

    fun registerViewRenderingMembership() : ViewRenderingMembership {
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
        register(viewRenderingMembership)
        return viewRenderingMembership
    }

    fun registerViewUsage() : ViewUsage {
        val viewUsage: ViewUsage = ViewUsageImpl()
        register(viewUsage)
        return viewUsage
    }

    fun registerWhileLoopActionUsage() : WhileLoopActionUsage {
        val whileLoopActionUsage: WhileLoopActionUsage = WhileLoopActionUsageImpl(
            bodyAction = ActionUsageImpl(),
            whileArgument = ExpressionImpl(
                result = FeatureImpl()
            )
        )
        register(whileLoopActionUsage)
        return whileLoopActionUsage
    }
}