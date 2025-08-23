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

# Evaluating Expressions
## Instructor: Carson Gross
## carson.gross@montana.edu


---
layout: two-cols
---

## Last Lecture


* OK!  We are now parsing tokenizing and parsing expressions!
* Now it's time to start doing something with these parsed expressions: turning them into actual computation

::right::
![syntax_trees_1.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/syntax_trees_1.png)


---
layout: two-cols
---

## Last Lecture


* We are going to do this three different ways:
  * Evaluation (easy)
  * Transpiling to Javascript (pretty easy)
  * Compiling to JVM bytecode (kinda hard)
* We'll look at evaluation today
* Since we are only handling expressions right now, this will be pretty easy...

::right::
![syntax_trees_1.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/syntax_trees_1.png)


---
layout: two-cols
---

## The Visitor Pattern...


* The book uses the visitor pattern to implement the evaluator
* I don't see a big advantage to doing this
  * More complicated
  * With a modern IDE, navigation of elements is fast enough...

::right::
![syntax_trees_1.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/syntax_trees_1.png)


---
layout: two-cols-x
---

## The Visitor Pattern...


* Instead, we are going to have an evaluate() method that is implemented by all Expression objects
* The base class throws an Unsupported Op exception
  * Not a great pattern in general, but makes the tests nice

::right::
```java {*}{lines:true}
public abstract class Expression extends ParseElement {

    public Object evaluate(CatscriptRuntime runtime) {
        throw new UnsupportedOperationException(
                "evaluate needs to be implemented for "
                        + this.getClass().getName());
    }
```

---
layout: two-cols-x
---

## Evaluating Literals


* Literal expressions are literal values encoded directly in the programming language
* Catscript has a few more literals than Lox
  * Strings
  * Integers
  * Booleans
  * Null
  * List literals

::right::
```java {*}{lines:true}
public abstract class Expression extends ParseElement {

    public Object evaluate(CatscriptRuntime runtime) {
        throw new UnsupportedOperationException(
                "evaluate needs to be implemented for "
                        + this.getClass().getName());
    }
```

---
layout: two-cols-x
---

## Evaluating Literals


* Let's look at IntegerLiteralExpression#evaluate() 
* Pretty darned simple!  All you have to do is return the integer value that you parsed!

::right::
```java {*}{lines:true}
//==============================================================
// Implementation
//==============================================================

@Override
public Object evaluate(CatscriptRuntime runtime) {
    return value;
}

@Override
public void transpile(StringBuilder javascript) {
    javascript.append(value);
}

@Override
public void compile(ByteCodeGenerator code) {
    super.compile(code);
}
```

---
layout: two-cols-x
---

## Evaluating Literals


* This makes sense when you think about it: we've already done the hard work turning the string into an integer value
* Now we just need to return it for the runtime to work with…
* Website demo...

::right::
```java {*}{lines:true}
//==============================================================
// Implementation
//==============================================================

@Override
public Object evaluate(CatscriptRuntime runtime) {
    return value;
}

@Override
public void transpile(StringBuilder javascript) {
    javascript.append(value);
}

@Override
public void compile(ByteCodeGenerator code) {
    super.compile(code);
}
```

---
layout: two-cols-x
---

## Evaluating Literals


* What about the boolean literal?
* Null literal?
* OK what about that list literal?
  * Left as an exercise for you to figure out

::right::
```java {*}{lines:true}
//==============================================================
// Implementation
//==============================================================

@Override
public Object evaluate(CatscriptRuntime runtime) {
    return value;
}

@Override
public void transpile(StringBuilder javascript) {
    javascript.append(value);
}

@Override
public void compile(ByteCodeGenerator code) {
    super.compile(code);
}
}
```

---
layout: two-cols
---

## Evaluating Parentheses


* OK, so that's literals
* What about parens?
* Pretty easy: just return the value that the enclosed expression evaluates to
  * This isn't magic kids!

::right::
```java {*}{lines:true}
@Override
public Object evaluate(CatscriptRuntime runtime) {
    return expression.evaluate(runtime);
}

@Override
public void transpile(StringBuilder javascript) {
    javascript.append("(");
    expression.transpile(javascript);
    javascript.append(")");
}

@Override
public void compile(ByteCodeGenerator code) {
    expression.compile(code);
}
```

---
layout: two-cols
---

## Evaluating Parentheses


* Side Note: Some parsers don't define tree nodes for parentheses. Instead, when parsing a parenthesized expression, they simply return the node for the inner expression.

::right::
```java {*}{lines:true}
@Override
public Object evaluate(CatscriptRuntime runtime) {
    return expression.evaluate(runtime);
}

@Override
public void transpile(StringBuilder javascript) {
    javascript.append("(");
    expression.transpile(javascript);
    javascript.append(")");
}

@Override
public void compile(ByteCodeGenerator code) {
    expression.compile(code);
}
```

---
layout: two-cols
---

## Unary Expressions


* Unary expressions are expressions with a single "argument" expression
  * `if(not false)` `{ … }`
  * `var x = -3`
* Currently, the unary expression doesn't have an implementation
  * You are gonna have to figure this one out!

::right::
```java
@Override
public Object evaluate(CatscriptRuntime runtime) {
    return super.evaluate(runtime);
}
```

---
layout: two-cols
---

## Unary Expressions


* However, the book makes it pretty clear how to do this
* Evaluate the right hand side
* Apply the operator to that value
  * NB: I don't like using the switch statement as much as the author does.  I am an “if” statement guy.

::right::
<<<@/snippets/evaluating_expressions_5.java

---
layout: two-cols-x
---

## Binary Expressions


* Binary expressions are expressions that have two “arguments”
  * Typically a right hand side (rhs) and a left hand side (lhs)
* Here is the AdditiveExpression evaluation

::right::
<<<@/snippets/evaluating_expressions_7.java

---
layout: two-cols-x
---

## Binary Expressions


* Once again, pretty simple, right?
  * Evaluate the left hand side
  * Evaluate the right hand side
  * Apply the operator to the values
* Note that in CatScript and Lox we also allow string concatenation with the ‘+' operator

::right::
<<<@/snippets/evaluating_expressions_7.java

---
layout: two-cols-x
---

## Binary Expressions


* The book handles the string concatenation dynamically 
* The runtime type of the values is inspected to determine the semantics of the `+` operator

::right::
<<<@/snippets/evaluating_expressions_7.java

---
layout: two-cols-x
---

## Binary Expressions


* You are allowed to do the same thing for CatScript 
* However, it is important to understand a crucial difference between CatScript and Lox:
  * Catscript is statically typed

::right::
<<<@/snippets/evaluating_expressions_7.java

---
layout: two-cols-x
---

## Static Type Information


* When you are done with the CatScript parser, you will know what the type of the lhs and rhs are 
* You can use this type information to determine what operation to perform

::right::
<<<@/snippets/evaluating_expressions_7.java

---
layout: two-cols-x
---

## Static Type Information


* By using static compile time information, the semantics of addition end up being much more stable and easy to reason about

::right::
<<<@/snippets/evaluating_expressions_7.java

---
layout: two-cols-x
---

## Static Type Information


* The book makes a big deal about runtime type-checking
* With CatScript, we don't have to worry about runtime types as much
  * We can know if a rhs or lhs has the appropriate type for a given operation
* This knowledge can boost runtime performance significantly

::right::
<<<@/snippets/evaluating_expressions_8.java

---
layout: two-cols
---

## Programs


* There is one other parse element I'd like to discuss because it is unique: the CatScriptProgram Statement 
* What's interesting about this parse element is that it can enclose either an expression or a list of statements

::right::
<<<@/snippets/evaluating_expressions_9.java

---
layout: two-cols
---

## Programs


* If a program consists only of an expression, then that expression is evaluated and printed 
* Otherwise all the statements of the program are executed in order
  * We will talk more about Statement evaluation later...

::right::
<<<@/snippets/evaluating_expressions_9.java

---
layout: two-cols
---

## Programs


* By this mechanism, you can type either an expression or a program of statements into the webapp, parse it and evaluate it 
* Pretty cool!

::right::
<<<@/snippets/evaluating_expressions_9.java

---
layout: two-cols
---

## Programs


* Note that we have an entire programming language: scanning, parsing, and execution! 
* Congratulations, you now know how to make a programming language!

::right::
![evaluating_expressions_10.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/evaluating_expressions_10.png)


---
layout: end
---

