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

# The Final Boss: JVM Byte Code
## Instructor: Carson Gross
## carson.gross@montana.edu


---
layout: two-cols
---

## The JVM


* We have been running our compiler code in the Java Virtual Machine all semester
* Now it's time to turn the snake around on itself and generate code, more specifically, byte code that can run on this mysterious machine

---
layout: two-cols
---

## The JVM


* The JVM, as the name suggests, is a virtual machine
* It emulates a simplified computing machine that can interpret Java bytecode
* Java bytecode is just a set of simple instructions, not unlike a simplified version of assembly code

::right::
![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/jvm_bytecode_1.png)


---
layout: two-cols
---

## The JVM


* The JVM fundamentally operates on three types of values
  * Integers
    * Various sizes
  * Floating point
    * Various sizes
  * References
    * These are… pointers!

::right::
![introduction_to_the_jvm_2.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_2.png)


---
layout: two-cols
---

## The JVM


* The JVM has ClassLoaders, whose job is to load, well, classes, specified in the Java bytecode format
* These classes can define methods, fields, etc and the JVM provides infrastructure for executing the classes logic

::right::
![introduction_to_the_jvm_2.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_2.png)


---
layout: two-cols
---

## The JVM


* The JVM has ClassLoaders, whose job is to load, well, classes, specified in the Java bytecode format
* These classes can define methods, fields, etc and the JVM provides infrastructure for executing the classes logic

::right::
![introduction_to_the_jvm_2.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_2.png)


---
layout: two-cols
---

## Garbage Collection


* One of the wonderful features of the JVM is that it is garbage collected
* References are occasionally scanned from the GC root references to determine if an object has anything pointing to it
  * If not, the object and memory are reclaimed

::right::
![introduction_to_the_jvm_3.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_3.png)


---
layout: two-cols
---

## Garbage Collection


* A GC root is something reachable within the current execution context
  * Static stuff
  * Things pointed to by the stack

::right::
![introduction_to_the_jvm_3.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_3.png)


---
layout: two-cols
---

## Garbage Collection


* The JVM uses a “Mark and Sweep” algorithm
  * Start at the current GC roots
    * Mark all objects referred to recursively
  * Sweep all of memory, reclaiming anything not marked
* This is a simple and well understood algorithm

::right::
![introduction_to_the_jvm_3.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_3.png)


---
layout: two-cols
---

## Garbage Collection


* It was noticed that most objects had either very short lives or very long lives
* This insight was used to create a mixed garbage collection mechanism
  * Objects begin in one area of memory
  * When they survive for a while, they are moved to another

::right::
![introduction_to_the_jvm_3.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_3.png)


---
layout: two-cols
---

## Garbage Collection


* The two areas have different gc algorithms, tuned for their behavior
* This is called generational garbage collection
  * The shorter lived area uses an algorithm called stop-and-copy which is more efficient if you don't have many live references

::right::
![introduction_to_the_jvm_3.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_3.png)


---
layout: two-cols
---

## Data Types


* As I mentioned earlier, the JVM has three fundamental data types
  * Integers
  * Floating point
  * References
* Note that there is no boolean
  * booleans are represented with integers
  * chars/bytes - same

---
layout: two-cols
---

## Data Types


* Integer and floating point values are called primitive values
* All other stuff (including arrays of primitives) are reference values

---
layout: two-cols
---

## Data Types


* This is the big distinction in the JVM: between primitives and references
* In GC, primitives are ignored, references are traced
* Most interesting things are references:
  * Strings
  * Lists
  * etc.

---
layout: two-cols
---

## Data Types


* Note that under the covers, reference values are pointers
* When you call a method with a String parameter, you are really passing a pointer to that string in memory, not making a copy of the string
* Java “hides the pointer”

---
layout: two-cols
---

## Autoboxing


* The java has reference types that correspond to the various primitive types
  * int → java.lang.Integer
  * char → java.lang.Character
  * …
  * float → java.lang.Float

::right::
```java {*}{lines:true}
int  x = 10;
Object y = x;
// x.toString();
System.out.println(y.toString());

```

---
layout: two-cols
---

## Autoboxing


* An interesting aspect of the JVM is that it supports autoboxing and unboxing
* Here we have a primitive int stored in x
* Yet we are allowed to assign it to a reference value Object

::right::
```java {*}{lines:true}
int  x = 10;
Object y = x;
// x.toString();
System.out.println(y.toString());

```

---
layout: two-cols
---

## Autoboxing


* Under the covers, Java will convert x to a java.lang.Integer
* Convenient!
* Also expensive...

::right::
```java {*}{lines:true}
int  x = 10;
Object y = x;
// x.toString();
System.out.println(y.toString());

```

---
layout: two-cols
---

## Autoboxing


* This means you can kind of use primitives with things like lists
* Here each primitive int is autoboxed into an Integer and added to the List

::right::
```java {*}{lines:true}
List<Integer> integers = Arrays.asList(1, 2, 3);

```

---
layout: two-cols
---

## Autoboxing


* You are going to have to support primitive ints in CatScript
* Sorry...

::right::
```java {*}{lines:true}
List<Integer> integers = Arrays.asList(1, 2, 3);

```

---
layout: two-cols
---

## Autoboxing


* Spot the NullPointerException...

::right::
```java {*}{lines:true}
int total = int1 + int2;
```

---
layout: two-cols
---

## Autoboxing


* Int1 is a reference type, java.lang.Integer
* When it is used in a mathematical operation, it is automatically unboxed
* If the reference is null, you get a NullPointerException!

::right::
```java {*}{lines:true}
Integer int1 = null;
int int2 = 10;
int total = int1 + int2;
```

---
layout: two-cols
---

## JVM Architecture


* The JVM runtime consists of
  * A stack per thread
  * A program counter per thread
* The Non-Heap
  * Constants, code, strings, etc.
* The Heap
  * Split into “young” and “old” objects

::right::
![introduction_to_the_jvm_9.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_9.png)

---
layout: two-cols
---

## The Stack


* Within a stack, you have frames, which correspond to function calls
* A frame has
  * A return value
  * Local “slots” for variables
  * A reference to the current class
  * An operand stack

::right::
![introduction_to_the_jvm_10.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_10.png)


---
layout: two-cols
---

## The Stack


* A method will shuffle variables to and from the local variable slots and use the operand stack to do computations

::right::
![introduction_to_the_jvm_10.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_10.png)


---
layout: two-cols
---

## The Operand Stack


* The operand stack is used to do expression evaluation
* int x = 1 + 1 ends up looking like this
  * Op stack starts empty : \[ \]
  * push 1 → \[ 1 \]
  * push 1 → \[ 1, 1 \]
  * add → \[ 2 \]
  * store to slot for x → \[   \]

::right::
![introduction_to_the_jvm_10.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_10.png)


---
layout: two-cols
---

## The Operand Stack


* This is the sort of code you will be writing for the Catscript compiler
* Thankfully the stack operations nicely fit in with the recursive layout of our parse tree
  * Not nearly as hard as it seems!

::right::
![introduction_to_the_jvm_10.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_10.png)


---
layout: two-cols
---

## Non-Heap Memory


* This area contains things like strings, runtime constants, etc. as well as the class data
* Class data includes constants, field references, method references, etc. as well as the actual bytecode implementation of methods of the class

::right::
![introduction_to_the_jvm_11.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_11.png)


---
layout: two-cols
---

## Non-Heap Memory


* At runtime, objects have pointers to their class data in order to properly look up methods, fields, etc.

::right::
![introduction_to_the_jvm_11.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_11.png)


---
layout: two-cols
---

## Heap Memory


* The Heap is where objects live
* The JVM does not operate directly on objects, but rather operates on references
* The stack never has an object on it, only ints, floats and pointers/references

::right::
![introduction_to_the_jvm_12.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_12.png)


---
layout: two-cols
---

## Heap Memory


* Note again that the JVM has a generational garbage collector
* The young generation has a faster gc algorithm, tuned for low survival rates
* GC of the old generation happens infrequently, using traditional mark-and-sweep

::right::
![introduction_to_the_jvm_12.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_12.png)


---
layout: two-cols
---

## JIT Compilation


* Java started as a pure virtual machine
  * Basically an emulator
  * It was slow, especially on hardware from the late 90s
* To address this, Sun Microsystems introduced JIT compilation under the name Hotspot

::right::
![introduction_to_the_jvm_13.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_13.png)


---
layout: two-cols
---

## JIT Compilation


* JIT Compilation is when bytecode is, itself, compiled further into machine specific code
  * This is done at runtime and as needed
* Can produce extremely fast code, but does incur some runtime cost

::right::
![introduction_to_the_jvm_13.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_13.png)


---
layout: two-cols
---

## JIT Compilation


* Generally, java will be about 20-50% slower than equivalent C
* However
  * Startup times will be significantly worse due to JVM overhead, JIT, etc.
  * Memory usage will almost certainly be worse as well

::right::
![introduction_to_the_jvm_14.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/introduction_to_the_jvm_14.png)


---
layout: two-cols
---

## The JVM


* Despite the performance issues, the JVM is a heck of a technical achievement
* It's too bad that java has become largely associated with big, boring corporate environments, because the JVM is a great piece of technology
  * Hotswap story...

---
layout: end
---

