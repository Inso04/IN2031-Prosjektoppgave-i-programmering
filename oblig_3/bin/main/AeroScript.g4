grammar AeroScript;

@header {
package no.uio.aeroscript.antlr;
}

// Whitespace and comments added
WS           : [ \t\r\n\u000C]+ -> channel(HIDDEN);
COMMENT      : '/*' .*? '*/' -> channel(HIDDEN) ;
LINE_COMMENT : '//' ~[\r\n]* -> channel(HIDDEN) ;

LCURL   : '{';
RCURL   : '}';
LSQUARE : '[';
RSQUARE : ']';
LPAREN  : '(';
RPAREN  : ')';

NEG     : '--';
SEMI    : ';';
COMMA   : ',';
GREATER : '>';

PLUS    : '+';
MINUS   : '-';
TIMES   : '*';

// Define all the elements of the language for the various keywords that you need
RANDOM  : 'random';
POINT   : 'point';

// Keywords
ID: [a-zA-Z_]+; // Allow underscore in ID
NUMBER: [0-9]+('.'[0-9]+)?;

/// Entry point
program : (execution)+ ; // 0 eller flere expression til END OF FILE?

execution : '->'? ID LCURL (statement)* RCURL ('->' ID)?;

statement : action | reaction; // Oblig 3 extention


// Oblig 3 extention
reaction : 'on' event '->' ID;

event : 'obstacle'
    | 'low battery'
    | 'message' LSQUARE ID RSQUARE
    ;
// Oblig 3 extention


action : (acDock 
	| acMove 
	| acTurn 
	| acAscend 
	| acDecend) 
    ('for' timeExp=expression 'seconds' 
	| 'at speed' speedExp=expression)?
	;

acDock : 'return to base';
acMove : 'move' ('to' 'point' point | 'by' NUMBER);
acTurn : 'turn' ('right' | 'left')? 'by' expression;
acAscend : 'ascend by' expression;
acDecend : 'descend by' expression | 'descend to ground';


expression : NEG expression #NegExp
            | left = expression TIMES right = expression #TimesExp
            | left = expression PLUS right = expression #PlusExp
            | left = expression MINUS right = expression #MinusExp
            | NUMBER #NumExp
            | RANDOM (range)? #RangeExp
            | POINT point #PointExp
            | LPAREN expression RPAREN #ParentExp
            ;

point : LPAREN left = expression COMMA right = expression RPAREN ;
range : LSQUARE left = expression COMMA right = expression RSQUARE ;