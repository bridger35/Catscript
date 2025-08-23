<!--- ****************************************************
CSCI 468 Capstone Template

This file provides a template Markdown file for you to write
your capstone documentation in.  You can generate this file
into a PDF in the /capstone/portfolio directory by running 
the csci468.capstone.GenCapstone.main() method.

The capstone must be completed by the Friday before finals week.

See the individual sections for more instructions

**************************************************** -->

<div style="text-align:center; padding-top: 200px">
  <h1>Capstone Documentation</h1>
  <h2>your name, your partners name</h2>
</div>

<div style="page-break-after: always;text-align:center">~ CSCI 468: Compilers ~</div>

# Section 1: Program

Please see the zipped source code & specification in [source.zip](./source.zip)

<div style="page-break-after: always;text-align:center"></div>

# Section 2: Teamwork

Describe how your team worked on this capstone project. List each team member’s 
primary contributions and estimate the percentage of time that was spent by each 
team member on the project.

Identify team members generically as team member 1 & team member 2.

There are two team members: the implementor (team member 1, you) and the tester/documentor
(team member 2, your partner)

Team member 1 contributed the code, implementation, etc.

Team member 2 contributed tests, found in `csci468.partner.PartnerTests` (include the
tests inline in the documentation) and documentation.

You should copy and paste your _partners_ documentation into the "Technical Writing" section
below.  If their documentation is not sufficient, please ask them to continue working on it.

<div style="page-break-after: always;text-align:center"></div>

# Section 3: Design Pattern

In our project you should implement the [Memoization Pattern](https://en.wikipedia.org/wiki/Memoization) in
`csci468.parser.CatscriptType.getListType()`.  Explain why you did this and how it improves on not doing
anything.

<div style="page-break-after: always;text-align:center"></div>

# Section 4: Technical Writing/Catscript Guide

Insert your partners documentation of Catscript here.  The documentation should be written as a guide for a 
potential Catscript user, explaining all the main features of the language, and include a complete program demonstrating
basic functionality

Code blocks can be specified like so:

```js
  var list = [1, 2, 3]
  for(i in list) {
      print(i)
  }
```

<div style="page-break-after: always;text-align:center"></div>

# Section 5: UML

Include a [Sequence Diagram](https://en.wikipedia.org/wiki/Sequence_diagram) generated via <https://sequencediagram.org/>

Here is an example diagram:

<img src="sequence-diagram.png" width="100%">

And here is the code from <https://sequencediagram.org>.

Please use a different expression.

```
title Parsing "1 + 1"

parseExpression()->parseEqualityExpression():
parseEqualityExpression()->parseComparisonExpression():
parseComparisonExpression()->parseAdditiveExpression():
parseAdditiveExpression()->parseFactorExpression():
parseFactorExpression()->parseUnaryExpression():
parseUnaryExpression()->parsePrimaryExpression():

parseUnaryExpression()<-parsePrimaryExpression():
parseFactorExpression()<-parseUnaryExpression():
parseAdditiveExpression()<-parseFactorExpression():

parseAdditiveExpression()->parseFactorExpression():
parseFactorExpression()->parseUnaryExpression():
parseUnaryExpression()->parsePrimaryExpression():

parseUnaryExpression()<-parsePrimaryExpression():
parseFactorExpression()<-parseUnaryExpression():
parseAdditiveExpression()<-parseFactorExpression():
parseComparisonExpression()<-parseAdditiveExpression():
parseEqualityExpression()<-parseComparisonExpression():
parseExpression()<-parseEqualityExpression():
```

<div style="page-break-after: always;text-align:center"></div>

# Section 6: Design Trade-offs

We will discuss the tradeoffs between a hand-written recursive descent parser and a 
parser generator in class.

<div style="page-break-after: always;text-align:center"></div>

# Section 7: Software Development Life Cycle Model

We used [Test Driven Development](https://en.wikipedia.org/wiki/Test-driven_development) as our
life cycle model.

Describe how you and your partner coordinated tests and the good and bad of this approach.