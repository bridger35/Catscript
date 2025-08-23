package csci468.parser;

import csci468.CatscriptTestBase;
import csci468.parser.statements.AssignmentStatement;
import csci468.parser.statements.Statement;
import csci468.tokenizer.TokenType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CatscriptParserErrorsTest extends CatscriptTestBase {

    @Test
    public void basicSymbolErrorWorks() {
        List<ParseError> errors = getErrors("asdf");
        assertError(errors, 0, ParseErrorKind.UNKNOWN_NAME, 1, 0);
    }

    @Test
    void assignmentUndeclaredVarError() {
        ParseErrorKind parseErrorKind = getFirstParseErrorKind("""
                x = true
                """);
        assertEquals(ParseErrorKind.UNKNOWN_NAME, parseErrorKind);
    }

    @Test
    void assignmentOfGlobalVariable() {
        List<Statement> statements = getProgramStatements("""
                var x = 0
                x = 1
                """);
        AssignmentStatement assignmentStatement = (AssignmentStatement) statements.get(1);
        assertTrue(assignmentStatement.isGlobal());
    }


    @Test
    void undefinedFunctionErrorCaught() {
        ParseErrorKind errorKind = getFirstParseErrorKind("foo()");
        assertEquals(ParseErrorKind.UNKNOWN_NAME, errorKind);
    }

    @Test
    void extraParameterErrorCaught() {
        ParseErrorKind errorKind = getFirstParseErrorKind("""
                function foo(x:int) {}
                foo(1, 2)
                """);
        assertEquals(ParseErrorKind.ARG_MISMATCH, errorKind);
    }

    @Test
    void missingParameterErrorCaught() {
        ParseErrorKind errorKind = getFirstParseErrorKind("""
                function foo(x:int, y:int) {}
                foo(1)
                """);
        assertEquals(ParseErrorKind.ARG_MISMATCH, errorKind);
    }

    @Test
    void scopingErrorInForStatement() {
        ParseErrorKind parseErrorKind = getFirstParseErrorKind("""
                for (x in [1, 2, 3]) {
                    print(x)
                    }
                print(x)
                """);
        assertEquals(ParseErrorKind.UNKNOWN_NAME, parseErrorKind);
    }

    @Test
    void  noScopingErrorInForStatement() {
        List<ParseError> errors = getErrors("""
                var y = 5
                for (x in [1, 2, 3]) {
                    print(x)
                    }
                print(y)
                """);
        assertEquals(0, errors.size());
    }

    @Test
    void noScopingErrorInIfStatement() {
        List<ParseError> errors = getErrors("""
                var y = 1
                if (true) {}
                y = 0
                """);
        assertEquals(0, errors.size());
    }

    @Test
    void scopingErrorInElseStatement() {
        ParseErrorKind parseError = getFirstParseErrorKind("""
                if (false) {} else {
                    var x = 1
                }
                x = 0
        """);
        assertEquals(ParseErrorKind.UNKNOWN_NAME, parseError);
    }

    @Test
    void indexAssignmentUndeclaredError() {
        ParseErrorKind parseError = getFirstParseErrorKind("""
                x[0] = 5
                """);
        assertEquals(ParseErrorKind.UNKNOWN_NAME, parseError);
    }

    @Test
    void noScopingErrorInWhileStatement() {
        List<ParseError> errors = getErrors("""
                var y = 0
                var x = 5
                while(x == 5) {
                    x = 0
                }
                y = 5
        """);
        assertEquals(0, errors.size());
    }

    @Test
    void scopingErrorInWhileStatement() {
        ParseErrorKind parseError = getFirstParseErrorKind("""
                var x = 5
                while(x == 5) {
                    x = 0
                    var y = 5
                }
                y = 0
        """);
        assertEquals(ParseErrorKind.UNKNOWN_NAME, parseError);
    }

    @Test
    public void functionHasReturnCoverage() {
        List<ParseError> errors = getErrors("""
                        function foo() : bool {
                            if(true) {
                             return true
                           } else {
                             return false
                           }
                        }""");
        assertEquals(0, errors.size());
    }

    @Test
    public void returnCoverageErrorInElseStatement() {
        List<ParseError> errors = getErrors("""
                function foo() : bool {
                    if(true) {
                        return true
                    }
                }
        """);
        assertError(errors, 0, ParseErrorKind.MISSING_RETURN_STATEMENT, 1, 0);
    }

    @Test
    public void returnCoverageErrorInIfStatement() {
        List<ParseError> errors = getErrors("""
                function foo() : bool {
                    if (true) {} else {
                        return true
                    }
                }
        """);
        assertError(errors, 0, ParseErrorKind.MISSING_RETURN_STATEMENT, 1, 0);
    }

    @Test
    public void returnCoverageErrorInForStatement() {
        List<ParseError> errors = getErrors("""
                        function foo() : bool {
                            for(x in []) {
                                return true
                                }
                        }
        """);
        assertError(errors, 0, ParseErrorKind.MISSING_RETURN_STATEMENT, 1, 0);
    }

    @Test
    public void topLevelReturnHasError() {
        List<ParseError> errors = getErrors("return true");
        assertError(errors, 0, ParseErrorKind.INVALID_RETURN_STATEMENT, 1, 0);
    }

    @Test
    public void topLevelReturnErrorPlacement() {
        ParseError error = getFirstParseError("return true");
        assertEquals(TokenType.RETURN, error.getLocation().getType());
    }

    private void assertError(List<ParseError> errors, int errorIndex, ParseErrorKind errorType) {
        assertError(errors, errorIndex, errorType, -1, -1);
    }
    private void assertError(List<ParseError> errors, int errorIndex, ParseErrorKind errorType, int line, int lineOffset) {
        if (errorIndex >= errors.size()) {
            fail("No error at index " + errorIndex);
        } else {
            ParseError parseError = errors.get(errorIndex);
            assertEquals(errorType, parseError.getErrorType());
            if (line > 0) {
                assertEquals(line, parseError.getLocation().getLine());
            }
            if (lineOffset > 0) {
                assertEquals(lineOffset, parseError.getLocation().getLineOffset());
            }
        }
    }


}
