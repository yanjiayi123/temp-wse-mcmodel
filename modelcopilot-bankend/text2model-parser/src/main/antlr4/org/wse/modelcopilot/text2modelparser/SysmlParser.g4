grammar SysmlParser;

import SysmlLexer;

/*options {
    tokenVocab = SysmlLexer;
}*/

root
    : rootNamespace
    ;

rootNamespace
    : packageBodyElement*
    ;

//------Annotation---------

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


//------comment-----------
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

metadataUsageKeyword
    : MetadataKeyword | AT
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
    : ( identification? 'definedByKeyword' )? ownedRelationship = metadataTyping+
    ;

metadataBody
    : SEMI
    | LBRACE ('DefinitionMember'+
        |  metadataBodyUsageMember+
        | 'AliasMember'+
     	| 'Import'+
     	      )*
     RBRACE
    ;

metadataBodyUsage
    : REF? ( ':>>' | REDEFINES )? ownedRelationship =  'OwnedRedefinition'+
      	'FeatureSpecializationPart'? valuePart?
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


//--------package-----------
packageBodyElement//TODO
    : packageMember
    ;

packageMember
    : memberPrefix (definitionElement | usageElement)
    ;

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

packageBody //TODO
    : SEMI
    | (LBRACE
        (
        packageMember
        )*
    RBRACE)
    ;


//------package elements-----------
definitionElement//TODO
    : package
    | libraryPackage
    | itemDefinition
    | partDefinition
    | enumerationDefinition
    | stateDefinition
    ;

usageElement
    : nonOccurrenceUsageElement
    | occurrenceUsageElement
    ;


//----------classifier-------------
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


//---------attributes-----------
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


//---------items------------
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


//---------parts-------------
partDefinition
    : occurrenceDefinitionPrefix PART DEF definition
    ;

partUsage
    : occurrenceUsagePrefix partUsageKeyword usage
    ;

partUsageKeyword
    : PART
    ;

//-----------Definitions-----------
basicDefinitionPrefix
    :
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

definitionBodyItem //TODO
    : definitionMember
    ;

definitionMember
    : memberPrefix definitionElement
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
    : (EQL | ASSIGN | DEFAULT (EQL | ASSIGN)) ownedExpression
    ;


//------Ports------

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

//------------Body Elements-----------
nonOccurrenceUsageElement//TODO
    : enumerationUsage
    ;

occurrenceUsageElement//TODO
    : structureUsageElement
    ;

structureUsageElement//TODO
    : partUsage
    | itemUsage
    ;

//------------Enumerations------------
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

//------------Occurrences-------------
occurrenceDefinitionPrefix//TODO
    : 'occurrenceDefinitionPrefix'?
    ;

occurrenceUsagePrefix//TODO
    : 'occurrenceUsagePrefix'?
    ;

//------------Features-------------
featureDeclaration//TODO
    : identification
    ;

//----------basic elements----------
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

//---------ACTION-------------

//---------Action Definitions-------------

actionKeyword//TODO
    : 'actionKeyword'
    ;
actionDefKeyword//TODO
    : 'actionDefKeyword'
    ;
actionDefinition//TODO
    : 'actionDefinition'
    ;
actionBody//TODO
    : 'actionBody'
    ;
actionBodyItem//TODO
    : 'actionBodyItem'
    ;
initialNodeMember//TODO
    : 'initialNodeMember'
    ;
actionNodeMember//TODO
    : 'actionNodeMember'
    ;
targetSuccessionMember//TODO
    : 'targetSuccessionMember'
    ;
guardedSuccessionMember//TODO
    : 'guardedSuccessionMember'
    ;

//---------Action Usages-------------

actionUsageKeyword//TODO
    : 'actionUsageKeyword'
    ;
actionUsage//TODO
    : 'actionUsage'
    ;
performActionUsage//TODO
    : 'performActionUsage'
    ;
performActionUsageDeclaration//TODO
    : 'performActionUsageDeclaration'
    ;
actionUsageDeclaration//TODO
    : 'actionUsageDeclaration'
    ;

//---------Action Nodes-------------

actionNode//TODO
    : 'actionNode'
    ;
actionNodeUsageDeclaration//TODO
    : 'actionNodeUsageDeclaration'
    ;
actionNodePrefix//TODO
    : 'actionNodePrefix'
    ;
acceptNode//TODO
    : 'acceptNode'
    ;
acceptNodeDeclaration//TODO
    : 'acceptNodeDeclaration'
    ;
acceptParameterPart//TODO
    : 'acceptParameterPart'
    ;
payloadParameterMember//TODO
    : 'payloadParameterMember'
    ;
payloadParameter//TODO
    : 'payloadParameter'
    ;
triggerValuePart//TODO
    : 'triggerValuePart'
    ;
triggerFeatureValue//TODO
    : 'triggerFeatureValue'
    ;
triggerExpression//TODO
    : 'triggerExpression'
    ;
timeTriggerKind//TODO
    : 'timeTriggerKind'
    ;
changeTriggerKind//TODO
    : 'changeTriggerKind'
    ;
argumentExpressionMember//TODO
    : 'argumentExpressionMember'
    ;
argumentExpression//TODO
    : 'argumentExpression'
    ;
argumentExpressionValue//TODO
    : 'argumentExpressionValue'
    ;
sendNode//TODO
    : 'sendNode'
    ;
sendNodeDeclaration//TODO
    : 'sendNodeDeclaration'
    ;
nodeParameterMember//TODO
    : 'nodeParameterMember'
    ;
nodeParameter//TODO
    : 'nodeParameter'
    ;
featureBinding//TODO
    : 'featureBinding'
    ;
assignmentNode//TODO
    : 'assignmentNode'
    ;
assignmentNodeDeclaration//TODO
    : 'assignmentNodeDeclaration'
    ;
assignmentTargetMember//TODO
    : 'assignmentTargetMember'
    ;
targetParameter//TODO
    : 'targetParameter'
    ;
targetFeatureMember//TODO
    : 'targetFeatureMember'
    ;
targetFeature//TODO
    : 'targetFeature'
    ;
targetAccessedFeatureMember//TODO
    : 'targetAccessedFeatureMember'
    ;
targetBinding//TODO
    : 'targetBinding'
    ;
targetExpression//TODO
    : 'targetExpression'
    ;
expressionParameterMember//TODO
    : 'expressionParameterMember'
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

stateBodyPart
// => StateBodyItem*
    : stateBodyItem*
    ;

stateBodyItem//TODO
    : 'Import'
    | 'AliasMember'
    | definitionMember
    | 'VariantUsageMember'
    | 'NonOccurrenceUsageMember'
    | 'emptySuccessionMember'?
      'structureUsageMember'
    | 'emptySuccessionMember'?
      'behaviorUsageMember'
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
    : 'emptyActionUsgae'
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

stateUsageKeyword//TODO
    : 'stateUsageKeyword'
    ;
stateUsage//TODO
    : 'stateUsage'
    ;
stateUsageBody//TODO
    : 'stateUsageBody'
    ;
exhibitStateUsage//TODO
    : 'exhibitStateUsage'
    ;

//---------Transition Usages-------------

transitionUsageKeyword//TODO
    : 'transitionUsageKeyword'
    ;
transitionUsage//TODO
    : 'transitionUsage'
    ;
targetTransitionUsage//TODO
    : 'targetTransitionUsage'
    ;
transitionSourceMember//TODO
    : 'transitionSourceMember'
    ;
triggerActionMember//TODO
    : 'triggerActionMember'
    ;
triggerAction//TODO
    : 'triggerAction'
    ;
guardExpressionMember//TODO
    : 'guardExpressionMember'
    ;
effectBehaviorMember//TODO
    : 'effectBehaviorMember'
    ;
effectBehaviorUsage//TODO
    : 'effectBehaviorUsage'
    ;
transitionSuccessionMember//TODO
    : 'transitionSuccessionMember'
    ;
transitionSuccession//TODO
    : 'transitionSuccession'
    ;

//-----------Kerml Expressions------------
ownedExpression//TODO
    : 'ownedExpression'?
    ;