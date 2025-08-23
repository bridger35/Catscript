---
defaults:
  layout: two-cols
mdc: true
fonts:
  mono: JetBrains Mono
  sans: Atkinson Hyperlegible
layout: cover
---

# Symbol Tables
## Managing Symbol Scope

---

# Symbol Tables
* Earlier in the course when we were looking into how to parse statements we took a mentioned the idea of a SymbolTable
* Symbol Tables are related to the idea of scoping in programming languages

::right::

```js {*}{lines:true}
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
// a global var
var x = "foo"
```


---

# Symbol Tables
* Earlier in the course when we were looking into how to parse statements we took a mentioned the idea of a SymbolTable
* SymbolTables are related to the idea of scoping in programming languages


::right::

```js {*}{lines:true}
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
// a global var
var x = "foo"
```

---

# Symbol Tables
* Symbol Tables are useful for:
  * Tracking identifiers & their associated attributes
  * Enable scoping & type checking
  * Efficient use of memory space when generating code

::right::

```js {*}{lines:true}
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
// a global var
var x = "foo"
```

---

# Symbol Tables
* The fundamental interface to a symbol table is a _mapping_ of a "symbol" (typically a string) to some sort of value
* This value is often a _type_ of some kind, particularly in statically typed programming languages

::right::

```js {*}{lines:true}
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
// a global var
var x = "foo"
```


---

# Symbol Tables
* We will talk more about scoping in a bit, but in a block-based programming language, like Catscript, the scope of a variable is typically captured by the block of code it is located in

::right::

```js {*}{lines:true}
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
// a global var
var x = "foo"
```


---

# Symbol Tables
* At right, we have a for loop in Catscript that has a variable `x` declared in it
* This variable is _scoped_ to the body of the for statement
* It is then followed by a _global_ variable statement that declares a variable with the same name

::right::

```js {*}{lines:true}
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
// a global var
var x = "foo"
```


---

# Symbol Tables
* Conceptually, how does a symbol table need to work in order to support this pattern?
* Obviously there is a _map_ of symbol name to type information...
* But what else?

::right::

```js {*}{lines:true}
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
// a global var
var x = "foo"
```

---

# Symbol Tables
* The other conceptual idea we need is _a stack_
  * Line 1: global scope
  * Lines 2-4: global scope &rarr; block scope
  * Lines 5-6: global scope

::right::


```js {*}{lines:true}
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
// a global var
var x = "foo"
```


---

# Symbol Tables
* So when a parser hits line 2 in _pushes_ a new scope _on top_ of the global scope
* This block scope (scoped to the for loop) is _another map_ of symbols

::right::

```js {*}{lines:true}
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
// a global var
var x = "foo"
```

---
layout: two-cols-x
---

# Catscript Symbol Table
* In the `CatscriptCompiler` the Symbol Table is called, er, well, `SymbolTable`
* It is used during the _verify_ step to help verify the correctness of Catscript programs
    * Semantic Analysis

::right::

```java
public class SymbolTable {

    LinkedList<Map<String, CatscriptType>> symbolStack = new LinkedList<>();

    public SymbolTable(){
        HashMap<String, CatscriptType> globalScope = new HashMap<>();
        symbolStack.add(globalScope);
    }
    
    // implementation...
}
```

---
layout: two-cols-x
---

# Catscript Symbol Table
* The SymbolTable consists of a `LinkedList` of `Maps`
* The Maps (that is the scopes) are a `String` to a `CatscriptType`

::right::


```java
public class SymbolTable {

    LinkedList<Map<String, CatscriptType>> symbolStack = new LinkedList<>();

    public SymbolTable(){
        HashMap<String, CatscriptType> globalScope = new HashMap<>();
        symbolStack.add(globalScope);
    }
    
    // implementation...
}
```

---
layout: two-cols-x
---

# Catscript Symbol Table
* If we look at the `verify()` function on `CatscriptProgram`, we see this code:
  * Create a new symbol table
  * This is the core symbol table that all the ParseElements in the program will be validated against
  * Pass the symbol table into `validate()` which is common to all ParseElements


::right::

```java
    public void verify() {
        SymbolTable symbolTable = new SymbolTable();
        validate(symbolTable);

        final LinkedList<ParseError> collector = new LinkedList<>();
        collectErrors(collector, this);
        if (collector.size() > 0) {
            throw new ParseErrorException(collector);
        }
    }
```

---
layout: two-cols-x
---

# Catscript Symbol Table
* In the `validate()` method on `CatscriptProgram` we have the following
* First, add all the functions into the symbol table
  * What is the type of a function!?!  More on that later :)
* Then validate all children

::right::

```java
public void validate(SymbolTable symbolTable) {
    registerFunctions(symbolTable);
    if (expression != null) {
        expression.validate(symbolTable);
    } else {
        for (Statement statement : statements) {
            statement.validate(symbolTable);
        }
    }
}
```

---
layout: two-cols-x
---

# Catscript Symbol Table
* What do we do when we call `validate()` on a `VariableStatement`?
  * Check to see if the symbol already exists in the current symbol table
  * If it does: error
  * If not, register it

::right::

```java
public void validate(SymbolTable symbolTable) {
    //TODO: Validate expression
    if (symbolTable.hasSymbol(variableName)) {
        addError(ParseErrorKind.DUPLICATE_NAME, variableName);
    } else {
        // TODO if there is an explicit type, ensure it is correct
        //  if not, infer the type from the right hand side expression
        symbolTable.registerSymbol(variableName, type);
    }
}
```

---
layout: two-cols-x
---

# Catscript Symbol Table
* Let's take a look at the implementations of `hasSymbol()` and `registerSymbol()`

::right::

```java
public void validate(SymbolTable symbolTable) {
    //TODO: Validate expression
    if (symbolTable.hasSymbol(variableName)) {
        addError(ParseErrorKind.DUPLICATE_NAME, variableName);
    } else {
        // TODO if there is an explicit type, ensure it is correct
        //  if not, infer the type from the right hand side expression
        symbolTable.registerSymbol(variableName, type);
    }
}
```

---
layout: two-cols-x
---

# Catscript Symbol Table
* What do we do when we encounter a block, like in a `ForStatement`?
  * We push a new scope at the beginning of the for loop
  * Then we pop it at the end of the loop
  * This ensures that any variables declared within the loop are _local_ to that block

::right::

```java
    public void validate(SymbolTable symbolTable) {
        symbolTable.pushScope();
        //TODO: Ensure variableName not already in symbolTable
        //TODO: Ensure expression type is a listType
        //TODO: Register variable component type in symbol table
        //TODO: Validate statements in body
        symbolTable.popScope();
    }
```

---

# Catscript Symbol Table
* This is the crux of block-based symbol tables
  * A stack of maps of types
  * When you encounter a new block you push the a new map/scope on
  * When you exit a block, you pop that scope off

::right::

```js {*}{lines:true}
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
// a global var
var x = "foo"
```

---

# Symbol Tables
* Now, consider this similar Catscript program to our first one
* This is invalid code despite appearing to be nearly the same
* Why?

::right::

```js {*}{lines:true}
// a global var
var x = "foo"
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
```

---

# Symbol Tables
* Because the scope of the global variable `x` now extends over the `for` loop
* Does that seem intuitive to you?


::right::

```js {*}{lines:true}
// a global var
var x = "foo"
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
```

---

# Symbol Tables
* How is this error detected in the Catscript parser?
  * The value `x` is added to the symbol table _before_ the `for` statement is validated
  * Therefore, `x` is in the global scope when the `for` statement is validated


::right::

```js {*}{lines:true}
// a global var
var x = "foo"
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
```

---

# Symbol Tables
* So, when the `VarStatement` inside the loop is verified, it finds an existing symbol with that name
* Error!


::right::

```js {*}{lines:true}
// a global var
var x = "foo"
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
```

---

# Symbol Tables
* Note that this is a _design choice_ that I made for the CatScript programming language
* What other choices could I have made?


::right::

```js {*}{lines:true}
// a global var
var x = "foo"
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
```

---

# Symbol Tables
* One choice, made by Rust, is variable _masking_, where a local variable masks a variable in th outer scopr
* How would I implement this choice in terms of my SymbolTable and validation?

::right::

```js {*}{lines:true}
// a global var
var x = "foo"
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
```

---

# Scoping
* Symbol Tables are data structures used for managing symbols & scopes during parsing
* Since CatScript has pretty standard block-based scoping a stack of maps works well

::right::

```js {*}{lines:true}
// a global var
var x = "foo"
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
```

---

# Scoping
* There are other types of scoping however!
* Java actually has a fairly complex notion of scopes, with a distinction between static and instance variables
* How does that work?
* Let’s go take a look...

::right::

```js {*}{lines:true}
// a global var
var x = "foo"
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
```

---

# Scoping
* So, in Java we have normal block-based scoping, static scoping and instance scoping
* Are other more exotic types of scoping possible?
* Yep!

::right::

```js {*}{lines:true}
// a global var
var x = "foo"
// a for loop
for (z in [1, 2, 3]) {
    var x = 12
}
```

---
layout: two-cols-x
---

# Dynamic Scoping
* This is code from the programming language Perl
* Perl was a dominant programming language during the early internet
* Fallen on relatively hard times since the rise of Python & Java

::right::

```perl
our $var = "global value";

sub outer {
    local $var = "outer value";  # dynamically scoped
    inner();
    print "In outer: $var\n";
}

sub inner {
    print "In inner: $var\n";
}

outer();
print "In main: $var\n";
```

---
layout: two-cols-x
---

# Dynamic Scoping
* This code will print the following:

```
In inner: outer value
In outer: outer value
In main: global value
```

::right::

```perl
our $var = "global value";

sub outer {
    local $var = "outer value";  # dynamically scoped
    inner();
    print "In outer: $var\n";
}

sub inner {
    print "In inner: $var\n";
}

outer();
print "In main: $var\n";
```

---
layout: two-cols-x
---

# Dynamic Scoping
* This is because `$var` is _dynamically_ bound to the latest value assigned to it
* Early Lisps worked this way as well
* Standard _lexical_ scoping, like we are used to, eventually won out though

::right::

```perl
our $var = "global value";

sub outer {
    local $var = "outer value";  # dynamically scoped
    inner();
    print "In outer: $var\n";
}

sub inner {
    print "In inner: $var\n";
}

outer();
print "In main: $var\n";
```

---

# Dynamic Scoping
* Created by Larry Wall, computer scientist and linguist
* A famously “ugly” programming language, with very terse syntax
* Slogans:
  > "There's more than one way to do it," commonly known as TMTOWTDI
  > "Easy things should be easy and hard things should be possible".

::right::

![](./public/468/larry_wall.png){width=350px}


---

# Thread Local Scoping
* In thread-local scoping you bind a variable’s lifetime to a particular thread
* This can be very useful
* Avoid race conditions: only one value for the thread
* Can be used to keep context around for a given thread and avoid passing around lots of values in parameters

::right::

```java
static final ThreadLocal<Integer> THREAD_LOCAL =
    new ThreadLocal<>();
```

---

# Thread Local Scoping
* Java does not have syntactic support for thread local scoping, but it does have a class, ThreadLocal, that assists in this
* Let’s take a look at how that works...

::right::

```java
static final ThreadLocal<Integer> THREAD_LOCAL =
    new ThreadLocal<>();
```
---

# Summary
* The notion of Symbol Tables & Scoping are closely related
* Block-based scoping can be achieved by using a stack of maps
* There are still decisions to be made even if you follow standard block-based scoping:
  * Shadowing?  Global scope semantics?
* There are also extended notions of scoping, with java's static vs. instance scope being a good example