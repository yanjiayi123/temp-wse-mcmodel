grammar SysmlParser;

import SysmlLexer;

/*options {
    tokenVocab = SysmlLexer;
}*/

//------ROOT NAMESPACE---------

root
    : rootNamespace
    ;

rootNamespace
    : packageBodyElement*
    ;

//----------BASIC ELEMENTS----------
// 可见性前缀
memberPrefix
    : visibilityIndicator?
    ;

visibilityIndicator
    : PUBLIC | PRIVATE | PROTECTED
    ;

// 变量名
identification
    :LT declaredShortName = name GT ( declaredName = name )?
    | declaredName = name
    ;

name
    : ID | UNRESTRICTED_NAME
    ;

relationshipBody
    : SEMI | LBRACE( ownedRelationship = ownedAnnotation+ )* RBRACE
    ;

qualifiedName
    : qualification? name
    ;

qualification
    : ( name '::' )+
    ;

//------DEPENDENCIES---------

dependency//TODO
    : 'dependency'
    ;

//------ANNOTATIONS---------

annotation
    : annotatedElement = qualifiedName // discussion
    ;

ownedAnnotation
    : ownedRelatedElement = annotatingElement+
    ;

annotatingMember
    : ownedRelatedElement = annotatingElement+
    ;

annotatingElement
    : comment|documentation|textualRepresentation|metadataUsage
    ;


//------Comments-----------
comment
    : ( COMMENT identification?
      	  (ABOUT ownedRelationship = annotation+
      	     ( COMMA ownedRelationship = annotation+ )* )?
      	)?
      	( LOCALE locale = STRING_VALUE )?
      	body = REGULAR_COMMENT
    ;

documentation
    : Doc identification?
    (LOCALE locale = STRING_VALUE)?
    body = REGULAR_COMMENT
    ;

//-------Textual Representation------
textualRepresentation
    :  ( REP identification? )?
          LANGUAGE language = STRING_VALUE
          body = REGULAR_COMMENT
    ;

//------Metadata----------
metadataKeyword
    : METADATA
    ;

metadataDefKeyword//TODO
    : metadataKeyword DEF
    ;

metadataUsageKeyword
    : metadataKeyword | AT
    ;

metadataDefinition
    : ( isAbstract = ABSTRACT )?
      	definitionExtensionKeyword * metadataDefKeyword
      	definition
    ;

metadataTyping
    : type = qualifiedName //SysML::Metaclass
    ;

metadataUsage
    : usageExtensionKeyword*
      	metadataUsageKeyword metadataUsageDeclaration
      	( ABOUT ownedRelationship = annotation+
      		( COMMA ownedRelationship = annotation+ )*
      	)?
      	metadataBody
    ;

metadataUsageDeclaration
    : ( identification? definedByKeyword )? ownedRelationship = metadataTyping+
    ;

metadataBody
    : SEMI
    | LBRACE (definitionMember+
        |  metadataBodyUsageMember+
        | aliasMember+
     	| importRule+
     	      )*
     RBRACE
    ;

metadataBodyUsage
    : REF? ( ':>>' | REDEFINES )? ownedRelationship =  ownedRedefinition +
      	featureSpecializationPart? valuePart?
      	metadataBody
      ;

metadataBodyUsageMember
    : ownedRelatedElement = metadataBodyUsage+
    ;

prefixMetadataMember
    : '#' ownedRelatedElement = prefixMetadataUsage+
    ;

prefixMetadataUsage
    : ownedRelationship = metadataTyping+
    ;

prefixMetadataAnnotation
    : '#' ownedRelatedElement = prefixMetadataUsage
    ;

//--------PACKAGES-----------
//--------Packages-----------

package
    : prefixMetadataMember*
    packageDeclaration packageBody
    ;

libraryPackage
    : (isStandard = STANDARD)? LIBRARY
    prefixMetadataMember*
    packageDeclaration packageBody
    ;

// package声明
packageDeclaration
    : PACKAGE identification?
    ;

packageBody
    : SEMI
    | (LBRACE (
        packageMember
        | elementFilterMember
        | aliasMember
        | importRule
      )* RBRACE)
    ;

//------Package Bodies-----------

packageBodyElement
    : packageMember
    | elementFilterMember
    | aliasMember
    | importRule
    ;

packageMember
    : memberPrefix (definitionElement | usageElement)
    ;

elementFilterMember
    : memberPrefix FILTER ownedRelatedElement = ownedExpression SEMI
    ;

aliasMember//TODO
    : memberPrefix
      	ALIAS ( LT memberShortName = name GT )? ( memberName = name )?
      	FOR memberElement = qualifiedName //SysML::Element
      	relationshipBody
    ;

// import部分spec和xtext不同
// spec可能有错误，这里用xtxt版本

importPrefix // not in spec
    : (visibility = visibilityIndicator)? IMPORT ( isImportAll = ALL )?
    ;

importRule
// name "import" as "importRule" to avoid conflict
// different from spec
    : (membershipImport | namespaceImport) relationshipBody
    ;

membershipImport // not in spec
    : importPrefix importedMembership
    ;

importedMembership // not in spec
    : qualifiedName ( DOUBLE_COLON isRecursive = DOUBLE_STAR )?
    ;

namespaceImport // not in spec
    : importPrefix (importedNamespace | filterPackage)
    ;

importedNamespace // different from spec
    : qualifiedName DOUBLE_COLON STAR ( DOUBLE_COLON isRecursive = DOUBLE_STAR )?
    ;

filterPackage
    : filterPackageImport filterPackageMember+
    ;

filterPackageImport // different from spec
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
    : LBRACKET ownedRelatedElement = ownedExpression RBRACKET
    ;

//------package elements-----------
definitionElement//TODO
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
    | flowConnectionDefinition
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

//----------CLASSIFIERS-------------

//----------Subclassification-------------
subclassificationPart
    : specializesKeyword ownedSubclassification
    ( ',' ownedSubclassification )*
    ;

specializesKeyword
    : SPECIALIZES | SPECIALIZATION
    ;

ownedSubclassification
    : superclassifier = qualifiedName
    ;

//----------FEATURES-------------

//------------Features-------------

featureDeclaration
    : identification featureSpecializationPart?
    | featureSpecializationPart
    ;

featureSpecializationPart
    : featureSpecialization+ multiplicityPart? featureSpecialization*
    | multiplicityPart featureSpecialization*
    ;

multiplicityPart
    : ownedRelationship = ownedMultiplicity
    | ( ownedRelationship = ownedMultiplicity ) ?
      ( isOrdered = ORDERED isNonunique = NONUNIQUE?
      | isNonunique = NONUNIQUE isOrdered = ORDERED?
      )
    ;

featureSpecialization
    : typings | subsettings | references | redefinitions
    ;

typings
    : typedBy (COMMA ownedRelationship = featureTyping)*
    ;

typedBy
    : definedByKeyword ownedRelationship = featureTyping
    ;

definedByKeyword
    : DEFINED_BY | DEFINED BY
    ;

subsettings
    : subsets (COMMA ownedRelationship = ownedSubsetting)*
    ;

subsets
    : subsetsKeyword ownedRelationship = ownedSubsetting
    ;

subsetsKeyword
    : SPECIALIZATION | SUBSETS
    ;

references
    : referencesKeyword ownedRelationship = ownedReferenceSubsetting
    ;

referencesKeyword
    : REFERENCE | REFERENCES
    ;

redefinitions
    : redefines (COMMA ownedRelationship = ownedRedefinition)*
    ;

redefines
    : redefinesKeyword ownedRelationship = ownedRedefinition
    ;

redefinesKeyword
    : REDEFINE | REDEFINES
    ;

//---------Feature Typing  Subsetting and Redefinition-----------

featureTyping
    : ownedFeatureTyping | conjugatedPortTyping
    ;

ownedSubsetting
    : subsettedFeature = qualifiedName
    | ownedRelatedElement = ownedFeatureChain
    ;

ownedReferenceSubsetting
    : referencedFeature = qualifiedName
    | ownedRelatedElement = ownedFeatureChain
    ;

ownedRedefinition
    : redefinedFeature = qualifiedName
    | ownedRelatedElement = ownedFeatureChain
    ;

//---------Multiplicity-----------

ownedMultiplicity
    : ownedRelatedElement = multiplicityRange
    ;

multiplicityRange
    : LBRACKET
        (ownedRelationship = multiplicityExpressionMember DOT DOT)?
        ownedRelationship = multiplicityExpressionMember
      RBRACKET
    ;

multiplicityExpressionMember//TODO
    : 'multiplicityExpressionMember'? | '0' | '1' //0 and 1 are for testing
    ;

//-----------DEFINITION AND USAGE-----------

//-----------Definitions-----------

basicDefinitionPrefix
    : ABSTRACT | VARIATION
    ;

definitionExtensionKeyword
    : ownedRelationship = prefixMetadataMember+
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
    | emptySuccessionMember? occurrenceUsageMember
    | aliasMember
    | importRule
    ;

definitionMember
    : memberPrefix definitionElement
    ;

variantUsageMember//TODO
    : 'variantUsageMember'
    ;

nonOccurrenceUsageMember
    : memberPrefix nonOccurrenceUsageElement
    ;

occurrenceUsageMember
    : memberPrefix occurrenceUsageElement
    ;

structureUsageMember//TODO
    : 'structureUsageMember'
    ;

behaviorUsageMember//TODO
    : 'behaviorUsageMember'
    ;

//--------------Usages----------------

featureDirection
    : in = IN
    | out = OUT
    | inout = INOUT
    ;

refPrefix
    : (direction = featureDirection)?
    (isAbstract = ABSTRACT | isVariation = VARIATION)?
    (isReadOnly = READONLY)?
    (isDerived = DERIVED)?
    (isEnd = END)?
    ;

basicUsagePrefix
    : refPrefix (isReference = REF)?
    ;

usageExtensionKeyword//todo
    : '123'
    ;

usagePrefix
    : basicUsagePrefix usageExtensionKeyword*
    ;

usage
    : usageDeclaration? usageCompletion
    ;

usageDeclaration
    : featureDeclaration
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
    : (ASSIGN | DEFINE | DEFAULT (ASSIGN | DEFINE)) ownedExpression
    ;

//---------Reference Usages----------

referenceKeyword//TODO
    : 'referenceKeyword'
    ;

referenceUsageKeyword//TODO
    : 'referenceUsageKeyword'
    ;

defaultReferenceUsage//TODO
    : 'defaultReferenceUsage'
    ;

referenceUsage//TODO
    : 'referenceUsage'
    ;

variantReference//TODO
    : 'variantReference'
    ;

//---------Body Elements-----------

//------------Body Elements-----------
nonOccurrenceUsageElement//TODO
    : enumerationUsage
    | bindingConnectorAsUsage
    ;

occurrenceUsageElement//TODO
    : structureUsageElement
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
    | flowConnectionUsage
    | successionFlowConnectionUsage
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

variantUsageElement//TODO
    : 'variantUsageElement'
    ;


//---------EXTENSION-----------

extendedDefinition//TODO
    : 'extendedDefinition'
    ;

extendedUsage//TODO
    : 'extendedUsage'
    ;

//---------ATTRIBUTES-----------
attributeKeyword
    : ATTRIBUTE
    ;

attributeDefKeyword
    : ATTRIBUTE DEF
    ;

attributeUsageKeyword
    : attributeKeyword
    ;

attributeDefinition
    : definitionPrefix attributeDefKeyword definition
    ;

attributeUsage
    : usagePrefix attributeUsageKeyword usage
    ;

//------------ENUMERATIONS------------
enumerationDefKeyword
    : ENUM DEF
    ;

enumerationUsageKeyword
    : ENUM
    ;

enumerationDefinition
    : enumerationDefKeyword definitionDeclaration enumerationBody
    ;

enumerationBody//TODO
    : SEMI
    | LBRACE
      enumerationUsageMember*
      RBRACE
    ;

enumerationUsageMember
    : memberPrefix enumeratedValue
    ;

enumeratedValue//TODO
    : enumerationUsageKeyword? usage
    ;

enumerationUsage//TODO
    : 'usagePrefix'* enumerationUsageKeyword usage
    ;

//------------OCCURRENCES-------------

//------------Occurrence Definitions-------------

occurrenceKeyword
    : OCCURRENCE
    ;

occurrenceDefKeyword
    : occurrenceKeyword DEF
    ;

occurrenceDefinitionPrefix
    : basicDefinitionPrefix?
      (INDIVIDUAL)?
      definitionExtensionKeyword*
    ;

occurrenceDefinition
    : occurrenceDefinitionPrefix occurrenceDefKeyword definition
    ;

individualDefinition
    : basicDefinitionPrefix? INDIVIDUAL
      definitionExtensionKeyword* DEF definition
    ;

lifeClassMembership
    : lifeClass
    ;

lifeClass//TODO
    : 'lifeClass'
    ;

//------------Occurrence Usages-------------

occurrenceUsageKeyword
    : occurrenceKeyword
    ;

occurrenceUsagePrefix
    : basicUsagePrefix INDIVIDUAL? (SNAPSHOT | TIMESLICE)? usageExtensionKeyword*
    ;

occurrenceUsage
    : occurrenceUsagePrefix occurrenceUsageKeyword usage
    ;

individualUsage
    : basicUsagePrefix INDIVIDUAL usageExtensionKeyword* usage
    ;

portionUsage
    : basicUsagePrefix INDIVIDUAL (SNAPSHOT | TIMESLICE)
      usageExtensionKeyword* usage
    ;

eventOccurrenceUsage
    : occurrenceUsagePrefix EVENT
      (ownedReferenceSubsetting featureSpecializationPart?
      | occurrenceUsageKeyword usageDeclaration?)
      usageCompletion
    ;

//---------Occurrence Successions------------

emptySuccessionMember
    : emptySuccession
    ;

emptySuccession
    : THEN multiplicitySourceEndMember emptyTargetEndMember
    ;

multiplicitySourceEndMember
    : multiplicitySourceEnd
    ;

multiplicitySourceEnd//TODO
    : ownedMultiplicity?
    ;

emptyTargetEndMember
    : emptyTargetEnd
    ;

emptyTargetEnd//TODO
    : 'emptyTargetEnd'
    ;

//---------ITEMS------------

itemKeyword
    : ITEM
    ;

itemDefKeyword
    : ITEM DEF
    ;

itemUsageKeyword
    : itemKeyword
    ;

itemDefinition
    : occurrenceDefinitionPrefix itemDefKeyword definition
    ;

itemUsage
    : occurrenceUsagePrefix itemUsageKeyword usage
    ;

//---------PARTS-------------
partDefinition
    : occurrenceDefinitionPrefix PART DEF definition
    ;

partUsage
    : occurrenceUsagePrefix partUsageKeyword usage
    ;

partUsageKeyword
    : PART
    ;

//------PORTS------

//------Port Definitions------

portDefKeyword
    : PORT DEF
    ;

portDefinition
    : definitionPrefix portDefKeyword definition ownedRelationship = conjugatedPortDefinitionMember+
    ;

conjugatedPortDefinitionMember
    : ownedRelatedElement = conjugatedPortDefinition+
    ;

conjugatedPortDefinition
    : ownedRelationship = portConjugation+
    ;

portConjugation
    : '123'//todo
    ;

conjugatedPortTyping
    : conjugatedQualifiedName
    ;

conjugatedQualifiedName
    : '~' qualifiedName
    ;

//------Port Usages------
portUsageKeyword
    : PORT
    ;

portUsage
    : occurrenceUsagePrefix portUsageKeyword usage
    ;

//---------CONNECTIONS-------------

//---------Connectors-------------

connectorEndMember
    : connectorEnd
    ;

connectorEnd
    : (name referencesKeyword)?
      ownedReferenceSubsetting
      ownedMultiplicity?
    ;

//---------Binding Connectors-------------

bindingKeyword
    : BINDING
    ;

bindingConnectorAsUsage
    : usagePrefix (bindingKeyword usageDeclaration)?
      BIND connectorEndMember
      ASSIGN connectorEndMember
      usageBody
    ;

//---------Successions-------------

successionKeyword
    : SUCCESSION
    ;

successionAsUsage
    : usagePrefix (successionKeyword usageDeclaration)?
      FIRST connectorEndMember
      THEN connectorEndMember
      usageBody
    ;

//---------Connection Definitions-------------

connectionKeyword
    : CONNECTION
    ;

connectionDefKeyword
    : connectionKeyword DEF
    ;

connectionDefinition
    : occurrenceDefinitionPrefix connectionDefKeyword definition
    ;

//---------Connection Usages-------------

connectorKeyword
    : CONNECT
    ;

connectionUsageKeyword
    : connectionKeyword
    ;

connectionUsage
    : occurrenceUsagePrefix
      (connectionUsageKeyword usageDeclaration? valuePart?
        (connectorKeyword connectorPart)?
       | connectorKeyword connectorPart
      ) usageBody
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

emptySourceEndMember
    : emptySourceEnd
    ;

emptySourceEnd//TODO
    : 'emptySourceEnd'?
    ;

//---------FLOW CONNECTIONS-------------

//---------Flow Connection Definitions-------------

flowConnectionKeyword//TODO
    : 'flowConnectionKeyword'
    ;

flowConnectionDefKeyword//TODO
    : 'flowConnectionDefKeyword'
    ;

flowConnectionDefinition//TODO
    : 'flowConnectionDefinition'
    ;

//---------Messages-------------

messageKeyword//TODO
    : 'messageKeyword'
    ;

message//TODO
    : 'message'
    ;

messageDeclaration//TODO
    : 'messageDeclaration'
    ;

messageEventMember//TODO
    : 'messageEventMember'
    ;

messageEvent//TODO
    : 'messageEvent'
    ;

//---------Flow Connection Usages-------------


flowConnectionUsage//TODO
    : 'flowConnectionUsage'
    ;

successionFlowConnectionKeyword//TODO
    : 'successionFlowConnectionKeyword'
    ;

successionFlowConnectionUsage//TODO
    : 'successionFlowConnectionUsage'
    ;

flowConnectionDeclaration//TODO
    : 'flowConnectionDeclaration'
    ;


//---------Flow Members-------------


itemFeatureMember//TODO
    : 'itemFeatureMember'
    ;

itemFeature//TODO
    : 'itemFeature'
    ;

payloadFeature//TODO
    : 'payloadFeature'
    ;

payloadFeatureSpecializationPart//TODO
    : 'payloadFeatureSpecializationPart'
    ;

flowEndMember//TODO
    : 'flowEndMember'
    ;

flowEnd//TODO
    : 'flowEnd'
    ;

flowEndSubsetting//TODO
    : 'flowEndSubsetting'
    ;

featureChainPrefix//TODO
    : 'featureChainPrefix'
    ;

flowFeatureMember//TODO
    : 'flowFeatureMember'
    ;

flowFeature//TODO
    : 'flowFeature'
    ;

flowRedefinition//TODO
    : 'flowRedefinition'
    ;

//---------INTERFACES-------------

//---------Interface Definitions-------------

interfaceKeyword
    : INTERFACE
    ;

interfaceDefKeyword
    : interfaceKeyword DEF
    ;

interfaceDefinition//TODO
    : 'interfaceDefinition'
    ;

interfaceBody
    : SEMI
    | LBRACE interfaceBodyItem* RBRACE
    ;

interfaceBodyItem//TODO
    : interfaceNonOccurrenceUsageMember
    | interfaceOccurrenceUsageMember
    ;

interfaceNonOccurrenceUsageMember
    : memberPrefix interfaceNonOccurrenceUsageElement
    ;

interfaceNonOccurrenceUsageElement//TODO
    : successionAsUsage
    ;

interfaceOccurrenceUsageMember
    : memberPrefix interfaceOccurrenceUsageElement
    ;

interfaceOccurrenceUsageElement
    : defaultInterfaceEnd | structureUsageElement | behaviorUsageElement
    ;

defaultInterfaceEnd//TODO
    : 'defaultInterfaceEnd'
    ;

//---------Interface Usages-------------

interfaceUsageKeyword
    : interfaceKeyword
    ;

interfaceUsage
    : occurrenceUsagePrefix interfaceUsageKeyword interfaceUsageDeclaration interfaceBody
    ;

interfaceUsageDeclaration
    : usageDeclaration? (connectorKeyword interfacePart)?
    | interfacePart
    ;

interfacePart//TODO
    : 'interfacePart'
    ;

binaryInterfacePart//TODO
    : 'binaryInterfacePart'
    ;

naryInterfacePart//TODO
    : 'naryInterfacePart'
    ;

interfaceEndMember//TODO
    : 'interfaceEndMember'
    ;

interfaceEnd//TODO
    : 'interfaceEnd'
    ;

//---------ALLOCATIONS-------------

//---------Allocation Definitions-------------

allocationKeyword
    : ALLOCATION
    ;

allocationDefKeyword
    : allocationKeyword DEF
    ;

allocationDefinition
    : occurrenceDefinitionPrefix allocationDefKeyword definition
    ;

//---------AllocationUsage Usages-------------

allocationUsageKeyword
    : allocationKeyword
    ;

allocateKeyword
    : ALLOCATE
    ;

allocationUsage
    : occurrenceUsagePrefix allocationUsageDeclaration usageBody
    ;

allocationUsageDeclaration
    : allocationUsageKeyword usageDeclaration (allocateKeyword connectorPart)?
    | allocateKeyword connectorPart
    ;

//---------ACTION-------------

//---------Action Definitions-------------

actionKeyword
    : ACTION
    ;

actionDefKeyword
    : actionKeyword DEF
    ;

actionDefinition
    : occurrenceDefinitionPrefix actionDefKeyword definitionDeclaration actionBody
    ;

actionBody
//'{' => ActionBodyItem* '}'
    : SEMI
    | LBRACE actionBodyItem* RBRACE
    ;

actionBodyItem
//ownedRelationship+=
    : Import
    | aliasMember
    | definitionMember
    | variantUsageMember
    | nonOccurrenceUsageMember
    | emptySuccessionMember? structureUsageMember
    | initialNodeMember targetSuccessionMember*
    | emptySuccessionMember? (behaviorUsageMember | actionNodeMember) targetSuccessionMember*
    | guardedSuccessionMember
    ;

//Rule in spec
/*nonBehaviorBodyItem
    : Import
    | aliasMember
    | definitionMember
    | variantUsageMember
    | nonOccurrenceUsageMember
    | emptySuccessionMember? structureUsageMember
    ;*/

//Rule in spec
/*actionBehaviorMember
    : behaviorUsageMember | actionNodeMember
    ;   */

initialNodeMember//TODO
//	MemberPrefix 'first' memberElement = [SysML::Feature|QualifiedName]
//	RelationshipBody
    : memberPrefix FIRST qualifiedName
      relationshipBody
    ;

actionNodeMember
//MemberPrefix ownedRelatedElement += ActionNode
    : memberPrefix actionNode
    ;

targetSuccessionMember
//MemberPrefix ownedRelatedElement += ActionTargetSuccession
    : memberPrefix actionTargetSuccession
    ;

guardedSuccessionMember//TODO
//ownedRelatedElement += GuardedSuccession
    : guardedSuccession
//    : memberPrefix guardedSuccession
    ;

//---------Action Usages-------------

actionUsageKeyword
    : actionKeyword
    ;

actionUsage
    : occurrenceUsagePrefix actionUsageKeyword actionUsageDeclaration actionBody
    ;

performActionUsage
    : occurrenceUsagePrefix PERFORM performActionUsageDeclaration actionBody
    ;

performActionUsageDeclaration
// ownedRelationship+=
    :
    ( ownedReferenceSubsetting featureSpecializationPart?
    | actionUsageKeyword usageDeclaration?)
      valuePart?
    ;

actionUsageDeclaration
    : usageDeclaration? valuePart?
    ;

//---------Action Nodes-------------

actionNode
    : sendNode | acceptNode | assignmentNode
    | ifNode | whileLoopNode | forLoopNode
    | controlNode
    ;

actionNodeUsageDeclaration
    : actionUsageKeyword usageDeclaration?
    ;

actionNodePrefix
    : occurrenceUsagePrefix actionNodeUsageDeclaration?
    ;

acceptNode
    : occurrenceUsagePrefix acceptNodeDeclaration actionBody
    ;

acceptNodeDeclaration
    : actionNodeUsageDeclaration ACCEPT acceptParameterPart
    ;

acceptParameterPart
//ownedRelationship+=
    : payloadParameterMember
    ( VIA nodeParameterMember
    | emptyParameterMember
    )
    ;

payloadParameterMember
//ownedRelatedElement += PayloadParameter
    : payloadFeatureSpecializationPart
    ;

payloadParameter
    : payloadFeature
    | identification? payloadFeatureSpecializationPart? triggerValuePart
    ;

triggerValuePart
//ownedRelationship += TriggerFeatureValue
    : triggerFeatureValue
    ;

triggerFeatureValue
//ownedRelatedElement += TriggerExpression
    : triggerExpression
    ;

triggerExpression//TODO
//kind= ownedRelationship+=
    : timeTriggerKind argumentMember
    | changeTriggerKind argumentExpressionMember
    ;

timeTriggerKind
//AT is '@'
    : 'at' | AFTER
    ;

changeTriggerKind
    : WHEN
    ;

argumentExpressionMember
//ownedRelatedElement += ArgumentExpression
    : argumentExpression
    ;

argumentExpression
//ownedRelationship += ArgumentExpressionValue
    : argumentExpressionValue
    ;

argumentExpressionValue//TODO
//ownedRelatedElement += OwnedExpressionReference
//No ownedExpressionReference in xtext and spec
    : 'ownedExpressionReference'
    ;

sendNode
    : occurrenceUsagePrefix sendNodeDeclaration actionBody
    ;

sendNodeDeclaration
//ownedRelationship+=
    : actionNodeUsageDeclaration? SEND nodeParameterMember
    ( VIA nodeParameterMember
    | emptyParameterMember
    )
    ( TO nodeParameterMember
    | emptyParameterMember
    )
    ;

nodeParameterMember
//ownedRelatedElement += NodeParameter
    : nodeParameter
    ;

nodeParameter
//ownedRelationship += FeatureBinding
    : featureBinding
    ;

featureBinding
//ownedRelatedElement += OwnedExpression
    : ownedExpression
    ;

assignmentNode
    : occurrenceUsagePrefix assignmentNodeDeclaration actionBody
    ;

assignmentNodeDeclaration
// ownedRelationship+=
    : actionNodeUsageDeclaration? 'assign'
      assignmentTargetMember
      featureChainMember DEFINE
      nodeParameterMember
    ;

//Not in xtext
featureChainMember
//memberElement = [QualifiedName] | OwnedFeatureChainMember
    : qualifiedName | ownedFeatureChainMember
    ;

//Not in xtext
ownedFeatureChainMember
//ownedRelatedElement += OwnedFeatureChain
    : ownedFeatureChain
    ;

assignmentTargetMember
//ownedRelatedElement += TargetParameter
    : targetParameter
    ;

targetParameter//TODO
/*	( => ownedRelationship += TargetBinding '.' )?
	ownedRelationship += TargetFeatureMember*/
    : (targetBinding DOT)?
      targetFeatureMember
    ;

targetFeatureMember
//ownedRelatedElement += TargetFeature
    : targetFeature
    ;

targetFeature
//ownedRelationship += TargetAccessedFeatureMember
    : targetAccessedFeatureMember
    ;

targetAccessedFeatureMember
//ownedRelatedElement += EmptyUsage
    : emptyUsage
    ;

targetBinding
//ownedRelatedElement += TargetExpression
    : targetExpression
    ;

targetExpression//TODO
//No NonFeatureChainPrimaryExpression in spec
//SysML::FeatureChainExpression.operand +=
//operator =, operand =, ownedRelationship +=
    : 'baseExpression'
    ( ( DOT featureChainMember )?
      ( LBRACKET 'sequenceExpression' RBRACKET
      | '->'
        'referenceTyping'
        ( 'expressionBodyMember'
        | 'functionReferenceMember'
        | 'argumentList'
        )
      | DOT 'expressionBodyMember'
      | '.?' 'expressionBodyMember'
      )
    )*
    ;

expressionParameterMember
//ownedRelatedElement += OwnedExpression
    : ownedExpression
    ;

ifNode//TODO
    : 'ifNode'
    ;

actionBodyParameterMember//TODO
    : 'actionBodyParameterMember'
    ;

actionBodyParameter//TODO
    : 'actionBodyParameter'
    ;

ifNodeParameterMember//TODO
    : 'ifNodeParameterMember'
    ;

whileLoopNode//TODO
    : 'whileLoopNode'
    ;

forLoopNode//TODO
    : 'forLoopNode'
    ;

forVariableDeclarationMember//TODO
    : 'forVariableDeclarationMember'
    ;

forVariableDeclaration//TODO
    : 'forVariableDeclaration'
    ;

controlNode//TODO
    : 'controlNode'
    ;

controlNodePrefix//TODO
    : 'controlNodePrefix'
    ;

mergeNode//TODO
    : 'mergeNode'
    ;

decisionNode//TODO
    : 'decisionNode'
    ;

joinNode//TODO
    : 'joinNode'
    ;

forkNode//TODO
    : 'forkNode'
    ;

actionNodeBody//TODO
    : 'actionNodeBody'
    ;

emptyParameterMember//TODO
    : 'emptyParameterMember'
    ;

emptyUsage//TODO
//{SysML::ReferenceUsage}
    : 'emptyUsage'
    ;

//---------Action Successions-------------

actionTargetSuccession//TODO
    : 'actionTargetSuccession'
    ;

targetSuccession//TODO
    : 'targetSuccession'
    ;

guardedTargetSuccession//TODO
    : 'guardedTargetSuccession'
    ;

defaultTargetSuccession//TODO
    : 'defaultTargetSuccession'
    ;

guardedSuccession//TODO
    : 'guardedSuccession'
    ;

//---------STATES-------------

//---------State Definitions-------------

stateKeyword
    : STATE
    ;

stateDefKeyword
    : stateKeyword DEF
    ;

stateDefinition
    : occurrenceDefinitionPrefix stateDefKeyword definitionDeclaration stateDefBody
    ;

stateDefBody
// ';' | ( isParallel ?= 'parallel' )? '{' StateBodyPart '}'
    : SEMI | PARALLEL? LBRACE stateBodyPart RBRACE
    ;

stateBodyPart//TODO
// => StateBodyItem*
    : stateBodyItem*
    ;

stateBodyItem
// ownedRelationship +=
    : Import
    | aliasMember
    | definitionMember
    | variantUsageMember
    | nonOccurrenceUsageMember
    | emptySuccessionMember?
      structureUsageMember
    | emptySuccessionMember?
      behaviorUsageMember
      targetTransitionUsageMember*
    | transitionUsageMember
    | entryActionMember
      entryTransitionMember*
    | doActionMember
    | exitActionMember
    ;

entryActionMember
// MemberPrefix kind = EntryActionKind ownedRelatedElement += StateActionUsage
    : memberPrefix entryActionKind stateActionUsage
    ;

entryActionKind
    : ENTRY
    ;

doActionMember
// MemberPrefix kind = DoActionKind ownedRelatedElement += StateActionUsage
    : memberPrefix doActionKind stateActionUsage
    ;

doActionKind
    : DO
    ;

exitActionMember
// MemberPrefix kind = ExitActionKind ownedRelatedElement += StateActionUsage
    : memberPrefix exitActionKind stateActionUsage
    ;

exitActionKind
    : EXIT
    ;

entryTransitionMember
/*	MemberPrefix
	( ownedRelatedElement += GuardedTargetSuccession
	| 'then' ownedRelatedElement += TransitionSuccession
	) ';'*/
    : memberPrefix
      (guardedTargetSuccession | THEN transitionSuccession)
      SEMI
    ;

stateActionUsage
    : emptyActionUsage SEMI
    | performActionUsage actionBody
    ;

emptyActionUsage//TODO
//{SysML::ActionUsage}
    : 'emptyActionUsgae'?
    ;

performedActionUsage
/*	  {SysML::PerformActionUsage} PerformActionUsageDeclaration
	| {SysML::AcceptActionUsage} AcceptNodeDeclaration
	| {SysML::SendActionUsage} SendNodeDeclaration
	| {SysML::AssignmentActionUsage} AssignmentNodeDeclaration*/
    : performActionUsageDeclaration
    | acceptNodeDeclaration
    | sendNodeDeclaration
    | assignmentNodeDeclaration
    ;

transitionUsageMember
// MemberPrefix ownedRelatedElement += TransitionUsage
    : memberPrefix transitionUsage
    ;

targetTransitionUsageMember
// MemberPrefix ownedRelatedElement += TargetTransitionUsage
    : memberPrefix targetTransitionUsage
    ;

//---------State Usages-------------

stateUsageKeyword
    : stateKeyword
    ;

stateUsage
    : occurrenceUsagePrefix stateUsageKeyword actionUsageDeclaration stateUsageBody
    ;

stateUsageBody
//';' | ( isParallel ?= 'parallel' )? '{' StateBodyPart '}'
    : SEMI
    | PARALLEL? LBRACE stateBodyPart RBRACE
    ;

exhibitStateUsage
/*    OccurrenceUsagePrefix 'exhibit'
    ( ownedRelationship += OwnedReferenceSubsetting FeatureSpecializationPart?
    | StateUsageKeyword UsageDeclaration?
    )
    ValuePart? StateUsageBody*/
    : occurrenceUsagePrefix EXHIBIT
    ( ownedReferenceSubsetting featureSpecializationPart?
    | stateUsageKeyword usageDeclaration?
    )
      valuePart? stateUsageBody
    ;

//---------Transition Usages-------------

transitionUsageKeyword
    : TRANSITION
    ;

transitionUsage
// ownedRelationship +=
    : transitionUsageKeyword (usageDeclaration? FIRST)?
//      featureChainMember
      transitionSourceMember
      emptyParameterMember
      (emptyParameterMember triggerActionMember)?
      guardExpressionMember?
      effectBehaviorMember?
      THEN transitionSuccessionMember
      actionBody
    ;

targetTransitionUsage//TODO
// ownedRelationship +=
    : emptyParameterMember
    (
      transitionUsageKeyword
      (emptyParameterMember triggerActionMember)?
      guardExpressionMember?
      effectBehaviorMember?
      |
      emptyParameterMember triggerActionMember
      guardExpressionMember?
      effectBehaviorMember?
      |
      guardExpressionMember effectBehaviorMember?
    )?
      THEN transitionSuccessionMember
      actionBody
    ;

transitionSourceMember//TODO
// Rule from xtext
/*TransitionSourceMember returns SysML::Membership :
	  memberElement = [SysML::Feature|QualifiedName]
	| {SysML::OwningMembership} ownedRelatedElement += OwnedFeatureChain
;*/

// Rule from spec
/*FeatureChainMember : Membership =
memberElement = [QualifiedName]
| OwnedFeatureChainMember*/
    : qualifiedName | ownedFeatureChain
    ;

triggerActionMember//TODO
//'accept' { kind = 'trigger' } ownedRelatedElement += TriggerAction
    : ACCEPT triggerAction
    ;

/*triggerFeatureKind
    :
	trigger = ACCEPT
    ;*/

triggerAction
    : acceptParameterPart
    ;

guardExpressionMember//TODO
//'if' { kind = 'guard' } ownedRelatedElement += OwnedExpression
    : IF ownedExpression
    ;

effectBehaviorMember//TODO
//'do' { kind = 'effect' } ownedRelatedElement += EffectBehaviorUsage
    : DO effectBehaviorUsage
    ;

effectBehaviorUsage
//Different rule
    : emptyActionUsage | performedActionUsage (LBRACE actionBodyItem* RBRACE)?
    ;

transitionSuccessionMember
    : transitionSuccession
    ;

transitionSuccession
    : emptySourceEndMember connectorEndMember
    ;

//---------CALCULATIONS-------------

//---------Calculation Definitions-------------

calculationKeyword//TODO
    : CALC
    ;

calculationDefKeyword//TODO
    : calculationKeyword DEF
    ;

calculationDefinition//TODO
    : occurrenceDefinitionPrefix calculationDefKeyword definitionDeclaration
      	calculationBody
    ;

calculationBody//TODO
    : SEMI | LBRACE calculationBodyPart RBRACE
    ;

calculationBodyPart//TODO
    : calculationBodyItem* (resultExpressionMember)?
    ;

calculationBodyItem//TODO
    : actionBodyItem |  ownedRelationship = returnParameterMember
    ;

returnParameterMember//TODO
    : memberPrefix RETURN
      	ownedRelatedElement = usageElement
    ;

resultExpressionMember//TODO
    : memberPrefix ownedRelatedElement = ownedExpression
    ;

//---------Calculation Usages-------------

calculationUsageKeyword//TODO
    : calculationKeyword
    ;

calculationUsage//TODO
    : occurrenceUsagePrefix calculationUsageKeyword actionUsageDeclaration calculationBody
    ;

//---------CONSTRAINTS-------------

//---------Constraint Definitions-------------

constraintKeyword//TODO
    : CONSTRAINT
    ;

constraintDefKeyword//TODO
    : constraintKeyword DEF
    ;

constraintDefinition//TODO
    : occurrenceDefinitionPrefix concernDefKeyword definitionDeclaration calculationBody
    ;

//---------Constraint Usages-------------

constraintUsageKeyword//TODO
    : constraintKeyword
    ;

constraintUsage//TODO
    : occurrenceUsagePrefix constraintUsageKeyword constraintUsageDeclaration calculationBody
    ;

assertConstraintUsage//TODO
    : occurrenceUsagePrefix ASSERT ( isNegated = NOT )?
    ( ownedRelationship = ownedReferenceSubsetting featureSpecializationPart?
    | constraintUsageKeyword constraintUsageDeclaration
    )
    calculationBody
    ;

constraintUsageDeclaration//TODO
    : usageDeclaration? valuePart?
    ;

//---------REQUIREMENTS-------------

//---------Requirement Definitions-------------

requirementKeyword
    : REQUIREMENT
    ;

requirementDefKeyword
    : requirementKeyword DEF
    ;

requirementDefinition
    : occurrenceDefinitionPrefix requirementDefKeyword definitionDeclaration requirementBody
    ;

requirementBody//TODO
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
    : memberPrefix? (ASSUME | REQUIRE) requirementConstraintUsage
    ;

requirementConstraintUsage
    : ownedReferenceSubsetting featureSpecializationPart? requirementBody
    | (usageExtensionKeyword* constraintUsageKeyword | usageExtensionKeyword+)
      constraintUsageDeclaration calculationBody
    ;

framedConcernMember
    : memberPrefix? FRAME framedConcernUsage
    ;

framedConcernUsage
    : ownedReferenceSubsetting featureSpecializationPart? calculationBody
    | (usageExtensionKeyword* concernUsageKeyword | usageExtensionKeyword+)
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

//---------Requirement Usages-------------

requirementUsageKeyword
    : requirementKeyword
    ;

requirementUsage
    : occurrenceUsagePrefix requirementUsageKeyword
    constraintUsageDeclaration requirementBody
    ;

satisfyRequirementUsage
    : occurrenceUsagePrefix ASSERT NOT SATISFY
    (ownedReferenceSubsetting featureSpecializationPart?
    | requirementUsageKeyword usageDeclaration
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

//---------CONCERNS-------------

//---------Concern Definitions-------------

concernKeyword//TODO
    : 'concernKeyword'
    ;

concernDefKeyword//TODO
    : 'concernDefKeyword'
    ;

concernDefinition//TODO
    : 'concernDefinition'
    ;

concernUsageKeyword
    : CONCERN
    ;

concernUsage//TODO
    : 'concernUsage'
    ;

//---------CASES-------------

//---------Case Definitions-------------

caseKeyword//TODO
    : 'caseKeyword'
    ;

caseDefKeyword//TODO
    : 'caseDefKeyword'
    ;

caseDefinition//TODO
    : 'caseDefinition'
    ;

caseBody//TODO
    : 'caseBody'
    ;

caseBodyItem//TODO
    : 'caseBodyItem'
    ;

objectiveMember//TODO
    : 'objectiveMember'
    ;

objectiveRequirementUsage//TODO
    : 'objectiveRequirementUsage'
    ;

//---------Case Usages-------------

caseUsageKeyword//TODO
    : 'caseUsageKeyword'
    ;

caseUsage//TODO
    : 'caseUsage'
    ;

//---------ANALYSIS CASES-------------

analysisCaseKeyword//TODO
    : 'analysisCaseKeyword'
    ;

analysisCaseDefKeyword//TODO
    : 'analysisCaseDefKeyword'
    ;

analysisCaseUsageKeyword//TODO
    : 'analysisCaseUsageKeyword'
    ;

analysisCaseDefinition//TODO
    : 'analysisCaseDefinition'
    ;

analysisCaseUsage//TODO
    : 'analysisCaseUsage'
    ;

//---------VERIFICATION CASES-------------

verificationCaseKeyword//TODO
    : 'verificationCaseKeyword'
    ;

verificationCaseDefKeyword//TODO
    : 'verificationCaseDefKeyword'
    ;

verificationCaseUsageKeyword//TODO
    : 'verificationCaseUsageKeyword'
    ;

verificationCaseDefinition//TODO
    : 'verificationCaseDefinition'
    ;

verificationCaseUsage//TODO
    : 'verificationCaseUsage'
    ;

requirementVerificationMember//TODO
    : 'requirementVerificationMember'
    ;

requirementVerificationUsage//TODO
    : 'requirementVerificationUsage'
    ;

//---------USE CASES-------------

useCaseKeyword//TODO
    : 'useCaseKeyword'
    ;

useCaseDefKeyword//TODO
    : 'useCaseDefKeyword'
    ;

useCaseUsageKeyword//TODO
    : 'useCaseUsageKeyword'
    ;

useCaseDefinition//TODO
    : 'useCaseDefinition'
    ;

useCaseUsage//TODO
    : 'useCaseUsage'
    ;

includeUseCaseUsage//TODO
    : 'includeUseCaseUsage'
    ;

//---------VIEWS-------------

//---------View Definitions-------------

viewKeyword
    : VIEW
    ;

viewDefKeyword
    : viewKeyword DEF
    ;

viewDefinition
    : occurrenceDefinitionPrefix viewDefKeyword definitionDeclaration viewDefinitionBody
    ;

viewDefinitionBody
    :   SEMI
      | LBRACE viewDefinitionBodyItem* RBRACE
    ;

viewDefinitionBodyItem
    :  definitionBodyItem
      	| elementFilterMember
      	| viewRenderingMember
    ;

viewRenderingMember
    : memberPrefix RENDER
      	ownedRelatedElement = viewRenderingUsage
    ;

viewRenderingUsage//TODO
    :   ownedRelationship = ownedReferenceSubsetting featureSpecialization * usageBody
      	| ( usageExtensionKeyword* RENDERING | usageExtensionKeyword+ ) usage
    ;

//---------View Usages-------------

viewUsageKeyword
    : viewKeyword
    ;

viewUsage
    : occurrenceUsagePrefix viewUsageKeyword usageDeclaration? valuePart? viewBody
    ;

viewBody
    : SEMI | LBRACE viewBodyItem* RBRACE
    ;

viewBodyItem//TODO
    : definitionBodyItem | elementFilterMember | expose | viewRenderingMember
    ;

exposePrefix//TODO
    : ( visibility = visibilityIndicator )? EXPOSE
    ;

expose//TODO
    : ( membershipExpose | namespaceExpose )
      	relationshipBody
    ;

membershipExpose//TODO
    : exposePrefix importedMembership
    ;

namespaceExpose//TODO
    : exposePrefix (importedNamespace | ownewRelatedElement = filterPackage )
    ;

//---------VIEWPOINTS-------------

viewpointKeyword//TODO
    : VIEWPOINT
    ;

viewpointDefKeyword//TODO
    : viewpointKeyword DEF
    ;

viewpointUsageKeyword//TODO
    : viewpointKeyword
    ;

viewpointDefinition//TODO
    : occurrenceDefinitionPrefix viewpointDefKeyword definitionDeclaration requirementBody
    ;

viewpointUsage//TODO
    : occurrenceUsagePrefix viewpointUsageKeyword constraintUsageDeclaration requirementBody
    ;

//---------RENDERINGS-------------

renderingKeyword//TODO
    : RENDERING
    ;

renderingDefKeyword//TODO
    : renderingKeyword DEF
    ;

renderingDefinition//TODO
    : occurrenceDefinitionPrefix renderingDefKeyword definition
    ;

renderingUsageKeyword//TODO
    : renderingKeyword
    ;

renderingUsage//TODO
    : occurrenceUsagePrefix renderingUsageKeyword usage
    ;

//---------EXPRESSIONS-------------

expressionBody//TODO
    : calculationBody
    ;

//-----------Kerml Expressions------------
ownedExpression//TODO
    : 'ownedExpression'?
    ;

ownedFeatureTyping
    : type = qualifiedName
	| ownedRelatedElement = ownedFeatureChain
    ;

ownedFeatureChain
    : featureChain
    ;

featureChain
    : ownedRelationship = ownedFeatureChaining
	( DOT ownedRelationship = ownedFeatureChaining )+
    ;

ownedFeatureChaining
    : chainingFeature = qualifiedName
    ;

argumentMember
//ownedMemberParameter = Argument
    : argument
    ;

argument
//ownedRelationship += ArgumentValue
    : argumentValue
    ;

argumentValue
//value = OwnedExpression
    : ownedExpression
    ;