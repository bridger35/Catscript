---
defaults:
  layout: two-cols
mdc: true
fonts:
  mono: JetBrains Mono
  sans: Atkinson Hyperlegible
layout: cover
---

# Error Handling
## Instructor: Carson Gross
## carson.gross@montana.edu

---

# Errors
* Thus far we have mainly been focusing on code that is written properly
* Sadly, code is often not in a good spot
* Programmers make mistakes all the time of course, but there’s more than that!

::right::

```java {*}{lines:true}
public class Errors {

  public static void main(String[] args) {
    pretty sad state of affairs...
    oh well
    int x = 10;
  }

}
```

---

# Errors
* IntelliJ is reparsing your code every time you make a change!
* The vast majority of the time it is in an error state!
* It still does a pretty good job of figuring things out
  * The IntelliJ parser is much more sophisticated than the javac parser!

::right::

```java {*}{lines:true}
public class Errors {

  public static void main(String[] args) {
    pretty sad state of affairs...
    oh well
    int x = 10;
  }

}
```
---

# Errors
* Broadly there are three classes of errors to be dealt with
  * Lexical errors
  * Syntax (grammatical) errors
  * Semantic errors

::right::

```java {*}{lines:true}
public class Errors {

  public static void main(String[] args) {
    pretty sad state of affairs...
    oh well
    int x = 10;
  }

}
```
---

# Lexical Errors
* Lexical errors are created by the Lexer
  * It encounters a character or combination of characters it doesn’t recognize
  * An invalid character is found within a sequence
  * etc.

::right::

```java {*}{lines:true}
public class Errors {

  public static void main(String[] args) {
    pretty sad state of affairs...
    oh well
    int x = 10;
  }

}
```

---

# Lexical Errors
* Typically Lexical errors are noted during the lexing phase but not reported
  * An error flag token is inserted into the stream for the parser to deal with
* This is so that the parser can still get a crack at the source code

::right::

```java {*}{lines:true}
public class Errors {

  public static void main(String[] args) {
    pretty sad state of affairs...
    oh well
    int x = 10;
  }

}
```

---

# Semantic Errors
* Semantic errors are things like type incompatibility errors
* For these errors to be found, you typically need to make another pass over the parse tree after it has been completed
  * This is done in ParseElement.validate() that you are working on

::right::

```java {*}{lines:true}
public class Errors {

  public static void main(String[] args) {
    pretty sad state of affairs...
    oh well
          int x = 10;
  }
}
```

---

# Syntax Errors
* Good syntax errors are a huge part of professional parsers
* You need to be informative as to what is wrong and, ideally, offer a way to fix it
  * This is actually even more true of semantic errors in complicated languages

::right::

```java {*}{lines:true}
public class Errors {

  public static void main(String[] args) {
    pretty sad state of affairs...
    oh well
          int x = 10;
  }
  
}
```

---

# Syntax Errors
* Generally good syntax error handling is hard
* It can be very difficult to tease out exactly what a user means by a given set of lexemes
  * Let’s all appreciate what a great job IntelliJ does!

::right::

```java {*}{lines:true}
public class Errors {

  public static void main(String[] args) {
    pretty sad state of affairs...
    oh well
          int x = 10;
  }
  
}
```
---
layout: two-cols-x
---

# Syntax Errors
* When a parser runs into a syntax error it must
  * NOT CRASH
    * This is harder than you might think, especially in a dangerous language like C!
* Detect and report the error
  * If you don’t detect it and pass it along to the back end, goodness knows what will happen!
    * Fun Guidewire Story

::right::
```java {*}{lines:true}
public class Errors {
    public static void main(String[] args) {
    pretty sad state of affairs...
    oh well
          int x = 10;
  }
}
```

---

# Syntax Errors
* In addition to this, a parser should also..
  * Be fast
  * Report as many different errors as there are
  * Minimize cascading errors

::right::

```java {*}{lines:true}
public class Errors {

  public static void main(String[] args) {
    pretty sad state of affairs...
    oh well
          int x = 10;
  }
  
}
```

---

# Just Throw It
  * The easiest way to handle parse errors is to simply throw a ParseException (or whatever) when you encounter an unexpected token in the parser
    * Simple
    * Annoying to users
    * I’m using it in hyperscript right now :)

::right::

```java {*}{lines:true}
public class Errors {

  public static void main(String[] args) {
    pretty sad state of affairs...
    oh well
          int x = 10;
  }
  
}
```

---

# Panic Mode
* The book discusses a common mechanism for handling parse errors: panic mode
* A special mode for recovering from errors and resuming parsing

::right::
```text
   /\  
  /  \ 
 /    \
/      \
| PANIC |
\      /
 \    /
  \  /
   \/
```
---

# Panic Mode
* The core idea is this:
  * Throw an exception when an error occurs
  * Catch the error in a major grammar loop in your parser
  * Advance to the next keyword for statements in that loop and resume parsing
    * This is called synchronizing

::right::

```text
   /\  
  /  \ 
 /    \
/      \
| PANIC |
\      /
 \    /
  \  /
   \/
```

---
layout: two-cols-x
---

# Throwing A Parse Error

  * Side note: in my opinion this is a bit sloppy, for two reasons
  * First: An Error is a specific type of exception in java & if it is going to be thrown should extend java.lang.Error
    * A better name would be ParseException

::right::

```java {*}{lines:true}
private ParseError error(Token token, String message) {
  Lox.error(token, message);
  return new ParseError();
}
```

---
layout: two-cols-x
---
# Throwing A Parse Error

* Secondly, note the side-effect call to Lox.error(token, message), which associates the error message with a given token
* I think that lexical information should be stored within the Exception instead
  * Bad “code smell” in my opinion

::right::

```java {*}{lines:true}
private ParseError error(Token token, String message) {
  Lox.error(token, message);
  return new ParseError();
}
```
---
layout: two-cols-x
---

# Catching The Parse Error

* In the Lox parser, he catches the error in the declaration element in his grammar
* This is basically his statement loop
* Note that when he catches the exception, he invokes the synchronize() method

::right::

```java {*}{lines:true}
//> Statements and State declaration
  private Stmt declaration() {
    try {
//> Classes match-class
      if (match(CLASS)) return classDeclaration();
//< Classes match-class
//> Functions match-fun
      if (match(FUN)) return function("function");
//< Functions match-fun
      if (match(VAR)) return varDeclaration();

      return statement();
} catch (ParseError error) {
      synchronize();
      return null;
    }
  }
```

---
layout: two-cols-x
---
# Synchronizing

* The synchronize() method advances the tokenizer to the next keyword or semicolon
* This would be where the next loop through the statement parsing would begin

::right::

```java {*}{lines:true}
private void synchronize() {
  advance();

while (!isAtEnd()) {
  if (previous().type == SEMICOLON) return;
  
  switch (peek().type) {
    case CLASS:
    case FUN:
    case VAR:
    case FOR:
    case IF:
    case WHILE:
    case PRINT:
    case RETURN:
      return;
    }
  
    advance();
  }
}
```

---
layout: two-cols-x
---
# Panic Mode

* Pretty easy, and a good way to go if you are writing a production parser
* Catscript isn’t a professional parser though, so we get away with something a bit simpler...

::right::

```java {*}{lines:true}
private void synchronize() {
  advance();

while (!isAtEnd()) {
  if (previous().type == SEMICOLON) return;
  
  switch (peek().type) {
    case CLASS:
    case FUN:
    case VAR:
    case FOR:
    case IF:
    case WHILE:
    case PRINT:
    case RETURN:
      return;
    }
  
    advance();
  }
}
```

---
layout: two-cols-x
---
# Swallowing Bad Tokens

* At the very bottom of our parsePrimaryExpression() we have the following code
* If we don’t understand the current token, we consume it and flag it as an error
* This guarantees we advance but also show the user an error

::right::

```java {*}{lines:true}
} else {
    SyntaxErrorExpression syntaxErrorExpression =
        new SyntaxErrorExpression();
    syntaxErrorExpression.setToken(Tokens.consumeToken());
    return syntaxErrorExpression;
}
```

---
layout: two-cols-x
---
# Swallowing Bad Tokens

* All pretty easy, and a good way to go if you are writing a production parser
* We aren’t though, so we can get away with something a bit simpler...

::right::

```java {*}{lines:true}
} else {
    SyntaxErrorExpression syntaxErrorExpression =
        new SyntaxErrorExpression();
    syntaxErrorExpression.setToken(Tokens.consumeToken());
    return syntaxErrorExpression;
}
```

---
layout: two-cols-x
---
# Swallowing Bad Tokens

* We do something similar in our parseStatement() method
* If we haven’t found anything that matches a statement grammar we return a SyntaxErrorStatement() and consume the bad token

::right::

```java {*}{lines:true}
} else {
    return new SyntaxErrorStatement(start);
}
```

---
layout: two-cols-x
---
# Swallowing Bad Tokens

* So we use ParseElements effectively as error sentinels in our parse tree
* What are some good things about this?
  * It’s simple!
  * Pretty general
  * We don’t have to deal with any exception handling in our parser

::right::

```java {*}{lines:true}
} else {
    return new SyntaxErrorStatement(start);
}
```

---

* Swallowing Bad Tokens

* Unfortunately, there are some downsides to this approach
* The biggest one is that error handling is noisy since we aren’t synchronizing
  * Errors can cascade and cause future parse errors
* For our simple parser, it’s fine

::right::

```java {*}{lines:true}
} else {
    return new SyntaxErrorStatement(start);
}
```

---

# Parse Errors

* Or is it?

::right::

CatScript

```java {*}{lines:true}
for x = 10

var y = 20
```

---

# Parse Errors

* Here we can see cascading errors
* The for statement doesn’t parse correctly and the parser never really recovers
* The errors continue on to the next line of code and the var statement doesn’t parse properly either...

::right::

```text
Parse Errors Occurred:
Line 1:for x = 10
           ^

Error: Unexpected Token
Line 1:for x = 10
             ^
Error: Unexpected Token
Line 1:for x = 10
              ^
Error: Unexpected Token
Line 1:for x = 10
              ^
```

---

# Parse Errors

* Let’s add a simple synchronization to the Catscript parser, shall we?

---

# Parse Errors
* Now we show really nice error messages to the user!
* Professional CatScript programmers will be very thankful for our hard work

::right::

```text
Line 1:for x = 10
          ^
Error: Unexpected Token
```

---

# Parse Errors
* Note also that we are able to show a line number and an arrow where the error is
* How are we able to do that?

::right::

```text
Line 1:for x = 10
          ^
Error: Unexpected Token
```

---

# Parse Errors
* Because of the hard work that you did to keep track of line numbers and line offsets, we can show the source of the line and a pointer to the exact location of the error

::right::

```text
Line 1:for x = 10
          ^
Error: Unexpected Token
```

---
layout: two-cols-x
---
# Parse Errors
* Let’s take a look at the code that makes this magic happen...

::right::

```java {*}{lines:true}
    public String getFullMessage() {
        StringBuilder sb = new StringBuilder();
        String lineStart = "Line " + getLocation().getLine() + ":";
        sb.append("\n");
        sb.append(lineStart);
        sb.append(getLocation().getLineContent());
        sb.append("\n");
        var offset = lineStart.length() + getLocation().getLineOffset();
        sb.append(" ".repeat(offset));
        sb.append("^ ");
        sb.append(message);
        sb.append("\n");
        sb.append(" ".repeat(offset));
        sb.append("throw from ");
        sb.append(source);
        sb.append("\n");
        sb.append(" ".repeat(offset));
        sb.append("by ");
        sb.append(owner.getName());
        return sb.toString();
    }
```

---

# Error Handling

* Parsers should handle errors well
* The right thing is Panic Mode
* We are using a simpler approach of swallowing bad tokens

---
layout: end
---
