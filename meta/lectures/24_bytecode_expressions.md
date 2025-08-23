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

# Byte Code 2 - Expressions
## Instructor: Carson Gross
## carson.gross@montana.edu


---
layout: two-cols
---

## Last Time


* In our last lecture we began looking at bytecode in Java
* We ended by looking at a how a simple addition looks in the JVM

---
layout: two-cols
---

## Bytecode


* Here is what the simple example we looked at from Java looked like
* Two instructions to load integers onto the operand stack

::right::
![jvm_bytecode_4.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_4.png)


---
layout: two-cols
---

## Bytecode


* An IADD to add them
  * Consumes the two integers on the operand stack
  * Does the addition
  * Pushes the result onto the operand stack
* An IRETURN to return an integer
  * Consumes the value on the operand stack
  * Places it in the return slot for the current activation frame

::right::
![jvm_bytecode_4.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_4.png)


---
layout: two-cols
---

## Generating Bytecode


* And here we have the simplified code for generating code with the Catscript compiler infrastructure
* When we compile an additive expression, we first compile the two sides of the expression
* Then we add an Addition or Subtraction expression

::right::
```java {*}{lines:true}
 @Override
    public void compile(ByteCodeGenerator code) {
        getLeftHandSide().compile(code);
        getRightHandSide().compile(code);
        if (isAdd()) {
            code.iAdd();
        } else {
            code.iSub();
        }
    }
```

---
layout: two-cols
---

## Generating Bytecode


* Pretty simple, and most of the binary expressions will work the same way
* There is one trick here, however:
  * The + operator is overloaded to include string concatenation
  * !!!
* What does string concatenation look like?

::right::
```java {*}{lines:true}
 @Override
    public void compile(ByteCodeGenerator code) {
        getLeftHandSide().compile(code);
        getRightHandSide().compile(code);
        if (isAdd()) {
            code.iAdd();
        } else {
            code.iSub();
        }
    }
```


---
layout: two-cols-x
---

## Generating Bytecode


* We want the code at top right (which is valid Java and Catscript) to compile into the java code at bottom
* String.valueOf() handles nulls for us
* .concat() does the actual concatenation

::right::
```java {*}{lines:true}
var x = "hello +" + "strings";

String foo = String.valueOf("hello ").concat(String.valueOf("strings"));

```

---
layout: two-cols
---

## Generating Bytecode


* The bytecode for this looks a little different
* We use LDC to load a constant onto the op stack
* We then issue an INVOKESTATIC instruction to invoke a static method
* The funky stuff to the right of the instruction is the method signature

::right::

![jvm_bytecode_2_12.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_12.png)

---
layout: two-cols
---

## Method Signatures


* A method signature is just a unique identifier for a given method in the JVM, but it uses a somewhat strange syntax
* NOTE: It's JUST A FORMAT don't freak out
* You'll get used to it

::right::
![jvm_bytecode_2_6.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_6.png)


---
layout: two-cols
---

## Method Signatures


* OK, so, let's pick this apart
* A method signature starts with the class or interface that the method is on
* In this case, java.lang.String
* However, it uses the internal name of the class, which uses slashes rather than dots
  * It's just a format

::right::
![jvm_bytecode_2_6.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_6.png)


---
layout: two-cols
---

## Method Signatures


* Next there is a ‘.' followed by the method name
* This is then followed by type information
  * The parameter types
  * The return type of the function

::right::
![jvm_bytecode_2_6.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_6.png)


---
layout: two-cols
---

## Method Signatures


* The next section is the types of the parameters, which uses a slightly different format
* Parameters are surrounded by parenthesis and followed by a return type
* The parameter types are specified in a pretty strange syntax
  * But keep in mind: it's just another format

::right::
![jvm_bytecode_2_6.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_6.png)


---
layout: two-cols
---

## Method Signatures


* The L signifies (this is a non-primitive  and non-array)
  * Followed by the “internal” name of the class
  * Then followed by a semicolon
* String.valueOf() takes an object
* String.concat() takes another string

::right::
![jvm_bytecode_2_6.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_6.png)


---
layout: two-cols
---

## Method Signatures


* The primitives are single characters:
  * B – byte
  * C – char
  * D – double
  * F – float
  * I – int
  * J – long
  * S – short
  * V – void
  * Z – boolean

::right::
![jvm_bytecode_2_7.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_7.png)


---
layout: two-cols
---

## Method Signatures


* Here we are invoking two methods on a String:
  * indexOf()
  * contains()
* Note that indexOf() takes an integer (really a char)
* Contains takes a CharSequence and returns a boolean (Z)

::right::
![jvm_bytecode_2_7.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_7.png)


---
layout: two-cols
---

## Method Signatures


* With the primitive types, there is no semicolon after them
* So the method at right would end up with the signature at bottom
* The (II) indicates two integers
  * lol… lmao

::right::
![jvm_bytecode_2_8.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_8.png)


---
layout: two-cols
---

## Method Signatures


* Arrays use yet another special syntax, with a preceding `[` character
* Here we have an array of objects
* An array of integers would be \[I
* Thankfully we don't use arrays in Catscript, so you don't need to worry about it

::right::
```java {*}{lines:true}
Object[] myArray = new Object[]{1, 2,3};
Object[] copy = Arrays.copyOf(myArray, 3);
```

![jvm_bytecode_2_10.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_10.png)


---
layout: two-cols-x
---

## Generating Bytecode


* OK, so now we (kinda) know how to specify a method name to invoke
* Recall
  * the catscript code
  * The equivalent java code
  * The bytecode for the equivalent java code

::right::
```java {*}{lines:true}
var x = "hello " + "strings";

String foo = String.valueOf("Hello ").concat(String.valueOf("strings"));
```

![jvm_bytecode_2_12.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_12.png)


---
layout: two-cols-x
---

## Generating Bytecode


* What's the difference between INVOKESTATIC and INVOKEVIRTUAL?

::right::
```java {*}{lines:true}
var x = "hello " + "strings";

String foo = String.valueOf("Hello ").concat(String.valueOf("strings"));
```

![jvm_bytecode_2_12.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_12.png)

---
layout: two-cols-x
---

## Generating Bytecode


* INVOKESTATIC will look up a static method and invoke it with no `this` pointer
* INVOKEVIRTUAL will expect an object on the op stack to “invoke” the method on

::right::
```java {*}{lines:true}
var x = "hello " + "strings";

String foo = String.valueOf("Hello ").concat(String.valueOf("strings"));
```

![jvm_bytecode_2_12.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_12.png)


---
layout: two-cols-x
---

## Generating Bytecode


* Both instructions expect the arguments to the method to be on the operand stack
* String.valueOf(“hello ”)
  * Load the constant “hello ”
  * Invoke static String.valueOf
  * Result is left on the op stack
* String.valueof(“strings”)
  * Same deal, now operand stack has “hello ” and “strings” on it

::right::
```java {*}{lines:true}
var x = "hello " + "strings";

String foo = String.valueOf("Hello ").concat(String.valueOf("strings"));
```

![jvm_bytecode_2_12.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_12.png)


---
layout: two-cols-x
---

## Generating Bytecode


* Next we issue an INVOKEVIRTUAL call to String.concat, an instance method
* This method takes one parameters, but also requires a “this”
* Remember, the stack is:   “hello “ “strings”

::right::
```java {*}{lines:true}
var x = "hello " + "strings";

String foo = String.valueOf("Hello ").concat(String.valueOf("strings"));
```

![jvm_bytecode_2_12.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_12.png)


---
layout: two-cols-x
---

## Generating Bytecode


* “hello “ becomes the this pointer in the method invocation
* “Strings” becomes the argument to the function
* The return value is the concatenated values, left in place of the two consumed values on the stack

::right::
```java {*}{lines:true}
var x = "hello " + "strings";

String foo = String.valueOf("Hello ").concat(String.valueOf("strings"));
```

![jvm_bytecode_2_12.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_12.png)


---
layout: two-cols-x
---

## Generating Bytecode


* So we have consumed two values and left a single value, the concatenated string, in its place
* Not unlike binary operators in this case

::right::
```java {*}{lines:true}
var x = "hello " + "strings";

String foo = String.valueOf("Hello ").concat(String.valueOf("strings"));
```

![jvm_bytecode_2_12.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_12.png)


---
layout: two-cols-x
---

## Generating Bytecode


* In general, you have the following rules
* For INVOKESTATIC, the arguments to the function must be in order on the op stack

::right::
```java {*}{lines:true}
var x = "hello " + "strings";

String foo = String.valueOf("Hello ").concat(String.valueOf("strings"));
```

![jvm_bytecode_2_12.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_12.png)


---
layout: two-cols-x
---

## Generating Bytecode


* In general, you have the following rules
* For INVOKEVIRTUAL the object on which the function is being invoked (the “this” pointer) must be on the stack first, followed by the parameters in order

::right::

```java {*}{lines:true}
var x = "hello " + "strings";

String foo = String.valueOf("Hello ").concat(String.valueOf("strings"));
```

![jvm_bytecode_2_12.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_12.png)


---
layout: two-cols-x
---

## Generating Bytecode


* In both cases, all the values will be consumed and the return value of the function call, if any, will be left on the operand stack
  * Remember, java has “void” functions!

::right::
```java {*}{lines:true}
var x = "hello " + "strings";

String foo = String.valueOf("Hello ").concat(String.valueOf("strings"));
```

![jvm_bytecode_2_12.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_2_12.png)


---
layout: two-cols-x
---

## Generating Bytecode


* What does this look like in our compile code?
* We use the code.addMethodInstruction()
* Pass in the appropriate arguments
* A little ugly, but not too bad if you just relax and accept the formats...

::right::
```java {*}{lines:true}
code.addMethodInstruction(Opcodes.INVOKESTATIC,
        internalNameFor(String.class),
        valueOf, "(Ljava/lang/Object;)Ljava/lang/String;");

code.addMethodInstruction(Opcodes.INVOKEVIRTUAL,
        internalNameFor(String.class),
        "concat", "(Ljava/lang/String;)Ljava/lang/String;");
```

---
layout: two-cols-x
---

## Generating Bytecode


* And now you know how to generate function calls in bytecode!
* This is actually really, really powerful, and a lot of the interesting things in the Catscript language rely on it:
  * The for loop
  * String concatenation
  * List literals

::right::
```java {*}{lines:true}
code.addMethodInstruction(Opcodes.INVOKESTATIC,
        internalNameFor(String.class),
        valueOf, "(Ljava/lang/Object;)Ljava/lang/String;");

code.addMethodInstruction(Opcodes.INVOKEVIRTUAL,
        internalNameFor(String.class),
        "concat", "(Ljava/lang/String;)Ljava/lang/String;");
```

---
layout: two-cols-x
---

## Summary


* Today we did a deep dive on how to implement string concatenation in java
* To do so, we need to invoke methods
* And to do that, we had to learn about method signatures
* Ugly, but remember: **ITS JUST CODE...**

::right::
```java {*}{lines:true}
code.addMethodInstruction(Opcodes.INVOKESTATIC,
        internalNameFor(String.class),
        valueOf, "(Ljava/lang/Object;)Ljava/lang/String;");

code.addMethodInstruction(Opcodes.INVOKEVIRTUAL,
        internalNameFor(String.class),
        "concat", "(Ljava/lang/String;)Ljava/lang/String;");
```

---
layout: end
---

