package csci468.eval;

import csci468.CatscriptTestBase;
import csci468.parser.expressions.NullLiteralExpression;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CatscriptBasicExpressionEvalTest extends CatscriptTestBase {

    @Test
    void integerLiteralEvaluatesProperly() {
        assertEquals(1, evaluateExpression("1"));
    }

    @Test
    void booleanLiteralEvaluatesProperly() {
        assertEquals(true, evaluateExpression("true"));
    }

    @Test
    void nullLiteralEvaluatesProperly() {
        assertNull(evaluateExpression("null"));
    }

    @Test
    void stringLiteralEvaluatesProperly() {
        assertEquals("asdf", evaluateExpression("\"asdf\""));
    }

    @Test
    void listLiteralEvaluatesProperly() {
        assertEquals(Arrays.asList(1, 2, 3), evaluateExpression("[1, 2, 3]"));
    }

    @Test
    void listLiteralValueEvaluatedProperly() {
        assertEquals(List.of(2), evaluateExpression("[1 + 1]"));
    }

    @Test
    void unaryNegationEvaluatesProperly() {
        assertEquals(-1, evaluateExpression("-1"));
    }

    @Test
    void unaryNotEvaluatesProperly() {
        assertEquals(false, evaluateExpression("not true"));
    }

    @Test
    void factorExpressionEvaluatesProperly() {
        assertAll(
                () -> assertEquals(2, evaluateExpression("1 * 2")),
                () -> assertEquals(4, evaluateExpression("8 / 2")),
                () -> assertEquals(4, evaluateExpression("2 * 4 / 2")),
                () -> assertEquals(0, evaluateExpression("4 % 2"))
        );
    }

    @Test
    void additiveExpressionEvaluatesProperly() {
        assertAll(
                () -> assertEquals(2, evaluateExpression("1 + 1")),
                () -> assertEquals(0, evaluateExpression("1 - 1")),
                () -> assertEquals(-2, evaluateExpression("1 - 2 - 1"))
        );
    }

    @Test
    void additiveStringExpressionEvaluatesProperly() {
        assertAll(
                () -> assertEquals("1a", evaluateExpression("1 + \"a\"")),
                () -> assertEquals("a1", evaluateExpression("\"a\" + 1")),
                () -> assertEquals("nulla", evaluateExpression("null + \"a\"")),
                () -> assertEquals("anull", evaluateExpression("\"a\" + null"))
        );
    }

    @Test
    void comparisonExpressionEvaluatesProperly() {
        assertAll(
                () -> assertEquals(false, evaluateExpression("1 > 2")),
                () -> assertEquals(false, evaluateExpression("1 >= 2")),
                () -> assertEquals(true, evaluateExpression("1 <= 2")),
                () -> assertEquals(true, evaluateExpression("1 < 2")),

                () -> assertEquals(true, evaluateExpression("2 > 1")),
                () -> assertEquals(true, evaluateExpression("2 >= 1")),
                () -> assertEquals(false, evaluateExpression("2 <= 1")),
                () -> assertEquals(false, evaluateExpression("2 < 1")),

                () -> assertEquals(false, evaluateExpression("1 > 1")),
                () -> assertEquals(true, evaluateExpression("1 >= 1")),
                () -> assertEquals(true, evaluateExpression("1 <= 1")),
                () -> assertEquals(false, evaluateExpression("2 < 1"))
        );

    }

    @Test
    void equalityExpressionEvaluatesProperly() {
        assertAll(
                () -> assertEquals(true, evaluateExpression("1 == 1")),
                () -> assertEquals(true, evaluateExpression("true == true")),
                () -> assertEquals(true, evaluateExpression("null == null")),
                () -> assertEquals(true, evaluateExpression("true != null")),
                () -> assertEquals(true, evaluateExpression("true != 1"))
        );
    }

    @Test
    void parenthesizedExpressionEvaluatesProperly() {
        assertEquals(1, evaluateExpression("(1)"));
    }

    @Test
    void listIndexingWorks() {
        assertAll(
                () -> assertNull(evaluateExpression("[][0]")),
                () ->  assertEquals(42, evaluateExpression("[42][0]")),
                () ->  assertEquals(3, evaluateExpression("[1, 2, 3, 4][2]")),
                () ->  assertEquals(0, evaluateExpression("[1, 2, 3, 4][6]")),
                () -> assertNull(evaluateExpression("[1, true, 3, 4][6]")),
                () ->  assertEquals(false, evaluateExpression("[true, false][2]")),
                () ->  assertEquals(List.of(), evaluateExpression("[[], []][1]"))
        );
    }
}
