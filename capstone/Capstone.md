<!--- ****************************************************
CSCI 468 Capstone Template

This file provides a template Markdown file for you to write
your capstone documentation in.  You can generate this file
into a PDF in the /capstone/portfolio directory by running 
the csci468.capstone.GenCapstone.main() method.

The capstone must be completed by the Friday before finals week.

See the individual sections for more instructions

**************************************************** -->

<div style="text-align:center; padding-top: 200px">
  <h1>Capstone Documentation</h1>
  <h2>Bridger Foran, Matthew Ivankovich</h2>
</div>

<div style="page-break-after: always;text-align:center">~ CSCI 468: Compilers ~</div>

# Section 1: Program

Please see the zipped source code & specification in [source.zip](./source.zip)

<div style="page-break-after: always;text-align:center"></div>

# Section 2: Teamwork

Team Member 1 (Bridger Foran): Implementor

Primary Contributions: Responsible for 100% of the compiler implementation, including the Tokenizer, Parser, Semantic Analysis, and Bytecode Generation (using the ASM library). Implemented all core language features such as functions, control flow, type checking, and the Java class generation backend.

Time Estimate: 95% (Implementation and Debugging)

Team Member 2 (Matthew Ivankovich): Tester & Documentor

Primary Contributions: Responsible for maintaining the test suite (`csci468.partner.PartnerTests`) and writing the technical documentation/user guide for the Catscript language.

Time Estimate: 5% (Testing and Documentation)



<div style="page-break-after: always;text-align:center"></div>

# Section 3: Design Pattern

In our project, we implemented the [Memoization Pattern](https://en.wikipedia.org/wiki/Memoization) in
`csci468.parser.CatscriptType.getListType()`. Catscript frequently utilizes list types (`e.g., list<int>, list<string>`). Without memoization, every time the compiler encounters a type declaration like `list<int>`, it might be tempted to instantiate a new ListType object wrapping the int type. In a program with many variables or function parameters, this would result in redundant object creation.

We implemented a listType field directly on the CatscriptType class. When getListType() is called on a type instance (e.g., CatscriptType.INT):
1. We check if the listType field is null.

2. If it is null, we create a new ListType that wraps the current component type and assign it to the field.

3. If it is not null, we simply return the previously created instance.

This guarantees that for any specific primitive or object type, only one corresponding ListType instance ever exists in memory. This reduces the memory footprint and allows us to perform fast equality checks on complex types.
<div style="page-break-after: always;text-align:center"></div>

# Section 4: Technical Writing/Catscript Guide

Catscript is a statically typed scripting language that runs on the Java Virtual Machine. It supports standard imperative programming constructs including variables, loops, conditionals, functions, and dynamic lists.

1. Type System

Catscript is statically typed with a small but versatile type system:

int: A 32-bit signed integer (e.g., 1, 42, -5).

string: A sequence of characters (e.g., "Hello World").

bool: A boolean value (true or false).

list<T>: A dynamic list of elements of type T (e.g., list<int>, list<string>).

object: A generic top-level type that can hold any value.

null: Represents the absence of a value.


2. Language Features

Variables

Variables are declared using the var keyword. Types can be inferred from the assignment or declared explicitly.

```js
var x = 10                // Implicitly typed as int
var y : string = "Hello"  // Explicitly typed as string
var z : list<int> = [1, 2, 3]
```

Control Flow

Catscript supports standard control structures:

If/Else Statements

```js
if (x > 5) {
print("Greater than 5")
} else {
print("Less or equal")
}
```

Loops
```js
// While Loop
while (x > 0) {
x = x - 1
}

// For Loop (Iterating over lists)
for (item in [10, 20, 30]) {
print(item)
}
```

Functions

Functions can be defined with or without explicit argument types and return types.
```js
// No explicit argument type, Void return (implicit)
function foo(x) {
print(x)
}
foo(1)

// Explicit argument type, Void return
function foo(x : object) {
print(x)
}
foo(1)

// No arguments, Explicit return type
function foo() : bool {
return true
}
print(foo())
```


Built-in Features
```js
print("Hello")           // Basic print function
parseInt("12", 10)       // Parses string into user specified base number
length("hello")          // Returns length of string (5)
length([1, 2, 3, 4])     // Returns size of list (4)
```

3. Catscript Grammar (EBNF)
```
catscript_program = expression | { program_statement };

program_statement = statement |
function_declaration;

statement = for_statement |
while_statement |
if_statement |
print_statement |
variable_statement |
assignment_statement |
return_statement |
function_call_statement;

for_statement = 'for', '(', IDENTIFIER, 'in', expression ')',
'{', { statement }, '}';

while_statement = 'while', '(', expression ')',
'{', { statement }, '}';

if_statement = 'if', '(', expression, ')', '{',
{ statement },
'}' [ 'else', ( if_statement | '{', { statement }, '}' ) ];

print_statement = 'print', '(', expression, ')'

variable_statement = 'var', IDENTIFIER,
[':', type_expression, ] '=', expression;

function_call_statement = function_call;

assignment_statement = IDENTIFIER, '=', expression;

function_declaration = 'function', IDENTIFIER, '(', parameter_list, ')' +
[ ':' + type_expression ], '{',  { statement },  '}';

parameter_list = [ parameter, {',' parameter } ];

parameter = IDENTIFIER [ , ':', type_expression ];

return_statement = 'return' [, expression];

expression = equality_expression;

equality_expression = comparison_expression { ("!=" | "==") comparison_expression };

comparison_expression = additive_expression { (">" | ">=" | "<" | "<=" ) additive_expression };

additive_expression = factor_expression { ("+" | "-" ) factor_expression };

factor_expression = unary_expression { ("/" | "*" | "%") unary_expression };

unary_expression = ( "not" | "-" ) unary_expression | index_expression;

index_expression = primary_expression { '[' expression ']' }

primary_expression = IDENTIFIER | STRING | INTEGER | "true" | "false" | "null"|
list_literal | function_call | "(", expression, ")"

list_literal = '[', expression,  { ',', expression } ']';

function_call = IDENTIFIER, '(', argument_list , ')';

argument_list = [ expression , { ',' , expression } ]

type_expression = 'int' | 'string' | 'bool' | 'object' | 'list' [, '<' , type_expression, '>']
```


4. Example Program

```js
var nums : list<int> = [1, 2, 3, 4, 5]
var total : int = 0

for (n in nums) {
total = total + n
}


print(total)  // prints 15
```


<div style="page-break-after: always;text-align:center"></div>

# Section 5: UML



<img src="sequence-diagram.png" width="100%">

And here is the code from <https://sequencediagram.org>.

```
title Parsing "8+1 >= 9"

parseExpression()->parseEqualityExpression():
parseEqualityExpression()->parseComparisonExpression():

note over parseComparisonExpression(): Parse LHS "8+1"
parseComparisonExpression()->parseAdditiveExpression():
parseAdditiveExpression()->parseFactorExpression():
parseFactorExpression()->parseUnaryExpression():
parseUnaryExpression()->parseIndexExpression():
parseIndexExpression()->parsePrimaryExpression():
parsePrimaryExpression()-->parseIndexExpression(): Returns Int(8)
parseIndexExpression()-->parseUnaryExpression():
parseUnaryExpression()-->parseFactorExpression():
parseFactorExpression()-->parseAdditiveExpression():

note over parseAdditiveExpression(): Operator "+" detected
parseAdditiveExpression()->parseFactorExpression():
parseFactorExpression()->parseUnaryExpression():
parseUnaryExpression()->parseIndexExpression():
parseIndexExpression()->parsePrimaryExpression():
parsePrimaryExpression()-->parseIndexExpression(): Returns Int(1)
parseIndexExpression()-->parseUnaryExpression():
parseUnaryExpression()-->parseFactorExpression():
parseFactorExpression()-->parseAdditiveExpression():
note over parseAdditiveExpression(): Returns Additive(8+1)
parseAdditiveExpression()-->parseComparisonExpression():

note over parseComparisonExpression(): Operator ">=" detected

note over parseComparisonExpression(): Parse RHS "9"
parseComparisonExpression()->parseAdditiveExpression():
parseAdditiveExpression()->parseFactorExpression():
parseFactorExpression()->parseUnaryExpression():
parseUnaryExpression()->parseIndexExpression():
parseIndexExpression()->parsePrimaryExpression():
parsePrimaryExpression()-->parseIndexExpression(): Returns Int(9)
parseIndexExpression()-->parseUnaryExpression():
parseUnaryExpression()-->parseFactorExpression():
parseFactorExpression()-->parseAdditiveExpression():
parseAdditiveExpression()-->parseComparisonExpression():

note over parseComparisonExpression(): Returns Comparison((8+1) >= 9)
parseComparisonExpression()-->parseEqualityExpression():
parseEqualityExpression()-->parseExpression():
```

<div style="page-break-after: always;text-align:center"></div>

# Section 6: Design Trade-offs

We chose to implement a handwritten recursive descent parser for the Catscript compiler over utilizing a parser generator. 
This decision allowed us to gain direct, firsthand experience with the core mechanics of LL parsing and the recursive nature of the parser, thereby deepening our technical understanding of compilation fundamentals. 
The resulting implementation code is significantly more straightforward and human-readable, with its structure directly mirroring the language's grammar. 
This design provided superior control over debugging and error reporting, enabling simple step-through analysis and the creation of precise, custom error messages. 
Furthermore, the handwritten approach is an industry standard, employed by major production compilers (e.g., GCC, Clang, Rust, Go), making the knowledge directly applicable to real-world development. 
Conversely, while a parser generator would have required less coding by automatically producing the lexer and parser, it yields unreadable generated code. 
Generators do offer advantages, such as producing a single-source declarative grammar usable by external tools (like syntax highlighters), and supporting rapid prototyping or highly complex grammars. 
Ultimately, we favored the handwritten recursive descent parser for its code readability, debugging capability, and intrinsic learning potential over the rapid development speed of a generator. 
This focus ensured we mastered the core mechanisms of compilation and produced a codebase that is straightforward and aligns with modern industry practices.
<div style="page-break-after: always;text-align:center"></div>

# Section 7: Software Development Life Cycle Model

We used [Test Driven Development](https://en.wikipedia.org/wiki/Test-driven_development) as our
life cycle model, which significantly increased code quality by requiring us, the developers, to thoroughly think through the design and specifications before implementation. 
This rigorous, test-first approach naturally resulted in cleaner, more modular, and loosely coupled components. 
Furthermore, the comprehensive test suite served as verifiable, living documentation for the language features, allowing the Implementor to safely optimize, refactor, or restructure large parts of the codebase without fear of introducing regression bugs. 
Since testing was done at the unit level for each stage of the compiler, bugs were discovered and fixed immediately upon introduction, resolving issues when they were cheapest to address. 
However, TDD did present trade-offs: the continuous cycle of adjusting code to pass tests sometimes felt like a bottleneck, contributing to slower initial development. 
Additionally, while effective for unit logic, TDD can lose effectiveness for proving correctness of high-level system architecture or performance optimization, and there is always a risk of wasting time by over-testing simple logic or, conversely, missing critical edge cases if tests are not exhaustive. 
For the partner component of the project, we coordinated by developing and exchanging tests asynchronously using a black-box testing methodology. 
This external, third-party testing approach prevented any developer bias from shaping the tests, thus ensuring true quality assurance of the compiler implementation. 
The main drawback of this asynchronous method was that it prevented either partner from collaboratively developing targeted tests for weak spots or obscure edge cases that might have been collectively overlooked.

