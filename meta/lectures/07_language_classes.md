---
defaults:
  layout: two-cols
mdc: true
fonts:
  mono: JetBrains Mono
  sans: Atkinson Hyperlegible
layout: cover
---

# Language Classes
## Different Types of Languages & Parsers

---

# Language Classes
* We have discussed two different _classes_ of languages thus far
  * Regular Languages
  * Context Free Languages

::right::

![](./public/468/chomsky-hierarchy.png){width=350px}

---

# Regular Languages
* Can be thought of as "specified" via a loop
* No recursion
  * "The set of all sentences consisting of one or more 'a's" ✅
  * "The set of all sentences with matching parenthesis" ❌

::right::

![](./public/468/chomsky-hierarchy.png){width=350px}

---

# Context Free Languages
* Specified by a Context Free Grammar
* Recursion
  * "The set of all sentences consisting of one or more 'a's" ✅
  * "The set of all sentences with matching parenthesis" ✅

::right::

![](./public/468/chomsky-hierarchy.png){width=350px}

---

# Language Hierarchies
* It turns out that languages exist in a hierarchy
* All _regular_ languages are _also_ context free
* And there are other types of languages beyond these as well

::right::

![](./public/468/chomsky-hierarchy.png){width=350px}

---

# Context Sensitive Languages
* There are also context-sensitive languages!
* A latter production's validity depends on earlier information 
  * "The set of all sentences consisting of one or more 'a's" ✅
  * "The set of all sentences with matching parenthesis" ✅
  * "The set of all sentences of N 'a's followed by N 'b's" ✅

::right::

![](./public/468/chomsky-hierarchy.png){width=350px}

---

# Recursive & Recursively Enumerable
* Beyond context-sensitive languages, there are also _recursive_ languages
* "Any language that can be recognized by a Turing Machine and will guarantee to halt in all cases"

::right::

![](./public/468/chomsky-hierarchy.png){width=350px}

![](./public/468/chomsky-hierarchy.png){width=350px}

---

# Recursive & Recursively Enumerable
* Finally, recursively enumerable languages
* "Any language that can be recognized by a Turing Machine, but with no guarantee it will halt"

::right::

![](./public/468/chomsky-hierarchy.png){width=350px}

---

# Language Classes
* It turns out these language classes correspond to computational models
* FSMs, Pushdown Automaton, etc.

::right::

| Grammar | Languages              | Recognizing automaton                           |
|---------|------------------------|-------------------------------------------------|
| Type-3  | Regular                | Finite-state automaton                          |
| Type-2  | Context-free           | Non-deterministic pushdown automaton            |
| Type-1  | Context-sensitive      | Linear-bounded non-deterministic Turing machine |
| Type-0  | Recursively enumerable | Turing machine                                  |

---

# Language Classes
* This hierarchy was described (invented?) by Noam Chomsky
* MIT Linguist
* First discussed in his paper "Three models for the description of language" in 1956

::right::

![](./public/468/chomsky.png){width=250px}

---

# Chomsky
* Chomsky took issue with the then-current dominant paradigm that language was _learned behavior_ (Skinner)
* Showed that there is an internal structure to languages

::right::

![](./public/468/chomsky.png){width=250px}

---

# Chomsky
* One of the most cited living intellectuals
* Went on to become a fierce left-wing critic of the Vietnam War, Capitalism, etc

::right::

![](./public/468/chomsky.png){width=250px}

---

# Parser Classes
* Most real-world parsers for Context-Free or Context-Sensitive languages
* Parsers also fall into a series of classes based on the techniques

::right::

![](./public/468/parse-tree-example.png){width=250px}

---

# Parser Classes
* The biggest distinction between parser is _bottom up_ vs. _top down_

::right::

![](./public/468/parse-tree-example.png){width=250px}

---

# Bottom Up Parsers
* Most academic work has focused on "bottom up" parsers
* These parsers start with a token stream and examine the tokens one at a time, building up from the "bottom" of the grammar

::right::

![](./public/468/parse-tree-example.png){width=250px}

---

# Bottom Up Parsers
* Consider the following tokens/statements:
  ```c 
  A = B + C *2;
  D = 1 
  ```

::right::

![](./public/468/parse-tree-example.png){width=250px}

---

# Bottom Up Parsers
* Parsing this from the bottom up would look something like this
* Start with the token `A`, an identifier
* This is the `var` (variable) of an assignment
* Next look for an `=` because we are now parsing an assignment

::right::

![](./public/468/bottom-up-parsing.png){width=250px}

---

# Bottom Up Parsers
* Parsing this from the bottom up would look something like this
* Next we look at `B`, another identifier, which is a `var`
* B can either be in a product (multiplication) or a sum (addition)

::right::

![](./public/468/bottom-up-parsing.png){width=250px}

---

# Bottom Up Parsers
* Looking at the next token we have a `+`, so we have an addition expression
* Looking at the next token we have another identifier, `C`

::right::

![](./public/468/bottom-up-parsing.png){width=250px}

---

# Bottom Up Parsers
* Here we get to a tricky part
* Do we want `B + C` to be the result of parsing?

::right::

![](./public/468/bottom-up-parsing.png){width=250px}

---

# Bottom Up Parsers
* No!  `C` is followed by a `*`, so there is a multiplication
* This is known as a _Shift vs Reduce_ decision

::right::

![](./public/468/bottom-up-parsing.png){width=250px}

---

# Bottom Up Parsers
* Do we "shift" the `C` onto a stack for further processing?
* Or do we "reduce" `B` & `C` to an addition expression?

::right::

![](./public/468/parse-tree-example.png){width=250px}

---

# Bottom Up Parsers
* In this case we favor the shift because the current "reduce" operator (addition) is lower precedence than the next token (`*`)

::right::

![](./public/468/bottom-up-parsing.png){width=250px}

---

# Bottom Up Parsers
* So we end up "shifting" the value `2` onto a stack _and then_ reducing that to `C * 2`

::right::

![](./public/468/parse-tree-example.png){width=250px}

---

# Bottom Up Parsers
* When that is done we can reduce `B` and `C * 2` to `B + (C * 2)`
* `C * 2` is properly nested

::right::

![](./public/468/parse-tree-example.png){width=250px}

---

# Bottom Up Parsers
* So in bottom up parsing a core idea is:
* Look at a token and deciding "do I shift or do I reduce?"
* Sometimes called "shift reduce parsing" because of this

::right::

![](./public/468/parse-tree-example.png){width=250px}

---

# Bottom Up Parsers
* Seem a little complicated?  It is.
* This algorithm was invented by Donald Knuth, a famous Stanford CS professor
* Turing Award winner

::right::

![](./public/468/knuth.png){width=300px}

---

# Bottom Up Parsers
* A *ton* of academic papers were written around this approach to parsing
* Parser generators, programs that generate parsers which we will talk about later, typically use this approach

::right::

![](./public/468/knuth.png){width=300px}

---

# Bottom Up Parsers
* Various shift reduce algorithms exist
  * LR - Look-Ahead, Left-to-Right
  * SLR - Simple Look-Ahead, Left-to-Right
  * LALR - Look-Ahead, Left-to-Right, Rightmost Derivation
  * etc.

::right::

![](./public/468/knuth.png){width=300px}

---

# Bottom Up Parsers
* LR parsers _tend_ to be pretty efficient
* Especially in terms of memory consumed and stack-space
* Big focus of parser research in the 20th century

::right::

![](./public/468/knuth.png){width=300px}

---

# LR(k)
* Sometimes you will see a number after a parser, `k`
* This stands for the number of tokens that the parser must "look ahead" to make decisions
* LR(1) means that the parser needs to look ahead 1 token
  * In this case the number is often omitted

::right::

![](./public/468/knuth.png){width=300px}

---

# Top Down Parsing
* What's the alternative to bottom up parsing?
* Top down parsing!

::right::

![](./public/468/parse-tree-example.png){width=250px}

---

# Top Down Parsing
* Rather than starting down at the tokens and deciding to "shift" or "reduce"
* Start at the "top" (in this case at `statements`) and "go down" from there

::right::

![](./public/468/parse-tree-example.png){width=250px}

---

# Top Down Parsing
* Rather than starting down at the tokens and deciding to "shift" or "reduce"
* Start at the "top" (in this case at `statements`) and "go down" from there

::right::

![](./public/468/top-down-parsing.png.png){width=250px}

---

# Top Down Parsing
* OK, so a `statements` consists of... well statements
* So let's parse a statement
* OK, one potential statement is an assignment statement, let's try that

::right::

![](./public/468/top-down-parsing.png.png){width=250px}

---

# Top Down Parsing
* OK, an assignment statement must start with an identifier
* Let's look and see if the current token is an identifier
* Sure is!  Consume it

::right::

![](./public/468/top-down-parsing.png.png){width=250px}

---

# Top Down Parsing
* Now let's look for (require, really) an `=` token
* Great!

::right::

![](./public/468/top-down-parsing.png.png){width=250px}

---

# Top Down Parsing
* OK, now lets look for a valid "right hand side" of the assignment
* Could be a "sums" (addition)

::right::

![](./public/468/top-down-parsing.png.png){width=250px}

---

# Top Down Parsing
* A "sums" consists of a "products" on the left hand side and a "products" on the right hand side
* Let's see if we have a "products"

::right::

![](./public/468/top-down-parsing.png.png){width=250px}

---

# Top Down Parsing
* Well, not really, we have a "var", but good enough we'll take that as the left hand side

::right::

![](./public/468/top-down-parsing.png.png){width=250px}

---

# Top Down Parsing
* And, yes, we've got a `+` so this is a "sums"
* So lets see if there is a "products" on the right hand side

::right::

![](./public/468/top-down-parsing.png.png){width=250px}

---

# Top Down Parsing
* Sure enough, there is!  So let's wrap those two "products" up in a "sums"
* That will be the right hand side of our assignment

::right::

![](./public/468/top-down-parsing.png.png){width=250px}

---

# Top Down Parsing
* And so on... Pretty easy, right?
* A technical term for this style of parser is `LL(k)`
  * "Left-to-right, leftmost derivation"
* `k` again stands for how much lookahead a given parser needs

::right::

![](./public/468/top-down-parsing.png.png){width=250px}

---

# Top Down Parsing
* Advantages of LL parsers
  * Much easier to understand (in my opinion)
  * Much easier to give good error messages

::right::

![](./public/468/top-down-parsing.png.png){width=250px}

---

# Top Down Parsing
* Top down parsing can be done easily with an algorith called "Recursive Descent Parsing"
* This is the algorithm I am going to teach you in this class!

::right::

![](./public/468/top-down-parsing.png.png){width=250px}

---
layout: default
---

* Languages fall into various "classes"
  * Regular, Context-Free, Context-Sensitive, etc.
* These classes correspond with the automata necessary to recognize them
* Parsers also fall in various classes
  * Bottom Up
    * Sometimes called "shift reduce" parsers, build parse trees up from "the bottom"
    * LR(k) - Left-to-Right Right-Most Derivation, with `k` lookahead
  * Top Down
    * LL(k) - Left-to-Right Left-Most Derivation, with `k` lookahead
    * Less popular in academia, but we're gonna use it!

---
layout: end
---

# Language Classes
## Different Types of Languages & Parsers
