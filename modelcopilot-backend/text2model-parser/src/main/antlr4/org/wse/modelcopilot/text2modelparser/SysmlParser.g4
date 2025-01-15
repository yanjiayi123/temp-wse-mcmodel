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
//ownedRelationship
    : SEMI | LBRACE(ownedAnnotation+ )* RBRACE
    ;

qualifiedName
    : qualification? name
    ;

qualification
    : ( name '::' )+
    ;

//------DEPENDENCIES---------

dependency
    : (ownedRelationship = prefixMetadataAnnotation)* DEPENDENCY dependencyDeclaration relationshipBody
    ;

dependencyDeclaration
    : (identification? FROM)? client += qualifiedName (COMMA client += qualifiedName)* TO supplier += qualifiedName (COMMA supplier += qualifiedName)*
    ;

//------ANNOTATIONS---------

annotation
//annotatedElement =
    : qualifiedName // discussion
    ;

ownedAnnotation
//ownedRelatedElement =
    : annotatingElement
    ;

annotatingMember
//ownedRelatedElement =
    : annotatingElement
    ;

annotatingElement
    : comment|documentation|textualRepresentation|metadataUsage
    ;


//------Comments-----------
comment
//ownedRelationship
    : ( COMMENT identification?
      	  (ABOUT ownedRelationship += annotation+
      	     ( COMMA ownedRelationship += annotation+ )* )?
      	)?
      	( LOCALE locale = STRING_VALUE )?
      	body = REGULAR_COMMENT
    ;

documentation
    : DOC identification?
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

metadataDefKeyword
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
//ownedRelationship
    : usageExtensionKeyword*
      	metadataUsageKeyword metadataUsageDeclaration
      	( ABOUT ownedRelationship += annotation
      		( COMMA ownedRelationship += annotation )*
      	)?
      	metadataBody
    ;

metadataUsageDeclaration
//ownedRelationship
    : ( identification? definedByKeyword )? metadataTyping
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
//ownedRelationship +=  ownedRedefinition
    : REF? ( REFERENCE | REDEFINES )? ownedRedefinition
      	featureSpecializationPart? valuePart?
      	metadataBody
      ;

metadataBodyUsageMember
//ownedRelatedElement
    : metadataBodyUsage
    ;

prefixMetadataMember
//ownedRelatedElement += prefixMetadataUsage
    : '#' prefixMetadataUsage
    ;

prefixMetadataUsage
//ownedRelatedElement
    : metadataTyping
    ;

prefixMetadataAnnotation
//ownedRelatedElement
    : '#' prefixMetadataUsage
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
//ownedRelatedElement
    : memberPrefix FILTER ownedExpression SEMI
    ;

aliasMember//TODO
    : memberPrefix
      	ALIAS ( LT memberShortName = name GT )? ( memberName = name )?
      	FOR memberElement = qualifiedName //SysML::Element
      	relationshipBody
    ;

// import部分spec和xtext不同
// spec可能有错误，这里用xtext版本

importPrefix // not in spec
    : (visibility = visibilityIndicator)? IMPORT ( isImportAll = ALL )?
    ;

importRule
// name "import" as "importRule" to avoid conflict
// different from spec
    : (membershipImport | namespaceImport) relationshipBody
    ;

membershipImport // different from spec
    : importPrefix importedMembership
    ;

importedMembership // not in spec
    : qualifiedName ( DOUBLE_COLON isRecursive = DOUBLE_STAR )?
    ;

namespaceImport // different from spec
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
//ownedRelatedElement
    : LBRACKET ownedExpression RBRACKET
    ;

//------package elements-----------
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
    : specializesKeyword ownedRelationship += ownedSubclassification
    ( ',' ownedRelationship += ownedSubclassification )*
    ;

specializesKeyword
    : SPECIALIZES | SPECIALIZATION
    ;

ownedSubclassification
//superclassifier =
    : qualifiedName
    ;

//----------FEATURES-------------

//------------Features-------------

featureDeclaration
    : identification featureSpecializationPart?
    | featureSpecializationPart
    ;

featureSpecializationPart
    : leftFeature += featureSpecialization+ multiplicityPart? rightFeature += featureSpecialization*
    | multiplicityPart featureSpecialization*
    ;

multiplicityPart
//ownedRelationship
    :  ownedMultiplicity
    | ( ownedMultiplicity) ?
      ( isOrdered = ORDERED isNonunique = NONUNIQUE?
      | isNonunique = NONUNIQUE isOrdered = ORDERED?
      )
    ;

featureSpecialization
    : typings | subsettings | references | redefinitions
    ;

typings
//ownedRelationship
    : typedBy (COMMA featureTyping)*
    ;

typedBy
//ownedRelationship
    : definedByKeyword featureTyping
    ;

definedByKeyword
    : DEFINED_BY | DEFINED BY
    ;

subsettings
//ownedRelationship
    : subsets (COMMA ownedSubsetting)*
    ;

subsets
//ownedRelationship
    : subsetsKeyword ownedSubsetting
    ;

subsetsKeyword
    : SPECIALIZATION | SUBSETS
    ;

references
//ownedRelationship
    : referencesKeyword ownedReferenceSubsetting
    ;

referencesKeyword
    : REFERENCE | REFERENCES
    ;

redefinitions
//ownedRelationship
    : redefines (COMMA ownedRedefinition)*
    ;

redefines
//ownedRelationship
    : redefinesKeyword ownedRedefinition
    ;

redefinesKeyword
    : REDEFINE | REDEFINES
    ;

//---------Feature Typing  Subsetting and Redefinition-----------

featureTyping
    : ownedFeatureTyping | conjugatedPortTyping
    ;

ownedSubsetting
//ownedRelatedElement
    : qualifiedName
    | ownedFeatureChain
    ;

ownedReferenceSubsetting
//ownedRelatedElement
    :  qualifiedName
    |  ownedFeatureChain
    ;

ownedRedefinition
//ownedRelatedElement
    : qualifiedName
    | ownedFeatureChain
    ;

//---------Multiplicity-----------

ownedMultiplicity
//ownedRelatedElement
    : multiplicityRange
    ;

multiplicityRange
//ownedRelationship
    : LBRACKET
        (ownedRelationship += multiplicityExpressionMember DOTDOT)?
        ownedRelationship += multiplicityExpressionMember
      RBRACKET
    ;

multiplicityExpressionMember
    : literalExpression | featureReferenceExpression
    ;

//-----------DEFINITION AND USAGE-----------

//-----------Definitions-----------

basicDefinitionPrefix
    : isAbstract = ABSTRACT | isVariation = VARIATION
    ;

definitionExtensionKeyword
//ownedRelationship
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
    | emptySuccessionMember? occurrenceUsageMember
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
//ownedRelatedElement
    : memberPrefix nonOccurrenceUsageElement
    ;

occurrenceUsageMember
//ownedRelatedElement
    : memberPrefix occurrenceUsageElement
    ;

structureUsageMember
//ownedRelatedElement
    : memberPrefix structureUsageElement
    ;

behaviorUsageMember
//ownedRelatedElement
    : memberPrefix behaviorUsageElement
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

usageExtensionKeyword
//ownedRelationship += PrefixMetadataMember
    : prefixMetadataMember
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
    : (ASSIGN | DEFINE | DEFAULT (ASSIGN | DEFINE)?) ownedExpression
    ;

//---------Reference Usages----------

referenceKeyword
    : REF
    ;

referenceUsageKeyword
    : referenceKeyword
    ;

defaultReferenceUsage
//RefPrefix UsageDeclaration ValuePart? UsageBody
    : refPrefix usage
    ;

referenceUsage
    : refPrefix referenceUsageKeyword usage
    ;

variantReference
//ownedRelationship
    : ownedReferenceSubsetting featureSpecialization* usageBody
    ;

//---------Body Elements-----------

//------------Body Elements-----------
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
    | flowConnectionUsage
    | successionFlowConnectionUsage
    | behaviorUsageElement
    ;


//---------EXTENSION-----------

extendedDefinition
//spec没有
    : basicDefinitionPrefix? definitionExtensionKeyword+ DEF definition
    ;

extendedUsage
//spec没有
    : basicUsagePrefix usageExtensionKeyword+ usage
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
    : definitionExtensionKeyword* enumerationDefKeyword definitionDeclaration enumerationBody
    ;

enumerationBody
// ( ownedRelationship += AnnotatingMember | ownedRelationship += EnumerationUsageMember )*
    : SEMI
    | LBRACE
      ( annotatingMember | enumerationUsageMember )*
      RBRACE
    ;

enumerationUsageMember
//ownedRelatedElement += EnumeratedValue
    : usageExtensionKeyword* memberPrefix enumeratedValue
    ;

enumeratedValue
//UsageExtensionKeyword* EnumerationUsageKeyword? Usage
    : usageExtensionKeyword* enumerationUsageKeyword? usage
    ;

enumerationUsage//bug
    : usagePrefix enumerationUsageKeyword usage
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
      (isIndividual = INDIVIDUAL ownedRelationship = lifeClassMembership)?
      definitionExtensionKeyword*
    ;

occurrenceDefinition
    : occurrenceDefinitionPrefix occurrenceDefKeyword definition
    ;

individualDefinition
    : basicDefinitionPrefix? isIndividual = INDIVIDUAL
      definitionExtensionKeyword* DEF definition
    ;

lifeClassMembership
    : lifeClass
    ;

lifeClass
//{SysML::LifeClass}
    :
    ;

//------------Occurrence Usages-------------

occurrenceUsageKeyword
    : occurrenceKeyword
    ;

occurrenceUsagePrefix
    : basicUsagePrefix (isIndividual = INDIVIDUAL)? (kind = portionKind)? usageExtensionKeyword*
    ;

occurrenceUsage
    : occurrenceUsagePrefix occurrenceUsageKeyword usage
    ;

individualUsage
    : basicUsagePrefix INDIVIDUAL usageExtensionKeyword* usage
    ;

portionUsage
    : basicUsagePrefix (isIndividual = INDIVIDUAL)? kind = portionKind usageExtensionKeyword* usage
    ;

portionKind
//snapshot=, timeslice=
    : SNAPSHOT | TIMESLICE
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

multiplicitySourceEnd
//{SysML::ReferenceUsage} ( ownedRelationship += OwnedMultiplicity )?
    : ownedMultiplicity?
    ;

emptyTargetEndMember
    : emptyTargetEnd
    ;

emptyTargetEnd
//{SysML::ReferenceUsage}
    :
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
    : definitionPrefix portDefKeyword definition conjugatedPortDefinitionMember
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
    : usagePrefix (successionKeyword usageDeclaration?)?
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

emptySourceEnd
//{SysML::ReferenceUsage}
    :
    ;

//---------FLOW CONNECTIONS-------------

//---------Flow Connection Definitions-------------

flowConnectionKeyword
    : FLOW
    ;

flowConnectionDefKeyword
    : flowConnectionKeyword DEF
    ;

flowConnectionDefinition
    : occurrenceDefinitionPrefix flowConnectionDefKeyword definition
    ;

//---------Messages-------------

messageKeyword
    : MESSAGE
    ;

message
    : occurrenceUsagePrefix messageKeyword messageDeclaration definitionBody
    ;

messageDeclaration
// ownedRelationship+=
    : usageDeclaration? valuePart?
      ( OF itemFeatureMember )?
      ( FROM messageEventMember
        TO messageEventMember )?
    | messageEventMember TO
      messageEventMember
    ;

messageEventMember
//ownedRelatedElement+=
    : messageEvent
    ;

messageEvent
//ownedRelationship+=
    : ownedReferenceSubsetting
    ;

//---------Flow Connection Usages-------------


flowConnectionUsage
    : occurrenceUsagePrefix flowConnectionKeyword
      flowConnectionDeclaration definitionBody
    ;

successionFlowConnectionKeyword
    : successionKeyword flowConnectionKeyword
    ;

successionFlowConnectionUsage
    : occurrenceUsagePrefix successionFlowConnectionKeyword
      flowConnectionDeclaration definitionBody
    ;

flowConnectionDeclaration
// ownedRelationship+=
    : usageDeclaration? valuePart?
      ( OF itemFeatureMember )?
      ( FROM flowEndMember
        TO flowEndMember )?
    | flowEndMember TO
      flowEndMember
    ;


//---------Flow Members-------------

// not in spec, spec's rule is FlowPayloadFeatureMember
itemFeatureMember
//ownedRelatedElement+=
    : itemFeature
    ;

// not in spec, spec's rule is FlowpayloadFeature
itemFeature
    : payloadFeature
    ;

// different in spec and xtext
payloadFeature//TODO
// ownedRelationship+=
    : identification? payloadFeatureSpecializationPart valuePart?
    | identification? valuePart
    | ownedFeatureTyping ownedMultiplicity?
    | ownedMultiplicity ownedFeatureTyping
    ;

payloadFeatureSpecializationPart//TODO
// 	  ( -> FeatureSpecialization )+ MultiplicityPart? FeatureSpecialization*
//	| MultiplicityPart FeatureSpecialization+
    : featureSpecialization+ multiplicityPart? featureSpecialization*
    | multiplicityPart featureSpecialization+
    ;

flowEndMember
// ownedRelatedElement+=
    : flowEnd
    ;

flowEnd
// ownedRelationship+=
    : flowEndSubsetting? flowFeatureMember
    ;

// different in spec and xtext
flowEndSubsetting//TODO
// referencedFeature=, ownedRelatedElement+=
    : qualifiedName DOT
    | featureChainPrefix
    ;

featureChainPrefix
// ownedRelationship+=
    : ( ownedFeatureChaining DOT )+ ownedFeatureChaining DOT
    ;

flowFeatureMember
// ownedRelatedElement+=
    : flowFeature
    ;

flowFeature
// ownedRelationship+=
    : flowRedefinition
    ;

flowRedefinition
// redefinedFeature=
    : qualifiedName
    ;

//---------INTERFACES-------------

//---------Interface Definitions-------------

interfaceKeyword
    : INTERFACE
    ;

interfaceDefKeyword
    : interfaceKeyword DEF
    ;

interfaceDefinition
    : occurrenceDefinitionPrefix interfaceDefKeyword definitionDeclaration interfaceBody
    ;

interfaceBody
    : SEMI
    | LBRACE interfaceBodyItem* RBRACE
    ;

interfaceBodyItem//TODO
// ownedRelationship += DefinitionMember
// | ownedRelationship += VariantUsageMember
// | ownedRelationship += InterfaceNonOccurrenceUsageMember
// | ( ownedRelationship += SourceSuccessionMember )?
// ownedRelationship += InterfaceOccurrenceUsageMember
// | ownedRelationship += AliasMember
// | ownedRelationship += Import
    : definitionMember
    | variantUsageMember
    | interfaceNonOccurrenceUsageMember
    | emptySuccessionMember? interfaceOccurrenceUsageMember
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
    : featureDirection?
    (ABSTRACT | VARIATION)?
    END usage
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
    : binaryInterfacePart | naryInterfacePart
    ;

binaryInterfacePart
//ownedRelationship += InterfaceEndMember 'to'
//	ownedRelationship += InterfaceEndMember
    : interfaceEndMember TO interfaceEndMember
    ;

naryInterfacePart
//ownedRelationship += InterfaceEndMember ','
// ownedRelationship += InterfaceEndMember
// ( ',' ownedRelationship += InterfaceEndMember )*
    : LPARENT interfaceEndMember COMMA interfaceEndMember ( COMMA interfaceEndMember )* RPARENT
    ;

interfaceEndMember
//ownedRelatedElement += InterfaceEnd
    : interfaceEnd
    ;

interfaceEnd
//( declaredName = Name ReferencesKeyword )?
//	ownedRelationship += OwnedReferenceSubsetting
//	( ownedRelationship += OwnedMultiplicity )?
    : (name referencesKeyword)?
    ownedReferenceSubsetting ownedMultiplicity?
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
    : importRule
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
// different in spec and xtext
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
    : actionNodeUsageDeclaration? ACCEPT acceptParameterPart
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
    : payloadParameter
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

triggerExpression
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

argumentExpressionValue
//ownedRelatedElement += OwnedExpressionReference
    : ownedExpressionReference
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
// different in spec and xtext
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

targetExpression
//No NonFeatureChainPrimaryExpression in spec
//SysML::FeatureChainExpression.operand +=
//operator =, operand =, ownedRelationship +=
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

expressionParameterMember
//ownedRelatedElement += OwnedExpression
    : ownedExpression
    ;

ifNode
//ownedRelationship+=
    : actionNodePrefix
      IF expressionParameterMember
      actionBodyParameterMember
      ( ELSE ( actionBodyParameterMember | ifNodeParameterMember ) )?
    ;

actionBodyParameterMember
//ownedRelatedElement+=
    : actionBodyParameter
    ;

actionBodyParameter
    : ( actionUsageKeyword usageDeclaration? )?
      LBRACE actionBodyItem* RBRACE
    ;

ifNodeParameterMember
//ownedRelatedElement+=
    : ifNode
    ;

whileLoopNode
//ownedRelationship+=
    : actionNodePrefix
    ( WHILE expressionParameterMember
    | LOOP emptyParameterMember
    )
      actionBodyParameterMember
    ( UNTIL expressionParameterMember SEMI )?
    ;

forLoopNode
//ownedRelationship+=
    : actionNodePrefix
      FOR forVariableDeclarationMember
      IN nodeParameterMember
      actionBodyParameterMember
    ;

forVariableDeclarationMember
//ownedRelatedElement+=
    : forVariableDeclaration
    ;

forVariableDeclaration
    : usageDeclaration
    ;

controlNode
    : mergeNode | decisionNode | joinNode | forkNode
    ;

controlNodePrefix
//isIndividual ?=
//portionKind =
    : refPrefix
      INDIVIDUAL?
      portionKind?
      usageExtensionKeyword*
    ;

mergeNode//TODO
// different in spec and xtext
    : controlNodePrefix MERGE usageDeclaration?
      actionNodeBody
    ;

decisionNode//TODO
// different in spec and xtext
    : controlNodePrefix DECIDE usageDeclaration?
      actionNodeBody
    ;

joinNode//TODO
// different in spec and xtext
    : controlNodePrefix JOIN usageDeclaration?
      actionNodeBody
    ;

forkNode//TODO
// different in spec and xtext
    : controlNodePrefix FORK usageDeclaration?
      actionNodeBody
    ;

actionNodeBody
//ownedRelationship+=
    : SEMI | LBRACE annotatingMember* RBRACE
    ;

emptyParameterMember
//ownedRelatedElement+=
    : emptyUsage
    ;

emptyUsage//TODO
//{SysML::ReferenceUsage}
    : 'emptyUsage'?
    ;

//---------Action Successions-------------

actionTargetSuccession
    : ( targetSuccession | guardedTargetSuccession | defaultTargetSuccession )
      usageBody
    ;

targetSuccession//TODO
//ownedRelationship+=
    : THEN multiplicitySourceEndMember
      connectorEndMember
    ;

guardedTargetSuccession
    : emptyParameterMember
      guardExpressionMember
      THEN transitionSuccessionMember
    ;

defaultTargetSuccession
//ownedRelationship+=
    : emptyParameterMember
      ELSE transitionSuccessionMember
    ;

guardedSuccession
//ownedRelationship+=
    : ( successionKeyword usageDeclaration )? FIRST
      transitionSourceMember emptyParameterMember guardExpressionMember
      THEN transitionSuccessionMember
      usageBody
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
    : SEMI | (isParallel = PARALLEL)? LBRACE stateBodyPart RBRACE
    ;

stateBodyPart//TODO
// => StateBodyItem*
    : stateBodyItem*
    ;

stateBodyItem
// ownedRelationship +=
    : importRule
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
    | performedActionUsage actionBody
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

triggerActionMember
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

guardExpressionMember
//'if' { kind = 'guard' } ownedRelatedElement += OwnedExpression
    : IF ownedExpression
    ;

effectBehaviorMember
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

calculationBody
    : SEMI | LBRACE calculationBodyPart RBRACE
    ;

calculationBodyPart
    : calculationBodyItem* (resultExpressionMember)?
    ;

calculationBodyItem
//ownedRelationship
    : actionBodyItem | returnParameterMember
    ;

returnParameterMember
//ownedRelatedElement
    : memberPrefix RETURN usageElement
    ;

resultExpressionMember
//ownedRelatedElement
    : memberPrefix ownedExpression
    ;

//---------Calculation Usages-------------

calculationUsageKeyword
    : calculationKeyword
    ;

calculationUsage
    : occurrenceUsagePrefix calculationUsageKeyword actionUsageDeclaration calculationBody
    ;

//---------CONSTRAINTS-------------

//---------Constraint Definitions-------------

constraintKeyword
    : CONSTRAINT
    ;

constraintDefKeyword
    : constraintKeyword DEF
    ;

constraintDefinition
    : occurrenceDefinitionPrefix constraintDefKeyword definitionDeclaration calculationBody
    ;

//---------Constraint Usages-------------

constraintUsageKeyword
    : constraintKeyword
    ;

constraintUsage
    : occurrenceUsagePrefix constraintUsageKeyword constraintUsageDeclaration calculationBody
    ;

assertConstraintUsage
//ownedRelationship
    : occurrenceUsagePrefix ASSERT ( isNegated = NOT )?
    ( ownedReferenceSubsetting featureSpecializationPart?
    | constraintUsageKeyword constraintUsageDeclaration
    )
    calculationBody
    ;

constraintUsageDeclaration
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

requirementBody
// ';' | '{' => RequirementBodyItem* '}'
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
    : occurrenceUsagePrefix ASSERT? ( isNegated = NOT )? SATISFY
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

concernKeyword
    : CONCERN
    ;

concernDefKeyword
    : CONCERN DEF
    ;

concernDefinition
    : occurrenceDefinitionPrefix concernDefKeyword definitionDeclaration requirementBody
    ;

concernUsageKeyword
    : CONCERN
    ;

concernUsage
    : occurrenceUsagePrefix concernUsageKeyword constraintUsageDeclaration requirementBody
    ;

//---------CASES-------------

//---------Case Definitions-------------
caseDefinition
    : occurrenceDefinitionPrefix CASE DEF definitionDeclaration caseBody
    ;

caseBody
//ownedRelationship
    : SEMI
    | LBRACE caseBodyItem* (resultExpressionMember)? RBRACE
    ;

caseBodyItem
    : calculationBodyItem
    | subjectMember
    | actorMember
    | objectiveMember
    ;

objectiveMember
//ownedRelatedElement
    : memberPrefix OBJECTIVE objectiveRequirementUsage
    ;

objectiveRequirementUsage
    : usageExtensionKeyword* constraintUsageDeclaration requirementBody
    ;

//---------Case Usages-------------
caseUsage
    : occurrenceUsagePrefix CASE actionUsageDeclaration caseBody
    ;

//---------ANALYSIS CASES-------------
analysisCaseDefinition
    : occurrenceDefinitionPrefix ANALYSIS DEF definitionDeclaration caseBody
    ;

analysisCaseUsage
    : occurrenceUsagePrefix ANALYSIS actionUsageDeclaration caseBody
    ;

//---------VERIFICATION CASES-------------
verificationCaseDefinition
    : occurrenceDefinitionPrefix VERIFICATION DEF definitionDeclaration caseBody
    ;

verificationCaseUsage
//actionUsageDeclaration
    : occurrenceUsagePrefix VERIFICATION actionUsageDeclaration caseBody
    ;

requirementVerificationMember
    : memberPrefix kind = VERIFY ownedRelatedElement = requirementVerificationUsage
    ;

requirementVerificationUsage
    : ownedRelationship = ownedReferenceSubsetting featureSpecialization* requirementBody
    | (usageExtensionKeyword* REQUIREMENT | usageExtensionKeyword+) constraintUsageDeclaration requirementBody
    ;

//---------USE CASES-------------

useCaseDefinition
    : occurrenceDefinitionPrefix USE CASE DEF definitionDeclaration caseBody
    ;

useCaseUsage
// xtext中constraintUsageDeclaration 是 ActionUsageDeclaration
    : occurrenceUsagePrefix USE CASE actionUsageDeclaration caseBody
    ;

includeUseCaseUsage
//xtext中usageDeclaration后有?
    : occurrenceUsagePrefix INCLUDE (ownedRelationship = ownedReferenceSubsetting featureSpecializationPart? | USE CASE usageDeclaration) valuePart? caseBody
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
//ownedRelatedElement
    : memberPrefix RENDER viewRenderingUsage
    ;

viewRenderingUsage
//ownedRelationship
    :   ownedReferenceSubsetting featureSpecialization * usageBody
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
//ownedRelatedElement
    : exposePrefix (importedNamespace | filterPackage )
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

emptyFeature
//{SysML::Feature}
    :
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

ownedFeatureTyping
    : type = qualifiedName
	| ownedRelatedElement = ownedFeatureChain
    ;

ownedFeatureChain
    : featureChain
    ;

featureChain
    : ownedRelationship += ownedFeatureChaining
	( DOT ownedRelationship += ownedFeatureChaining )+
    ;

ownedFeatureChaining
    : chainingFeature = qualifiedName
    ;

argumentList
    : LPARENT (positionalArgumentList | namedArgumentList)? RPARENT
    ;

positionalArgumentList
    : ownedRelationship += argumentMember ( COMMA ownedRelationship += argumentMember )*
    ;

argumentMember
//ownedMemberParameter = Argument
    : argument
    ;

argument
//ownedRelationship += ArgumentValue
    : argumentValue
    ;

namedArgumentList
    : ownedRelationship += namedArgumentMember (COMMA ownedRelationship += namedArgumentMember)*
    ;

namedArgumentMember
// different from spec
    : ownedMemberFeature = namedArgument
    ;

namedArgument
    : parameterRedefinition ASSIGN argumentValue
    ;

parameterRedefinition
    : qualifiedName
    ;

argumentValue
//value = OwnedExpression
    : ownedExpression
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
