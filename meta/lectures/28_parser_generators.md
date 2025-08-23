---
defaults:
  layout: two-cols
mdc: true
fonts:
  mono: JetBrains Mono
  sans: Atkinson Hyperlegible
layout: cover
---

![0_msu_title.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/0_msu_title.png)


---
layout: center
---

# Parser Generators
## Instructor: Carson Gross
## carson.gross@montana.edu


---
layout: two-cols
---

## Parser Generators


* In this class we learned the recursive descent algorithm for creating parsers
* It is a wonderful algorithm!
  * Widely used in industry
  * Teaches the recursive nature of grammars in a very clear way
  * Practical and pedagogical!  What's not to like?

::right::
![parser_generators_3.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_3.png)


---
layout: two-cols
---

## Parser Generators


* Turns out that in the vast majority of universities, this technique is not being taught
* Rather, most departments (including Cal and Stanford) focus on Parser Generators

::right::
![parser_generators_2.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_2.png)


---
layout: two-cols
---

## Parser Generators


* Parser generators are programs that take a language specification and generate a parser for that specification
  * Typically the input is
    * A lexical grammar in some sort of Regular Expression

    * A language grammar in some sort of EBNF

::right::
![parser_generators_3.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_3.png)

---
layout: two-cols
---

## Parser Generators


* This is what I learned at Stanford
  * lex - a lexer generator
    * yacc - yet another compiler compiler
    * See here for the gory details: 

https://web.archive.org/web/20220901045121/http://dinosaur.compilertools.net/lex/

::right::
![parser_generators_3.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_3.png)


---
layout: two-cols
---

## Parser Generators


* We are going to discuss another parser generator, ANTLR 

https://www.antlr.org/  

* Another Tool for Language Recognition
  * Created by Terence Parr of USF
  * Licenced under BSD

::right::
![parser_generators_3.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_3.png)

---
layout: two-cols
---

```text
grammar Expr;
prog:   (expr NEWLINE)* ;
expr:   expr ('*'|'/') expr
|   expr ('+'|'-') expr
|   INT
|   '(' expr ')'
;
NEWLINE : [\r\n]+ ;
INT     : [0-9]+ ;
```

::right::
```text
prog:1
  └── expr:2
        ├── expr:3
        │     └── 10
        ├── +
        └── expr:1
              ├── expr:3
              │     └── 20
              ├── *
              └── expr:3
                    └── 30
```

---
layout: two-cols-x
---

## Defining Your Lexer


* Antlr files end with the .g (grammar) extension
* The ‘lexer grammar' tells ANTLR this is a lexer with the name TLexer
  * The name will be used later on in generated java files
* A few options are set on the lexer
  * Including some header code to include in the generated class

::right::
```text {*}{lines:true}
lexer grammar TLexer;

options { 
    language=Java; // Default
    
    // Tell ANTLR to make the generated lexer class extend the
    // the named class, which is where any supporting code and
    // variables will be placed.
    
    superClass = AbstractTLexer;
}

// What package should the generated source exist in?

@header {
    package org.example;
}
```

---
layout: two-cols-x
---

## Defining Your Lexer


* Remember, this will generate a lexer for you, so there are a lot of options to tweak exactly how that class is generated
  * We will look at the generated code in a bit

::right::
```text {*}{lines:true}
lexer grammar TLexer;

options { 
    language=Java; // Default
    
    // Tell ANTLR to make the generated lexer class extend the
    // the named class, which is where any supporting code and
    // variables will be placed.
    
    superClass = AbstractTLexer;
}

// What package should the generated source exist in?

@header {
    package org.example;
}
```


---
layout: two-cols-x
---

## Defining Your Lexer


* Next we have token definition
* This is a mix of regular expressions, character literals and directives
  * The `{skip();}` directive tells the tokenizer to not include the given token in the output stream
* Note also the support for fragments, which are not part of the lexical grammar but are used in other rules

::right::
```text {*}{lines:true}
ADD :   '+' ;
SEMI:   ';' ;

ID  :   ('a'..'z'|'A'..'Z'|'_') ('a'..'z'|'A'..'Z'|'0'..'9'|'_')*
    ;
INT :   '0'..'9'+
    ;
COMMENT
    :   '//' ~('\n'|'\r')* '\r'? '\n' {skip();}
    |   '/*' ( options {greedy=false;} : . )* '*/' {skip();}
    ;
    
WS  :   ( ' '
        | '\t'
        | '\r'
        | '\n'
        ) {skip();}
    ;
STRING
    : '"' ( ESC_SEQ | ~('\\'|'"') )* '"'
    ;
    
fragment
HEX_DIGIT : ('0'..'9'|'a'..'f'|'A'..'F');
```


---
layout: two-cols-x
---

## Defining Your Lexer


* Pretty ugly in my opinion, but this is what you have to do to generate a lexer

::right::
```text {*}{lines:true}
ADD :   '+' ;
SEMI:   ';' ;

ID  :   ('a'..'z'|'A'..'Z'|'_') ('a'..'z'|'A'..'Z'|'0'..'9'|'_')*
    ;
INT :   '0'..'9'+
    ;
COMMENT
    :   '//' ~('\n'|'\r')* '\r'? '\n' {skip();}
    |   '/*' ( options {greedy=false;} : . )* '*/' {skip();}
    ;
    
WS  :   ( ' '
        | '\t'
        | '\r'
        | '\n'
        ) {skip();}
    ;
STRING
    : '"' ( ESC_SEQ | ~('\\'|'"') )* '"'
    ;
    
fragment
HEX_DIGIT : ('0'..'9'|'a'..'f'|'A'..'F');
```


---
layout: two-cols-x
---

## Generated Code


* All of this will generate a class, org.example.TLexer, that can be used to tokenize a program
* Let's go look at that code...

::right::
```text {*}{lines:true}
ADD :   '+' ;
SEMI:   ';' ;

ID  :   ('a'..'z'|'A'..'Z'|'_') ('a'..'z'|'A'..'Z'|'0'..'9'|'_')*
    ;
INT :   '0'..'9'+
    ;
COMMENT
    :   '//' ~('\n'|'\r')* '\r'? '\n' {skip();}
    |   '/*' ( options {greedy=false;} : . )* '*/' {skip();}
    ;
    
WS  :   ( ' '
        | '\t'
        | '\r'
        | '\n'
        ) {skip();}
    ;
STRING
    : '"' ( ESC_SEQ | ~('\\'|'"') )* '"'
    ;
    
fragment
HEX_DIGIT : ('0'..'9'|'a'..'f'|'A'..'F');
```


---
layout: two-cols
---

## Generated Code


* All of this will generate a class, org.example.TLexer, that can be used to tokenize a program
* Let's go look at that code...

::right::
![parser_generators_2.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_2.png)


---
layout: two-cols
---

## Creating A Parser


* Creating a generated parser is similar, using the “parser grammar” directive and again, giving it a name
* This includes some configuration variables like what the super class for the parser should be, etc.

::right::
![parser_generators_7.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_7.png)


---
layout: two-cols
---

## Creating A Parser


* Again, you have a header to allow you to inject additional code in the generated class
* Then you have a series of EBNF-like rules
  * Focus on the last two
  * This is the basic additive expression
  * addExpr is the equivalent to our primary expression

::right::
![parser_generators_8.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_8.png)


---
layout: two-cols
---

## Creating A Parser


* Note that the vertical bar as usual represents a choice between various alternatives
* addExpr can be an ID, INT or STRING
* Note that all of these are token types, taken from the token grammar

::right::
![parser_generators_8.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_8.png)


---
layout: two-cols
---

## Creating A Parser


* Given this code, Antlr will generate a parser for us
* Let's go take a look at it...

::right::
![parser_generators_8.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_8.png)


---
layout: two-cols
---

## Creating A Parser


* Given this code, Antlr will generate a parser for us
* Let's go take a look at it...

::right::
![parser_generators_2.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_2.png)


---
layout: two-cols-x
---

## Using A Generated Parser


* OK, given all this, how do we use this generated parser?
* Actually pretty similarly to how we use the Catscript parser:
  * Create a tokenizer
  * Set the source into it
  * Get a token stream (or array)
  * Pass it to the parser

::right::
```java {*}{lines:true}
TLexer lexer = new TLexer();

String source = args[0]

System.out.println("source: " + source);

lexer.setCharStream(new ANTLRStringsStream(source));

CommonTokenStream tokens = new CommonTokenStream(lecer);

Tree tree = parseSource(tokens);

printTree(tree, 0); //depth = 0
```

---
layout: two-cols
---

## Using A Generated Parser


* The parser takes the generated tokens and then you invoke the root rule (in this case the a() rule) to get the results
* We then get the Abstract Syntax Tree out of the result

::right::
![parser_generators_11.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_11.png)


---
layout: two-cols
---

## Using A Generated Parser


* We can go ahead and print out the tree in our demo
* Note that unlike in Catscript, the visitor pattern would be useful here:
  * We do not have great control over the generated classes, so we need a technique for working with a tree that we don't control
  * The visitor pattern is that technique

::right::
![parser_generators_11.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_11.png)


---
layout: two-cols
---

## Using A Generated Parser


* This is one reason why the parser world is big on the visitor pattern
  * I was a little surprised that the Crafting Interpreters book recommended it, given it used recursive descent

::right::
![parser_generators_11.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_11.png)


---
layout: two-cols
---

## Using A Generated Parser


* Let's write a tree-walk interpreter together…
  * DEMO

::right::
![parser_generators_11.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_11.png)


---
layout: two-cols
---

## Using A Generated Parser


* So, that's parser generators, and that's how most people learn about parsing these days
* What's good about it?
  * It's less written code than doing it all by hand
  * Certainly less infrastructure to get right

::right::
![parser_generators_11.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_11.png)


---
layout: two-cols
---

## Using A Generated Parser


* What's bad about it?
  * Pretty far from the metal
  * Obscure syntax for things that are obvious when you do it by hand
  * Doesn't give students a good feel for the recursive nature of grammars
  * Not used very much in industry!

::right::
![parser_generators_11.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_11.png)


---
layout: two-cols
---

## Using A Generated Parser


* Oh, one more thing...
  * Parser generators are much beloved by academics because they are so complicated that they generate an endless stream of papers

::right::
![parser_generators_11.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_11.png)


---
layout: two-cols
---

## Using A Generated Parser


* Oh, one more thing...
  * Parser generators are much beloved by academics because they are so complicated that they generate an endless stream of papers

::right::
![parser_generators_2.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_2.png)


---
layout: two-cols
---

## Conclusion


* OK, so that's parser generators
* I hope you can appreciate how much better recursive descent is, at least from a learning perspective
* It turns out that production parser are also almost always recursive descent too

::right::
![parser_generators_12.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/parser_generators_12.png)


---
layout: two-cols
---
* Frequently asked antler questions
  * https://github.com/antlr/antlr4/blob/master/doc/faq/index.md
---
layout: end
---

