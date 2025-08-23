package csci468.synchronization;

import csci468.CatscriptTestBase;
import csci468.parser.ParseElement;
import csci468.parser.ParseError;
import csci468.parser.statements.FunctionDefinitionStatement;
import csci468.parser.statements.Statement;
import csci468.parser.statements.SyntaxErrorStatement;
import csci468.parser.statements.VariableStatement;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

public class CatscriptSynchronizationTests extends CatscriptTestBase {

    @Test
    public void statementsRecoverWithOneParseError() {
        List<ParseError> errors = getErrors("""
                for x = 10
                var y = 20
                """);
        assertEquals(1, errors.size());
    }

    @Test
    public void statementsAreCorrect() {
        List<Statement> statements = getProgramStatements("""
                for x = 10
                var y = 20
                """);
        assertEquals(2, statements.size());
        assertInstanceOf(SyntaxErrorStatement.class, statements.getFirst());
        assertInstanceOf(VariableStatement.class, statements.getLast());
    }

    @Test
    public void statementsAreCorrectInProgram() {
        List<Statement> statements = getProgramStatements("""
                        function foo() {
                            for x = 10
                            var y = 20
                        }
                        var z = 5
                """);
        assertEquals(2, statements.size());
        assertInstanceOf(FunctionDefinitionStatement.class, statements.getFirst());
        assertInstanceOf(VariableStatement.class, statements.getLast());
    }

    @Test
    public void programRecoversAfterSyntaxError() {
        List<Statement> statements = getProgramStatements("""
                function foo() {
                        for x = 10
                        var y = 20
                    }
                var z = 5
                """);
        List<ParseElement> functionDefStmts = statements.getFirst().getChildren();
        assertEquals(2, functionDefStmts.size());
        assertInstanceOf(SyntaxErrorStatement.class, functionDefStmts.getFirst());
        assertInstanceOf(VariableStatement.class, functionDefStmts.get(1));
    }

    @Test
    public void recoversFunctionWithOnlyOneParseError() {
        List<ParseError> errors = getErrors("""
                function foo() {
                    for x = 10
                    var y = 20
                }
                var z = 5
        """);
        assertEquals(1, errors.size());
    }

    @Test
    public void ensureParseExceptionIsCaught() {
        List<Statement> statements = getProgramStatements("""
                function x{a : int) {
                    var x = 254
                    var y = 255
                }
                var z = 256
                """);
        assertInstanceOf(SyntaxErrorStatement.class, statements.getFirst());
    }

    @Test
    public void ensureRecoveryForFuncDefStatements() {
        List<ParseError> errors = getErrors("""
                function x{a : int) {
                    var x = 254
                    var y = 255
                }
                var z = 256
                """);
        assertEquals(2, errors.size());
    }

    @Test
    public void statementsAreCorrectWithFuncDefnStmtError() {
        List<Statement> statements = getProgramStatements("""
                function x{a : int) {
                    var x = 254
                    var y = 255
                }
                var z = 256
                """);
        assertInstanceOf(SyntaxErrorStatement.class, statements.getFirst());
        assertInstanceOf(VariableStatement.class, statements.get(1));
        assertInstanceOf(VariableStatement.class, statements.get(2));
        assertInstanceOf(SyntaxErrorStatement.class, statements.get(3));
        assertInstanceOf(VariableStatement.class, statements.get(4));
    }
}
