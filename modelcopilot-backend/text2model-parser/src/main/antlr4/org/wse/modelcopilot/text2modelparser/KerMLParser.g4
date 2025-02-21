grammar KerMLParser;

import KerMLLexer, KerMLExpressions;

/* ROOT NAMESPACE */

//root
//    : rootNamespace
//    ;
//
//rootNamespace
//    : namespaceBodyElement*
//    ;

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
    : ( namespaceMember
    | aliasMember
    | importRule )*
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
      featureMember
      aliasMember
      importRule )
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
    ( SPECIALIZATION Identification? )?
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
	( DISJOINING Identification? )?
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
    : typePrefix CLASSFIER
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
    SUBCLASSFIER subclassifier = qualifiedName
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

featureDirection//TODO
    : 'featureDirection'
    ;

featurePrefix//TODO
    : 'featurePrefix'
    ;

feature//TODO
    : 'feature'
    ;

featureDeclaration//TODO
    : 'featureDeclaration'
    ;

featureRelationshipPart//TODO
    : 'featureRelationshipPart'
    ;

chainingPart//TODO
    : 'chainingPart'
    ;

invertingPart//TODO
    : 'invertingPart'
    ;

typeFeaturingPart//TODO
    : 'typeFeaturingPart'
    ;

featureSpecializationPart//TODO
    : 'featureSpecializationPart'
    ;

multiplicityPart//TODO
    : 'multiplicityPart'
    ;

featureSpecialization//TODO
    : 'featureSpecialization'
    ;

typings//TODO
    : 'typings'
    ;

typedBy//TODO
    : 'typedBy'
    ;

subsettings//TODO
    : 'subsettings'
    ;

subsets//TODO
    : 'subsets'
    ;

references//TODO
    : 'references'
    ;

redefinitions//TODO
    : 'redefinitions'
    ;

redefines//TODO
    : 'redefines'
    ;

/* Feature Inverting */

featureInverting//TODO
    : 'featureInverting'
    ;

ownedFeatureInverting//TODO
    : 'ownedFeatureInverting'
    ;

/* Type Featuring */

typeFeaturing//TODO
    : 'typeFeaturing'
    ;

ownedTypeFeaturing//TODO
    : 'ownedTypeFeaturing'
    ;

/* Feature Typing */

featureTyping//TODO
    : 'featureTyping'
    ;

ownedFeatureTyping//TODO
    : 'ownedFeatureTyping'
    ;

featureType//TODO
    : 'featureType'
    ;

/* Subsetting */

subsetting//TODO
    : 'subsetting'
    ;

ownedSubsetting//TODO
    : 'ownedSubsetting'
    ;

ownedReferenceSubsetting//TODO
    : 'ownedReferenceSubsetting'
    ;

/* Redefinition */

redefinition//TODO
    : 'redefinition'
    ;

ownedRedefinition//TODO
    : 'ownedRedefinition'
    ;

/* Feature Conjugation */

featureConjugationPart//TODO
    : 'featureConjugationPart'
    ;

featureConjugation//TODO
    : 'featureConjugation'
    ;

/* FEATURE VALUES */

valuePart//TODO
    : 'valuePart'
    ;

featureValue//TODO
    : 'featureValue'
    ;

/* MULTIPLICITIES */

multiplicity//TODO
    : 'multiplicity'
    ;

multiplicitySubset//TODO
    : 'multiplicitySubset'
    ;

multiplicityRange//TODO
    : 'multiplicityRange'
    ;

ownedMultiplicity//TODO
    : 'ownedMultiplicity'
    ;

ownedMultiplicityRange//TODO
    : 'ownedMultiplicityRange'
    ;

multiplicityBounds//TODO
    : 'multiplicityBounds'
    ;

multiplicityExpressionMember//TODO
    : 'multiplicityExpressionMember'
    ;

/* CLASSIFICATION */

/* Data Types */

dataType//TODO
    : 'dataType'
    ;

/* Classes */

class//TODO
    : 'class'
    ;

/* STRUCTURES */

structure//TODO
    : 'structure'
    ;

/* ASSOCIATIONS */

association//TODO
    : 'association'
    ;

associationStructure//TODO
    : 'associationStructure'
    ;

/* CONNECTORS */

/* Connectors */

connector//TODO
    : 'connector'
    ;

connectorDeclaration//TODO
    : 'connectorDeclaration'
    ;

binaryConnectorDeclaration//TODO
    : 'binaryConnectorDeclaration'
    ;

naryConnectorDeclaration//TODO
    : 'naryConnectorDeclaration'
    ;

connectorEndMember//TODO
    : 'connectorEndMember'
    ;

connectorEnd//TODO
    : 'connectorEnd'
    ;

/* Binding Connectors */

bindingConnector//TODO
    : 'bindingConnector'
    ;

bindingConnectorDeclaration//TODO
    : 'bindingConnectorDeclaration'
    ;

/* Successions */

succession//TODO
    : 'succession'
    ;

successionDeclaration//TODO
    : 'successionDeclaration'
    ;

/* BEHAVIORS */

/* Behaviors */

behavior//TODO
    : 'behavior'
    ;

/* Steps */

step//TODO
    : 'step'
    ;

stepDeclaration//TODO
    : 'stepDeclaration'
    ;

/* FUNCTIONS */

/* Functions */

function//TODO
    : 'function'
    ;

functionBody//TODO
    : 'functionBody'
    ;

functionBodyPart//TODO
    : 'functionBodyPart'
    ;

returnFeatureMember//TODO
    : 'returnFeatureMember'
    ;

resultExpressionMember//TODO
    : 'resultExpressionMember'
    ;

/* Expressions */

expression//TODO
    : 'expression'
    ;

expressionDeclaration//TODO
    : 'expressionDeclaration'
    ;

/* Predicates */

predicate//TODO
    : 'predicate'
    ;

/* Boolean Expressions */

booleanExpression//TODO
    : 'booleanExpression'
    ;

/* Invariants */

invariant//TODO
    : 'invariant'
    ;

/* INTERACTIONS */

/* Interactions */

interaction//TODO
    : 'interaction'
    ;

/* Item Flows */

itemFlow//TODO
    : 'itemFlow'
    ;

successionItemFlow//TODO
    : 'successionItemFlow'
    ;

itemFlowDeclaration//TODO
    : 'itemFlowDeclaration'
    ;

itemFeatureMember//TODO
    : 'itemFeatureMember'
    ;

itemFeature//TODO
    : 'itemFeature'
    ;

itemFeatureSpecializationPart//TODO
    : 'itemFeatureSpecializationPart'
    ;

itemFlowEndMember//TODO
    : 'itemFlowEndMember'
    ;

itemFlowEnd//TODO
    : 'itemFlowEnd'
    ;

itemFlowEndSubsetting//TODO
    : 'itemFlowEndSubsetting'
    ;

featureChainPrefix//TODO
    : 'featureChainPrefix'
    ;

itemFlowFeatureMember//TODO
    : 'itemFlowFeatureMember'
    ;

itemFlowFeature//TODO
    : 'itemFlowFeature'
    ;

itemFlowRedefinition//TODO
    : 'itemFlowRedefinition'
    ;

/* METADATA */

metaclass//TODO
    : 'metaclass'
    ;

prefixMetadataAnnotation//TODO
    : 'prefixMetadataAnnotation'
    ;

prefixMetadataMember//TODO
    : 'prefixMetadataMember'
    ;

prefixMetadataFeature//TODO
    : 'prefixMetadataFeature'
    ;

metadataFeature//TODO
    : 'metadataFeature'
    ;

metadataFeatureDeclaration//TODO
    : 'metadataFeatureDeclaration'
    ;

metadataTyping//TODO
    : 'metadataTyping'
    ;

metadataBody//TODO
    : 'metadataBody'
    ;

metadataBodyFeatureMember//TODO
    : 'metadataBodyFeatureMember'
    ;

metadataBodyFeature//TODO
    : 'metadataBodyFeature'
    ;

/* EXPRESSIONS */

expressionBody//TODO
    : 'expressionBody'
    ;
