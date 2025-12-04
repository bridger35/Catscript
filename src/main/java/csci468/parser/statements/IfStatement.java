package csci468.parser.statements;

import csci468.bytecode.ByteCodeGenerator;
import csci468.bytecode.Label;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;
import csci468.parser.expressions.Expression;

import java.util.Collections;
import java.util.List;

public class IfStatement extends Statement {
    private Expression expression;
    private List<Statement> trueStatements = Collections.emptyList();
    private List<Statement> elseStatements = Collections.emptyList();

    public Expression getExpression() {
        return expression;
    }

    public void setExpression(Expression expression) {
        this.expression = addChild(expression);
    }

    public List<Statement> getTrueStatements() {
        return trueStatements;
    }

    public void setTrueStatements(List<Statement> statements) {
        statements.forEach(this::addChild);
        this.trueStatements = statements;
    }

    public List<Statement> getElseStatements() {
        return elseStatements;
    }

    public void setElseStatements(List<Statement> statements) {
        statements.forEach(this::addChild);
        this.elseStatements = statements;
    }

    @Override
    public void validate(SymbolTable symbolTable) {

        //TODO: Ensure validation of expression
        expression.validate(symbolTable);
        //TODO: Ensure Boolean is compatible with expression type
        if(expression.getType() != CatscriptType.BOOLEAN){
            addError(ParseErrorKind.INCOMPATIBLE_TYPES);
        }
        //TODO: Ensure Correct Scoping (See ForStatement for help)
        //TODO: Ensure validation of trueStatements and elseStatements
        symbolTable.pushScope();
        for(Statement statement : trueStatements){
            statement.validate(symbolTable);
        }
        symbolTable.popScope();
        symbolTable.pushScope();
        for(Statement statement : elseStatements){
            statement.validate(symbolTable);
        }
        symbolTable.popScope();

    }

    //==============================================================
    // Implementation
    //==============================================================
    @Override
    public void execute(CatscriptRuntime runtime) {
        runtime.pushScope();
        try {
            Boolean exp = (Boolean) expression.evaluate(runtime);
            if (exp) {

                for (Statement stmt : trueStatements) {
                    stmt.execute(runtime);
                }
            } else {
                for (Statement stmt : elseStatements) {
                    stmt.execute(runtime);
                }
            }
        }finally {
            runtime.popScope();
        }
    }

    @Override
    public void transpile(StringBuilder javascript) {
        javascript.append("if(");
        expression.transpile(javascript);
        javascript.append("){");
        for (Statement stmt : trueStatements) {
            stmt.transpile(javascript);
        }
        javascript.append("} else {");
        for (Statement stmt : elseStatements) {
            stmt.transpile(javascript);
        }
        javascript.append("}");
    }

    @Override
    public void compile(ByteCodeGenerator code) {
       Label end = code.createLabel("end");
       Label elseLabel = code.createLabel("else");
       expression.compile(code);
       code.printCurrentStack();
       code.jumpIfZero(elseLabel);
       for (Statement stmt : trueStatements) {
           stmt.compile(code);
       }
       if(!code.isTerminated()) {
           code.jumpTo(end);
       }
       code.addLabel(elseLabel);
       for (Statement stmt : elseStatements) {
           stmt.compile(code);
       }
        code.addLabel(end);
    }

}
