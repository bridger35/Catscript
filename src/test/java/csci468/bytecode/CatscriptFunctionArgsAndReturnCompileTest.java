package csci468.bytecode;

import csci468.CatscriptTestBase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CatscriptFunctionArgsAndReturnCompileTest extends CatscriptTestBase
{

    @Test
    void noValueLeftOnStack() {
        //functionCallExpression leaves a value (int) on the stack
        //after compilation of functionCallStatement no value should be left on the stack
        assertEquals("", compile("""
                function foo() : int {
                    return 1
                }
                foo()
        """));
    }

    @Test
    void voidFunctionWorksProperly() {
        assertEquals("10\n", compile("""
                var x = 10
                function foo() {}
                foo()
                print(x)
                """));
    }

    @Test
    void noTypeArgWorksProperly() {
        assertEquals("1\n", compile("""
                function foo(x) {
                    print(x)
                }
                foo(1)
                """));
    }

    @Test
    void objectTypeArgWorksProperly() {
        assertEquals("1\n", compile("""
                function foo(x : object) {
                    print(x)
                }
                foo(1)
                """));
    }

    @Test
    void intTypeArgWorksProperly() {
        assertEquals("1\n", compile("""
                function foo(x : int) {
                    print(x)
                }
                foo(1)
                """));
    }

    @Test
    void booleanTypeArgWorksProperly() {
        assertEquals("true\n", compile("""
                function foo(x : bool) {
                    print(x)
                }
                foo(true)
                """));
    }

    @Test
    void stringTypeArgWorksProperly() {
        assertEquals("foo\n", compile("""
                function foo(x : string) {
                    print(x)
                }
                foo(\"foo\")
                """));
    }

    @Test
    void listTypeArgWorksProperly() {
        assertEquals("[1, 2, 3]\n", compile("""
                function foo(x : list) {
                    print(x)
                }
                foo([1, 2, 3])
                """));
    }

    @Test
    void listTypeWithComponentTypeArgWorksProperly() {
        assertEquals("[1, 2, 3]\n", compile("""
                function foo(x : list<int>) {
                    print(x)
                }
                foo([1, 2, 3])
                """));
    }

    @Test
    void mutliArgumentFunctionsWork() {
        assertAll(
                () -> assertEquals("1\n", compile("""
                        function foo(x, y, z) {
                            print(x)
                        }
                        foo(1, 2, 3)
                        """)),
                () -> assertEquals("2\n", compile("""
                        function foo(x, y, z) {
                            print(y)
                        }
                        foo(1, 2, 3)
                        """)),
                () -> assertEquals("3\n", compile("""
                        function foo(x, y, z) {
                            print(z)
                        }
                        foo(1, 2, 3)
                        """))
        );
    }

    @Test
    void returnObjectWorksProperly() {
        assertAll(
                () -> assertEquals("1\n", compile("""
                        function foo() : object {
                            return 1
                        }
                        print(foo())
                        """)),
                () -> assertEquals("true\n", compile("""
                        function foo() : object {
                            return true
                        }
                        print(foo())
                        """)),
                () -> assertEquals("foo\n", compile("""
                        function foo() : object {
                            return \"foo\"
                        }
                        print(foo())
                        """))
        );
    }

    @Test
    void returnIntWorksProperly() {
        assertEquals("1\n", compile("""
                function foo() : int {
                    return 1
                }
                print(foo())
                """));
    }

    @Test
    void returnBoolWorksProperly() {
        assertEquals("true\n", compile("""
                function foo() : bool {
                    return true
                }
                print(foo())
                """));
    }

    @Test
    void returnListWorksProperly() {
        assertEquals("[1, 2, 3]\n", compile("""
                function foo() : list {
                    return [1, 2, 3]
                }
                print(foo())
                """));
    }


    @Test
    void returnListWithComponentTypeWorksProperly() {
        assertEquals("[1, 2, 3]\n", compile("""
                function foo() : list<int> {
                    return [1, 2, 3]
                }
                print(foo())
                """));
    }

    @Test
    void returnListWithComponentTypeWorksProperlyWithMultipleReturnOptions() {
        assertEquals("[1, 2, 3]\n", compile("""
                function foo() : list<int> {
                    if(true) {
                        return [1, 2, 3]
                    } else {
                        return null
                    }
                }
                print(foo())
                """));
    }

    @Test
    void returnVoidWorksProperly() {
        assertEquals("1\n", compile("""
                var x = 0
                function foo() {
                    if (true) {
                        x = 1
                        return
                    } else { print("Java") }
                    print("also a good coffee")
                }
                foo()
                print(x)
                """));
    }

    @Test
    void getListLength() {
        assertEquals("[1, 2, 3]\n", compile("""
            function foo() : list<int> {
                var a = [1, 2, 3]
                var b = [1, 2, 3, 4]
                if (length(a) < length(b)) {
                    return a
                }
                return b
            }
            print(foo())
            """));
    }

    @Test
    void checkcastIsImplementInIndexExpression() {
        assertEquals("b\n", compile("""
            var x = ["a","b"][1]
            print(x)
            """));
    }
}
