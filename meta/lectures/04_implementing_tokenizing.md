---
defaults:
  layout: two-cols
mdc: true
fonts:
  mono: JetBrains Mono
  sans: Atkinson Hyperlegible
layout: cover
---

# Implementing Tokenizing
## The Catscript Tokenizer

---

# The Catscript Tokenizer
* Today we are going to work on the Catscript Tokenizer
* I am going to implement the following
  * Scanning Comments
  * Scanning Numbers
  * Scanning Identifiers & Keywords
  * Scanning Syntax (e.g. `$`)

::right::

![](./public/468/alligator-tokenizer.png){width=350px}

---

# The Catscript Tokenizer
* I am going to leave scanning strings up to you
* It's not simple!
* We'll talk about it more at the end

::right::

![](./public/468/alligator-tokenizer.png){width=350px}

---

# The Catscript Tokenizer
* OK, first things first: let's look at the general structure of the scanner & the helper methods available

::right::

![](./public/468/alligator-tokenizer.png){width=350px}

---

# Strings
* Let's quickly talk about strings
* Somewhat similar to comments in that there will be a starting token, `"`
* Once you encounter that, consume until EOF or another `"`

::right::

```js

var str = "Hello Strings"

```

---

# Strings
* If it's an EOF, that's an _unterminated string_ and should be an ERROR token
* If it's a `"` then it's a good string
* The _value_ of the String is the characters _between_ the quotes

::right::

```js

var str = "Hello Strings"

```

---

# Strings
* One tricky thing is _escaping_
* To include escape characters in a string you use a backslash
* e.g. `"asdf\"asdf"`

::right::

```js

var str = "Hello Strings"

```

---

# Strings
* You will need to handle the following escape sequences:
  * `\"`, `\'`, `\n`, `\\`, `\t`, `\r`, `\b`, `\f` 

::right::

```js

var str = "Hello Strings"

```

---

# Strings
* OK, OK: I'm soft, let me give you a bit of the string tokenizer too...

::right::

```js

var str = "Hello Strings"

```