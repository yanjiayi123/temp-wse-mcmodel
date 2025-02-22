grammar KerMLParser;
import KerMLLexer;
/* ROOT NAMESPACE */

root
    : rootNamespace
    ;

rootNamespace//TODO
    : 'rootNamespace'
    ;

/* ELEMENTS */

/* Elements */

identification//TODO
    : 'identification'
    ;

/* Relationships */

relationshipBody//TODO
    : 'relationshipBody'
    ;

relationshipOwnedElement//TODO
    : 'relationshipOwnedElement'
    ;

ownedRelatedElement//TODO
    : 'ownedRelatedElement'
    ;

/* DEPENDENCIES */

dependency//TODO
    : 'dependency'
    ;

/* ANNOTATIONS */

annotation//TODO
    : 'annotation'
    ;

ownedAnnotation//TODO
    : 'ownedAnnotation'
    ;

annotatingElement//TODO
    : 'annotatingElement'
    ;

/* Comments */

comment//TODO
    : 'comment'
    ;

documentation//TODO
    : 'documentation'
    ;

/* Textual Representation */

textualRepresentation//TODO
    : 'textualRepresentation'
    ;

/* NAMESPACES */

namespace//TODO
    : 'namespace'
    ;

namespaceDeclaration//TODO
    : 'namespaceDeclaration'
    ;

namespaceBody//TODO
    : 'namespaceBody'
    ;

/* Namespace Bodies */

namespaceBodyElement//TODO
    : 'namespaceBodyElement'
    ;

memberPrefix//TODO
    : 'memberPrefix'
    ;

namespaceMember//TODO
    : 'namespaceMember'
    ;

nonFeatureMember//TODO
    : 'nonFeatureMember'
    ;

namespaceFeatureMember//TODO
    : 'namespaceFeatureMember'
    ;

aliasMember//TODO
    : 'aliasMember'
    ;

importPrefix//TODO
    : 'importPrefix'
    ;

importRule//TODO
// name "import" as "importRule" to avoid conflict
    : 'import'
    ;

membershipImport//TODO
    : 'membershipImport'
    ;

importedMembership//TODO
    : 'importedMembership'
    ;

namespaceImport//TODO
    : 'namespaceImport'
    ;

importedNamespace//TODO
    : 'importedNamespace'
    ;

filterPackage//TODO
    : 'filterPackage'
    ;

filterPackageImport//TODO
    : 'filterPackageImport'
    ;

filterPackageMembershipImport//TODO
    : 'filterPackageMembershipImport'
    ;

filterPackageNamespaceImport//TODO
    : 'filterPackageNamespaceImport'
    ;

filterPackageMember//TODO
    : 'filterPackageMember'
    ;

filterPackageMemberVisibility//TODO
    : 'filterPackageMemberVisibility'
    ;

visibilityIndicator//TODO
    : 'visibilityIndicator'
    ;

/* Namespace Elements */

memberElement//TODO
    : 'memberElement'
    ;

nonFeatureElement//TODO
    : 'nonFeatureElement'
    ;

featureElement//TODO
    : 'featureElement'
    ;

/* PACKAGES */

package//TODO
    : 'package'
    ;

libraryPackage//TODO
    : 'libraryPackage'
    ;

packageDeclaration//TODO
    : 'packageDeclaration'
    ;

packageBody//TODO
    : 'packageBody'
    ;

elementFilterMember//TODO
    : 'elementFilterMember'
    ;

/* TYPES */

/* Types */

typePrefix//TODO
    : 'typePrefix'
    ;

type//TODO
    : 'type'
    ;

typeDeclaration//TODO
    : 'typeDeclaration'
    ;

specializationPart//TODO
    : 'specializationPart'
    ;

conjugationPart//TODO
    : 'conjugationPart'
    ;

typeRelationshipPart//TODO
    : 'typeRelationshipPart'
    ;

disjoiningPart//TODO
    : 'disjoiningPart'
    ;

unioningPart//TODO
    : 'unioningPart'
    ;

intersectingPart//TODO
    : 'intersectingPart'
    ;

differencingPart//TODO
    : 'differencingPart'
    ;

typeBody//TODO
    : 'typeBody'
    ;

/* Feature Membership */

featureMember//TODO
    : 'featureMember'
    ;

typeFeatureMember//TODO
    : 'typeFeatureMember'
    ;

ownedFeatureMember//TODO
    : 'ownedFeatureMember'
    ;

/* Specialization */

specialization//TODO
    : 'specialization'
    ;

ownedSpecialization//TODO
    : 'ownedSpecialization'
    ;

/* Conjugation */

conjugation//TODO
    : 'conjugation'
    ;

ownedConjugation//TODO
    : 'ownedConjugation'
    ;

/* Disjoining */

disjoining//TODO
    : 'disjoining'
    ;

ownedDisjoining//TODO
    : 'ownedDisjoining'
    ;

/* Unioning, Intersecting and Differencing */

unioning//TODO
    : 'unioning'
    ;

intersecting//TODO
    : 'intersecting'
    ;

differencing//TODO
    : 'differencing'
    ;

/* CLASSIFIERS */

/* Classifiers */

classifier//TODO
    : 'classifier'
    ;

classifierDeclaration//TODO
    : 'classifierDeclaration'
    ;

superclassingPart//TODO
    : 'superclassingPart'
    ;

classifierConjugationPart//TODO
    : 'classifierConjugationPart'
    ;

/* Subclassification */

subclassification//TODO
    : 'subclassification'
    ;

ownedsubclassification//TODO
    : 'ownedsubclassification'
    ;

/* Classifier Conjugation */

classifierConjugation//TODO
    : 'classifierConjugation'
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
    : typePrefix CLASS
    classifierDeclaration typeBody
    ;

/* STRUCTURES */

structure//TODO
    : typePrefix STRUCT
    classifierDeclaration typeBody
    ;

/* ASSOCIATIONS */

association//TODO
    : typePrefix ASSOC
    classifierDeclaration typeBody
    ;

associationStructure//TODO
    : typePrefix ASSOC STRUCT
    classifierDeclaration typeBody
    ;

/* CONNECTORS */

/* Connectors */

connector//TODO
    : featurePrefix CONNECTOR
    (featureDeclaration? valuePart?
    | connectorDeclaration
    )
    typeBody
    ;

connectorDeclaration//TODO
    : binaryConnectorDeclaration | naryConnectorDeclaration
    ;

binaryConnectorDeclaration//TODO
    : (featureDeclaration? FROM | ALL? FROM?)? //isSufficient ?= 'all'
    connectorEndMember TO
    connectorEndMember
    ;

naryConnectorDeclaration//TODO
    : featureDeclaration?
    LBRACE connectorEndMember COMMA
    connectorEndMember
    (COMMA connectorEndMember)*
    RBRACE
    ;

connectorEndMember//TODO
    : connectorEnd
    ;

connectorEnd//TODO
    : //( declaredName = Name ReferencesKeyword )?
    ownedReferenceSubsetting
    ownedMultiplicity?
    ;

/* Binding Connectors */

bindingConnector//TODO
    : featurePrefix BINDING
    bindingConnectorDeclaration typeBody
    ;

bindingConnectorDeclaration//TODO
    : featureDeclaration
    (OF connectorEndMember
    ASSIGN connectorEndMember)?
    | ALL?
    (OF? connectorEndMember
    ASSIGN connectorEndMember)?
    ;

/* Successions */

succession//TODO
    : featurePrefix SUCCESSION
    successionDeclaration typeBody
    ;

successionDeclaration//TODO
    : featureDeclaration
    (FIRST connectorEndMember
    THEN connectorEndMember)?
    | ALL?
    (FIRST connectorEndMember
    THEN connectorEndMember)?
    ;

/* BEHAVIORS */

/* Behaviors */

behavior//TODO
    : typePrefix BEHAVIOR
    classifierDeclaration typeBody
    ;

/* Steps */

step//TODO
    : featurePrefix STEP
    stepDeclaration typeBody
    ;

stepDeclaration//TODO
    : featureDeclaration? valuePart?
    ;

/* FUNCTIONS */

/* Functions */

function//TODO
    : typePrefix FUNCTION
    classifierDeclaration functionBody
    ;

functionBody//TODO
    : SEMI | LBRACE functionBodyPart RBRACE
    ;

functionBodyPart//TODO
    : (nonFeatureMember
    | featureMember
    | aliasMember
    | importRule
    | returnFeatureMember
    )*
    resultExpressionMember?
    ;

returnFeatureMember//TODO
    : memberPrefix RETURN
    featureElement
    ;

resultExpressionMember//TODO
    : memberPrefix // OwnedExpression
    ;

/* Expressions */

expression//TODO
    : featurePrefix EXPR
    expressionDeclaration functionBody
    ;

expressionDeclaration//TODO
    : featureDeclaration? valuePart?
    ;

/* Predicates */

predicate//TODO
    : typePrefix PREDICATE
    classifierDeclaration functionBody
    ;

/* Boolean Expressions */

booleanExpression//TODO
    : featurePrefix BOOL
    expressionDeclaration functionBody
    ;

/* Invariants */

invariant//TODO
    : typePrefix INTERACTION
    classifierDeclaration typeBody
    ;

/* INTERACTIONS */

/* Interactions */

interaction//TODO
    : featurePrefix FLOW itemFlowDeclaration typeBody
    ;

/* Item Flows */

itemFlow//TODO
    : featurePrefix FLOW itemFlowDeclaration typeBody
    ;

successionItemFlow//TODO
    : featurePrefix SUCCESSION FLOW itemFlowDeclaration typeBody
    ;

itemFlowDeclaration//TODO
    : featureDeclaration? valuePart?
    (OF itemFeatureMember)?
    (FROM itemFlowEndMember
    TO itemFlowEndMember)?
    | ALL? //( isSufficient ?= 'all' )?
    itemFlowEndMember TO itemFlowEndMember
    ;

itemFeatureMember//TODO
    : itemFeature
    ;

itemFeature//TODO
    : identification? itemFeatureSpecializationPart valuePart?
    | identification? valuePart
    | ownedFeatureTyping (ownedMultiplicity)?
    | ownedMultiplicity ownedFeatureTyping
    ;

itemFeatureSpecializationPart//TODO
    : (featureSpecialization)+ multiplicityPart? featureSpecialization*
          | multiplicityPart featureSpecialization+
    ;

itemFlowEndMember//TODO
    : itemFlowEnd
    ;

itemFlowEnd//TODO
    : ( itemFlowEndSubsetting )?
    itemFlowFeatureMember
    ;

itemFlowEndSubsetting//TODO
    : //referencedFeature = [SysML::Feature | QualifiedName]
    DOT|
    featureChainPrefix
    ;

featureChainPrefix//TODO
    : 'featureChainPrefix'
//    : (ownedFeatureChaining DOT)+
//    ownedFeatureChaining DOT
    ;

itemFlowFeatureMember//TODO
    : itemFlowFeature
    ;

itemFlowFeature//TODO
    : itemFlowRedefinition
    ;

itemFlowRedefinition//TODO
    : 'itemFlowRedefinition'
    //redefinedFeature = [SysML::Feature|QualifiedName]
    ;

/* METADATA */

metaclass//TODO
    : typePrefix METACLASS
      classifierDeclaration typeBody
    ;

prefixMetadataAnnotation//TODO
    : '#' prefixMetadataFeature
    ;

prefixMetadataMember//TODO
    : '#' prefixMetadataFeature
    ;

prefixMetadataFeature//TODO
    : metadataTyping
    ;

metadataFeature//TODO
    : (prefixMetadataMember)*
    (AT|METADATA) metadataFeatureDeclaration
    (ABOUT annotation
    (COMMA annotation)*
    )?
    metadataBody
    ;

metadataFeatureDeclaration//TODO
    : (identification (DEFINED_BY |TYPED BY))? metadataTyping
    ;

metadataTyping//TODO
    : 'metadataTyping'
    //type = qualifiedName //SysML::Metaclass
    ;

metadataBody//TODO
    : SEMI
    | LBRACE (
        nonFeatureMember
        | metadataBodyFeatureMember
        | aliasMember
        | importRule
        )*
      RBRACE
    ;

metadataBodyFeatureMember//TODO
    : metadataBodyFeature
    ;

metadataBodyFeature//TODO
    : FEATURE? (REDEFINE|REDEFINES)? ownedRedefinition
    featureSpecializationPart? valuePart? metadataBody
    ;

/* EXPRESSIONS */

expressionBody//TODO
    : LBRACE functionBodyPart RBRACE
    ;

