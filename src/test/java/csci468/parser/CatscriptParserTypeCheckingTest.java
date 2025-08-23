package csci468.parser;

import csci468.CatscriptTestBase;
import csci468.parser.expressions.*;
import csci468.parser.statements.*;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CatscriptParserTypeCheckingTest extends CatscriptTestBase {

    @Test
    void basicExpressionsHaveProperType() {
        assertAll(
                () -> assertEquals(CatscriptType.INT, parseExpression("1").getType()),
                () -> assertEquals(CatscriptType.STRING, parseExpression("\"\"").getType()),
                () -> assertEquals(CatscriptType.BOOLEAN, parseExpression("true").getType()),
                () -> assertEquals(CatscriptType.BOOLEAN, parseExpression("false").getType()),
                () -> assertEquals(CatscriptType.NULL, parseExpression("null").getType()),
                () -> assertEquals(CatscriptType.INT, parseExpression("1 + 1").getType()),
                () -> assertEquals(CatscriptType.STRING, parseExpression("\"\" + 1").getType()),
                () -> assertEquals(CatscriptType.INT, parseExpression("1 * 1").getType()),
                () -> assertEquals(CatscriptType.BOOLEAN, parseExpression("1 > 1").getType()),
                () -> assertEquals(CatscriptType.BOOLEAN, parseExpression("1 == 1").getType()),
                () -> assertEquals(CatscriptType.INT, parseExpression("-1").getType()),
                () -> assertEquals(CatscriptType.BOOLEAN, parseExpression("not true").getType())
        );
    }

    @Test
    void identifiersAreCorrect() {
        PrintStatement printStatement = parseStatement("var x = 1 print( x )", 1);
        assertEquals(CatscriptType.INT, printStatement.getExpression().getType());
    }

    @Test
    void functionCallsAreCorrect() {
        PrintStatement printStatement = parseStatement("function x():int{return 10} print( x() )", 1);
        assertEquals(CatscriptType.INT, printStatement.getExpression().getType());
    }

    @Test
    void typeInferenceForVars() {
        VariableStatement variableStatement = parseStatement("var x = 10");
        assertEquals(CatscriptType.INT, variableStatement.getType());
    }

    @Test
    void varTypeError() {
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, getFirstParseErrorKind("var x : bool = 10"));
    }

    @Test
    void assignmentTypeError() {
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, getFirstParseErrorKind("""
                var x = 10
                x = true
                """));
    }

    @Test
    void unaryNotTypeError() {
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, getFirstParseErrorKind("not 1"));
    }

    @Test
    void unaryNegationTypeError() {
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, getFirstParseErrorKind("- true"));
    }

    @Test
    void factorTypeErrorLeftSide() {
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, getFirstParseErrorKind("true * 1"));
    }

    @Test
    void factorTypeErrorRightSide() {
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, getFirstParseErrorKind("1 * false"));
    }

    @Test
    void additiveTypeErrorRightSide() {
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, getFirstParseErrorKind("1 + true"));
    }

    @Test
    void additiveTypeErrorLeftSide() {assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, getFirstParseErrorKind("true + 1"));}

    @Test
    void comparativeTypeErrorRightSide() {
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, getFirstParseErrorKind("1 > true"));
    }

    @Test
    void comparativeTypeErrorLeftSide() {
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, getFirstParseErrorKind("true > 1"));
    }

    @Test
    void expectedBoolButIntReturned() {
        // int is not compatible with boolean
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, getFirstParseErrorKind("function foo() : bool {return 1}"));
    }

    @Test
    void expectedBoolButVoidReturned() {
        // must return something
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, getFirstParseErrorKind("function foo() : bool {return}"));
    }

    @Test
    void expectedVoidButIntReturned() {
        // int is not compatible with void
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, getFirstParseErrorKind("function foo() {return 1}"));
    }

   @Test
   void functionCallAssignabilityTypeError() {
        ParseErrorKind errorKind = getFirstParseErrorKind("""
                function foo(x:int) {}
                foo(true)
                """);
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, errorKind);
   }

    @Test
    void incorrectCallCaught() {
        ParseErrorKind errorKind = getFirstParseErrorKind("""
                function foo() {}
                var x = 5
                x()
        """);
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, errorKind);
    }

    @Test
    void functionTypeIsSet() {
        List<Statement> statements = getProgramStatements("""
                function foo() :int {return 1}
                foo()
        """);
        FunctionCallStatement funcCallStmt = (FunctionCallStatement) statements.get(1);
        FunctionCallExpression funcCallExpr = (FunctionCallExpression) funcCallStmt.getChildren().getFirst();
        assertEquals(CatscriptType.getFunctionType(
                Collections.emptyList(), CatscriptType.INT),
                funcCallExpr.getFunctionType());
    }

    @Test
    void indexExpressionIndexTypeError() {
        ParseErrorKind parseErrorKind = getFirstParseErrorKind("""
               [1, 2, 3]["Vergil"]
        """);
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, parseErrorKind);

    }

    @Test
    void indexExpressionExprTypeError() {
        ParseErrorKind parseErrorKind = getFirstParseErrorKind("""
                "Mickey"[1]
        """);
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, parseErrorKind);
    }

    @Test
    void listIsCorrectType() {
        IndexExpression indexExpression = parseExpression("""
                [1, "Dutch", 3][2]
        """);
        ListLiteralExpression listLiteralExpression = (ListLiteralExpression) indexExpression.getExpression();
        assertEquals(CatscriptType.ListType.OBJECT.getListType(), listLiteralExpression.getType());
    }

    @Test
    void emptyListIsCorrectType() {
        ListLiteralExpression listLiteralExpression = parseExpression("[]");
        assertEquals(CatscriptType.ListType.OBJECT.getListType(), listLiteralExpression.getType());
    }

    @Test
    void componentTypeIsCorrect() {
        ForStatement forStatement = parseStatement("""
                for (x in [1, 2, 3]) { print(x) }
                """);
        PrintStatement printStatement = (PrintStatement) forStatement.getBody().getFirst();
        IdentifierExpression identifierExpression = (IdentifierExpression) printStatement.getExpression();
        assertEquals(CatscriptType.INT, identifierExpression.getType());
    }

    @Test
    void ensureErrorForIncorrectExpression() {
        ParseErrorKind parseErrorKind = getFirstParseErrorKind("""
                for (x in "Huragok") {}
                """);
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, parseErrorKind);
    }

    @Test
    void ifStmtExpressionTypeError() {
        ParseErrorKind parseError = getFirstParseErrorKind("""
                if ("hello") {
                    print("hello")
                }""");
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, parseError);
    }

    @Test
    void indexAssignmentIndexTypeError() {
        ParseErrorKind parseError = getFirstParseErrorKind("""
                var x = [1, 2, 3]
                x["s"] = 5
        """);
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, parseError);
    }

    @Test
    void indexAssignmentListTypeError() {
        ParseErrorKind parseError = getFirstParseErrorKind("""
                var x = 1
                x[0] = 5
        """);
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, parseError);
    }

    @Test
    void indexAssignmentValueTypeError() {
        ParseErrorKind parseError = getFirstParseErrorKind("""
                var x = [1, 2, 3]
                x[0] = "s"
        """);
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, parseError);
    }

    @Test
    void whileStmtExpressionError() {
        ParseErrorKind parseError = getFirstParseErrorKind("""
                var x = 5
                while(x) {
                    x = 0
                }
        """);
        assertEquals(ParseErrorKind.INCOMPATIBLE_TYPES, parseError);
    }

    @Test
    void ensureCorrectTypeInFuncDefnStmt() {
        FunctionDefinitionStatement functionDefinitionStatement = parseStatement("""
            function foo(x : int){
                print(x)
            }
            """);
        PrintStatement printStatement = (PrintStatement) functionDefinitionStatement.getBody().getFirst();
        CatscriptType identifierType = printStatement.getExpression().getType();
        assertEquals(CatscriptType.INT, identifierType);
    }
}
