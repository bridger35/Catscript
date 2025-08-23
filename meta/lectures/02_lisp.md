---
defaults:
  layout: two-cols
mdc: true
fonts:
  mono: Cascadia Mono
  sans: Atkinson Hyperlegible
layout: cover
---

# Implementing A Lisp
## 🤦 

---

# Lisp
* How many of you have heard of lisp?
* How many of you have written lisp?

::right::

```lisp
; Hello World In Lisp!
(write-line "Hello Lisp!")
```

---

# Lisp
* Invented by John McCarthy in 1958
* Second-oldest high-level programming language (after Fortran)
* Created as a formalism for recursive functions and symbolic computation

::right::

![](./public/468/john_mccarthy.png){width=300px}

---

# Lisp
* Became the dominant language in artificial intelligence research in the 1970s–1980s
* Symbolic processing made Lisp a natural fit
* Lisp Machines: specialized hardware for running Lisp

::right::

![](./public/468/john_mccarthy.png){width=300px}

---

# Lisp
* No longer widely used, even in AI
* Lots of Insignificant Stupid Parentheses
* Still has a passionate group of users, however!

::right::

![](./public/468/john_mccarthy.png){width=300px}

---

# CatLisp
* In this class we are going to implement a toy Lisp: CatLisp
* We are going to do this because
  * Lisp is easy to parse
  * It will show you how easy it is to create a full programming langauge!

::right::

```lisp
(write 
  (- (+ 1 2) 3)
```

---

# CatLisp
* Recall the basics of a compiler:
  * Tokenize
  * Parse
  * Analyse
  * Generate

::right::

```lisp
(write 
  (- (+ 1 2) 3)
```

---

# CatLisp
* We are going to do a simplified version:
  * Tokenize
  * Parse
  * _Evaluate_

::right::

```lisp
(write 
  (- (+ 1 2) 3)
```

---

# CatLisp
* The language will only support a few operations
  * `write <val>` will write the values passed to it to standard out
  * `set <var> <val>` will set the global variable `var` to the given value

::right::

```lisp
(write 
  (- (+ 1 2) 3)
```
---

# CatLisp
* The language will only support a few operations
  * `+`, `-` will add or subtract a list of values
  * `(` and `)` enclose expressions
  * Integers and symbolic names (symbols)

::right::

```lisp
(write 
  (- (+ 1 2) 3)
```

---

# CatLisp

::right::

```lisp
(write 
  (- (+ 1 2) 3)
```

