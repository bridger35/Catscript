# CSCI 468 TODO file

## General

* Bytecode guide
* Clean up lectures

## Testing

Ideas for improving testing:

- break all tests that make multiple assertions up into separate tests
- add better error messages in tests that are obscure
- add more end-to-end tests that test features in combination (e.g. an if statement in a loop)
  ```js
  var x = [1, 2, 3, 4]
  for(i in x) {
    if(i % 2 == 0){
      print(i)
    }
  }
  ```
- Test deeper nesting, especially of symbols
- Final end-to-end test of real algorithms
  - Fibonacci (iterative and recursive)
  - Newtons method
  - etc.
- Organize tests into proper categories
  - Tokenizing
  - Parsing
  - Semantic Validation
  - Eval
  - Bytecode
- Create Test Suites for each of the checkpoints w/ the appropriate
- Note error messages in `FOR_STUDENTS` branch, improve where necessary