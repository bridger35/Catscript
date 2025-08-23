package csci468.parser;

import csci468.CatscriptTestBase;
import csci468.parser.expressions.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CatscriptParserExpressionsTest extends CatscriptTestBase {

    @Test
    public void integerLiteralParses() {
        IntegerLiteralExpression ile = parseExpression("1", false);
        assertEquals(1, ile.getValue());
    }

    @Test
    public void stringLiteralParses() {
        StringLiteralExpression expr = parseExpression("\"asdf\"", false);
        assertEquals("asdf", expr.getValue());
    }

    @Test
    public void additiveExpressionParses() {
        AdditiveExpression expr = parseExpression("1 + 1", false);
        assertTrue(expr.isAdd());
    }

    @Test
    public void additiveExpressionsAreLeftAssociative() {
        AdditiveExpression expr = parseExpression("1 + 1 + 1", false);
        assertTrue(expr.isAdd());
        assertInstanceOf(AdditiveExpression.class, expr.getLeftHandSide());
        assertInstanceOf(IntegerLiteralExpression.class, expr.getRightHandSide());
    }

    @Test
    public void additiveExpressionsCanBeParenthesized() {
        AdditiveExpression expr = parseExpression("1 + (1 + 1)", false);
        assertTrue(expr.isAdd());
        assertInstanceOf(IntegerLiteralExpression.class, expr.getLeftHandSide());
        assertInstanceOf(ParenthesizedExpression.class, expr.getRightHandSide());
    }

    @Test
    public void subtractionExpressionParses() {
        AdditiveExpression expr = parseExpression("1 - 1", false);
        assertFalse(expr.isAdd());
    }

    @Test
    public void trueExpressionParses() {
        BooleanLiteralExpression expr = parseExpression("true", false);
        assertTrue(expr.getValue());
    }

    @Test
    public void falseExpressionParses() {
        BooleanLiteralExpression expr = parseExpression("false", false);
        assertFalse(expr.getValue());
    }

    @Test
    public void nullExpressionParses() {
        NullLiteralExpression expr = parseExpression("null", false);
        assertNotNull(expr);
    }

    @Test
    public void identifierExpressionParses() {
        IdentifierExpression expr = parseExpression("x", false);
        assertEquals("x", expr.getName());
    }

    @Test
    public void listLiteralExpressionParses() {
        ListLiteralExpression expr = parseExpression("[1, 2, 3]", false);
        assertEquals(3, expr.getValues().size());
    }

    @Test
    public void emptyListLiteralExpressionParses() {
        ListLiteralExpression expr = parseExpression("[]", false);
        assertEquals(0, expr.getValues().size());
    }

    @Test
    public void functionCallExpressionParses() {
        FunctionCallExpression expr = parseExpression("foo(1, 2, 3)", false);
        assertEquals("foo", expr.getName());
        assertEquals(3, expr.getArguments().size());
    }

    @Test
    public void noArgFunctionCallExpressionParses() {
        FunctionCallExpression expr = parseExpression("foo()", false);
        assertEquals("foo", expr.getName());
        assertEquals(0, expr.getArguments().size());
    }

    @Test
    public void negativeUnaryExpressionParses() {
        UnaryExpression expr = parseExpression("-1", false);
        assertTrue(expr.isMinus());
        assertInstanceOf(IntegerLiteralExpression.class, expr.getRightHandSide());
    }

    @Test
    public void notUnaryExpressionParses() {
        UnaryExpression expr = parseExpression("not true", false);
        assertTrue(expr.isNot());
        assertInstanceOf(BooleanLiteralExpression.class, expr.getRightHandSide());
    }

    @Test
    public void nestedUnaryExpressionParses() {
        UnaryExpression expr = parseExpression("not not true", false);
        assertTrue(expr.isNot());
        assertInstanceOf(UnaryExpression.class, expr.getRightHandSide());
    }

    @Test
    public void multiplyExpressionParses() {
        FactorExpression expr = parseExpression("1 * 1",  false);
        assertTrue(expr.isMultiply());
    }

    @Test
    public void divideExpressionParses() {
        FactorExpression expr = parseExpression("1 / 1", false);
        assertFalse(expr.isMultiply());
        assertTrue(expr.isDivide());
    }

    @Test
    public void factorIsHigherPrecedenceThanAdd() {
        AdditiveExpression  expr = parseExpression("1 * 1 + 1 / 1", false);
        assertTrue(expr.isAdd());
        assertInstanceOf(FactorExpression.class, expr.getLeftHandSide());
        assertInstanceOf(FactorExpression.class, expr.getRightHandSide());
    }

    @Test
    public void factorExpressionsAreLeftAssociative() {
        FactorExpression expr = parseExpression("1 * 1 * 1", false);
        assertTrue(expr.isMultiply());
        assertInstanceOf(FactorExpression.class, expr.getLeftHandSide());
        assertInstanceOf(IntegerLiteralExpression.class, expr.getRightHandSide());
    }

    @Test
    public void lessThanExpressionParses() {
        ComparisonExpression expr = parseExpression("1 < 1", false);
        assertTrue(expr.isLessThan());
    }

    @Test
    public void lessThanEqualsExpressionParses() {
        ComparisonExpression expr = parseExpression("1 <= 1", false);
        assertTrue(expr.isLessThanOrEqual());
    }

    @Test
    public void greaterThanExpressionParses() {
        ComparisonExpression expr = parseExpression("1 > 1", false);
        assertTrue(expr.isGreater());
    }

    @Test
    public void greaterThanEqualsExpressionParses() {
        ComparisonExpression expr = parseExpression("1 >= 1", false);
        assertTrue(expr.isGreaterThanOrEqual());
    }

    @Test
    public void equalityExpressionParses() {
        EqualityExpression expr = parseExpression("1 == 1", false);
        assertTrue(expr.isEqual());
    }

    @Test
    public void notEqualExpressionParses() {
        EqualityExpression equalityExpression = parseExpression("1 != 1", false);
        assertFalse(equalityExpression.isEqual());
    }

    @Test
    public void indexExpressionParses() {
        IndexExpression expr = parseExpression("[256][0]", false);
        assertInstanceOf(ListLiteralExpression.class, expr.getExpression());
        assertInstanceOf(IntegerLiteralExpression.class, expr.getIndex());
        assertEquals(CatscriptType.INT, expr.getIndex().getType());
    }

    @Test
    public void functionCallTokensSet() {
        FunctionCallExpression expr = parseExpression("foo()", false);
        assertNotNull(expr.getStart());
        assertNotNull(expr.getEnd());
    }

    @Test
    public void syntaxErrorExpressionTokensSet() {
        SyntaxErrorExpression synErrExpr = parseExpression("!= 2", false);
        assertNotNull(synErrExpr.getStart());
        assertNotNull(synErrExpr.getEnd());
    }

    @Test
    public void parenthesizedExpressionTokensSet() {
        ParenthesizedExpression expr = parseExpression("(1)", false);
        assertNotNull(expr.getStart());
        assertNotNull(expr.getEnd());
    }

    @Test
    public void listLiteralExpressionTokensSet() {
        ListLiteralExpression expr = parseExpression("[1, 2, 3]", false);
        assertNotNull(expr.getStart());
        assertNotNull(expr.getEnd());
    }

    @Test
    public void identifierExpressionTokensSet() {
        IdentifierExpression expr = parseExpression("x", false);
        assertNotNull(expr.getStart());
        assertNotNull(expr.getEnd());
    }

    @Test
    public void nullLiteralExpressionTokensSet() {
        NullLiteralExpression expr = parseExpression("null", false);
        assertNotNull(expr.getStart());
        assertNotNull(expr.getEnd());
    }

    @Test
    public void booleanLiteralExpressionTokensSet() {
        BooleanLiteralExpression expr = parseExpression("true", false);
        assertNotNull(expr.getStart());
        assertNotNull(expr.getEnd());
    }

    @Test
    public void stringLiteralExpressionTokensSet() {
        StringLiteralExpression expr = parseExpression("\"foo\"", false);
        assertNotNull(expr.getStart());
        assertNotNull(expr.getEnd());
    }

    @Test
    public void integerLiteralExpressionTokensSet() {
        IntegerLiteralExpression expr = parseExpression("1", false);
        assertNotNull(expr.getStart());
        assertNotNull(expr.getEnd());
    }

    @Test
    public void equalityExpressionTokensSet() {
        EqualityExpression expr = parseExpression("1 == 1", false);
        assertNotNull(expr.getStart());
        assertNotNull(expr.getEnd());
    }

    @Test
    public void indexExpressionTokensSet() {
        IndexExpression expr = parseExpression("[256][0]", false);
        assertNotNull(expr.getStart());
        assertNotNull(expr.getEnd());
    }

    @Test
    public void unaryExpressionTokensSet() {
        UnaryExpression expr = parseExpression("-1", false);
        assertNotNull(expr.getStart());
        assertNotNull(expr.getEnd());
    }

    @Test
    public void factorExpressionTokensSet() {
        FactorExpression expr = parseExpression("1 / 1", false);
        assertNotNull(expr.getStart());
        assertNotNull(expr.getEnd());
    }

    @Test
    public void additiveExpressionTokensSet() {
        AdditiveExpression expr = parseExpression("1 + 1", false);
        assertNotNull(expr.getStart());
        assertNotNull(expr.getEnd());
    }

    @Test
    public void comparisonExpressionTokensSet() {
        ComparisonExpression expr = parseExpression("1 > 1", false);
        assertNotNull(expr.getStart());
        assertNotNull(expr.getEnd());
    }

    @Test
    public void factorExpressionModulusParses() {
        FactorExpression expr = parseExpression("1 % 1", false);
        assertTrue(expr.isRemainder());
    }

}
