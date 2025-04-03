grammar KerMLParser;

import KerMLLexer, KerMLExpressions;

/* Written according to the Kernel Modeling Language Specification of Version 1.0 Beta 2.4 (Release 2024-12)*/


/* ROOT NAMESPACE */

root
    : rootNamespace
    ;

rootNamespace
    : namespaceBodyElement*
    ;

/* ELEMENTS */

/* Elements */

identification
    : LT declaredShortName = name GT ( declaredName = name )?
    | declaredName = name
    ;

name
    : ID | UNRESTRICTED_NAME
    ;

qualifiedName
    : qualification? name
    ;

qualification
    : ( name '::' )+
    ;

/* Relationships */

relationshipBody
    : SEMI | LBRACE relationshipOwnedElement* RBRACE
    ;

relationshipOwnedElement
    : ownedRelatedElement += ownedRelatedElements
    | ownedRelationship += ownedAnnotation
    ;

// rename ownedRelatedElement to ownedRelatedElements to avoid conflict
ownedRelatedElements
    : nonFeatureElement | featureElement
    ;

/* DEPENDENCIES */

dependency
    :
    ( ownedRelationship += prefixMetadataAnnotation )*
    DEPENDENCY ( identification? FROM )?
    client += qualifiedName ( COMMA client += qualifiedName )* TO
    supplier += qualifiedName ( COMMA supplier += qualifiedName )*
    relationshipBody
    ;

/* ANNOTATIONS */

annotation
    : annotatedElement = qualifiedName
    ;

ownedAnnotation
    : ownedRelatedElement += annotatingElement
    ;

annotatingElement
    : comment
    | documentation
    | textualRepresentation
    | metadataFeature
    ;

/* Comments */

comment
    :
    ( COMMENT identification?
      ( ABOUT ownedRelationship += annotation
         ( COMMA ownedRelationship += annotation )* )?
    )?
    ( LOCALE locale = STRING_VALUE )?
    body = REGULAR_COMMENT
    ;

documentation
    :
    DOC identification?
    ( LOCALE locale = STRING_VALUE )?
    body = REGULAR_COMMENT
    ;

/* Textual Representation */

textualRepresentation
    :
    ( REP identification? )?
    LANGUAGE language = STRING_VALUE
    body = REGULAR_COMMENT
    ;

/* NAMESPACES */

namespace
    :
    ( ownedRelationship += prefixMetadataMember )*
    namespaceDeclaration namespaceBody
    ;

namespaceDeclaration
    : NAMESPACE identification?
    ;

namespaceBody
    : SEMI
    | LBRACE ( namespaceMember
             | aliasMember
             | importRule )*
      RBRACE
    ;

/* Namespace Bodies */

namespaceBodyElement
    : namespaceMember
    | aliasMember
    | importRule
    ;

memberPrefix
    : ( visibility = visibilityIndicator )?
    ;

namespaceMember
    : nonFeatureMember | namespaceFeatureMember
    ;

nonFeatureMember
    : memberPrefix ownedRelatedElement += memberElement
    ;

namespaceFeatureMember
    : memberPrefix ownedRelatedElement += featureElement
    ;

aliasMember
    :
    memberPrefix
    ALIAS ( LT memberShortName = name GT )? ( memberName = name )?
    FOR qualifiedName
    relationshipBody
    ;

importPrefix
    : visibility = visibilityIndicator
      IMPORT ALL?
    ;

importRule
// name "import" as "importRule" to avoid conflict
    : ( membershipImport | namespaceImport )
      relationshipBody
    ;

membershipImport
    : importPrefix importedMembership
    ;

importedMembership
    :
    qualifiedName
    ( DOUBLE_COLON DOUBLE_STAR )?
    ;

namespaceImport
    : importPrefix
    ( importedNamespace
    | ownedRelatedElement += filterPackage
    )
    ;

importedNamespace
    :
    qualifiedName DOUBLE_COLON STAR
    ( DOUBLE_COLON DOUBLE_STAR )?
    ;

filterPackage
    : filterPackageImport filterPackageMember+
    ;

filterPackageImport
    : filterPackageMembershipImport | filterPackageNamespaceImport
    ;

filterPackageMembershipImport
    : importedMembership
    ;

filterPackageNamespaceImport
    : importedNamespace
    ;

filterPackageMember
    : LBRACKET ownedRelatedElement += ownedExpression RBRACKET
    ;

filterPackageMemberVisibility//TODO
    : 'filterPackageMemberVisibility'
    ;

visibilityIndicator
    : PUBLIC | PRIVATE | PROTECTED
    ;

/* Namespace Elements */

memberElement
    : annotatingElement | nonFeatureElement
    ;

nonFeatureElement
    : dependency
    | namespace
    | package
    | libraryPackage
    | multiplicity
    | type
    | classifier
    | class
    | structure
    | metaclass
    | dataType
    | association
    | associationStructure
    | interaction
    | behavior
    | function
    | predicate
    | specialization
    | conjugation
    | featureTyping
    | subclassification
    | disjoining
    | featureInverting
    | subsetting
    | redefinition
    | typeFeaturing
    ;

featureElement
    : feature
    | step
    | expression
    | booleanExpression
    | invariant
    | connector
    | bindingConnector
    | succession
    | itemFlow
    | successionItemFlow
    ;

/* PACKAGES */

package
    :
    ( ownedRelationship += prefixMetadataMember )*
    packageDeclaration packageBody
    ;

libraryPackage
    :
    ( isStandard = STANDARD )? LIBRARY
    ( ownedRelationship += prefixMetadataMember )*
    packageDeclaration packageBody
    ;

packageDeclaration
    : PACKAGE identification?
    ;

packageBody
    : SEMI
    | LBRACE
    ( namespaceMember
    | elementFilterMember
    | aliasMember
    | importRule )*
    RBRACE
    ;

elementFilterMember//TODO
    : memberPrefix
      FILTER ownedRelatedElement += ownedExpression SEMI
    ;

/* TYPES */

/* Types */

typePrefix
    :
    ( isAbstract = ABSTRACT )?
    ( ownedRelationship += prefixMetadataMember )*
    ;

type
    : typePrefix TYPE
      typeDeclaration typeBody
    ;

typeDeclaration
    :
    ( isSufficient = ALL )? identification?
    ( ownedRelationship += ownedMultiplicity )?
    ( specializationPart | conjugationPart )
    typeRelationshipPart*
    ;

specializationPart
    :
    ( SPECIALIZE | SPECIALIZES ) ownedRelationship += ownedSpecialization
    ( COMMA ownedRelationship += ownedSpecialization )*
    ;

conjugationPart
    : ( NOT | CONJUGATES ) ownedRelationship += ownedConjugation
    ;

typeRelationshipPart
    : disjoiningPart | unioningPart | intersectingPart | differencingPart
    ;

disjoiningPart
    :
    DISJOINT FROM ownedRelationship += ownedDisjoining
    ( COMMA ownedRelationship += ownedDisjoining )*
    ;

unioningPart
    :
    UNIONS ownedRelationship += unioning
    ( COMMA ownedRelationship += unioning )*
    ;

intersectingPart
    :
    INTERSECTS ownedRelationship += intersecting
	( COMMA ownedRelationship += intersecting )*
    ;

differencingPart
    :
	DIFFERENCES ownedRelationship += differencing
	( COMMA ownedRelationship += differencing )*
    ;

typeBody
    : SEMI
    | LBRACE
    ( nonFeatureMember
     | featureMember
     | aliasMember
     | importRule )*
      RBRACE
    ;

/* Feature Membership */

featureMember
    : typeFeatureMember | ownedFeatureMember
    ;

typeFeatureMember
    : memberPrefix MEMBER ownedRelatedElement += featureElement
    ;

ownedFeatureMember
    : memberPrefix ownedRelatedElement += featureElement
    ;

/* Specialization */

specialization
    :
    ( SPECIALIZATION identification? )?
    SUBTYPE
	( specific = qualifiedName
	| ownedRelatedElement += ownedFeatureChain )
    ( SPECIALIZE | SPECIALIZES)
	( general = qualifiedName
	| ownedRelatedElement += ownedFeatureChain )
	relationshipBody
    ;

ownedSpecialization
    : general = qualifiedName
    | ownedRelatedElement += ownedFeatureChain
    ;

/* Conjugation */

conjugation
    :
	( CONJUGATION identification? )?
    CONJUGATE
    ( conjugatedType = qualifiedName
	| ownedRelatedElement += ownedFeatureChain )
    ( NOT | CONJUGATES )
    ( originalType = qualifiedName
	| ownedRelatedElement += ownedFeatureChain )
	relationshipBody
    ;

ownedConjugation
    : originalType = qualifiedName
    | ownedRelatedElement += ownedFeatureChain
    ;

/* Disjoining */

disjoining
    :
	( DISJOINING identification? )?
	DISJOINT
	( typeDisjoined = qualifiedName
	| ownedRelatedElement += ownedFeatureChain )
	FROM
	( disjoiningType = qualifiedName
	| ownedRelatedElement += ownedFeatureChain )
	relationshipBody
    ;

ownedDisjoining
    : disjoiningType = qualifiedName
    | ownedRelatedElement += ownedFeatureChain
    ;

/* Unioning, Intersecting and Differencing */

unioning
    : unioningType = qualifiedName
    | ownedRelatedElement += ownedFeatureChain
    ;

intersecting
    : intersectingType = qualifiedName
    | ownedRelatedElement += ownedFeatureChain
    ;

differencing
    : differencingType = qualifiedName
    | ownedRelatedElement += ownedFeatureChain
    ;

/* CLASSIFIERS */

/* Classifiers */

classifier
    : typePrefix CLASSIFIER
      classifierDeclaration typeBody
    ;

classifierDeclaration
    :
    (isSufficient = ALL )? identification?
	( ownedRelationship += ownedMultiplicity )?
	( superclassingPart | classifierConjugationPart )?
	typeRelationshipPart*
    ;

superclassingPart
    :
	( SPECIALIZE | SPECIALIZES ) ownedRelationship += ownedsubclassification
	( COMMA ownedRelationship += ownedsubclassification )*
    ;

classifierConjugationPart
    : ( NOT | CONJUGATES ) ownedRelationship += classifierConjugation
    ;

/* Subclassification */

subclassification
    :
	( SPECIALIZATION identification? )?
    SUBCLASSIFIER subclassifier = qualifiedName
    ( SPECIALIZE | SPECIALIZES ) superclassifier = qualifiedName
    relationshipBody
    ;

ownedsubclassification
    : superclassifier = qualifiedName
    ;

/* Classifier Conjugation */

classifierConjugation
    : originalType = qualifiedName
    ;

/* FEATURES */

/* Features */

featureDirection
    : in = IN | out = OUT | inout = INOUT
    ;

basicFeaturePrefix
    :
    ( direction = featureDirection )?
    ( isAbstract = ABSTRACT )?
    ( isComposite = COMPOSITE | isPortion = PORTION )?
    ( isReadOnly = READONLY )?
    ( isDerived = DERIVED )?
    ;

featurePrefix
    :
	( isEnd = END ( ownedRelationship += ownedCrossingFeatureMember )?
	| basicFeaturePrefix
	)
	prefixMetadataMember*
    ;

ownedCrossingFeatureMember
    : ownedRelatedElement += ownedCrossingFeature
    ;

ownedCrossingFeature
    : basicFeaturePrefix featureDeclaration
    ;

feature
    :
	( featurePrefix
	  ( FEATURE | ownedRelationship += prefixMetadataMember )
	  featureDeclaration?
	| ( isEnd = END | basicFeaturePrefix )
	  featureDeclaration
	)
	valuePart? typeBody
    ;

featureDeclaration
    :
	( isSufficient = ALL )?
	( identification ( featureSpecializationPart | featureConjugationPart )?
	| featureSpecializationPart
	| featureConjugationPart
	)
	featureRelationshipPart*
    ;

featureRelationshipPart
    : typeRelationshipPart | chainingPart | invertingPart | typeFeaturingPart
    ;

chainingPart
    : CHAINS ( ownedRelationship += ownedFeatureChaining | featureChain )
    ;

invertingPart
    : INVERSE OF ownedRelationship += ownedFeatureInverting
    ;

typeFeaturingPart
    :
	FEATURED BY ownedRelationship += ownedTypeFeaturing
	( COMMA ownedRelationship += ownedTypeFeaturing )*
    ;

featureSpecializationPart
    : featureSpecialization+ multiplicityPart? featureSpecialization*
	| multiplicityPart featureSpecialization*
    ;

multiplicityPart
    :
	  ownedRelationship += ownedMultiplicity
	| ( ownedRelationship += ownedMultiplicity )?
	  ( isOrdered = ORDERED isNonunique = NONUNIQUE?
	  | isNonunique = NONUNIQUE isOrdered = ORDERED?
	  )
    ;

featureSpecialization
    : typings | subsettings | references | crossings | redefinitions
    ;

typings
    : typedBy ( COMMA ownedRelationship += ownedFeatureTyping )*
    ;

typedBy
    : ( DEFINED_BY | TYPED BY ) ownedRelationship += ownedFeatureTyping
    ;

subsettings
    : subsets ( COMMA ownedRelationship += ownedSubsetting )*
    ;

subsets
    : ( SPECIALIZE | SUBSETS ) ownedRelationship += ownedSubsetting
    ;

references
    : referencesKeyword ownedRelationship += ownedReferenceSubsetting
    ;

referencesKeyword
    : REFERENCE | REFERENCES
    ;

crossings
    : ( CROSS | CROSSES ) ownedRelationship += ownedCrossSubsetting
    ;

redefinitions
    : redefines ( COMMA ownedRelationship += ownedRedefinition )*
    ;

redefines
    : ( REDEFINE | REDEFINES ) ownedRelationship += ownedRedefinition
    ;

/* Feature Inverting */

featureInverting
    :
	( INVERTING identification? )?
	INVERSE
	( featureInverted = qualifiedName
	| ownedRelatedElement += ownedFeatureChain )
	OF
	( invertingFeature = qualifiedName
	| ownedRelatedElement += ownedFeatureChain )
	relationshipBody
    ;

ownedFeatureInverting
    : invertingFeature = qualifiedName
	| ownedRelatedElement += ownedFeatureChain
    ;

/* Type Featuring */

typeFeaturing
    :
	FEATURING ( identification? OF)?
	featureOfType = qualifiedName
	BY featuringType = qualifiedName
	relationshipBody
    ;

ownedTypeFeaturing
    : featuringType = qualifiedName
    ;

/* Feature Typing */

featureTyping
    :
	( SPECIALIZATION identification? )?
    TYPING typedFeature = qualifiedName
    ( COMMA | TYPED BY ) featureType
    relationshipBody
    ;

ownedFeatureTyping
    : featureType
    ;

featureType
    : qualifiedName
	| ownedRelatedElement += ownedFeatureChain
    ;

/* Subsetting */

subsetting
    :
	( SPECIALIZATION identification? )?
    SUBSET
    ( subsettingFeature = qualifiedName
	| ownedRelatedElement += ownedFeatureChain )
    ( SPECIALIZE | SUBSETS )
    ( subsettedFeature = qualifiedName
	| ownedRelatedElement += ownedFeatureChain )
	relationshipBody
    ;

ownedSubsetting
    : subsettedFeature = qualifiedName
	| ownedRelatedElement += ownedFeatureChain
    ;

ownedReferenceSubsetting
    : referencedFeature = qualifiedName
	| ownedRelatedElement += ownedFeatureChain
    ;

ownedCrossSubsetting
    : crossedFeature = qualifiedName
    | ownedRelatedElement += ownedFeatureChain
    ;

/* Redefinition */

redefinition
    :
	( SPECIALIZATION identification? )?
    REDEFINITION
    ( redefiningFeature = qualifiedName
	| ownedRelatedElement += ownedFeatureChain )
    ( REDEFINE | REDEFINES )
    ( redefinedFeature = qualifiedName
	| ownedRelatedElement += ownedFeatureChain )
	relationshipBody
    ;

ownedRedefinition
    : redefinedFeature = qualifiedName
	| ownedRelatedElement += ownedFeatureChain
    ;

/* Feature Conjugation */

featureConjugationPart
    : 	( NOT | CONJUGATES ) ownedRelationship += featureConjugation
    ;

featureConjugation
    : originalType = qualifiedName
    ;

/* FEATURE VALUES */

valuePart
    : ownedRelationship += featureValue
    ;

featureValue
    :
	( ASSIGN
	| isInitial = DEFINE
	| isDefault = DEFAULT ( ASSIGN | isInitial = DEFINE )?
	)
	ownedRelatedElement += ownedExpression
    ;

/* MULTIPLICITIES */

multiplicity
    : multiplicitySubset | multiplicityRange
    ;

multiplicitySubset
    : MULTIPLICITY identification? subsets typeBody
    ;

multiplicityRange
    : MULTIPLICITY identification? multiplicityBounds typeBody
    ;

ownedMultiplicity
    : ownedRelatedElement += ownedMultiplicityRange
    ;

ownedMultiplicityRange
    : multiplicityBounds
    ;

multiplicityBounds
    : LBRACKET ownedRelationship += multiplicityExpressionMember
    ( DOTDOT ownedRelationship += multiplicityExpressionMember )? RBRACKET
    ;

multiplicityExpressionMember
    : ( literalExpression | featureReferenceExpression )
    ;

/* CLASSIFICATION */

/* Data Types */

dataType
    : typePrefix DATATYPE
      classifierDeclaration typeBody
    ;

/* Classes */

class
    : typePrefix CLASS
    classifierDeclaration typeBody
    ;

/* STRUCTURES */

structure
    : typePrefix STRUCT
    classifierDeclaration typeBody
    ;

/* ASSOCIATIONS */

association
    : typePrefix ASSOC
    classifierDeclaration typeBody
    ;

associationStructure
    : typePrefix ASSOC STRUCT
    classifierDeclaration typeBody
    ;

/* CONNECTORS */

/* Connectors */

connector
    : featurePrefix CONNECTOR
    (featureDeclaration? valuePart?
    | connectorDeclaration
    )
    typeBody
    ;

connectorDeclaration
    : binaryConnectorDeclaration | naryConnectorDeclaration
    ;

binaryConnectorDeclaration
    : (featureDeclaration? FROM | isSufficient = ALL  FROM?)? //( FeatureDeclaration? 'from' | isSufficient ?= 'all' 'from'? )?
    connectorEndMember TO
    connectorEndMember
    ;

naryConnectorDeclaration
    : featureDeclaration?
    LPARENT connectorEndMember COMMA
    connectorEndMember
    (COMMA connectorEndMember)*
    RPARENT
    ;

connectorEndMember
    : connectorEnd
    ;

connectorEnd
    :
    ( ownedRelationship += ownedCrossingMultiplicityMember )?
    ( declaredName = name referencesKeyword )?
    ownedReferenceSubsetting
    ;

ownedCrossingMultiplicityMember
    : ownedRelatedElement += ownedCrossingMultiplicity
    ;

ownedCrossingMultiplicity
    : ownedRelationship += ownedMultiplicity
    ;

/* Binding Connectors */

bindingConnector
    : featurePrefix BINDING
    bindingConnectorDeclaration typeBody
    ;

bindingConnectorDeclaration
    : featureDeclaration
    (OF connectorEndMember
    ASSIGN connectorEndMember)?
    | isSufficient = ALL?
    (OF? connectorEndMember
    ASSIGN connectorEndMember)?
    ;

/* Successions */

succession
    : featurePrefix SUCCESSION
    successionDeclaration typeBody
    ;

successionDeclaration
    : featureDeclaration
    (FIRST connectorEndMember
    THEN connectorEndMember)?
    | (isSufficient = ALL)?
    (FIRST? connectorEndMember
    THEN connectorEndMember)?
    ;

/* BEHAVIORS */

/* Behaviors */

behavior
    : typePrefix BEHAVIOR
    classifierDeclaration typeBody
    ;

/* Steps */

step
    : featurePrefix STEP
    stepDeclaration typeBody
    ;

stepDeclaration
    : featureDeclaration? valuePart?
    ;

/* FUNCTIONS */

/* Functions */

function
    : typePrefix FUNCTION
    classifierDeclaration functionBody
    ;

functionBody
    : SEMI | LBRACE functionBodyPart RBRACE
    ;

functionBodyPart
    : (nonFeatureMember
    | featureMember
    | aliasMember
    | importRule
    | returnFeatureMember
    )*
    resultExpressionMember?
    ;

returnFeatureMember
    : memberPrefix RETURN
    featureElement
    ;

resultExpressionMember
    : memberPrefix  ownedExpression
    ;

/* Expressions */

expression
    : featurePrefix EXPR
    expressionDeclaration functionBody
    ;

expressionDeclaration
    : featureDeclaration? valuePart?
    ;

/* Predicates */

predicate
    : typePrefix PREDICATE
    classifierDeclaration functionBody
    ;

/* Boolean Expressions */

booleanExpression
    : featurePrefix BOOL
    expressionDeclaration functionBody
    ;

/* Invariants */

invariant
    : featurePrefix INV (TRUE | isNagated = FALSE )?
    expressionDeclaration functionBody
    ;

/* INTERACTIONS */

/* Interactions */

interaction
    : typePrefix INTERACTION classifierDeclaration typeBody
    ;

/* Item Flows */

itemFlow
    : featurePrefix FLOW itemFlowDeclaration typeBody
    ;

successionItemFlow
    : featurePrefix SUCCESSION FLOW itemFlowDeclaration typeBody
    ;

itemFlowDeclaration
    : featureDeclaration? valuePart?
    (OF itemFeatureMember)?
    (FROM itemFlowEndMember
    TO itemFlowEndMember)?
    | ALL? //( isSufficient ?= 'all' )?
    itemFlowEndMember TO itemFlowEndMember
    ;

itemFeatureMember
    : itemFeature
    ;

itemFeature
    : identification? itemFeatureSpecializationPart valuePart?
    | identification? valuePart
    | ownedFeatureTyping (ownedMultiplicity)?
    | ownedMultiplicity ownedFeatureTyping
    ;

itemFeatureSpecializationPart
    : (featureSpecialization)+ multiplicityPart? featureSpecialization*
          | multiplicityPart featureSpecialization+
    ;

itemFlowEndMember
    : itemFlowEnd
    ;

itemFlowEnd
    : ( itemFlowEndSubsetting )?
    itemFlowFeatureMember
    ;

itemFlowEndSubsetting
    : referenceFeature = qualifiedName //referencedFeature = [SysML::Feature | QualifiedName]
    DOT|
    featureChainPrefix
    ;

featureChainPrefix
    : (ownedFeatureChaining DOT)+
    ownedFeatureChaining DOT
    ;

itemFlowFeatureMember
    : itemFlowFeature
    ;

itemFlowFeature
    : itemFlowRedefinition
    ;

itemFlowRedefinition
    : redefinedFeature = qualifiedName
    //redefinedFeature = [SysML::Feature|QualifiedName]
    ;

/* METADATA */

metaclass
    : typePrefix METACLASS
      classifierDeclaration typeBody
    ;

prefixMetadataAnnotation
    : '#' prefixMetadataFeature
    ;

prefixMetadataMember
    : '#' prefixMetadataFeature
    ;

prefixMetadataFeature
    : metadataTyping
    ;

metadataFeature
    : (prefixMetadataMember)*
    (AT|METADATA) metadataFeatureDeclaration
    (ABOUT annotation
    (COMMA annotation)*
    )?
    metadataBody
    ;

metadataFeatureDeclaration
    : (identification (DEFINED_BY |TYPED BY))? metadataTyping
    ;

metadataTyping
    : qualifiedName
    //type = qualifiedName //SysML::Metaclass
    ;

metadataBody
    : SEMI
    | LBRACE (
        nonFeatureMember
        | metadataBodyFeatureMember
        | aliasMember
        | importRule
        )*
      RBRACE
    ;

metadataBodyFeatureMember
    : metadataBodyFeature
    ;

metadataBodyFeature
    : FEATURE? (REDEFINE|REDEFINES)? ownedRedefinition
    featureSpecializationPart? valuePart? metadataBody
    ;

/* EXPRESSIONS */

expressionBody
    : LBRACE functionBodyPart RBRACE
    ;
