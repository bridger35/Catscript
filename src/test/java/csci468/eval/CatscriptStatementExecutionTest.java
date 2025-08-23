package csci468.eval;

import csci468.CatscriptTestBase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CatscriptStatementExecutionTest extends CatscriptTestBase {

    @Test
    void printStatementWorksProperly() {
        assertAll(
                () -> assertEquals("1\n", executeProgram("print(1)")),
                () -> assertEquals("1\n2\n", executeProgram("""
                        print(1)
                        print(2)
                """)),
                () -> assertEquals("true\n", executeProgram("print(true)")),
                () -> assertEquals("[1, 2, 3]\n", executeProgram("print([1, 2, 3])"))
        );
    }

    @Test
    void ifStatementWorksProperly() {
        assertAll(
                () -> assertEquals("1\n", executeProgram("if(true){ print(1) }")),
                () -> assertEquals("", executeProgram("if(false){ print(1) }")),
                () -> assertEquals("1\n", executeProgram("if(true){ print(1) } else { print(2) }")),
                () -> assertEquals("2\n", executeProgram("if(false){ print(1) }  else { print(2) }"))
        );
    }

    @Test
    void varStatementWorksProperly() {
        assertAll(
                () -> assertEquals("1\n", executeProgram("""
                            var x = 1
                            print(x)
                       """)),
                () -> assertEquals("1\n", executeProgram("""
                            var x = 1
                            var y = x
                            print(y)
                       """)),
                () -> assertEquals("null\n", executeProgram("""
                            var x = null
                            print(x)
                       """))
        );
    }

    @Test
    void localVarStatementsWorkProperly() {
        assertEquals("1\n2\n3\n", executeProgram("""
                for( x in [1, 2, 3] ) {
                  var y = x
                  print(y)
                }
        """));
    }

    @Test
    void indexAssignmentValueWorksProperly() {
        assertEquals("2\n", executeProgram("""
                var x = [1, 2, 3]
                x[0] = 1 + 1
                print(x[0])
                """));
    }

    @Test
    void testArrayAssignment() {
        assertEquals("[1, 2, 3]\n", executeProgram("""
                var a = [1]
                a[2] = 3
                a[1] = 2
                print(a)
        """));
    }

    @Test
    void varInsideFunctionWorksProperly() {
        assertEquals("42\n", executeProgram("""
                function foo() : int {
                    var x = 42
                    return x
                }
                print( foo() )
        """));
    }

    @Test
    void forStatementWorksProperly() {
        assertEquals("1\n2\n3\n", executeProgram("""
                for(x in [1, 2, 3]) {
                    print(x)
                }
        """));
    }

    @Test
    public void assignmentStatementWorksProperly() {
        assertEquals("1\n", executeProgram("""
                var x = 0
                x = 1
                print(x)
                """)
        );
    }

    @Test
    void whileStatementWorksProperly() {
        assertEquals("1\n2\n3\n", executeProgram("""
                var x = 1
                while(x <= 3) {
                    print(x)
                    x = x + 1
                }
        """));
    }

    @Test
    void functionDeclarationWorksProperly() {
        assertEquals("1\n2\n3\n", executeProgram("""
                function foo(x) {
                    print(x)
                }
                foo(1)
                foo(2)
                foo(3)
        """));
    }

    @Test
    void recursiveFunctionWorksProperly() {
        assertEquals("9\n8\n7\n6\n5\n4\n3\n2\n1\n0\n", executeProgram("""
                 function foo(x : int) {
                    print(x)
                    if(x > 0) {
                        foo(x - 1)
                    }
                }
                foo(9)
        """));
    }

    @Test
    void returnStatementWorks() {
        assertEquals("10\n", executeProgram("""
                function foo(x : int) : int {
                    return x + 1
                }
                print(foo(9))
        """));
    }

    @Test
    void testUserInputWorks() {
        assertEquals("$ echo 3\n3\n", executeProgram("""
            var msg = prompt("$ echo")
            print(msg)
        """, "3"));
    }

    @Test
    void testLength() {
        assertEquals("4\n2\n", executeProgram("""
            print(length("hey!"))
            print(length([1, 2]))
        """));
    }

    @Test
    void testParseInt() {
        assertEquals("255\n", executeProgram("""
            print(parseInt("FF", 16))
        """));
    }
}
