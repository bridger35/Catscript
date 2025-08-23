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

# Transpiling
## Instructor: Carson Gross
## carson.gross@montana.edu


---
layout: two-cols
---

## Transpiling Catscript


* With bytecode behind us, we are now done with the main content of this course
* Congrats, you know how to build a real, honest compiler!
* But recall our compiler mountain from the book:

::right::
![transpiling_5.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_5.png)


---
layout: two-cols
---

## Transpiling Catscript


* There are a few different destinations
  * A High-Level Language
  * Bytecode
  * Machine Code
* We are finishing up generating JVM bytecode
  * Yay
* Today we are going look at Javascript transpilation

::right::
![transpiling_5.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_5.png)


---
layout: two-cols
---

## Transpiling Catscript


* Transpilation is just a fancy word for: concatenating a bunch of code for another language together from a parse tree
* Sometimes this is called a source-to-source compiler

::right::
![transpiling_5.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_5.png)


---
layout: two-cols
---

## Transpiling Catscript


* Transpilers came out of the javascript community and are used heavily there
* A language that compiles to javascript is called a compile-to-JS language
* A compiler can target javascript

::right::
![transpiling_5.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_5.png)


---
layout: two-cols
---

## Transpiling Catscript


* It is actually far more likely that you will build a transpiling compiler than a JVM byte code compiler in the real world
* “We need to convert files from format X to format Y”

::right::
![transpiling_5.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_5.png)


---
layout: two-cols
---

## Transpiling Catscript


* While “transpiling” might sound like a hack (and it is), it's actually an important technology
* Increasingly people are using transpiled languages, especially in the web development world!

::right::
![transpiling_5.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_5.png)


---
layout: two-cols
---

## Transpiling Catscript


* CoffeeScript was one of the original “Transpiled to JavaScript” languages 

https://coffeescript.org/ 

* Offered a lot of niceties over plain JavaScript circa 2010
* JavaScript has improved dramatically, so CoffeeScript has become less relevant
* However, there is a new transpiled language on the block…

::right::
![transpiling_2.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_2.png)


---
layout: two-cols
---

## Transpiling Catscript


* TypeScript!

https://www.typescriptlang.org/  

* Typescript is a scripting language from Microsoft that transpiles into JavaScript
* Provides static typing as well as a lot of other features on top of JavaScript
* Basically C#-in-the-browser
* A good language!

::right::
![transpiling_3.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_3.png)


---
layout: two-cols
---

## Transpiling Catscript


* Increasingly popular!
* 28% of developers were using in the 2022 StackOverflow survey
  * More than use C!
* Proof that transpiled languages are not just toys

::right::
![transpiling_4.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_4.png)


---
layout: two-cols
---

## Transpiling Catscript


* And here is an example of a programming language that was transpiled at one point: 

https://hyperscript.org/

* I'll explain why I went back to an interpreted runtime at the end of this lecture…

::right::
![transpiling_5.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_5.png)


---
layout: two-cols
---

## Transpiling Catscript


* So, what does transpiling consist of?
* Taking CatScript like this:   

1 + 1

and turning it into JavaScript like this:

1 + 1 

::right::
![transpiling_5.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_5.png)


---
layout: two-cols
---

## Transpiling Catscript


* So, what does transpiling consist of?
* Taking CatScript like this:

1 + 1 

and turning it into JavaScript like this:

1 + 1 

::right::
![transpiling_6.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_6.png)


---
layout: two-cols
---

## Transpiling Catscript


* Catscript was intentionally designed to be easy to transpile into javascript
  * We use a lot of the same keywords
  * Javascript syntax is pretty standard anyway
* JavaScript bytecode is hard enough, why make transpilation hard?

::right::
![transpiling_5.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_5.png)


---
layout: two-cols
---

## Transpiling Catscript


* So, how do we transpile?
* With a Visitor...
  * lol, no
* We just jam another method on the parse tree
  * transpile()
* The transpile() method takes a StringBuilder
  * A class for building a string

::right::
```java {*}{lines:true}
@Override
public void transpile(StringBuilder javascript) {
    javascript.append(integerVal);
}
```

---
layout: two-cols
---

## Transpiling Catscript


* It is the job of each element in the parse tree to generate the equivalent javascript
* Fortunately this is extremely simple for most elements!

::right::
```java {*}{lines:true}
@Override
public void transpile(StringBuilder javascript) {
    javascript.append(integerVal);
}
```


---
layout: two-cols
---

## Transpiling Catscript


* Here we can see how the IntegerLiteral transpiles to javascript
* It just appends its literal value to the output
* Easy

::right::
```java {*}{lines:true}
@Override
public void transpile(StringBuilder javascript) {
    javascript.append(integerVal);
}
```


---
layout: two-cols-x
---

## Transpiling Catscript


* Here we are transpiling the additive expression
* This captures the crux of transpilation: we are taking our parse tree and turning it into source code for another programming language

::right::
```java {*}{lines:true}
    @Override
    public void transpile(StringBuilder javascript) {
        getLeftHandSide().transpile(javascript);
        javascript.append(operator.getStringValue());
        getRightHandSide().transpile(javascript);
    }
```

---
layout: two-cols
---

## Transpiling Catscript


* Most of the parse elements are pretty straight forward to transpile
* One element that, surprisingly, is not straight-forward is the ForStatement!

::right::
```ts {*}{lines:true}
var x = [1, 2, 10]
for (number in x) {
    print(number)
}
```

---
layout: two-cols
---

## Transpiling Catscript


* Consider the Catscript code at right
* It must transpile into the following javascript

::right::
```ts {*}{lines:true}
var x = [1, 2, 10]
for (number in x) {
    print(number)
}
```


---
layout: two-cols
---

## Transpiling Catscript


* Consider the Catscript code at right
* It must transpile into the following javascript
  * NB: we are targeting an older version of javascript, so you can't use the for loop newer constructs

::right::
```ts {*}{lines:true}
var x = [1, 2, 10]
for (var i = 0; i < x.length; i++) {
    const number = x[i];
    console.log(number)
}
```

---
layout: two-cols
---

## Transpiling Catscript


* You need to be particularly careful about that variable i
* The Catscript didn't have an explicit index variable, but the javascript does
* If you nest for loops, you don't want them to both have the same index variable name!

::right::
```ts {*}{lines:true}
var x = [1, 2, 10]
for (var i = 0; i < x.length; i++) {
    const number = x[i];
    console.log(number)
}
```


---
layout: two-cols
---

## Transpiling Catscript


* Solution: keep a counter and generate i1, i2, i3, etc.
* Transpilation tends to be filled with hacks like this: automatic name generation, name mangling, etc.

::right::
```ts {*}{lines:true}
var x = [1, 2, 10]
for (var i = 0; i < x.length; i++) {
    const number = x[i];
    console.log(number)
}
```


---
layout: two-cols
---

## Transpiling Gotchas


* The further apart the input and output languages are in semantics and feature sets, the harder transpilation is
* It is difficult to transpile Java into JavaScript, because Java has much firmer type semantics than JavaScript
  * TypeScript does it though!

::right::
```ts {*}{lines:true}
var x = [1, 2, 10]
for (var i = 0; i < x.length; i++) {
    const number = x[i];
    console.log(number)
}
```


---
layout: two-cols
---

## Transpiling Gotchas


* Places you can get in trouble in transpilation:
  * Operator precedence
  * Scoping
  * Type checking
  * Missing features
    * Closures
    * String interpolation
    * etc.

::right::
```ts {*}{lines:true}
var x = [1, 2, 10]
for (var i = 0; i < x.length; i++) {
    const number = x[i];
    console.log(number)
}
```


---
layout: two-cols
---

## Transpiling Gotchas


* Catscript transpiles relatively easily into Javascript
* Catscript could also be transpiled into Java fairly easily as well since it has static types with an obvious mapping to Java types

::right::
```ts {*}{lines:true}
var x = [1, 2, 10]
for (var i = 0; i < x.length; i++) {
    const number = x[i];
    console.log(number)
}
```


---
layout: two-cols
---

## Source Maps


* One problem with transpilation is: how do you debug?
* The top TypeScript transpiles down to the bottom JavaScript
* How do you debug that?!?

::right::
![transpiling_12.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_12.png)


---
layout: two-cols
---

## Source Maps


* The solution is a technology called source maps
* Source maps provide a mapping between generated JavaScript and the underlying source that generated them
* So, what does the source map look like for the code at right?

::right::
![transpiling_12.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_12.png)


---
layout: two-cols
---

## Source Maps


* The solution is a technology called source maps
* Source maps provide a mapping between generated JavaScript and the underlying source that generated them
* So, what does the source map look like for the code at right?

::right::
![transpiling_15.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_15.png)


---
layout: two-cols
---

## Source Maps


* The solution is a technology called source maps
* Source maps provide a mapping between generated JavaScript and the underlying source that generated them
* So, what does the source map look like for the code at right?

::right::
![transpiling_6.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_6.png)


---
layout: two-cols
---

## Source Maps


* The mappings are encoded in that “mappings” field
* Pretty obscure, but does allow a browser like Chrome to debug into TypeScript files
* I'm not a huge fan of all this indirection, and my experience with source maps is not good

::right::
![transpiling_15.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_15.png)


---
layout: two-cols
---

## Source Maps


* I tend to stick with plain JavaScript in my web programming to avoid:
  * A code generation step
  * Source maps
  * Having complicated deployments with multiple files
* YMMV

::right::
![transpiling_15.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_15.png)


---
layout: two-cols
---

## Transpiling In The JS Community


* Transpilation, as mentioned before, came out of the javascript community
* It is used to convert newer versions of javascript into older versions, for browser compatibility

https://babeljs.io/

::right::
![transpiling_16.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_16.png)


---
layout: two-cols
---

## Transpiling In The JS Community


* Many modern javascript libraries rely on transpilation for browser compatibility
* A transpilation step is often part of the build for large javascript projects
* See 

https://scotch.io/tutorials/javascript-transpilers-what-they-are-why-we-need-them

::right::
![transpiling_16.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_16.png)


---
layout: two-cols
---

## Transpiling In The JS Community


* This has created a “culture of transpilation” in the JS community
  * Hacks on top of hacks
* Can you think of a major problem with transpiling code?
  * What does Carson tell you to learn how to do?

::right::
![transpiling_16.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_16.png)


---
layout: two-cols
---

## Why Interpreted


* OK, let's talk about why hyperscript went from being interpreted to being transpiled and back again...

::right::
![transpiling_16.png](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/transpiling_16.png)


---
layout: default
---

## Summary

* Transpilation is a pretty simple idea: given an input source language, create an output program in another high level programming language
* Catscript is relatively easy to transpile into javascript, but with a few significant gotchas
  * ForStatement
* Transpiling is a major part of the Javascript community
  * And they deserve it!


---
layout: end
---

