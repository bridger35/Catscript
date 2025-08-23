package csci468.parser;

import csci468.CatscriptTestBase;
import csci468.parser.statements.Statement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class CatscriptParserSymbolCheckingTest extends CatscriptTestBase {

    @Test
    void duplicateVarsErrors() {
        assertEquals(ParseErrorKind.DUPLICATE_NAME, getFirstParseErrorKind("""
                var x = 10
                var x = 12
                """));
    }

    @Test
    void varFunctionConflict() {
        assertEquals(ParseErrorKind.DUPLICATE_NAME, getFirstParseErrorKind("""
                var x = 10
                function x() {}
                """));
    }

    @Test
    void functionVarConflict() {
        assertEquals(ParseErrorKind.DUPLICATE_NAME, getFirstParseErrorKind("""
                var x = 10
                function x() {}
                """));
    }

    @Test
    void functionFunctionConflict() {
        assertEquals(ParseErrorKind.DUPLICATE_NAME, getFirstParseErrorKind("""
                function x() {}
                function x() {}
                """));
    }

    @Test
    void forVarConflict() {
        assertEquals(ParseErrorKind.DUPLICATE_NAME, getFirstParseErrorKind("""
                var x = 10
                for(x in []) {
                    print(x)
                }
                """));
    }

    @Test
    void paramsConflictWithGlobalVars() {
        assertEquals(ParseErrorKind.DUPLICATE_NAME, getFirstParseErrorKind("""
                var x = 10
                function foo(x){
                    print(x)
                }
                """));
    }

    @Test
    void paramsDoNotConflictWithEachOther() {
        Statement statement = parseStatement("""
                function foo(x){ print(x) }
                function bar(x){ print(x) }
                """);
        assertNotNull(statement);
    }

    @Test
    void ifStatementBranchesDoNotConflict() {
        Statement statement = parseStatement("""
                if (true) {
                    var x = 10
                } else {
                    var x = true
                }
                """);
        assertNotNull(statement);
    }

}
