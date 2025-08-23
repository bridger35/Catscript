---
defaults:
  layout: two-cols
mdc: true
fonts:
  mono: JetBrains Mono
  sans: Atkinson Hyperlegible
layout: cover
---

# Tokenizing
## Splitting Strings Into Tokens

---

## Tokenization
* Recall that tokenization is the splitting of a string into individual tokens
  * These tokens will eventually be fed to a Parser
  * Tokenization is also called
    * Lexing
    * Lexical Analysis
    * Scanning

::right::
![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_1.png)

---

## Tokenization
* At right we see a simple string that conforms to the Lox programming language
* Below, you can see this string broken into lexemes
* A lexeme is the smallest sequence of characters that still represents something in the language

::right::
![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_1.png)


---


## Tokenization
* Lexemes are only the raw characters
* When a lexeme is bundled with other data, it becomes a token
* What are some of these other things?

::right::
![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_1.png)

---

## Tokens
* Token Type
  * A token has a token type, which can be used by the parser to match a particular token
  * Example token types:
    * Left paren
    * Plus
    * String
    * Number
    * For

::right::
![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_1.png)

---

## Tokens
* Literal values
  * Some tokens represent Literal Values
    * string literals: “foo”
    * numeric literals: 1, 2.3
    * boolean literals: true, false
  * As opposed to a symbolic value like a variable
  * A token of a literal value needs to know the actual value that it represents

::right::
![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_1.png)

---

## Tokens
* Question: what value does the string literal lexeme “lox” represent?

::right::
![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_1.png)

---

## Tokens
* Location Information
  * A token should know where it is located in the source code
  * Ideally
    * Line number
    * Line offset
    * Absolute offset
    * Absolute end
  * Not all of this is strictly necessary, but makes for better error messages, tools, etc.
    
::right::
![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_1.png)

---

## Implementing A Tokenizer
* The core of any tokenization algorithm is going to be a loop that is scanning over the characters in a string:
  * while( more tokens )
    * examine next token to determine lexeme type
    * scan until lexeme ends
    * add token information

::right::

![](./public/468/alligator-tokenizer.png){width=350px}

---


## Regular Expressions
* Tokenization is closely related to Regular Expressions
* Here is the regex for variable names:    \[a-zA-Z_\]\[a-zA-Z_0-9\]*
* The rules for matching lexemes in a language are called the lexical grammar of that language

::right::

![](./public/468/alligator-tokenizer.png){width=350px}

---

## Regular Expressions
* The lexical grammar of most languages are simple enough to be classified as a regular language
* Intuitively, you can think of this as meaning that the lexing of a language is only a loop, it never recurses

::right::

![](./public/468/alligator-tokenizer.png){width=350px}

---

## Regular Expressions

* There are tools that you can use that will take regular expressions and give you back a complete scanner
  * Lex or Flex are two popular examples
* We will be writing our scanner by hand
  * You will learn more
  * It's easy
  * It's more flexible

::right::

![](./public/468/alligator-tokenizer.png){width=350px}

---

## Implementing A Tokenizer

* There are many ways to implement a scanner
* We will look at the way that Bob does it and then look at implementing some of the Catscript tokenizer

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_3.png)

---

## Implementing A Tokenizer
* This is the basic outline of the algorithm
  * While we are not at the end of the string
    * Scan the next token
  * Finally, add an EOF and return the list of tokens

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_3.png)

---

## Implementing A Tokenizer
* So, what does scanning a token look like?
* Let's start with the simple stuff: one character tokens

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_4.png)

---

## Implementing A Tokenizer
* Pretty simple!
* Advance the tokenizer to the next character
* See what it is
  * This is why I like doing it by hand, it's not that hard

::right::
![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_4.png)

---

## Implementing A Tokenizer
* So, given the string “+”, the first character would be ‘+'
* It would fall through to the “case ‘+'” statement, add a PLUS token and then break
* You'd then be at the end of the file, and be done
* Congrats, you're lexing!

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_4.png)

---

## Implementing A Tokenizer
* What if you don't recognize a token?
* You still need to record this somehow for user feedback
* This is called a Lexical Error
* In lox, they added an error handler in the default case for the switch

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_5.png)

---

## Implementing A Tokenizer
* What about "compound" lexemes, like “!=”?
* When you first encounter the “!” you don't know if it is “!” as in “!true” or “!=” as in “10 != 3”
* In this case, Bob uses a second test with the match() method

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_6.png)

---

## Implementing A Tokenizer
* A match method is very common in tokenizers:
  * If the next token matches the given character, consume it and return true
  * Otherwise return false
* Note that he uses a ternary expression here
  * kinda cutesy, I'm not a fan

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_6.png)

---

## Longer Lexemes
* OK, what about longer tokens like  comments?
* If we see a slash, check if there is another slash
* Then consume the rest of the line until a newline character or EOF
* Note the use of a new method, peek()

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_7.png)


---

## Longer Lexemes
* peek(), like match() is a very common method in tokenizers
* It looks at the next character, without consuming it
* This lets you do a match, without consuming that character

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_7.png)

---

## Longer Lexemes
* Next, Bob takes on white space
* Pretty easy, you just ignore it
* Note that he keeps track of the line when he hits newline characters
  * In Catscript, we will also keep track of line offset and absolute offset

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_8.png)

---

## Longer Lexemes
* Now the big guys: literals and symbols
* String literals are probably the hardest thing to tokenize
* If you encounter a quote, start scanning a string
* While you do not encounter a quote AND you are not at the end of the input, advance

::right::
![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_9.png)

---

## Longer Lexemes
* Note that new lines are allowed in strings in lox
* Note that there is no way to include a quote character
  * Where's the backslash support?
* Note that he tests to see if the string wasn't closed
* Question: why doesn't he have to match() the final quote?

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_9.png)

---

## Longer Lexemes

* Finally, note that he produces the literal value of the string by taking the substring of the string, sans the leading and trailing quotes

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_9.png)

---

## Longer Lexemes
* Next, digits
* Similar to strings:
  * If the current character is a number, consume the remainder of the number
* Note that in lox, everything is a double
  * Catscript only supports integers
* Question: why no EOF check?

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_10.png)

---

## Longer Lexemes
* Finally, reserved words and identifiers
* What's a reserved word?
  * Things like “true”, “false”, “for”, “if”, “else”, etc.
* What's an identifier?
  * Things like “x”, “str”, etc.

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_10.png)

---

## Longer Lexemes

* Same ol' stuff, just different character classes
  * If the current token is alpha
    * consume alphanumeric characters
  * When we are done consuming characters, extract the string from the source code
  * Use a Map to look up if this is a keyword or not

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_11.png)

---

## Longer Lexemes
* If it's not a keyword, add it as an Identifier
* Question: Why do we have to consume all alphanumeric tokens before we decide if something is a keyword?

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_11.png)

---

## Longer Lexemes
* Answer: unlike with literals like strings and numbers, there are conflicts between identifiers and keywords that are not resolvable until a lexeme is fully constructed
  * “or” and “order”
* We need “maximal munch”: the match with the most characters wins

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_11.png)

---

## Interesting Notes
* Not all languages have regular lexical grammars
  * Haskell, Python (!!!)
* White space is usually not significant beyond separating alphanumeric lexems
  * Significant in Python
  * Also sneaky significant in C, Ruby and CoffeeScript!

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_11.png)

---

## Implementing Comments
* OK, enough lecturing, let's implement some stuff!

::right::

![](https://raw.githubusercontent.com/msu/legacy-img/refs/heads/master/images/tokenizing_12.png)

---
layout: end
---

# Tokenizing
## Splitting Strings Into Tokens