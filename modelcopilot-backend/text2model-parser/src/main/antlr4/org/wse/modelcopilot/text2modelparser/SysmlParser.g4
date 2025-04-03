grammar SysmlParser;

import SysmlLexer;

/* Written according to the SysML document 8.2.2 Textual Notation section of Version 2.0 Beta 2.4 (Release 2024-12)*/

root
    : rootNamespace
    ;

//  Elements and Relationships Textual Notation

identification
    :LT declaredShortName = NAME GT ( declaredName = NAME )?
    | declaredName = NAME
    ;

relationshipBody
    : SEMI
    | LBRACE ownedAnnotation* RBRACE
    ;

// Dependencies Textual Notation

dependency
    : prefixMetadataAnnotation* DEPENDENCY dependencyDeclaration relationshipBody
    ;

dependencyDeclaration
    : (identification? FROM)? client += qualifiedName (COMMA client += qualifiedName)* TO supplier += qualifiedName (COMMA supplier += qualifiedName)*
    ;


// Annotations Textual Notation
// Annotations

annotation // annotatedElement = [QualifiedName]
    : qualifiedName
    ;

ownedAnnotation
    : annotatingElement
    ;

annotatingMember
    : annotatingElement
    ;

annotatingElement
    : comment
    | documentation
    | textualRepresentation
    | metadataUsage
    ;

// Comments and Documentation

comment
    : ( COMMENT identification?
      	  (ABOUT annotation
      	     ( COMMA annotation )*
      	  )?
      )?
      ( LOCALE locale = STRING_VALUE )?
      body = REGULAR_COMMENT
    ;

documentation
    : DOC identification?
    (LOCALE locale = STRING_VALUE)?
    body = REGULAR_COMMENT
    ;

// Textual Representation

textualRepresentation
    :  ( REP identification? )? LANGUAGE language = STRING_VALUE body = REGULAR_COMMENT
    ;


// Namespaces and Packages Textual Notation
// Packages

rootNamespace
    : packageBodyElement*
    ;

package
    : prefixMetadataMember* packageDeclaration packageBody
    ;

libraryPackage
    : (isStandard = STANDARD)? LIBRARY prefixMetadataMember* packageDeclaration packageBody
    ;

packageDeclaration
    : PACKAGE identification
    ;

packageBody
    : SEMI
    | (LBRACE packageBodyElement* RBRACE)
    ;

packageBodyElement
    : packageMember
    | elementFilterMember
    | aliasMember
    | importRule
    ;

memberPrefix
    : visibilityIndicator?
    ;

packageMember
    : memberPrefix (definitionElement | usageElement)
    ;

elementFilterMember
    : memberPrefix FILTER ownedExpression SEMI
    ;

aliasMember
    : memberPrefix
      	ALIAS ( LT memberShortName = NAME GT )? ( memberName = NAME )?
      	FOR memberElement = qualifiedName
      	relationshipBody
    ;

importRule // name "import" as "importRule" to avoid conflict
    : visibility = visibilityIndicator IMPORT (isImportAll = ALL)? importDeclaration relationshipBody
    ;

importDeclaration
    : membershipImport | namespaceImport
    ;

membershipImport
    : importedMembership
    ;

importedMembership // not in spec
    : qualifiedName ( DOUBLE_COLON isRecursive = DOUBLE_STAR )?
    ;

namespaceImport
    : importedNamespace
    | filterPackage
    ;

importedNamespace // not in spec
    : qualifiedName DOUBLE_COLON STAR ( DOUBLE_COLON isRecursive = DOUBLE_STAR )?
    ;

filterPackage
    : filterPackageImport filterPackageMember+
    ;

filterPackageImport // not in spec
    : filterPackageMembershipImport
    | filterPackageNamespaceImport
    ;

filterPackageMembershipImport // not in spec
    : importedMembership
    ;

filterPackageNamespaceImport // not in spec
    : importedNamespace
    ;

filterPackageMember
    : LBRACKET ownedExpression RBRACKET
    ;

visibilityIndicator
    : PUBLIC | PRIVATE | PROTECTED
    ;

// Package Elements

definitionElement
    : package
    | libraryPackage
    | annotatingElement
    | dependency
    | attributeDefinition
    | enumerationDefinition
    | occurrenceDefinition
    | individualDefinition
    | itemDefinition
    | metadataDefinition
    | partDefinition
    | connectionDefinition
    | flowDefinition
    | interfaceDefinition
    | allocationDefinition
    | portDefinition
    | actionDefinition
    | calculationDefinition
    | stateDefinition
    | constraintDefinition
    | requirementDefinition
    | concernDefinition
    | caseDefinition
    | analysisCaseDefinition
    | verificationCaseDefinition
    | useCaseDefinition
    | viewDefinition
    | viewpointDefinition
    | renderingDefinition
    | extendedDefinition
    ;

usageElement
    : nonOccurrenceUsageElement
    | occurrenceUsageElement
    ;

// Definition and Usage Textual Notation
// Definitions

basicDefinitionPrefix
    : isAbstract = ABSTRACT | isVariation = VARIATION
    ;

definitionExtensionKeyword
    : prefixMetadataMember
    ;

definitionPrefix
    : basicDefinitionPrefix? definitionExtensionKeyword*
    ;

definition
    : definitionDeclaration definitionBody
    ;

definitionDeclaration
    : identification? subclassificationPart?
    ;

definitionBody
    : SEMI
    | (LBRACE definitionBodyItem* RBRACE)
    ;

definitionBodyItem
    : definitionMember
    | variantUsageMember
    | nonOccurrenceUsageMember
    | sourceSuccessionMember? occurrenceUsageMember
    | aliasMember
    | importRule
    ;

definitionMember
    : memberPrefix definitionElement
    ;

variantUsageMember
    : memberPrefix VARIANT ownedVariantUsage = variantUsageElement
    ;

nonOccurrenceUsageMember
    : memberPrefix nonOccurrenceUsageElement
    ;

occurrenceUsageMember
    : memberPrefix occurrenceUsageElement
    ;

structureUsageMember
    : memberPrefix structureUsageElement
    ;

behaviorUsageMember
    : memberPrefix behaviorUsageElement
    ;

// Usages

featureDirection
    : IN
    | OUT
    | INOUT
    ;

refPrefix
    : (direction = featureDirection)?
    (isAbstract = ABSTRACT | isVariation = VARIATION)?
    (isReadOnly = READONLY)?
    (isDerived = DERIVED)?
    ;

basicUsagePrefix
    : refPrefix (isReference = REF)?
    ;

endUsagePrefix
    : (isEnd = END) ownedCrossFeatureMember?
    ;

ownedCrossFeatureMember
    : ownedCrossFeature
    ;

ownedCrossFeature
    : basicUsagePrefix usageDeclaration
    ;

usageExtensionKeyword
    : prefixMetadataMember
    ;

unextendedUsagePrefix
    : endUsagePrefix
    | basicUsagePrefix
    ;

usagePrefix
    : unextendedUsagePrefix usageExtensionKeyword*
    ;

usage
    : usageDeclaration? usageCompletion
    ;

usageDeclaration // dif from spec
    : identification featureSpecializationPart?
    | featureSpecializationPart
    ;

usageCompletion
    : valuePart? usageBody
    ;

usageBody
    : definitionBody
    ;

valuePart
    : featureValue
    ;

featureValue
    : (ASSIGN_OP | DEFINE | DEFAULT (ASSIGN_OP | DEFINE)?) ownedExpression
    ;

// Reference Usages

defaultReferenceUsage // dif from spec
    : (isEnd = END)? refPrefix usageDeclaration valuePart? usageBody
    ;

referenceUsage
    : (endUsagePrefix | refPrefix) REF usage
    ;

variantReference
    : ownedReferenceSubsetting featureSpecialization* usageBody
    ;

// Body Elements

nonOccurrenceUsageElement
    : defaultReferenceUsage
    | referenceUsage
    | attributeUsage
    | enumerationUsage
    | bindingConnectorAsUsage
    | successionAsUsage
    | extendedUsage
    ;

occurrenceUsageElement
    : structureUsageElement
    | behaviorUsageElement
    ;

structureUsageElement
    : occurrenceUsage
    | individualUsage
    | portionUsage
    | eventOccurrenceUsage
    | itemUsage
    | partUsage
    | viewUsage
    | renderingUsage
    | portUsage
    | connectionUsage
    | interfaceUsage
    | allocationUsage
    | message
    | flowUsage
    | successionFlowUsage
    ;

behaviorUsageElement
    : actionUsage
    | calculationUsage
    | stateUsage
    | constraintUsage
    | requirementUsage
    | concernUsage
    | caseUsage
    | analysisCaseUsage
    | verificationCaseUsage
    | useCaseUsage
    | viewpointUsage
    | performActionUsage
    | exhibitStateUsage
    | includeUseCaseUsage
    | assertConstraintUsage
    | satisfyRequirementUsage
    ;

variantUsageElement
    : variantReference
    | referenceUsage
    | attributeUsage
    | bindingConnectorAsUsage
    | successionAsUsage
    | occurrenceUsage
    | individualUsage
    | portionUsage
    | eventOccurrenceUsage
    | itemUsage
    | partUsage
    | viewUsage
    | renderingUsage
    | portUsage
    | connectionUsage
    | interfaceUsage
    | allocationUsage
    | message
    | flowUsage
    | successionFlowUsage
    | behaviorUsageElement
    ;

// Specialization

subclassificationPart
    : specializesKeyword ownedRelationship += ownedSubclassification
    ( ',' ownedRelationship += ownedSubclassification )*
    ;

specializesKeyword
    : SPECIALIZES | COLON_ARROW
    ;

ownedSubclassification
    : qualifiedName
    ;

featureSpecializationPart
    : leftFeature += featureSpecialization+ multiplicityPart? rightFeature += featureSpecialization*
    | multiplicityPart featureSpecialization*
    ;

featureSpecialization
    : typings | subsettings | references | crosses | redefinitions
    ;

typings
    : typedBy (COMMA featureTyping)*
    ;

typedBy
    : definedByKeyword featureTyping
    ;

definedByKeyword
    : DEFINED_BY | DEFINED BY
    ;

featureTyping
    : ownedFeatureTyping | conjugatedPortTyping
    ;

ownedFeatureTyping
    : type = qualifiedName
	| ownedRelatedElement = ownedFeatureChain
    ;

subsettings
    : subsets (COMMA ownedSubsetting)*
    ;

subsets
    : subsetsKeyword ownedSubsetting
    ;

subsetsKeyword
    : SUBSETS | COLON_ARROW
    ;

ownedSubsetting
    : qualifiedName
    | ownedFeatureChain
    ;

references
    : REFERENCES ownedReferenceSubsetting
    ;


ownedReferenceSubsetting
    :  qualifiedName
    |  ownedFeatureChain
    ;

crosses
    : CROSSES ownedCrossSubsetting
    ;

ownedCrossSubsetting
    : qualifiedName
    | ownedFeatureChain
    ;

redefinitions
    : redefines (COMMA ownedRedefinition)*
    ;

redefines
    : REDEFINES ownedRedefinition
    ;

ownedRedefinition
    : qualifiedName
    | ownedFeatureChain
    ;

ownedFeatureChain
    : ownedFeatureChaining (DOT ownedFeatureChaining) +
    ;

ownedFeatureChaining
    : chainingFeature = qualifiedName
    ;

// Multiplicity

multiplicityPart
    :  ownedMultiplicity
    | ( ownedMultiplicity) ?
      ( isOrdered = ORDERED isNonunique = NONUNIQUE?
      | isNonunique = NONUNIQUE isOrdered = ORDERED?
      )
    ;

ownedMultiplicity
    : multiplicityRange
    ;

multiplicityRange
    : LBRACKET
        (ownedRelationship += multiplicityExpressionMember DOTDOT)?
        ownedRelationship += multiplicityExpressionMember
      RBRACKET
    ;

multiplicityExpressionMember
    : literalExpression | featureReferenceExpression
    ;

// Attributes Textual Notation

attributeDefinition
    : definitionPrefix ATTRIBUTE DEF definition
    ;

attributeUsage
    : usagePrefix ATTRIBUTE usage
    ;

// Enumerations Textual Notation

enumerationDefinition
    : definitionExtensionKeyword* ENUM DEF definitionDeclaration enumerationBody
    ;

enumerationBody
    : SEMI
    | LBRACE
      ( annotatingMember | enumerationUsageMember )*
      RBRACE
    ;

enumerationUsageMember
    : memberPrefix enumeratedValue
    ;

enumeratedValue // dif from spec
    : usageExtensionKeyword* ENUM? usage
    ;

enumerationUsage//bug
    : usagePrefix ENUM usage
    ;

// Occurrences Textual Notation
// Occurrence Definitions

occurrenceDefinitionPrefix
    : basicDefinitionPrefix?
      (isIndividual = INDIVIDUAL)?
      definitionExtensionKeyword*
    ;

occurrenceDefinition
    : occurrenceDefinitionPrefix OCCURRENCE DEF definition
    ;

individualDefinition // dif from spec
    : basicDefinitionPrefix? isIndividual = INDIVIDUAL
      definitionExtensionKeyword* DEF definition
    ;

// Occurrence Usages

occurrenceUsagePrefix
    : (endUsagePrefix | basicUsagePrefix (isIndividual = INDIVIDUAL)? (kind = portionKind)? ) usageExtensionKeyword*
    ;

occurrenceUsage
    : occurrenceUsagePrefix OCCURRENCE usage
    ;

individualUsage
    : basicUsagePrefix INDIVIDUAL usageExtensionKeyword* usage
    ;

portionUsage
    : basicUsagePrefix (isIndividual = INDIVIDUAL)? kind = portionKind usageExtensionKeyword* usage
    ;

portionKind
    : SNAPSHOT | TIMESLICE
    ;

eventOccurrenceUsage
    : occurrenceUsagePrefix EVENT
      (ownedReferenceSubsetting featureSpecializationPart?
      | OCCURRENCE usageDeclaration?)
      usageCompletion
    ;

// Occurrence Successions

sourceSuccessionMember
    : THEN sourceSuccession
    ;

sourceSuccession
    : sourceEndMember
    ;

sourceEndMember
    : sourceEnd
    ;

sourceEnd
    : ownedMultiplicity?
    ;

// Items Textual Notation

itemDefinition
    : occurrenceDefinitionPrefix ITEM DEF definition
    ;

itemUsage
    : occurrenceUsagePrefix ITEM usage
    ;

// Parts Textual Notation

partDefinition
    : occurrenceDefinitionPrefix PART DEF definition
    ;

partUsage
    : occurrenceUsagePrefix PART usage
    ;

// Ports Textual Notation

portDefinition
    : definitionPrefix PORT DEF definition conjugatedPortDefinitionMember
    //TODO { conjugatedPortDefinition.ownedPortConjugator.originalPortDefinition = this }
    ;

conjugatedPortDefinitionMember
    : conjugatedPortDefinition
    ;

conjugatedPortDefinition
    : portConjugation
    ;

portConjugation
//{SysML::PortConjugation}
    :
    ;

portUsage
    : occurrenceUsagePrefix PORT usage
    ;

conjugatedPortTyping
    : conjugatedQualifiedName
    ;

conjugatedQualifiedName
    : '~' qualifiedName
    ;

// Connections Textual Notation
// Connection Definition and Usage

connectionDefinition
    : occurrenceDefinitionPrefix CONNECTION DEF definition
    ;

connectionUsage // dif from spec
    : occurrenceUsagePrefix
      (CONNECTION usageDeclaration? valuePart? (CONNECT connectorPart)?
       | CONNECT connectorPart)
      usageBody
    ;

connectorPart
    : binaryConnectorPart | naryConnectorPart
    ;

binaryConnectorPart
    : connectorEndMember TO connectorEndMember
    ;

naryConnectorPart
    : LPARENT connectorEndMember COMMA connectorEndMember
      (COMMA connectorEndMember)* RPARENT
    ;

connectorEndMember
    : connectorEnd
    ;

connectorEnd
    : ownedCrossMultiplicityMember? (NAME REFERENCES)? ownedReferenceSubsetting
    ;

ownedCrossMultiplicityMember
    : ownedCrossMultiplicity
    ;

ownedCrossMultiplicity
    : ownedMultiplicity
    ;

// Binding Connectors

bindingConnectorAsUsage
    : usagePrefix (BINDING usageDeclaration)?
      BIND connectorEndMember
      ASSIGN_OP connectorEndMember
      usageBody
    ;

// Successions

successionAsUsage
    : usagePrefix (SUCCESSION usageDeclaration?)?
      FIRST connectorEndMember
      THEN connectorEndMember
      usageBody
    ;

// Interfaces Textual Notation
// Interface Definitions

interfaceDefinition
    : occurrenceDefinitionPrefix INTERFACE DEF definitionDeclaration interfaceBody
    ;

interfaceBody
    : SEMI
    | LBRACE interfaceBodyItem* RBRACE
    ;

interfaceBodyItem
    : definitionMember
    | variantUsageMember
    | interfaceNonOccurrenceUsageMember
    | sourceSuccessionMember? interfaceOccurrenceUsageMember
    | aliasMember
    | importRule
    ;

interfaceNonOccurrenceUsageMember
    : memberPrefix interfaceNonOccurrenceUsageElement
    ;

interfaceNonOccurrenceUsageElement
    : referenceUsage
    | attributeUsage
    | enumerationUsage
    | bindingConnectorAsUsage
    | successionAsUsage
    ;

interfaceOccurrenceUsageMember
    : memberPrefix interfaceOccurrenceUsageElement
    ;

interfaceOccurrenceUsageElement
    : defaultInterfaceEnd | structureUsageElement | behaviorUsageElement
    ;

defaultInterfaceEnd
    : END usage
    ;

// Interface Usages

interfaceUsage
    : occurrenceUsagePrefix INTERFACE interfaceUsageDeclaration interfaceBody
    ;

interfaceUsageDeclaration
    : usageDeclaration? (CONNECT interfacePart)?
    | interfacePart
    ;

interfacePart
    : binaryInterfacePart | naryInterfacePart
    ;

binaryInterfacePart
    : interfaceEndMember TO interfaceEndMember
    ;

naryInterfacePart
    : LPARENT interfaceEndMember COMMA interfaceEndMember ( COMMA interfaceEndMember )* RPARENT
    ;

interfaceEndMember
    : interfaceEnd
    ;

interfaceEnd
    : ownedCrossMultiplicityMember? (NAME REFERENCES)? ownedReferenceSubsetting
    ;

// Allocations Textual Notation

allocationDefinition
    : occurrenceDefinitionPrefix ALLOCATION DEF definition
    ;

allocationUsage
    : occurrenceUsagePrefix allocationUsageDeclaration usageBody
    ;

allocationUsageDeclaration
    : ALLOCATION usageDeclaration (ALLOCATE connectorPart)?
    | ALLOCATE connectorPart
    ;

// Flow Connections Textual Notation

flowDefinition
    : occurrenceDefinitionPrefix FLOW DEF definition
    ;

message
    : occurrenceUsagePrefix MESSAGE messageDeclaration definitionBody
    ;

messageDeclaration // dif from spec
    : usageDeclaration? valuePart?
      ( OF flowPayloadFeatureMember )?
      ( FROM messageEventMember
        TO messageEventMember )?
    | messageEventMember TO
      messageEventMember
    ;

messageEventMember
    : messageEvent
    ;

messageEvent
    : ownedReferenceSubsetting
    ;

flowUsage
    : occurrenceUsagePrefix FLOW flowDeclaration definitionBody
    ;

successionFlowUsage
    : occurrenceUsagePrefix SUCCESSION FLOW flowDeclaration definitionBody
    ;

flowDeclaration
    : usageDeclaration? valuePart?
      ( OF flowPayloadFeatureMember )?
      ( FROM flowEndMember
        TO flowEndMember )?
    | flowEndMember TO
      flowEndMember
    ;

flowPayloadFeatureMember
    : flowPayloadFeature
    ;

flowPayloadFeature
    : payloadFeature
    ;

payloadFeature//TODO
    : identification? payloadFeatureSpecializationPart valuePart?
    | ownedFeatureTyping ownedMultiplicity?
    | ownedMultiplicity ownedFeatureTyping
    ;
// xtext中还有下面这行
//| identification? valuePart

payloadFeatureSpecializationPart
    : featureSpecialization+ multiplicityPart? featureSpecialization*
    | multiplicityPart featureSpecialization+
    ;

flowEndMember
    : flowEnd
    ;

flowEnd
    : flowEndSubsetting? flowFeatureMember
    ;

// dif from spec
flowEndSubsetting
    : qualifiedName DOT
    | featureChainPrefix
    ;

featureChainPrefix
    : ( ownedFeatureChaining DOT )+ ownedFeatureChaining DOT
    ;

flowFeatureMember
    : flowFeature
    ;

flowFeature
    : flowFeatureRedefinition
    ;

flowFeatureRedefinition
// redefinedFeature=
    : qualifiedName
    ;

// Actions Textual Notation
// Action Definitions

actionDefinition
    : occurrenceDefinitionPrefix ACTION DEF definitionDeclaration actionBody
    ;

actionBody
    : SEMI
    | LBRACE actionBodyItem* RBRACE
    ;

actionBodyItem
    : nonBehaviorBodyItem
    | initialNodeMember actionTargetSuccessionMember*
    | sourceSuccessionMember? actionBehaviorMember actionTargetSuccessionMember*
    | guardedSuccessionMember
    ;

nonBehaviorBodyItem
    : importRule
    | aliasMember
    | definitionMember
    | variantUsageMember
    | nonOccurrenceUsageMember
    | sourceSuccessionMember? structureUsageMember
    ;

actionBehaviorMember
    : behaviorUsageMember
    | actionNodeMember
    ;

initialNodeMember
    : memberPrefix FIRST qualifiedName
      relationshipBody
    ;

actionNodeMember
    : memberPrefix actionNode
    ;

actionTargetSuccessionMember
    : memberPrefix actionTargetSuccession
    ;

guardedSuccessionMember
    : memberPrefix guardedSuccession
    ;

// Action Usages

actionUsage
    : occurrenceUsagePrefix ACTION actionUsageDeclaration actionBody
    ;

actionUsageDeclaration // dif from spec
    : usageDeclaration? valuePart?
    ;

performActionUsage
    : occurrenceUsagePrefix PERFORM performActionUsageDeclaration actionBody
    ;

performActionUsageDeclaration
    :
    ( ownedReferenceSubsetting featureSpecializationPart?
    | ACTION usageDeclaration?)
      valuePart?
    ;

actionNode
    : sendNode
    | acceptNode
    | assignmentNode
    | ifNode
    | whileLoopNode
    | forLoopNode
    | controlNode
    | terminateNode
    ;

actionNodeUsageDeclaration
    : ACTION usageDeclaration?
    ;

actionNodePrefix
    : occurrenceUsagePrefix actionNodeUsageDeclaration?
    ;

// Control Nodes

controlNode
    : mergeNode | decisionNode | joinNode | forkNode
    ;

controlNodePrefix
    : refPrefix INDIVIDUAL? portionKind? usageExtensionKeyword*
    ;

mergeNode // dif from spec
    : controlNodePrefix MERGE usageDeclaration?
      actionNodeBody
    ;

decisionNode // dif from spec
    : controlNodePrefix DECIDE usageDeclaration?
      actionNodeBody
    ;

joinNode // dif from spec
    : controlNodePrefix JOIN usageDeclaration?
      actionNodeBody
    ;

forkNode // dif from spec
    : controlNodePrefix FORK usageDeclaration?
      actionNodeBody
    ;

actionNodeBody
    : SEMI | LBRACE annotatingMember* RBRACE
    ;

// Send and Accept Action Usages

acceptNode
    : occurrenceUsagePrefix acceptNodeDeclaration actionBody
    ;

acceptNodeDeclaration
    : actionNodeUsageDeclaration? ACCEPT acceptParameterPart
    ;

acceptParameterPart
    : payloadParameterMember ( VIA nodeParameterMember)?
    ;

payloadParameterMember
    : payloadParameter
    ;

payloadParameter
    : payloadFeature
    | identification? payloadFeatureSpecializationPart? triggerValuePart
    ;

triggerValuePart
    : triggerFeatureValue
    ;

triggerFeatureValue
    : triggerExpression
    ;

triggerExpression
    : timeTriggerKind argumentMember
    | WHEN argumentExpressionMember
    ;

timeTriggerKind
    : AT | AFTER
    ;

argumentMember
    : argument
    ;

argument
    : argumentValue
    ;


argumentValue
    : ownedExpression
    ;

argumentExpressionMember
    : argumentExpression
    ;

argumentExpression
    : argumentExpressionValue
    ;

argumentExpressionValue
    : ownedExpressionReference
    ;

sendNode
    : occurrenceUsagePrefix actionNodeUsageDeclaration? SEND
      (nodeParameterMember senderReceiverPart? | emptyParameterMember senderReceiverPart)
      actionBody
    ;

sendNodeDeclaration
    : actionNodeUsageDeclaration? SEND nodeParameterMember senderReceiverPart?
    ;

senderReceiverPart
    : VIA nodeParameterMember (TO nodeParameterMember)?
    | emptyParameterMember TO nodeParameterMember
    ;

nodeParameterMember
    : nodeParameter
    ;

nodeParameter
    : featureBinding
    ;

featureBinding
    : ownedExpression
    ;

emptyParameterMember
    : emptyUsage
    ;

emptyUsage
    :
    ;

// Assignment Action Usages

assignmentNode
    : occurrenceUsagePrefix assignmentNodeDeclaration actionBody
    ;

assignmentNodeDeclaration
    : actionNodeUsageDeclaration? ASSIGN assignmentTargetMember featureChainMember DEFINE nodeParameterMember
    ;

assignmentTargetMember
    : assignmentTargetParameter
    ;

assignmentTargetParameter
    : (assignmentTargetBinding DOT)?
    ;

assignmentTargetBinding
    : targetExpression
    //todo nonFeatureChainPrimaryExpression
    ;

featureChainMember
    : qualifiedName | ownedFeatureChainMember
    ;

ownedFeatureChainMember
    : ownedFeatureChain
    ;

// Terminate Action Usages

terminateNode
    : occurrenceUsagePrefix actionNodeUsageDeclaration? TERMINATE nodeParameterMember? actionBody
    ;

// Structured Control Action Usages

ifNode
    : actionNodePrefix
      IF expressionParameterMember
      actionBodyParameterMember
      ( ELSE ( actionBodyParameterMember | ifNodeParameterMember ) )?
    ;

expressionParameterMember
    : ownedExpression
    ;

actionBodyParameterMember
    : actionBodyParameter
    ;

actionBodyParameter
    : ( ACTION usageDeclaration? )?
      LBRACE actionBodyItem* RBRACE
    ;

ifNodeParameterMember
    : ifNode
    ;

whileLoopNode
    : actionNodePrefix
    ( WHILE expressionParameterMember
    | LOOP emptyParameterMember
    )
      actionBodyParameterMember
    ( UNTIL expressionParameterMember SEMI )?
    ;

forLoopNode
    : actionNodePrefix
      FOR forVariableDeclarationMember
      IN nodeParameterMember
      actionBodyParameterMember
    ;

forVariableDeclarationMember
    : forVariableDeclaration
    ;

forVariableDeclaration
    : usageDeclaration
    ;

// Action Successions

actionTargetSuccession
    : ( targetSuccession | guardedTargetSuccession | defaultTargetSuccession )
      usageBody
    ;

targetSuccession
    : sourceEndMember THEN connectorEndMember
    ;

guardedTargetSuccession
    : guardExpressionMember
      THEN transitionSuccessionMember
    ;

defaultTargetSuccession
    : ELSE transitionSuccessionMember
    ;

guardedSuccession
    : ( SUCCESSION usageDeclaration )?
      FIRST featureChainMember guardExpressionMember
      THEN transitionSuccessionMember usageBody
    ;

// States Textual Notation
// State Definitions

stateDefinition
    : occurrenceDefinitionPrefix STATE DEF definitionDeclaration stateDefBody
    ;

stateDefBody
    : SEMI
    | (isParallel = PARALLEL)? LBRACE stateBodyItem* RBRACE
    ;

stateBodyPart //TODO delete
    : stateBodyItem*
    ;

stateBodyItem
    : nonBehaviorBodyItem
    | sourceSuccessionMember? behaviorUsageMember targetTransitionUsageMember*
    | transitionUsageMember
    | entryActionMember entryTransitionMember*
    | doActionMember
    | exitActionMember
    ;

entryActionMember
    : memberPrefix ENTRY stateActionUsage
    ;

doActionMember
    : memberPrefix DO stateActionUsage
    ;

exitActionMember
    : memberPrefix EXIT stateActionUsage
    ;

entryTransitionMember
    : memberPrefix
      (guardedTargetSuccession | THEN transitionSuccession)
      SEMI
    ;

stateActionUsage
    : emptyActionUsage SEMI
    | statePerformActionUsage
    | stateAcceptActionUsage
    | stateSendActionUsage
    | stateAssignmentActionUsage
    ;

emptyActionUsage
    :
    ;

statePerformActionUsage
    : performActionUsageDeclaration actionBody
    ;

stateAcceptActionUsage
    : acceptNodeDeclaration actionBody
    ;

stateSendActionUsage
    : sendNodeDeclaration actionBody
    ;

stateAssignmentActionUsage
    : assignmentNodeDeclaration actionBody
    ;

transitionUsageMember
    : memberPrefix transitionUsage
    ;

targetTransitionUsageMember
    : memberPrefix targetTransitionUsage
    ;

// State Usages

stateUsage
    : occurrenceUsagePrefix STATE actionUsageDeclaration stateUsageBody
    ;

stateUsageBody
    : SEMI
    | PARALLEL? LBRACE stateBodyPart RBRACE
    ;

exhibitStateUsage // dif from spec
    : occurrenceUsagePrefix EXHIBIT
    ( ownedReferenceSubsetting featureSpecializationPart?
    | STATE usageDeclaration?
    )
      valuePart? stateUsageBody
    ;

// Transition Usages

transitionUsage // dif from spec
    : TRANSITION (usageDeclaration? FIRST)? featureChainMember emptyParameterMember
      (emptyParameterMember triggerActionMember)? guardExpressionMember? effectBehaviorMember?
      THEN transitionSuccessionMember actionBody
    ;

targetTransitionUsage
    : emptyParameterMember
    ( TRANSITION (emptyParameterMember triggerActionMember)? guardExpressionMember? effectBehaviorMember?
    | emptyParameterMember triggerActionMember guardExpressionMember? effectBehaviorMember?
    | guardExpressionMember effectBehaviorMember?
    )?
      THEN transitionSuccessionMember actionBody
    ;

triggerActionMember
    : ACCEPT triggerAction
    ;

triggerAction
    : acceptParameterPart
    ;

guardExpressionMember
    : IF ownedExpression
    ;

effectBehaviorMember
    : DO effectBehaviorUsage
    ;

effectBehaviorUsage
    : emptyActionUsage
    | transitionPerformActionUsage
    | transitionAcceptActionUsage
    | transitionSendActionUsage
    | transitionAssignmentActionUsage
    ;

transitionPerformActionUsage
    : performActionUsageDeclaration (LBRACE actionBodyItem* RBRACE)?
    ;

transitionAcceptActionUsage
    : acceptNodeDeclaration (LBRACE actionBodyItem* RBRACE)?
    ;

transitionSendActionUsage
    : sendNodeDeclaration (LBRACE actionBodyItem* RBRACE)?
    ;

transitionAssignmentActionUsage
    : assignmentNodeDeclaration (LBRACE actionBodyItem* RBRACE)?
    ;

transitionSuccessionMember
    : transitionSuccession
    ;

transitionSuccession
    : emptyEndMember connectorEndMember
    ;

emptyEndMember
    : emptyFeature
    ;

emptyFeature
    :
    ;

// Calculations Textual Notation

calculationDefinition
    : occurrenceDefinitionPrefix CALC DEF definitionDeclaration calculationBody
    ;

calculationUsage
    : occurrenceUsagePrefix CALC actionUsageDeclaration calculationBody
    ;

calculationBody
    : SEMI | LBRACE calculationBodyPart RBRACE
    ;

calculationBodyPart
    : calculationBodyItem* resultExpressionMember?
    ;

calculationBodyItem
    : actionBodyItem
    | returnParameterMember
    ;

returnParameterMember
    : memberPrefix RETURN usageElement
    ;

resultExpressionMember
    : memberPrefix ownedExpression
    ;

// Constraints Textual Notation

constraintDefinition
    : occurrenceDefinitionPrefix CONSTRAINT DEF definitionDeclaration calculationBody
    ;

constraintUsage
    : occurrenceUsagePrefix CONSTRAINT constraintUsageDeclaration calculationBody
    ;

assertConstraintUsage
    : occurrenceUsagePrefix ASSERT ( isNegated = NOT )?
    ( ownedReferenceSubsetting featureSpecializationPart?
    | CONSTRAINT constraintUsageDeclaration
    )
    calculationBody
    ;

constraintUsageDeclaration
    : usageDeclaration? valuePart?
    ;

// Requirements Textual Notation
// Requirement Definitions

requirementDefinition
    : occurrenceDefinitionPrefix REQUIREMENT DEF definitionDeclaration requirementBody
    ;

requirementBody
    : SEMI | LBRACE requirementBodyItem* RBRACE
    ;

requirementBodyItem
    : definitionBodyItem
    | subjectMember
    | requirementConstraintMember
    | framedConcernMember
    | requirementVerificationMember
    | actorMember
    | stakeholderMember
    ;

subjectMember
    : memberPrefix subjectUsage
    ;

subjectUsage
    : SUBJECT usageExtensionKeyword* usage
    ;

requirementConstraintMember
    : memberPrefix (ASSUME | REQUIRE) requirementConstraintUsage
    ;

requirementConstraintUsage
    : ownedReferenceSubsetting featureSpecializationPart? requirementBody
    | (usageExtensionKeyword* CONSTRAINT | usageExtensionKeyword+)
      constraintUsageDeclaration calculationBody
    ;

framedConcernMember
    : memberPrefix FRAME framedConcernUsage
    ;

framedConcernUsage
    : ownedReferenceSubsetting featureSpecializationPart? calculationBody
    | (usageExtensionKeyword* CONCERN | usageExtensionKeyword+)
      constraintUsageDeclaration calculationBody
    ;

actorMember
    : memberPrefix actorUsage
    ;

actorUsage
    : ACTOR usageExtensionKeyword* usage
    ;

stakeholderMember
    : memberPrefix stakeholderUsage
    ;

stakeholderUsage
    : STAKEHOLDER usageExtensionKeyword* usage
    ;

// Requirement Usages

requirementUsage
    : occurrenceUsagePrefix REQUIREMENT
    constraintUsageDeclaration requirementBody
    ;

satisfyRequirementUsage
    : occurrenceUsagePrefix ASSERT? ( isNegated = NOT )? SATISFY
    (ownedReferenceSubsetting featureSpecializationPart?
    | REQUIREMENT usageDeclaration
    )
    valuePart?
    (BY satisfactionSubjectMember)?
    requirementBody
    ;

satisfactionSubjectMember
    : satisfactionParameter
    ;

satisfactionParameter
    : satisfactionFeatureValue
    ;

satisfactionFeatureValue
    : satisfactionReferenceExpression
    ;

satisfactionReferenceExpression
    : featureChainMember
    ;

// Concerns

concernDefinition
    : occurrenceDefinitionPrefix CONCERN DEF definitionDeclaration requirementBody
    ;

concernUsage
    : occurrenceUsagePrefix CONCERN constraintUsageDeclaration requirementBody
    ;

// Cases Textual Notation

caseDefinition
    : occurrenceDefinitionPrefix CASE DEF definitionDeclaration caseBody
    ;

caseUsage
    : occurrenceUsagePrefix CASE actionUsageDeclaration caseBody
    ;

caseBody
    : SEMI
    | LBRACE caseBodyItem* resultExpressionMember? RBRACE
    ;

caseBodyItem
    : calculationBodyItem
    | subjectMember
    | actorMember
    | objectiveMember
    ;

objectiveMember
    : memberPrefix OBJECTIVE objectiveRequirementUsage
    ;

objectiveRequirementUsage
    : usageExtensionKeyword* constraintUsageDeclaration requirementBody
    ;

// Analysis Cases Textual Notation

analysisCaseDefinition
    : occurrenceDefinitionPrefix ANALYSIS DEF definitionDeclaration caseBody
    ;

analysisCaseUsage
    : occurrenceUsagePrefix ANALYSIS actionUsageDeclaration caseBody
    ;

// Verification Cases Textual Notation

verificationCaseDefinition
    : occurrenceDefinitionPrefix VERIFICATION DEF definitionDeclaration caseBody
    ;

verificationCaseUsage
    : occurrenceUsagePrefix VERIFICATION actionUsageDeclaration caseBody
    ;

requirementVerificationMember
    : memberPrefix kind = VERIFY ownedRelatedElement = requirementVerificationUsage
    ;

requirementVerificationUsage
    : ownedRelationship = ownedReferenceSubsetting featureSpecialization* requirementBody
    | (usageExtensionKeyword* REQUIREMENT | usageExtensionKeyword+) constraintUsageDeclaration requirementBody
    ;

//  Use Cases Textual Notation

useCaseDefinition
    : occurrenceDefinitionPrefix USE CASE DEF definitionDeclaration caseBody
    ;

useCaseUsage // dif from spec
    : occurrenceUsagePrefix USE CASE actionUsageDeclaration caseBody
    ;

includeUseCaseUsage // dif from spec
    : occurrenceUsagePrefix INCLUDE
      ( ownedRelationship = ownedReferenceSubsetting featureSpecializationPart?
        | USE CASE usageDeclaration
      ) valuePart? caseBody
    ;

// Views and Viewpoints Textual Notation
// View Definitions

viewDefinition
    : occurrenceDefinitionPrefix VIEW DEF definitionDeclaration viewDefinitionBody
    ;

viewDefinitionBody
    : SEMI
    | LBRACE viewDefinitionBodyItem* RBRACE
    ;

viewDefinitionBodyItem
    : definitionBodyItem
    | elementFilterMember
    | viewRenderingMember
    ;

viewRenderingMember
    : memberPrefix RENDER viewRenderingUsage
    ;

viewRenderingUsage
    : ownedReferenceSubsetting featureSpecializationPart? usageBody
    | ( usageExtensionKeyword* RENDERING | usageExtensionKeyword+ ) usage
    ;

// View Usages

viewUsage
    : occurrenceUsagePrefix VIEW usageDeclaration? valuePart? viewBody
    ;

viewBody
    : SEMI | LBRACE viewBodyItem* RBRACE
    ;

viewBodyItem
    : definitionBodyItem
    | elementFilterMember
    | expose
    | viewRenderingMember
    ;

expose
    : EXPOSE ( membershipExpose | namespaceExpose ) relationshipBody
    ;

membershipExpose // dif from spec
    : importedMembership
    ;

namespaceExpose // dif from spec
    : (importedNamespace | filterPackage )
    ;

// Viewpoints

viewpointDefinition
    : occurrenceDefinitionPrefix VIEWPOINT DEF definitionDeclaration requirementBody
    ;

viewpointUsage
    : occurrenceUsagePrefix VIEWPOINT constraintUsageDeclaration requirementBody
    ;

// Renderings

renderingDefinition
    : occurrenceDefinitionPrefix RENDERING DEF definition
    ;

renderingUsage
    : occurrenceUsagePrefix RENDERING usage
    ;

// Metadata Textual Notation

metadataDefinition
    : ( isAbstract = ABSTRACT )? definitionExtensionKeyword* METADATA DEF definition
    ;

prefixMetadataAnnotation
    : HASH prefixMetadataUsage
    ;

prefixMetadataMember
    : HASH prefixMetadataUsage
    ;

prefixMetadataUsage
    : ownedFeatureTyping
    ;

metadataUsage
    : usageExtensionKeyword* (METADATA | AT_OP) metadataUsageDeclaration
      ( ABOUT annotation
      	( COMMA annotation )*
      )?
      metadataBody
    ;

metadataUsageDeclaration // dif from spec
    : ( identification? definedByKeyword )? ownedFeatureTyping
    ;

metadataBody
    : SEMI
    | LBRACE (definitionMember
        |  metadataBodyUsageMember
        | aliasMember
     	| importRule
     	      )*
     RBRACE
    ;

metadataBodyUsageMember
    : metadataBodyUsage
    ;

metadataBodyUsage
    : REF? REDEFINES? ownedRedefinition
      featureSpecializationPart? valuePart? metadataBody
    ;

extendedDefinition
    : basicDefinitionPrefix? definitionExtensionKeyword+ DEF definition
    ;

extendedUsage
    : unextendedUsagePrefix usageExtensionKeyword+ usage
    ;






//TODO 下面的文法属于KerML

qualifiedName
    : ( NAME DOUBLE_COLON )* NAME
    ;

//---------EXPRESSIONS-------------

targetExpression //TODO delete
    : baseExpression
    ( ( DOT featureChainMember )?
      ( LBRACKET sequenceExpression RBRACKET
      | ARROW
        referenceTyping
        ( expressionBodyMember
        | functionReferenceMember
        | argumentList
        )
      | DOT expressionBodyMember
      | DOT_QUESTION_MARK expressionBodyMember
      )
    )*
    ;

expressionBody//TODO
    : calculationBody
    ;

//-----------Kerml Expressions------------

ownedExpressionMember
    : ownedRelatedElement = ownedExpression
    ;

ownedExpression
// 和spec不同
    : conditionalExpression
    ;

ownedExpressionReference
    : ownedRelationship = ownedExpressionMember
    ;

conditionalExpression
// 和spec不同
    : nullCoalescingExpression
    | operator = conditionalOperator nullCoalescingExpression '?' ownedExpressionReference 'else' ownedExpressionReference
    ;

conditionalOperator
    : 'if'
    ;

nullCoalescingExpression
// 规则都不在spec中
    : impliesExpression (operator = nullCoalescingOperator operand += impliesExpressionReference)*
    ;

nullCoalescingOperator
    : '??'
    ;

impliesExpressionReference
    : ownedRelationship = impliesExpressionMember
    ;

impliesExpressionMember
    : ownedRelatedElement = impliesExpression
    ;

impliesExpression
    : orExpression (operator = impliesOperator operand += orExpressionReference)*
    ;

impliesOperator
    : 'implies'
    ;

orExpressionReference
    : ownedRelationship = orExpressionMember
    ;

orExpressionMember
    : ownedRelatedElement = orExpression
    ;

orExpression
    : xorExpression (orOperator xorExpression
      		        | conditionalOrOperator xorExpressionReference)*
    ;

orOperator
    : '|'
    ;

conditionalOrOperator
    : 'or'
    ;

xorExpressionReference
    : ownedRelationship = xorExpressionMember
    ;

xorExpressionMember
    : ownedRelatedElement = xorExpression
    ;

xorExpression
    : andExpression (operator = xorOperator operand += andExpression )*
    ;

xorOperator
    : 'xor'
    ;

andExpression
    : equalityExpression ( andOperator equalityExpression
      		             | conditionalAndOperator equalityExpressionReference)*
    ;

andOperator
    : '&'
    ;

conditionalAndOperator
    : 'and'
    ;

equalityExpressionReference
    : ownedRelationship = equalityExpressionMember
    ;

equalityExpressionMember
    : ownedRelatedElement = equalityExpression
    ;

equalityExpression
    : classificationExpression (operator = equalityOperator operand += classificationExpression )*
    ;

equalityOperator
    : '==' | '!=' | '===' | '!=='
    ;

classificationExpression
    : relationalExpression ( classificationTestOperator typeReferenceMember
      	                   | castOperator typeResultMember )?
    | selfReferenceExpression classificationTestOperator typeReferenceMember
    | metadataReference metaClassificationTestOperator typeReferenceMember
    | selfReferenceExpression castOperator typeResultMember
    | metadataReference metaCastOperator typeResultMember
    ;

classificationTestOperator
    : 'hastype' | 'istype' | '@'
    ;

metaClassificationTestOperator
    : '@@'
    ;

castOperator
    : 'as'
    ;

metaCastOperator
    : 'meta'
    ;

metadataReference
    : referencedElement = qualifiedName
    ;

typeReferenceMember
    : ownedRelatedElement = typeReference
    ;

typeResultMember
    : ownedRelatedElement = typeReference
    ;

typeReference
    : ownedRelationship = referenceTyping
    ;

referenceTyping
    : type = qualifiedName
    ;

selfReferenceExpression
    : ownedRelationship = selfReferenceMember
    ;

selfReferenceMember
    : ownedRelatedElement = emptyFeature
    ;

relationalExpression
    : rangeExpression (operator = relationalOperator operand += rangeExpression)*
    ;

relationalOperator
    : '<' | '>' | '<=' | '>='
    ;

rangeExpression
    : additiveExpression (operator = '..' operand += additiveExpression)?
    ;

additiveExpression
    : multiplicativeExpression (operator = additiveOperator operand += multiplicativeExpression)*
    ;

additiveOperator
    : '+' | '-'
    ;

multiplicativeExpression
    : exponentiationExpression (operator = multiplicativeOperator operand += exponentiationExpression)*
    ;

multiplicativeOperator
    : '*' | '/' | '%'
    ;

exponentiationExpression
    : unaryExpression (operator = exponentiationOperator operand += exponentiationExpression)?
    ;

exponentiationOperator
    : '**' | '^'
    ;

unaryExpression
    : operator = unaryOperator operand += extentExpression
    | extentExpression
    ;

unaryOperator
    : '+' | '-' | '~' | 'not'
    ;

extentExpression
    : operator = 'all' ownedRelationship += typeResultMember
    | primaryExpression
    ;

primaryExpression
    : baseExpression ('.' featureChainMember)?
      	( (operator = '#' '(' sequenceExpression ')'
      	  | operator = '[' operand += sequenceExpression ']'
      	  | '->' referenceTyping ( bodyExpression
      	                         | functionReferenceExpression
      	                         | argumentList)
      	  | '.' bodyExpression
      	  | '.?' bodyExpression ) ( '.' featureChainMember )?
      	)*
    ;

functionReferenceExpression
    : ownedRelationship = functionReferenceMember
    ;

functionReferenceMember
    : ownedRelatedElement = functionReference
    ;

functionReference
    : ownedRelationship = referenceTyping
    ;

//featureChainMember//TODO
//    : 'featureChainMember'
//    ;

baseExpression
    : nullExpression
    | literalExpression
    | featureReferenceExpression
    | metadataAccessExpression
    | invocationExpression
    | bodyExpression
    | LPARENT sequenceExpression RPARENT
    ;

bodyExpression
    : ownedRelationship = expressionBodyMember
    ;

expressionBodyMember
    : ownedMemberFeature = expressionBody
    ;

//expressionBody//TODO
//    : 'expressionBody'
//    ;

//resultExpressionMember//TODO
//    : 'resultExpressionMember'
//    ;

bodyParameterMember//TODO
    : 'bodyParameterMember'
    ;

bodyParameter//TODO
    : 'bodyParameter'
    ;

sequenceExpression
// different from spec
    : ownedExpression
      ( ','
      	| operator = ',' operand += sequenceExpression
      )?
    ;

featureReferenceExpression
    : featureReferenceMember
    ;

featureReferenceMember
    : qualifiedName
    ;

metadataAccessExpression
    : qualifiedName DOT METADATA
    ;

invocationExpression
    : ownedRelationship += ownedFeatureTyping argumentList
    ;


featureChain
    : ownedRelationship += ownedFeatureChaining
	( DOT ownedRelationship += ownedFeatureChaining )+
    ;


argumentList
    : LPARENT (positionalArgumentList | namedArgumentList)? RPARENT
    ;

positionalArgumentList
    : ownedRelationship += argumentMember ( COMMA ownedRelationship += argumentMember )*
    ;



namedArgumentList
    : ownedRelationship += namedArgumentMember (COMMA ownedRelationship += namedArgumentMember)*
    ;

namedArgumentMember
// different from spec
    : ownedMemberFeature = namedArgument
    ;

namedArgument
    : parameterRedefinition ASSIGN_OP argumentValue
    ;

parameterRedefinition
    : qualifiedName
    ;


nullExpression
    : NULL
    | LPARENT RPARENT
    ;

literalExpression
    : literalBoolean
    | literalString
    | literalInteger
    | literalReal
    | literalInfinity
    ;

literalBoolean
    : booleanValue
    ;

booleanValue
    : TRUE | FALSE
    ;

literalString
    : STRING_VALUE
    ;

literalInteger
    : DECIMAL_VALUE
    ;

literalReal
    : realValue
    ;

realValue
    : DECIMAL_VALUE? DOT (DECIMAL_VALUE | EXP_VALUE)
    | EXP_VALUE
    ;

literalInfinity
    : STAR
    ;
