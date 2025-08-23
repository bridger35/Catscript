package csci468.parser;

import csci468.CatscriptTestBase;
import csci468.parser.statements.FunctionDefinitionStatement;
import csci468.parser.statements.Statement;
import csci468.parser.statements.SyntaxErrorStatement;
import csci468.tokenizer.Token;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CatScriptParserStatementsTestErrors extends CatscriptTestBase {

    @Test
    public void printStatementEnsuresClosingParen() {
        Statement statement = parseStatement("print(1", false);
        assertNotNull(statement);
        assertTrue(statement.hasErrors());
    }

    @Test
    public void forStatementEnsuresClosingBrace() {
        Statement statement = parseStatement("for(x in [1, 2, 3]){ print(x)", false);
        assertNotNull(statement);
        assertTrue(statement.hasErrors());
    }

    @Test
    public void whileStatementEnsuresClosingBrace() {
        Statement statement = parseStatement("while(true){ print(\"foo\")", false);
        assertNotNull(statement);
        assertTrue(statement.hasErrors());
    }

    @Test
    public void ifStatementEnsuresClosingBrace() {
        Statement statement = parseStatement("if(x > 10){ print(x)", false);
        assertNotNull(statement);
        assertTrue(statement.hasErrors());
    }

    @Test
    public void elseStatementEnsuresClosingBrace() {
        Statement statement = parseStatement("if(x > 10){ print(x) } else { ", false);
        assertNotNull(statement);
        assertTrue(statement.hasErrors());
    }

    @Test
    public void listTypeTokenError() {
        Statement statement = parseStatement("var x : list<int) = [1, 2, 3]", false);
        List<ParseError> errors = statement.getErrors();
        assertNotNull(errors);
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, errors.getFirst().getErrorType());
    }

    @Test
    public void variableStmtIncorrectIdentifier() {
        ParseErrorKind error = getFirstParseErrorKind("var 1 = 1");
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, error);
    }

    @Test
    public void variableStmtIncorrectAssignment() {
        ParseErrorKind error = getFirstParseErrorKind("var x > 1");
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, error);
    }

    @Test
    public void ifStatementLeftParenError() {
        Statement statement = parseStatement("if [10 == 10) {}", false);
        assertTrue(statement.hasError(ParseErrorKind.UNEXPECTED_TOKEN));
    }

    @Test
    public void ifStatementRightParenError() {
        ParseErrorKind error = getFirstParseErrorKind("if (10 == 10] {}");
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, error);
    }

    @Test
    public void ifStatementLeftBraceError() {
        ParseErrorKind error = getFirstParseErrorKind("if (10 == 10) [}");
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, error);
    }

    @Test
    public void ifStatementRightBraceError() {
        ParseErrorKind error = getFirstParseErrorKind("if (10 == 10) {]");
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, error);
    }

    @Test
    public void elseStmtLeftBraceError() {
        ParseErrorKind error = getFirstParseErrorKind("if (10 == 10) {} else [}");
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, error);
    }

    @Test
    public void elseStmtRightBraceError() {
        ParseErrorKind error = getFirstParseErrorKind("if (10 == 10) {} else {]");
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, error);
    }

    @Test
    public void forStatementLeftParenError() {
        Statement statement = parseStatement("for )x in [1, 2, 3]){ print(x) }", false);
        List<ParseError> errors = statement.getErrors();
        assertFalse(errors.isEmpty());
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, errors.getFirst().getErrorType());
    }

    @Test
    public void forStatementIdentifierError() {
        Statement statement = parseStatement("for (1 in [1, 2, 3]){ print(x) }", false);
        List<ParseError> errors = statement.getErrors();
        assertFalse(errors.isEmpty());
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, errors.getFirst().getErrorType());
    }

    @Test
    public void forStatementKeywordError() {
        Statement statement = parseStatement("for (x im [1, 2, 3]){ print(x) }", false);
        List<ParseError> errors = statement.getErrors();
        assertFalse(errors.isEmpty());
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, errors.getFirst().getErrorType());
    }

    @Test
    public void forStatementRightParenError() {
        Statement statement = parseStatement("for (x in [1, 2, 3]({ print(x) }", false);
        List<ParseError> errors = statement.getErrors();
        assertFalse(errors.isEmpty());
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, errors.getFirst().getErrorType());
    }

    @Test
    public void forStatementLeftBraceError() {
        Statement statement = parseStatement ("for (x in [1, 2, 3])} print(x) }",  false);
        List<ParseError> errors = statement.getErrors();
        assertFalse(errors.isEmpty());
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, errors.getFirst().getErrorType());
    }

    @Test
    public void whileStatementLeftParenError() {
        Statement statement = parseStatement("while )10 == 10) {}", false);
        List<ParseError> errors = statement.getErrors();
        assertFalse(errors.isEmpty());
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, errors.getFirst().getErrorType());
    }

    @Test
    public void whileStatementRightParenError() {
        Statement statement = parseStatement("while (10 == 10( {}", false);
        List<ParseError> errors = statement.getErrors();
        assertFalse(errors.isEmpty());
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, errors.getFirst().getErrorType());
    }

    @Test
    public void whileStatementLeftBraceError() {
        Statement statement = parseStatement("while ( 10 == 10) }}", false);
        List<ParseError> errors = statement.getErrors();
        assertFalse(errors.isEmpty());
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, errors.getFirst().getErrorType());
    }

    @Test
    public void indexAssignmentStmtRightBracketError() {
        Statement statement = parseStatement("x[0) = 254", false);
        List<ParseError> errors = statement.getErrors();
        assertFalse(errors.isEmpty());
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, errors.getFirst().getErrorType());
    }

    @Test
    public void indexAssignmentStmtEqualsTokenError() {
        Statement statement = parseStatement("x[0] { 254", false);
        List<ParseError> errors = statement.getErrors();
        assertFalse(errors.isEmpty());
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, errors.getFirst().getErrorType());
    }

    @Test
    public void funcDefnStmtIdentifierTokenError() {
        Statement statement = parseStatement("function 1() : int {return 10}", false);
        List<ParseError> errors = statement.getErrors();
        assertFalse(errors.isEmpty());
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, errors.getFirst().getErrorType());
    }

    @Test
    public void functionDefinitionStatementLeftParenError() {
        Statement statement = parseStatement("""
                       function foo{) : int {
                            return 254
                       }
                       """, false);
        List<ParseError> errors = statement.getErrors();
        assertFalse(errors.isEmpty());

        ParseError error = errors.getFirst();
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, errors.getFirst().getErrorType());
        assertEquals("{", error.getLocation().getStringValue());
    }

    @Test
    public void funcDefnStmtParameterError() {
        Statement statement = parseStatement("""
                       function x(1 : object, b : int, c : bool) {}
       """, false);
        List<ParseError> errors = statement.getErrors();
        assertFalse(errors.isEmpty());

        ParseError error = errors.getFirst();
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, error.getErrorType());
        assertEquals("1", error.getLocation().getStringValue());
    }

    @Test
    public void syntaxErrorAfterIdentifierCaught() {
        FunctionDefinitionStatement functionDefinitionStatement = parseStatement("""
                       function foo() : int {
                            x{
                            return 254
                       }
                       """, false);
        Statement syntaxErrorStatement = functionDefinitionStatement.getBody().getFirst();
        assertInstanceOf(SyntaxErrorStatement.class, syntaxErrorStatement);

        Token unexpectedToken = syntaxErrorStatement.getStart();
        assertEquals("{", unexpectedToken.getStringValue());
    }

    @Test
    public void badTypeForParameterCaught() {
        FunctionDefinitionStatement functionDefinitionStatement = parseStatement("""
                      function x(a : Type404) {}
                      """, false);
        ParseElement typeLiteral = functionDefinitionStatement.getChildren().getFirst();
        ParseError error = typeLiteral.getErrors().getFirst();
        assertEquals(ParseErrorKind.BAD_TYPE_NAME, error.getErrorType());
    }

    @Test
    public void funcDefnStmtRightPrenError() {
        ParseErrorKind error = getFirstParseErrorKind("function x(a} {}");
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, error);
    }

    @Test
    public void funcDefnStmtLeftBraceError() {
        ParseErrorKind error = getFirstParseErrorKind("function x(a) (}");
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, error);
    }

    @Test
    public void funcDefnStmtRightBraceError() {
        ParseErrorKind error = getFirstParseErrorKind("function x(a) {)");
        assertEquals(ParseErrorKind.UNEXPECTED_TOKEN, error);
    }
}
