package csci468.parser;

import csci468.CatscriptTestBase;
import csci468.parser.expressions.Expression;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CatScriptParserExpressionsTestErrors extends CatscriptTestBase {

    @Test
    public void parenthesizedExpressionTokenError() {
        Expression expression = parseExpression("(1]", false);
        ParseErrorKind errorKind = expression.getErrors().getFirst().getErrorType();
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, errorKind);
    }

    @Test
    public void indexExpressionTokenError() {
        Expression expression = parseExpression("[256][0)", false);
        ParseErrorKind errorKind = expression.getErrors().getFirst().getErrorType();
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, errorKind);
    }

    @Test
    public void unterminatedFunctionCallExpressionCaught() {
        Expression expression = parseExpression("foo(1, 2", false);
        assertTrue(expression.hasError(ParseErrorKind.UNEXPECTED_TOKEN));
    }

    @Test
    public void unterminatedListLiteralCaught() {
        Expression expr = parseExpression("[1,, 2", false);
        assertTrue(expr.hasError(ParseErrorKind.UNEXPECTED_TOKEN));
    }
}
