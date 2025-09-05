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

SEMI    : ';';
COMMA   : ',';

NEG     : '--';
PLUS    : '+';
MINUS   : '-';
TIMES   : '*';
RANDOM  : 'random';
POINT   : 'point';

// Keywords
NUMBER: '-'?[0-9]+('.'[0-9]+)?;

// Entry point
program : (expression)* EOF; // 0 eller flere expression til END OF FILE

expression : NEG num1=expression                    // -- expr
	| num1=expression (PLUS|MINUS|TIMES) num2=expression   // expr +|-|* expr
	| RANDOM (range)?                            // ref til range
	| POINT point                                // ref til point
	| NUMBER                                     // NUM
	| LPAREN num1=expression RPAREN              // (expr)
	;
// kan gjøre treet penere i ANTLR Lab ved å legge til en ekstra expression for simpel matte: NUM +|-|* NUM

point : LPAREN num1=expression COMMA num2=expression RPAREN; // (NUM, NUM)
range : LSQUARE num1=expression COMMA num2=expression RSQUARE; // [NUM, NUM]
// kan egentlig endre expression til NUMBER ^, men jeg følger oblig1handout

/* 
point og range hadde orginalt ett tegn 'p'/'r' før kommentaren "Insert point/range",
men i expression.aero så bruker de ikke bokstaven men det står "random".
Derfor har jeg valgt å fjerne tegnene og heller skrive ut slik grammatikken for point og range er.
*/
