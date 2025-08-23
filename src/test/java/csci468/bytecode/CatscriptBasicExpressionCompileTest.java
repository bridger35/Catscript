package csci468.bytecode;

import csci468.CatscriptTestBase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CatscriptBasicExpressionCompileTest extends CatscriptTestBase {

    @Test
    void integerLiteralExpressionsCompilesProperly() {
        assertEquals("1\n", compile("1"));
    }

    @Test
    void booleanLiteralExpressionsCompilesProperly() {
        assertEquals("true\n", compile("true"));
    }

    @Test
    void nullLiteralExpressionsCompilesProperly() {
        assertEquals("null\n", compile("null"));
    }

    @Test
    void stringLiteralExpressionsCompilesProperly() {
        assertEquals("asdf\n", compile("\"asdf\""));
    }

    @Test
    void listLiteralExpressionsCompilesProperly() {
        assertEquals("[1, 2, 3]\n", compile("[1, 2, 3]"));
    }

    @Test
    void unaryNegationCompilesProperly() {
        assertEquals("-1\n", compile("-1"));
    }

    @Test
    void unaryNotCompilesProperly() {
        assertEquals("false\n", compile("not true"));
    }

    @Test
    void factorExpressionCompilesProperly() {
        assertAll(
                () -> assertEquals("2\n", compile("1 * 2")),
                () -> assertEquals("4\n", compile("8 / 2")),
                () -> assertEquals("4\n", compile("2 * 4 / 2")),
                () -> assertEquals("0\n", compile("4 % 2"))
        );
    }

    @Test
    void additiveExpressionCompilesProperly() {
        assertAll(
                () -> assertEquals("2\n", compile("1 + 1")),
                () -> assertEquals("0\n", compile("1 - 1")),
                () -> assertEquals("-2\n", compile("1 - 2 - 1"))
        );
    }

    @Test
    void additiveStringExpressionCompilesProperly() {
        assertAll(
                () -> assertEquals("1a\n", compile("1 + \"a\"")),
                () -> assertEquals("a1\n", compile("\"a\" + 1")),
                () -> assertEquals("nulla\n", compile("null + \"a\"")),
                () -> assertEquals("anull\n", compile("\"a\" + null"))
        );
    }

    @Test
    void comparisonExpressionCompilesProperly() {
        assertAll(
                () -> assertEquals("false\n", compile("1 > 2")),
                () -> assertEquals("false\n", compile("1 >= 2")),
                () -> assertEquals("true\n", compile("1 <= 2")),
                () -> assertEquals("true\n", compile("1 < 2")),

                () -> assertEquals("true\n", compile("2 > 1")),
                () -> assertEquals("true\n", compile("2 >= 1")),
                () -> assertEquals("false\n", compile("2 <= 1")),
                () -> assertEquals("false\n", compile("2 < 1")),

                () -> assertEquals("false\n", compile("1 > 1")),
                () -> assertEquals("true\n", compile("1 >= 1")),
                () -> assertEquals("true\n", compile("1 <= 1")),
                () -> assertEquals("false\n", compile("2 < 1"))
        );
    }

    @Test
    void equalityExpressionCompilesProperly() {
        assertAll(
                () -> assertEquals("true\n", compile("1 == 1")),
                () -> assertEquals("true\n", compile("true == true")),
                () -> assertEquals("true\n", compile("null == null")),
                () -> assertEquals("true\n", compile("true != null")),
                () -> assertEquals("true\n", compile("true != 1"))
        );
    }

    @Test
    void parenthesizedExpressionCompilesProperly() {
        assertEquals("1\n", compile("(1)"));
    }

    @Test
    void listIndexingWorks() {
        assertAll(
                () -> assertEquals("null\n", compile("[][0]")),
                () -> assertEquals("42\n", compile("[42][0]")),
                () -> assertEquals("3\n", compile("[1, 2, 3, 4][2]")),
                () -> assertEquals("0\n", compile("[1, 2, 3, 4][6]")),
                () -> assertEquals("null\n", compile("[1, true, 3, 4][6]")),
                () -> assertEquals("false\n", compile("[true, false][2]")),
                () -> assertEquals("[]\n", compile("[[], []][1]"))
        );
    }
}
