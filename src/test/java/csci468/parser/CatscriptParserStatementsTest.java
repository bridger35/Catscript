package csci468.parser;

import csci468.CatscriptTestBase;
import csci468.parser.expressions.*;
import csci468.parser.statements.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CatscriptParserStatementsTest extends CatscriptTestBase {

    @Test
    public void printStatementParses() {
        PrintStatement printStatement = parseStatement("print(1)", false);
        assertNotNull(printStatement);
    }

    @Test
    public void forStatementParses() {
        ForStatement forStatement = parseStatement("for(x in [1, 2, 3]){ print(x) }", false);
        assertNotNull(forStatement);
        assertEquals("x", forStatement.getVariableName());
        assertInstanceOf(ListLiteralExpression.class, forStatement.getExpression());
        assertEquals(1, forStatement.getBody().size());
    }

    @Test
    public void whileStatementParses() {
        WhileStatement whileStatement = parseStatement("while(true){ print(\"foo\") }", false);
        assertNotNull(whileStatement);
        assertInstanceOf(BooleanLiteralExpression.class, whileStatement.getExpression());
        assertEquals(1, whileStatement.getBody().size());
    }

    @Test
    public void ifStatementParses() {
        IfStatement ifStatement = parseStatement("if(x > 10){ print(x) }", false);
        assertNotNull(ifStatement);
        assertInstanceOf(ComparisonExpression.class, ifStatement.getExpression());
        assertEquals(1, ifStatement.getTrueStatements().size());
        assertEquals(0, ifStatement.getElseStatements().size());
    }
    @Test
    public void ifEmbeddedStatementParses() {
        IfStatement ifStatement = parseStatement("if(x > 10){ print(x) } else if (x < 0){ print(x) print(x)} else { print(5) }", false);
        assertNotNull(ifStatement);
        assertInstanceOf(ComparisonExpression.class, ifStatement.getExpression());
        assertEquals(1, ifStatement.getTrueStatements().size());
        assertEquals(1, ifStatement.getElseStatements().size());
    }

    @Test
    public void ifStatementWithElseParses() {
        IfStatement ifStatement = parseStatement("if(x > 10){ print(x) } else { print( 10 ) }", false);
        assertNotNull(ifStatement);
        assertInstanceOf(ComparisonExpression.class, ifStatement.getExpression());
        assertEquals(1, ifStatement.getTrueStatements().size());
        assertEquals(1, ifStatement.getElseStatements().size());
    }

    @Test
    public void varStatementImplicitTypeParses() {
        VariableStatement variableStatement = parseStatement("var x = 10", false);
        assertNotNull(variableStatement);
        assertEquals("x", variableStatement.getVariableName());
        assertInstanceOf(IntegerLiteralExpression.class, variableStatement.getExpression());
    }

    @Test
    public void varStatementIntTypeParses() {
        VariableStatement variableStatement = parseStatement("var x : int = 10", false);
        assertNotNull(variableStatement);
        assertEquals("x", variableStatement.getVariableName());
        assertEquals(CatscriptType.INT, variableStatement.getExplicitType());
        assertInstanceOf(IntegerLiteralExpression.class, variableStatement.getExpression());
    }

    @Test
    public void varStatementBoolTypeParses() {
        VariableStatement variableStatement = parseStatement("var x : bool = true", false);
        assertNotNull(variableStatement);
        assertEquals("x", variableStatement.getVariableName());
        assertEquals(CatscriptType.BOOLEAN, variableStatement.getExplicitType());
        assertInstanceOf(BooleanLiteralExpression.class, variableStatement.getExpression());
    }

    @Test
    public void varStatementStringTypeParses() {
        VariableStatement variableStatement = parseStatement("var x : string = \"\"", false);
        assertNotNull(variableStatement);
        assertEquals("x", variableStatement.getVariableName());
        assertEquals(CatscriptType.STRING, variableStatement.getExplicitType());
        assertInstanceOf(StringLiteralExpression.class, variableStatement.getExpression());
    }

    @Test
    public void varStatementObjectTypeParses() {
        VariableStatement variableStatement = parseStatement("var x : object = \"\"", false);
        assertNotNull(variableStatement);
        assertEquals("x", variableStatement.getVariableName());
        assertEquals(CatscriptType.OBJECT, variableStatement.getExplicitType());
        assertInstanceOf(StringLiteralExpression.class, variableStatement.getExpression());
    }

    @Test
    public void varStatementListTypeParses() {
        VariableStatement variableStatement = parseStatement("var x : list<int> = [1, 2, 3]", false);
        assertNotNull(variableStatement);
        assertEquals("x", variableStatement.getVariableName());
        assertEquals(CatscriptType.INT.getListType(), variableStatement.getExplicitType());
        assertInstanceOf(ListLiteralExpression.class, variableStatement.getExpression());
    }

    @Test
    public void assigmentStatementParses() {
        AssignmentStatement assignmentStatement = parseStatement("x = null", false);
        assertNotNull(assignmentStatement);
        assertEquals("x", assignmentStatement.getVariableName());
        assertInstanceOf(NullLiteralExpression.class, assignmentStatement.getExpression());
    }

    @Test
    public void functionCallStatementParses() {
        FunctionCallStatement functionCallStatement = parseStatement("x(1, 2, 3) y = 1", false);
        assertNotNull(functionCallStatement);
        assertEquals("x", functionCallStatement.getName());
        assertEquals(3, functionCallStatement.getArguments().size());
    }

    @Test
    public void functionDefStatementParses() {
        FunctionDefinitionStatement functionDefinitionStatement = parseStatement("function x() {}", false);
        assertNotNull(functionDefinitionStatement);
        assertEquals("x", functionDefinitionStatement.getName());
        assertEquals(0, functionDefinitionStatement.getParameterCount());
    }

    @Test
    public void functionDefParametersParses() {
        FunctionDefinitionStatement functionDefinitionStatement = parseStatement("function x(a, b, c) {}", false);
        assertNotNull(functionDefinitionStatement);
        assertEquals("x", functionDefinitionStatement.getName());
        assertEquals(3, functionDefinitionStatement.getParameterCount());
        assertEquals("a", functionDefinitionStatement.getParameterName(0));
        assertEquals("b", functionDefinitionStatement.getParameterName(1));
        assertEquals("c", functionDefinitionStatement.getParameterName(2));
        assertEquals(CatscriptType.OBJECT, functionDefinitionStatement.getParameterType(0));
        assertEquals(CatscriptType.OBJECT, functionDefinitionStatement.getParameterType(1));
        assertEquals(CatscriptType.OBJECT, functionDefinitionStatement.getParameterType(2));
    }

    @Test
    public void functionDefParameterTypesParses() {
        FunctionDefinitionStatement functionDefinitionStatement = parseStatement("function x(a : object, b : int, c : bool) {}", false);
        assertNotNull(functionDefinitionStatement);
        assertEquals(CatscriptType.OBJECT, functionDefinitionStatement.getParameterType(0));
        assertEquals(CatscriptType.INT, functionDefinitionStatement.getParameterType(1));
        assertEquals(CatscriptType.BOOLEAN, functionDefinitionStatement.getParameterType(2));
    }

    @Test
    public void returnStatementWithNoExpr() {
        FunctionDefinitionStatement functionDefinitionStatement = parseStatement("function x() {return}", false);
        assertNotNull(functionDefinitionStatement);
        assertEquals("x", functionDefinitionStatement.getName());
        ReturnStatement returnStatement = (ReturnStatement) functionDefinitionStatement.getBody().getFirst();
        assertNotNull(returnStatement);
    }

    @Test
    public void returnStatementWithExpr() {
        FunctionDefinitionStatement functionDefinitionStatement = parseStatement("function x() : int {return 10}", false);
        assertNotNull(functionDefinitionStatement);
        assertEquals("x", functionDefinitionStatement.getName());
        ReturnStatement returnStatement = (ReturnStatement) functionDefinitionStatement.getBody().getFirst();
        assertNotNull(returnStatement);
        assertInstanceOf(IntegerLiteralExpression.class, returnStatement.getExpression());
    }

    @Test
    public void returnStatementTokensSet() {
        ReturnStatement returnStmt = parseStatement("return 10", false);
        assertNotNull(returnStmt.getStart());
        assertNotNull(returnStmt.getEnd());
    }

    @Test
    public void variableStmtTokensSet() {
        VariableStatement varStmt = parseStatement("var x = 10", false);
        assertNotNull(varStmt.getStart());
        assertNotNull(varStmt.getEnd());
    }


    @Test
    public void ifStatementTokensSet() {
        IfStatement ifStmt = parseStatement("if (10 == 10) {}", false);
        assertNotNull(ifStmt.getStart());
        assertNotNull(ifStmt.getEnd());
    }

    @Test
    public void elseStmtNotEmpty() {
        IfStatement ifStatement = parseStatement("if (10 == 10) {} else {var x = 10}", false);
        assertFalse(ifStatement.getElseStatements().isEmpty());
    }

    @Test
    public void forStatementTokensSet() {
        ForStatement forStmt = parseStatement("for(x in [1, 2, 3]){ print(x) }", false);
        assertNotNull(forStmt.getStart());
        assertNotNull(forStmt.getEnd());
    }

    @Test
    public void whileStatementTokensSet() {
        WhileStatement whileStmt = parseStatement("while(10 == 10) {}", false);
        assertNotNull(whileStmt.getStart());
        assertNotNull(whileStmt.getEnd());
    }

    @Test
    public void printStatementTokenSet() {
        PrintStatement printStmt = parseStatement("print(10)", false);
        assertNotNull(printStmt.getStart());
        assertNotNull(printStmt.getEnd());
    }

    @Test
    public void assignmentStatementTokenSet() {
        AssignmentStatement assignmentStatement = parseStatement("x = null", false);
        assertNotNull(assignmentStatement.getStart());
        assertNotNull(assignmentStatement.getEnd());
    }

    @Test
    public void functionCallStatementTokenSet() {
        FunctionCallStatement functionCallStmt = parseStatement("x(1, 2, 3) y = 1", false);
        assertNotNull(functionCallStmt.getStart());
        assertNotNull(functionCallStmt.getEnd());
    }

    @Test
    public void indexAssignmentStatementTokenSet() {
        IndexAssignmentStatement stmt = parseStatement("x[0] = 254", false);
        assertNotNull(stmt.getStart());
        assertNotNull(stmt.getEnd());
    }

    @Test
    public void indexAssignmentStatementNameSet() {
        IndexAssignmentStatement stmt = parseStatement("x[0] = 254", false);
        assertNotNull(stmt.getVariable());
    }

    @Test
    public void indexAssignmentStmtIndexSet() {
        IndexAssignmentStatement stmt = parseStatement("x[0] = 254", false);
        assertNotNull(stmt.getIndex());
    }

    @Test
    public void indexAssignmentStmtValueSet() {
        IndexAssignmentStatement stmt = parseStatement("x[0] = 254", false);
        assertNotNull(stmt.getValue());
    }

    @Test
    public void functionDefinitionStatementTokenSet() {
        FunctionDefinitionStatement functionDefinitionStmt = parseStatement("function x() : int {return 10}", false);
        assertNotNull(functionDefinitionStmt.getStart());
        assertNotNull(functionDefinitionStmt.getEnd());
    }

    @Test
    public void badTypeForParameterTokensSet() {
        FunctionDefinitionStatement functionDefinitionStatement = parseStatement("""
                      function x(a : Type404) {}
                      """, false);
        TypeLiteral typeLiteral = (TypeLiteral) functionDefinitionStatement.getChildren().getFirst();
        assertEquals(CatscriptType.OBJECT, typeLiteral.getType());
        assertNotNull(typeLiteral.getStart());
        assertEquals("Type404", typeLiteral.getStart().getStringValue());
    }

    @Test
    public void intParameterTypeTokensSet() {
        FunctionDefinitionStatement functionDefinitionStatement = parseStatement("""
                      function x(a : int) {}
                      """, false);
        TypeLiteral typeLiteral = (TypeLiteral) functionDefinitionStatement.getChildren().getFirst();
        assertNotNull(typeLiteral.getStart());
    }

    @Test
    public void stringParameterTypeTokensSet() {
        FunctionDefinitionStatement functionDefinitionStatement = parseStatement("""
                      function x(a : string) {}
                      """, false);
        TypeLiteral typeLiteral = (TypeLiteral) functionDefinitionStatement.getChildren().getFirst();
        assertNotNull(typeLiteral.getStart());
    }

    @Test
    public void boolParameterTypeTokenSet() {
        FunctionDefinitionStatement functionDefinitionStatement = parseStatement("""
                      function x(a : bool) {}
                      """, false);
        TypeLiteral typeLiteral = (TypeLiteral) functionDefinitionStatement.getChildren().getFirst();
        assertNotNull(typeLiteral.getStart());
    }

    @Test
    public void objectParameterTypeTokenSet() {
        FunctionDefinitionStatement functionDefinitionStatement = parseStatement("""
                      function x(a : object) {}
                      """, false);
        TypeLiteral typeLiteral = (TypeLiteral) functionDefinitionStatement.getChildren().getFirst();
        assertNotNull(typeLiteral.getStart());
    }

    @Test
    public void listParameterTypeTokenSet() {
        FunctionDefinitionStatement functionDefinitionStatement = parseStatement("""
                      function x(a : list) {}
                      """, false);
        functionDefinitionStatement.getParameterTypes().getFirst();

        TypeLiteral typeLiteral = (TypeLiteral) functionDefinitionStatement.getChildren().getFirst();
        assertNotNull(typeLiteral.getStart());
    }

    @Test
    public void parameterTypeInference() {
        FunctionDefinitionStatement functionDefinitionStatement = parseStatement("""
                      function x(a) {}
                      """, false);
        CatscriptType type = functionDefinitionStatement.getParameterTypes().getFirst();
        assertEquals(CatscriptType.OBJECT, type);
    }

}
