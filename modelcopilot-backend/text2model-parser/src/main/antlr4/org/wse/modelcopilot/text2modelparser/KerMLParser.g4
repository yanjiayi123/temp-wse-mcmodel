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

