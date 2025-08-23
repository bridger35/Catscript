---
defaults:
  layout: two-cols
mdc: true
fonts:
  mono: JetBrains Mono
  sans: Atkinson Hyperlegible
layout: cover
---

# Java Generics
## Making Sense Of The Insanity

---

# Generics Introduction
* What are Java Generics?
* Why are they important?
* Basic syntax and usage
* Generic classes, methods, and interfaces
* Wildcards and type bounds
* Best practices and pitfalls

---

# Generics Introduction
* Generics provide _type parameters_ to classes, interfaces, and methods
* Allow you to specify type parameters in a class or method definition
* Introduced in Java 5 to improve type safety

::right::


```java {*}{lines:true}

void genericsDemo() {

    List<String> list =
            new ArrayList<String>();

    for (String str : list) {
        System.out.println(str.length());
    }

}

```

<style>
pre.slidev-code code {
  font-size:10pt;
}
</style>

---

# Why Use Generics?
* Type Safety: Compile-time checks help prevent runtime ClassCastException
* Code Reuse: Write one class or method to work with different data types
* Readability: Clearer API usage, explicit types in method signatures
* Eliminate Casts: No manual casting from Object to specific types

::right::

```java {*}{lines:true}

void genericsDemo() {

    List<String> list =
            new ArrayList<String>();

    for (String str : list) {
        System.out.println(str.length());
    }

}

```

<style>
pre.slidev-code code {
  font-size:10pt;
}
</style>

---

# Basic Syntax
* Here is an example of a generic _type_ in Java
* `T` here is a _class_ type parameter
* Can use any identifier you'd like
* Convention is to use an upper case single letter

::right::

```java {*}{lines:true}

class GenericClass<T> {
    T field = ...
}

```

---

# Basic Syntax
* This class can now be instantiated as a _parameterized_ instance
* The compiler now has _compile time_ information now about the field that this
  instance holds

::right::

```java {*}{lines:true}

  GenericClass<String> example = 
          new GenericClass<String>();

```
---

# Basic Syntax
* Note that this information is entirely compile time
* This instance of the class cannot know what type it has been 
  instantiated with: it is purely _generic_

::right::

```java {*}{lines:true}

  GenericClass<String> example = 
          new GenericClass<String>();

```
---

# Basic Syntax
* This is called _erasure_ and is a unique aspect of Java's generics
  implementation
* Controversial, but ensured backwards compatibility when generics were
  introduced

::right::

```java {*}{lines:true}

  GenericClass<String> example = 
          new GenericClass<String>();

```

---

# Basic Syntax
* Let's make our class a little more useful
* We'll add getters and setters to it

::right::

```java {*}{lines:true}

class GenericClass<T> {
    T field;
    public T getField() {
        return field;
    }
    public void setField(T val) {
        field = val;
    }
}

```

--- 

# Basic Syntax
* Now we can actually set and get values with our 
  generic class
* Cool!  We have type safety!
* And, even cooler, this same class can work with `Integer`, etc!

::right::

```java {*}{lines:true}

GenericClass<String> example =
        new GenericClass<String>();

example.setField("Demo");

String value = example.getField();
```

--- 

# Basic Syntax
* Now we can actually set and get values with our 
  generic class
* Cool!  We have type safety!
* And, even cooler, this same class can work with `Integer`, etc!

::right::

```java {*}{lines:true}

GenericClass<Integer> example =
        new GenericClass<Integer>();

example.setField(1);

Integer value = example.getField();
```

--- 

# Basic Syntax
* What about primitives?
* Primitives _cannot_ be used with generic types
* But you _can_ take advantage of _auto-boxing_

::right::

```java {*}{lines:true}

GenericClass<Integer> example =
        new GenericClass<Integer>();

example.setField(1);

Integer value = example.getField();
```

---

# Collections
* It turns out one of the most useful aspects of generics is in _collections_
* `List<T>`, `Set<T>`, `Map<K, V>` are all generic on the type
  of data that they store

::right::

```java {*}{lines:true}

List<String> strings =
        List.of("A", "B", "C");

for (String s : strings) {
    print(s.length());    
}

```

---

# Collections
* `Map<K, V>` demonstrates that a generic type can have _multiple_
  type parameters
* In this case `K` is the type of the keys of the map and `V` is the type
  of the values

::right::

```java {*}{lines:true}

List<String> strings =
        List.of("A", "B", "C");

for (String s : strings) {
    print(s.length());    
}

```

---

# Assignability
* Recall that one of the primary questions in type systems is: "Is X _assignable_ to Y?"
* How does this work with generics?
* Remember in Java an _array_ of component type X is assignable to an array of type Y IF
  X is assignable to Y
* We say that arrays in java are _covariant_ on their component type

::right::

```java {*}{lines:true}

List<String> strings =
        List.of("A", "B", "C");

for (String s : strings) {
    print(s.length());    
}

```

---

# Assignability
* And recall that we pointed out that this was _not_ type safe
* Java Generics do NOT allow this assigment

::right::

```java {*}{lines:true}

List<String> strings =
        List.of("A", "B", "C");

// compilation error
List<Object> objects = strings;

```

---

# Assignability
* If they did, then the following code would be legal!
* Worse, because generic types are _erased_ at runtime,
  inserting an Integer wouldn't even cause an exception at insert time!

::right::

```java {*}{lines:true}

List<String> strings =
        List.of("A", "B", "C");

// compilation error
List<Object> objects = strings;

// oops
objects.add(new Integer(1));

```

---

# Assignability
* Instead, the error would occur at _read_ time
* Here, the runtime exception would occur in the `for` loop, not
  when the integer was added

::right::

```java {*}{lines:true}

List<String> strings =
        List.of("A", "B", "C");

// compilation error
List<Object> objects = strings;

// oops
objects.add(new Integer(1));

// double oops
for (String s : strings) {
  print(s.length());
}

```

---

# Assignability
* What about _plain_ types?
* Like good old `List`
* What's the assignability rules there?

::right::

```java {*}{lines:true}

List<String> strings =
        List.of("A", "B", "C");

// NOT a compilation error?!?!
List objects = strings;

// oops
objects.add(new Integer(1));

// double oops
for (String s : strings) {
  print(s.length());
}

```

---

# Assignability
* Turns out `List<String>` (and any parameterized list) _is_ assignable to `List`
* And we can get exactly the error that we talked about earlier
* This is a serious hole in generics, but it was done to make backwards compatibility easier

::right::

```java {*}{lines:true}

List<String> strings =
        List.of("A", "B", "C");

// NOT a compilation error?!?!
List objects = strings;

// oops
objects.add(new Integer(1));

// double oops
for (String s : strings) {
  print(s.length());
}

```

---

# Assignability
* OK, so we can't assign `List<String>` to `List<Object>`
* But what if we want to create a method that takes, for example, a list of _interfaces_?
* Here we are taking a list of `Runnable` objects, and we want
  to run each one

::right::

```java {*}{lines:true}

void runAll(List<Runnable> runnables) {
  for (Runnable runnable : runnables) {
      runnable.run();
  }
}

```

---

# Assignability
* Can we call this with a list of, for example, `MyRunnable` objects?
* No!  `MyRunable` _is_ assignable to `Runnable`, but `List<MyRunnable>` is _not_ assignable to `List<Runnable>`
* Ugh!

::right::

```java {*}{lines:true}

class MyRunnable implements Runnable {
  @Override
  public void run() {
    print("Hello Runnables!");
  }
}

List<MyRunnable> lst =
        List.of(new MyRunnable(),
                new MyRunnable(),
                new MyRunnable());

// compilation error!
runAll(lst);
```

---

# Assignability
* So does that mean we need to create a _separate_ `runAll()` method for every class that extends `Runnable`?
* That seems to defeat the whole _point_ of generics, doesn't it?

::right::

```java {*}{lines:true}

class MyRunnable implements Runnable {
  @Override
  public void run() {
    print("Hello Runnables!");
  }
}

List<MyRunnable> lst =
        List.of(new MyRunnable(),
                new MyRunnable(),
                new MyRunnable());

// compilation error!
runAll(lst);
```

---

# Assignability
* The Java language designers recognized this problem 
* Remember, in Java, arrays _are_ covariant to handle this exact situation!

::right::

```java {*}{lines:true}

class MyRunnable implements Runnable {
  @Override
  public void run() {
    print("Hello Runnables!");
  }
}

List<MyRunnable> lst =
        List.of(new MyRunnable(),
                new MyRunnable(),
                new MyRunnable());

// compilation error!
runAll(lst);
```

---

# Assignability
* To deal with this problem, the Java team introduced the concept of generic _wildcards_
* The syntax for a wildcard is `? <constraint>`
* `<constraint>` is a _type constraint_ that restricts the allowed type

::right::

```java {*}{lines:true}

class MyRunnable implements Runnable {
  @Override
  public void run() {
    print("Hello Runnables!");
  }
}

List<MyRunnable> lst =
        List.of(new MyRunnable(),
                new MyRunnable(),
                new MyRunnable());

// compilation error!
runAll(lst);
```

---

# Assignability
* `? extends Runnable` says: "I don't know what this type is, but I do know it extends `Runnable`"
* So we can update our generic method to use this _wildcard type_
* Now we _can_ invoke this method with our list of `MyRunnable` objects!

::right::

```java {*}{lines:true}

void runAll(List<? extends Runnable> runnables) {
  for (Runnable runnable : runnables) {
    runnable.run();
  }
}
```

<style>
pre.slidev-code code {
  font-size:10pt;
}
</style>

---

# Assignability
* But wait a sec, can't we now add any instance of Runnable to the given list?
* Doesn't this break generics again?

::right::

```java {*}{lines:true}

void runAll(List<? extends Runnable> runnables) {
  for (Runnable runnable : runnables) {
    runnable.run();
  }
  
  // ???
  runnables.add(new SomeOtherRunnable());
}
```

<style>
pre.slidev-code code {
  font-size:10pt;
}
</style>


---

# Assignability
* Turns out _no_, because this assignment is not allowed by Java
* The rule is that you can _read_ from a wildcard type in terms of the bounding type
* But you _cannot_ write to a memory location that has a wildcard type

::right::

```java {*}{lines:true}

void runAll(List<? extends Runnable> runnables) {
  for (Runnable runnable : runnables) {
    runnable.run();
  }
  
  // ???
  runnables.add(new SomeOtherRunnable());
}
```

<style>
pre.slidev-code code {
  font-size:10pt;
}
</style>

---

# Assignability
* What do I mean "write to" a location?
* We are calling a method here, not writing to a field or whatever, right?
* Right, but what is the _type_ of the parameter to add?

::right::

```java {*}{lines:true}

void runAll(List<? extends Runnable> runnables) {
  for (Runnable runnable : runnables) {
    runnable.run();
  }
  
  // ???
  runnables.add(new SomeOtherRunnable());
}
```

<style>
pre.slidev-code code {
  font-size:10pt;
}
</style>


---

# Assignability
* Looking at the generic definition of `List`, it's `E`
* So, in our parameterized code, the type of the parameter is `? extends Runnable`
* But what does "passing a parameter" mean in Java?

::right::

```java {*}{lines:true}

public interface List<E> {
    boolean add(E e);
}
```

<style>
pre.slidev-code code {
  font-size:10pt;
}
</style>

---

# Assignability
* Well, you know now: it means that that value is going to be placed into a _slot_ in a Frame in the JVM
* So it _is_ writing to a memory location
* And the Java type system does not allow you to write to a memory location that has a wildcard type
* This ensures type safety in generics, at least to an extent

::right::

```java {*}{lines:true}

void runAll(List<? extends Runnable> runnables) {
  for (Runnable runnable : runnables) {
    runnable.run();
  }
  
  // ???
  runnables.add(new SomeOtherRunnable());
}
```

<style>
pre.slidev-code code {
  font-size:10pt;
}
</style>

---

# Type Constraint Insanity
* It turns out that type constraints can also be applied to regular generic type variables
* If we wanted to restrict our `GenericClass` to only things that extended `Runnable` we could write the following

::right::

```java {*}{lines:true}

class GenericClass<T extends Runnable> {
  T field;
  public T getField() {
    return field;
  }
  public T setField(T val) {
    field = value;
  }
}

```

<style>
pre.slidev-code code {
  font-size:10pt;
}
</style>

---

# Type Constraint Insanity
* We can have type constraints on generic type variables that involve _other_ type variables
* This code compiles because the compiler can determine that `V` is assignable to `T` because
  we constrained it to extend `T` in its type definition
* Insanity!

::right::

```java {*}{lines:true}
class GenericClass<T, V extends T> {
  T field;
  public T getField() {
    return field;
  }
  public T setField(T val) {
    field = value;
  }
  public void take(V val) {
      field = val;
  }
}

```

<style>
pre.slidev-code code {
  font-size:10pt;
}
</style>

---

# Type Constraint Insanity
* I hesitate to even _mention_ this because it is even crazier, but you can actually constrain a
  wildcard type to be a _super class_ of a given type
* This new signature says that the List must be of some type that is a _superclass_ of runnable
* So we could pass in a `List<Runnable>` but we could _also_ pass in a `List<Object>`

::right::

```java {*}{lines:true}

void runAll(List<? super Runnable> runnables) {
  for (Object runnable : runnables) {
      // illegal!
      // runnable.run();
  }
  
}

```

<style>
pre.slidev-code code {
  font-size:10pt;
}
</style>

---

# Type Constraint Insanity
* But now we _can't_ interate over the list in terms of `Runnable`, because we aren't guaranteed the list contains
  `Runnable` objects.  It _could_ contain anything!
* Uhhhh, how is this useful?

::right::

```java {*}{lines:true}

void runAll(List<? super Runnable> runnables) {
  for (Object runnable : runnables) {
      // illegal!
      // runnable.run();
  }
  
}

```

<style>
pre.slidev-code code {
  font-size:10pt;
}
</style>


---

# Type Constraint Insanity
* It turns out that you _can_ now invoke the `add()` method, with whatever `Runnable` you'd like
* This typechecks because you are guaranteed that the `List` at _least_ contains `Runnables` or, worst case, `Object`s

::right::

```java {*}{lines:true}

void runAll(List<? super Runnable> runnables) {
  for (Object runnable : runnables) {
      // illegal!
      // runnable.run();
  }
  // allowed !?!?
  runnables.add(new SomeOtherRunnable());
}

```

<style>
pre.slidev-code code {
  font-size:10pt;
}
</style>

---

# Type Constraint Insanity
* And `SomeOtherRunnable` is (presumably) assignable to both of those
* (╯°□°）╯︵ ┻━┻

::right::

```java {*}{lines:true}

void runAll(List<? super Runnable> runnables) {
  for (Object runnable : runnables) {
      // illegal!
      // runnable.run();
  }
  // allowed !?!?
  runnables.add(new SomeOtherRunnable());
}

```

<style>
pre.slidev-code code {
  font-size:10pt;
}
</style>

---

# Generic Methods
* Oh, we're not done yet!
* There is actually another form of generics in Java: generic _methods_
* These are methods that have a type parameter associated with them
* To declare one of these things, you put the  type variable _before_ the return type

::right::

```java {*}{lines:true}

public static <T> T pickOne(T a, T b) {
  return Math.random() < 0.5 ? a : b;
}
```

---

# Generic Methods
* Generic methods are actually very useful
* Here we have a method that will pick a random element between two options
* And it can do so _generically_

::right::

```java {*}{lines:true}

public static <T> T pickOne(T a, T b) {
  return Math.random() < 0.5 ? a : b;
}
```

---

# Generic Methods
* Here the first invocation of `pickOne` is done with `String`s and the return type of the method is.. `String`!
* The second invocation of `pickOne` is done with `Integer`s and the return type of the method is.. `Integer`!
* Java does _type inference_ to figure out what the return type is

::right::

```java {*}{lines:true}

String s = pickOne("apple", "banana");

Integer i = pickOne(1, 2);

```

---

# Generic Methods
* Cool!
* Sooooooo... what's the type of ??? here?

::right::

```java {*}{lines:true}

??? s = pickOne("apple", 1);

```

---

# Generic Methods
* `Object`!
* The java compiler does the same type-unification algorithm you did with lists
* You remember doing type unification for lists, right?  right?

::right::

```java {*}{lines:true}

Object s = pickOne("apple", 1);

```

---

# Generics
* Suffice it to say, Java Generics can get _very_ complicated
* I _strongly_ recommend keeping things as simple as possible when using them
* Use them mainly for collection-type objects

---
layout: quote
---

> generics especially dangerous here, grug try limit generics to container classes for most part where most value add
