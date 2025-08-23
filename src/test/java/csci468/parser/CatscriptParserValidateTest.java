package csci468.parser;

import csci468.CatscriptTestBase;
import csci468.tokenizer.TokenType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CatscriptParserValidateTest extends CatscriptTestBase {

    @Test
    void whileBodyStmtsAreValidated() {
        ParseError parseError = getFirstParseError("""
                var x = true
                var count = 0
                while(x) {
                    var count = 1
                    x = false
                }
        """);
        assertEquals(ParseErrorKind.DUPLICATE_NAME, parseError.getErrorType());
        assertEquals(TokenType.VAR, parseError.getLocation().getType());
    }

    @Test
    void additiveExprValidated() {
        //ensure validation on assignmentStmt and additiveExpr
        List<ParseError> errors = getErrors("""
                var x = 1
                var y = 2
                x = x + y
                """);
        assertEquals(0, errors.size());
    }

    @Test
    void comparisonExpressionSidesValidated() {
        List<ParseError> errors = getErrors("""
                var x = 1
                var y = 2
                var z = y > x
        """);
        assertEquals(0, errors.size());
    }

    @Test
    void equalityExpressionRightValidated() {
        ParseError parseError = getFirstParseError("""
                var x = 2
                var y = 2
                var z = a == y
        """);
        assertEquals(ParseErrorKind.UNKNOWN_NAME, parseError.getErrorType());
        assertEquals(TokenType.IDENTIFIER, parseError.getLocation().getType());
    }

    @Test
    void equalityExpressionLeftValidated() {
        ParseError parseError = getFirstParseError("""
                var x = 2
                var y = 2
                var z = x == b
        """);
        assertEquals(ParseErrorKind.UNKNOWN_NAME, parseError.getErrorType());
        assertEquals(TokenType.IDENTIFIER, parseError.getLocation().getType());
    }

    @Test
    void factorExpressionSidesValidated() {
        List<ParseError> errors = getErrors("""
                var x = 2
                var y = 2
                var z = x / y
        """);
        assertEquals(0, errors.size());
    }

    @Test
    void functionCallExprArgumentsValidated() {
        List<ParseError> errors = getErrors("""
                var x = 2
                function foo(y : int) {
                    print(y)
                }
                foo(x)
        """);
        assertEquals(0, errors.size());
    }

    @Test
    void indexExpressionIndexValidated() {
        List<ParseError> errors = getErrors("""
                var x = [1, 2, 3]
                var y = 0
                var z = x[y]
        """);
        assertEquals(0, errors.size());
    }

    @Test
    void listLiteralExpressionValueValidated() {
        List<ParseError> errors = getErrors("""
                var y = 2
                var x = [1, y, 3]
        """);
        assertEquals(0, errors.size());
    }

    @Test
    void parenthesizedExprExprValidated() {
        ParseError parseError = getFirstParseError("""
                var y = (x)
        """);
        assertEquals(ParseErrorKind.UNKNOWN_NAME, parseError.getErrorType());
        assertEquals(TokenType.IDENTIFIER, parseError.getLocation().getType());
    }

    @Test
    void unaryExprExprValidated() {
        List<ParseError> errors = getErrors("""
                var x = 1
                var y = -x
        """);
        assertEquals(0, errors.size());
    }

    @Test
    void trueStatementsValidated() {
        ParseError parseError = getFirstParseError("""
                if (true) {
                    var y = x
                }
        """);
        assertEquals(ParseErrorKind.UNKNOWN_NAME, parseError.getErrorType());
        assertEquals(TokenType.IDENTIFIER, parseError.getLocation().getType());
    }

    @Test
    void elseStatementsValidated() {
        ParseError parseError = getFirstParseError("""
                if (false) {} else {
                    var y = x
                }
        """);
        assertEquals(ParseErrorKind.UNKNOWN_NAME, parseError.getErrorType());
        assertEquals(TokenType.IDENTIFIER, parseError.getLocation().getType());
    }

    @Test
    void indexAssignStmtIndexValidated() {
        List<ParseError> errors = getErrors("""
                var x = [1, 2, 3]
                var y = 0
                x[y] = 5
        """);
        assertEquals(0, errors.size());
    }

    @Test
    void indexAssignStmtValueValidated() {
        List<ParseError> errors = getErrors("""
                var x = [1, 1, 3]
                var y = 7
                x[2] = y
        """);
        assertEquals(0, errors.size());
    }

    @Test
    void returnStatementExprValidated() {
        List<ParseError> errors = getErrors("""
                function foo() : int {
                    var x = 117
                    return x
                }
        """);
        assertEquals(0, errors.size());
    }
}
