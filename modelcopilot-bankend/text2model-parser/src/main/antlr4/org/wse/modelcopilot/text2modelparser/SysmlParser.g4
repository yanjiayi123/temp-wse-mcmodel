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

//-----------Kerml Expressions------------
ownedExpression//TODO
    : 'ownedExpression'?
    ;