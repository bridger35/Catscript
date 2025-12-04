package csci468.bytecode;

import csci468.CatscriptTestBase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CatscriptStatementExecutionTest extends CatscriptTestBase {

    @Test
    void printStatementWorksProperly() {
        assertAll(
                () -> assertEquals("1\n", compile("print(1)")),
                () -> assertEquals("1\n2\n", compile("""
                    print(1)
                    print(2)
                    """)),
                () -> assertEquals("true\n", compile("print(true)")),
                () -> assertEquals("[1, 2, 3]\n", compile("print([1, 2, 3])"))
        );
    }

    @Test
    void ifStatementWorksProperly() {
        assertAll(
                () -> assertEquals("1\n", compile("if(true){ print(1) }")),
                () -> assertEquals("", compile("if(false){ print(1) }")),
                () -> assertEquals("1\n", compile("if(true){ print(1) } else { print(2) }")),
                () -> assertEquals("2\n", compile("if(false){ print(1) }  else { print(2) }"))
        );
    }

    @Test
    void varStatementWorksProperly() {
        assertAll(
                () -> assertEquals("1\n", compile("""
                var x = 1
                print(x)
                """)),
                () -> assertEquals("1\n", compile("""
                var x = 1
                var y = x
                print(y)
                """)),
                () -> assertEquals("null\n", compile("""
                var x = null
                print(x)
                """)),
                () -> assertEquals("true\n", compile("""
                var z = true
                print(z)
                """))
        );
    }

    @Test
    void varStatementBoxingWorksProperly() {
        assertEquals("1\n", compile("""
                var z : object = 1
                print(z)
                """));
    }

    @Test
    void localVarIntStatementsWorkProperly() {
        assertEquals("1\n2\n3\n", compile("""
                for( x in [1, 2, 3] ) {
                    var y = x
                    print(y)
                }
                """));
    }

    @Test
    void localVarBoolStatementsWorkProperly() {
        assertEquals("true\nfalse\ntrue\n", compile("""
                for( x in [true, false, true] ) {
                    var y = x
                    print(y)
                }
                """));
    }

    @Test
    void localVarStatementBoxingWorksProperly() {
        assertEquals("1\n", compile("""
                if(true) {
                    var y : object = 1
                    print(y)
                }
                """));
    }

    @Test
    void testArrayAssignment() {
        assertEquals("[1, 2, 3]\n", compile("""
                var a = [1]
                a[2] = 3
                a[1] = 2
                print(a)
                """));
    }

    @Test
    void testArrayLocalAssignment() {
        assertEquals("[1, 2, 3]\n", compile("""
                if (true) {
                    var a = [1]
                    a[2] = 3
                    a[1] = 2
                    print(a)
                }
                """));
    }

    @Test
    void varInsideFunctionWorksProperly() {
        assertEquals("42\n", compile("""
                function foo() : int {
                    var x = 42
                    return x
                }
                print( foo() )
                """));
    }

    @Test
    void globalAssignmentStatementsWork() {
        assertEquals("20\n", compile("""
                var x = 20
                var y = 10
                y = x
                print(y)
                """));
    }

    @Test
    void globalAssignmentBoxingWorks() {
        assertEquals("20\n", compile("""
                var y : object = 10
                y = 20
                print(y)
                """));
    }

    @Test
    void localAssignmentBoxingWorks() {
        assertEquals("20\n", compile("""
                if (true) {
                    var x : object = 10
                    x = 20
                    print(x)
                }
        """));
    }

    @Test
    void globalVarStatementsAreSharedAcrossFunctionCalls() {
        assertEquals("10\n", compile("""
                var x = 20
                function foo() {
                    x = 10
                }
                function bar() {
                    print( x )
                }
                foo()
                bar()
                """));
    }

    @Test
    void localAssignmentStatementsWork() {
        assertEquals("20\n", compile("""
                function foo() {
                    var x = 20
                    var y = 10
                    y = x
                    print(y)
                }
                foo()
                """));
    }

    @Test
    void forStatementWorksProperly() {
        assertEquals("1\n2\n3\n", compile("""
            for(x in [1, 2, 3]) {
                print(x)
            }
            """));
    }

    @Test
    void forStatementListOfObjectsWorksProperly() {
        assertEquals("string\n1\ntrue\n", compile("""
                for( x in ["string", 1, true] ) {
                    var y = x
                    print(y)
                }
                """));
    }

    @Test
    void whileStatementWorksProperly() {
        assertEquals("1\n2\n3\n", compile("""
                var x = 1
                while(x <= 3) {
                    print(x)
                    x = x + 1
                }
                """));
    }


    @Test
    void functionDeclarationWorksProperly() {
        assertEquals("1\n2\n3\n", compile("""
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
        assertEquals("9\n8\n7\n6\n5\n4\n3\n2\n1\n0\n", compile("""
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
        assertEquals("10\n", compile("""
                function foo(x : int) : int {
                    return x + 1
                }
                print(foo(9))
        """));
    }

    @Test
    void testParseInteger() {
        assertEquals("12\n", compile("print(parseInt(\"12\", 10))"));
    }

    @Test
    void testUserInput() {
        assertEquals("do you have anything to declare? hello, world\nyou entered 'hello, world'\n", compile("""
                var msg = prompt("do you have anything to declare?")
                print("you entered '" + msg + "'")
                """, "hello, world"));
    }

    @Test
    void testLength() {
        assertEquals("12\n2\n", compile("""
                print(length("hello, world"))
                print(length([7, 8])) // where's 9???
                """));
    }
    //                print(length("hello, world"))
}
