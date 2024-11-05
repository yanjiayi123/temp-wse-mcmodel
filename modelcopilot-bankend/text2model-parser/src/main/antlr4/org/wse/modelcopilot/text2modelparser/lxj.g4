grammar lxj;

import SysmlLexer;

relationshipBody
    : ';'|'{'( ownedRelationship += ownedAnnotation )* '}'
    ;



//------Annotation---------

annotation
    : annotatedElement = []
    ;

owenedAnnotation
    : ownedRelatedElement += annotatingElement
    ;

annotatingMember
    : ownedRelatedElement += annotatingElement
    ;

annotatingElement
    : comment|documentation|textualRepresentation|metadataUsage



//------comment-----------
comment
    : ( COMMENT identification?
      	  (ABOUT ownedRelationship += annotation
      	     ( ',' ownedRelationship += annotation )* )?
      	)?
      	( LOCALE locale = STRING_VALUE )?
      	body = REGULAR_COMMENT
    ;