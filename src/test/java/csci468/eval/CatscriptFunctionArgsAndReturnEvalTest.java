package csci468.eval;

import csci468.CatscriptTestBase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CatscriptFunctionArgsAndReturnEvalTest extends CatscriptTestBase {

    @Test
    void voidFunctionWorksProperly() {
        assertEquals("10\n", executeProgram("""
                var x = 10
                function foo() {}
                foo()
                print(x)
        """));
    }

    @Test
    void noTypeArgWorksProperly() {
        assertEquals("1\n", executeProgram("""
                function foo(x) { print(x) }
                foo(1)
        """));
    }

    @Test
    void objectTypeArgWorksProperly() {
        assertEquals("1\n", executeProgram("""
                function foo(x : object) { print(x) }
                foo(1)
        """));
    }

    @Test
    void intTypeArgWorksProperly() {
        assertEquals("1\n", executeProgram("""
                function foo(x : int) { print(x) }
                foo(1)
        """));
    }

    @Test
    void booleanTypeArgWorksProperly() {
        assertEquals("true\n", executeProgram("""
                function foo(x : bool) { print(x) }
                foo(true)
        """));
    }

    @Test
    void stringTypeArgWorksProperly() {
        assertEquals("foo\n", executeProgram("""
                function foo(x : string) { print(x) }
                foo(\"foo\")
        """));
    }

    @Test
    void listTypeArgWorksProperly() {
        assertEquals("[1, 2, 3]\n", executeProgram("""
                function foo(x : list) { print(x) }
                foo([1, 2, 3])
        """));
    }

    @Test
    void listTypeWithComponentTypeArgWorksProperly() {
        assertEquals("[1, 2, 3]\n", executeProgram("""
                function foo(x : list<int>) { print(x) }
                foo([1, 2, 3])
        """));
    }

    @Test
    void mutliArgumentFunctionsWork() {
        assertAll(
                () -> assertEquals("1\n", executeProgram("""
                        function foo(x, y, z) { print(x) }
                        foo(1, 2, 3)
                """)),
                () -> assertEquals("2\n", executeProgram("""
                        function foo(x, y, z) { print(y) }
                        foo(1, 2, 3)
                """)),
                () -> assertEquals("3\n", executeProgram("""
                        function foo(x, y, z) { print(z) }
                        foo(1, 2, 3)
                """))
        );
    }

    @Test
    void returnObjectWorksProperly() {
        assertAll(
                () -> assertEquals("1\n", executeProgram("""
                        function foo() : object { return 1 }
                        print(foo())
                """)),
                () -> assertEquals("true\n", executeProgram("""
                        function foo() : object { return true }
                        print(foo())
                """)),
                () -> assertEquals("foo\n", executeProgram("""
                        function foo() : object { return \"foo\" }
                        print(foo())
                """))
        );
    }

    @Test
    void returnIntWorksProperly() {
        assertEquals("1\n", executeProgram("""
                function foo() : int { return 1 }
                print(foo())
        """));
    }

    @Test
    void returnBoolWorksProperly() {
        assertEquals("true\n", executeProgram("""
                function foo() : bool { return true }
                print(foo())
        """));
    }

    @Test
    void returnListWorksProperly() {
        assertEquals("[1, 2, 3]\n", executeProgram("""
                function foo() : list { return [1, 2, 3] }
                print(foo())
        """));
    }

    @Test
    void returnListWithComponentTypeWorksProperly() {
        assertEquals("[1, 2, 3]\n", executeProgram("""
                function foo() : list<int> { return [1, 2, 3] }
                print(foo())
        """));
    }

    @Test
    void EndToEndFibonacci() {
        assertEquals("1\n1\n2\n3\n5\n8\n13\n21\n34\n55\n89\n144\n233\n", executeProgram("""
                var a = 1
                var b = 1
                print(a)
                print(b)
                while (b < 100) {
                    a = a + b
                    b = a - b
                    print(a)
                }
                """));
    }

    @Test
    void EndToEndCollatz() {
        assertEquals("12\n6\n3\n10\n5\n16\n8\n4\n2\n1\n", executeProgram("""
                var n = 12
                while (n != 1) {
                    print(n)
                    if (n % 2 == 0) {
                        n = n / 2
                    } else {
                        n = (n * 3) + 1
                    }
                }
                print(n)
                """));
    }

}