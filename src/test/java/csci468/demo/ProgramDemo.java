package csci468.demo;

import csci468.parser.statements.CatScriptProgram;
/*
  var y = 20
  function foo(i : int) {
    var x = 10
    print(x)
    print(y)
    print(x + y)
  }
  function bar(o : object){
    print(o)
  }
  foo(10)
  bar(10)
 */

public class ProgramDemo extends CatScriptProgram {

    // global vars are fields
    int y = 20;

    // functions are instance functions
    void foo(int i) {
        var x = 10;
        println(x);
        println(y);
        println(x + y);
    }

    @Override
    public void execute() {
        y = 20;
        this.foo(10);
    }
}
