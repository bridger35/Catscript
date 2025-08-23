---
defaults:
  layout: two-cols
mdc: true
fonts:
  mono: Cascadia Mono
  sans: Atkinson Hyperlegible
layout: cover
---

# CSCI 468 - Compilers
## Instructor: Carson Gross
## carson.gross@montana.edu


---
layout: quote
---

# Course Goals

“Senior capstone course. Compiler design and construction. Scanning, parsing, symbol tables, semantic analysis,
intermediate representations, run-time memory management, target code generation, and optimization. Implementation of a
small compiler.”

---
layout: quote
---

# Course Goals
* To give you a broad understanding of how compilers work
* To help you learn how to navigate a large code base
* To get better at debugging software
* To teach you how the JVM works
* To get some experience with more advance Java features

---

## Who Am I?
* A big fan of making programming languages!
  * https://gosu-lang.github.io/
  * https://hyperscript.org
  * https://littlemanstackmachine.org/firth.html
* I try to make “hands on” classes

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/1_profile.png){width=250px}

---
layout: full
---

# Classroom Mechanics

* See Canvas for Lecture & Office Hour times/places
* All lectures live-streamed via YouTube
  * Will post links to Canvas
* All assignments, lectures and tests available online
  * Class can be taken asynchronously
* Please join the Discord
  * Link in Canvas

---
layout: full
---

## Course Difficulty

* This is a code heavy course
* You will be working extensively with Java data structures
* You will be writing 1000+ lines of Java code
  * But I have given you 4500+ LOC already! 💪
* That being said, at the course end and assuming you didn't cheat, you will know a lot more about building real software in Java
* Always Remember: It's Just Code!

---

# Crafting Interpreters
* We will be using the excellent book "Crafting Interpreters" by Robert Nystrom
* Does a _great_ job of explaining the Recursive Descent parsing algorithm
http://www.craftinginterpreters.com/

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/2_interpreters_book.png)

---
layout: default
---

# Course Outline

* This course will be a grand tour of compilers, going through all the stages of compilation, and then a few different
  execution models:
  * Tokenizing
  * Parsing
  * Semantic Analysis
  * Evaluation
  * Bytecode Generation

--- 
layout: default
---

# Before That: What is a Compiler?
* A compiler is a computer program that takes code written in one language and translates it into another language
* The input language is typically, though not always, in human-readable text form
* The output language is often, although not always, in some sort of binary form

---

# Tokenizing
* Tokenizing is the process of breaking a string into a set of "tokens"
* Also sometimes called Lexing or Scanning
  * I use all these terms interchangeably, but usually use "Tokenize"

::right::

```
    "1 + 1" 
       v
["1", "+", "1"]
```

---

# Tokenizing
* Tokenizing is related conceptually to the ideas of Regular Expressions and Finite State Machines

::right::

```
    "1 + 1" 
       v
["1", "+", "1"]
```

---

# Parsing
* Parsing is the process of taking a set of tokens and turning it into a tree
* This is done based on something called a "grammar"
* A grammar specifies how tokens should be combined to produce "sentences" in the language is specifies.

::right::

```text
Input Tokens: ["1", "+", "1" ]

Parse Tree:

        (plus)
        /    \
 (literal 1) (literal 1)

```

---

# Semantic Analysis
* When we finish parsing we can then do _semantic analysis_ of the parse tree we produced
* For example, in this tree: we have an addition, do the left and right hand sides make sense to add?

::right::

```text
Input Tokens: ["1", "+", "1" ]

Parse Tree:

        (plus)
        /    \
 (literal 1) (literal 1)

```

---

# Semantic Analysis
* What about this parse tree?

::right::

```text
Input Tokens: ["1", "+", "x" ]

Parse Tree:

        (plus)
        /    \
 (literal 1) (symbol `x`)

```

---

# Evaluation

* After semantic analysis is complete (and hopefully passes) we need to _do_ something with the resulting parse tree
* One thing we can do is _evaluate_ it: produce a value by directly interpreting the resulting parse tree

::right::


```python

tokens = ["1", "+", "1"]
parse_tree = parse(tokens)
result = evaluate(parse_tree)
print(result) # should print 2!

```

---

# Bytecode Generation
* Another thing we can do is _generate_ code for another target langauge
* For example, we can generate code for the JVM: JVM Bytecode!
* At right is the unoptimized bytecode for the expression `1 + 1`

::right::

```
    BIPUSH 1
    BIPUSH 1
    IADD
```

---

# Assembly Generation
* We could also generate _assembly_ code 
* Here is some ARM64 assembly for the code `1 + 1`

::right::

```
    mov w0, 1
    mov w1, 1
    add w0, w0, w1
```

---

# Project - Catscript

* We will be writing a compiler for a programming language called CatScript
* Simple enough to complete a compiler for in a semester
* Complex enough to give you a real world project

::right::

```js
print("Hello Catscript!")

for (x in [1, 2, 3]) {
    print(x)
}
```

---

# Project - Catscript

* In Catscript, we will
  * Tokenize
  * Parse
  * Do semantic analysis
  * Evaluate
  * Produce JVM Bytecode

::right::

```js
print("Hello Catscript!")

for (x in [1, 2, 3]) {
    print(x)
}
```

---

# Project - Catscript

* The project will be done individually, but you will need a partner for the capstone documentation

::right::

```js
print("Hello Catscript!")

for (x in [1, 2, 3]) {
    print(x)
}
```

---

# Capstone

* In addition to completing the project over the semester, you will need to produce a capstone document
* I have tried this year to make this as easy as possible for you
* You will need a partner for this part of the course, so start looking for one

::right::

```js
print("Hello Catscript!")

for (x in [1, 2, 3]) {
    print(x)
}
```

---
layout: default
---

# Grading

* Quizzes - 45%
  * Designed to test your theoretical knowledge of the concepts covered in class
* Assignments - 55%
  * Assignments in this class will all be checkpoints along the way as we build a compiler

---
layout: default
---

# Quizzes

* Quizzes every other week, starting in week 3
  * If it's an odd week (and not week 1) there is a quiz on Friday
* Available online in Canvas
  * I will not be in class on Quiz days: will be available online
* Quizzes are designed to take about 20-25 minutes on average
  * No time limit
* Cover the preceding couple of weeks material _except_ the final quiz, which is cumulative
* No Midterm or Final: only quizzes, all with the same weight

---
layout: default
---

# Assignments

* Again, these will be checkpoints along the way as we build a compiler
* Typically due on Mondays at midnight
* Submissions will be via Canvas
  * You will submit a URL for your assignment, more on this in a sec


---
layout: default
---

# Github & The Autograder

* We will be using Github for this class
  * If you do not have a github account yet, please set one up!
* Homework 1 will be submitting your _github profile url_ in Canvas
  * My profile url is <https://github.com/1cg>, for example
  * Due by Friday, don't wait!
* Once you have submitted your github URL, I will generate a _private_ class repo for you
  * You will be invited to collaborate on the repository, accept this invitation

---
layout: default
---

# Github & The Autograder

* Once your private class repository is set up, you can clone it to your local machine to do work
* First order of business is to edit `/meta/student.json` to include your student information
  * This will make it easier to track which repo belongs to various students
* Every time you push, the `autograder` script will grade your projects
* You will submit a URL of the results for assignments
  * **DEMO**

---
layout: default
---

## Cheating

* In the era of AI, cheating is a huge temptation, I understand that
  * In general, you face far more temptations to misbehave than any preceding generation
* Sincerely: you are only cheating yourself
  * I get paid the same regardless
* I am a good teacher, you (or your parents) are paying good money to go here: you might as well learn something

---
layout: default
---

## Cheating

* What's OK:
  * Discuss programming assignments (not answers) with other people
  * Helping other people debug (not write) their program
* What's Not:
  * Share code with other people
  * Submit code that you did not write (small snippets from StackOverflow are OK)
  * Modify someone else's solution and claim it as your own

---
layout: default
---

## Cheating

* On each quiz I will ask if you didn't cheat (true/false)
* If you cheat on a quiz and also say you didn't, you are being both a cheater & a liar
  * You are better than that!
* Also, I can't make you, but I strongly suggest you disable AI in your IDE

---
layout: default
---

## IDE

* Speaking of IDEs, I strongly recommend the Jetbrains IntelliJ IDE for this class
  * <https://www.jetbrains.com/idea/download/download-thanks.html>
* Excellent debugger & tooling!
* In office hours I will be more helpful if you are using IntelliJ!

---
layout: default
---

# Teaching Style

<center>

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/systems_programming_10.png){width=500px}

</center>

---
layout: default
---

## Teaching Style

<center>

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/systems_programming_11.png){width=300px}

</center>

---
layout: center
---

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/systems_programming_13.png){width=600px}

---
layout: end
---

See you Friday!

Don't forget to sumbit your Github Profile URL in Canvas!