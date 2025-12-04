package csci468.parser.statements;

import csci468.bytecode.ByteCodeGenerator;
import csci468.bytecode.Label;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;
import csci468.parser.expressions.Expression;

import java.util.LinkedList;
import java.util.List;

public class WhileStatement extends Statement {
    private Expression expression;
    private List<Statement> body;

    public void setExpression(Expression expression) {
        this.expression = addChild(expression);
    }

    public void setBody(List<Statement> statements) {
        this.body = new LinkedList<>();
        for (Statement statement : statements) {
            this.body.add(addChild(statement));
        }
    }

    public Expression getExpression() {
        return expression;
    }


    public List<Statement> getBody() {
        return body;
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        symbolTable.pushScope();
        //TODO: Implement proper scoping (See ForStatement for help)
        //TODO: Ensure type of expression is Boolean
        expression.validate(symbolTable);
        if(expression.getType() != CatscriptType.BOOLEAN){
            addError(ParseErrorKind.INCOMPATIBLE_TYPES);
        }
        //TODO: Validate statements in body
        for(Statement statement : body){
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
            while (exp) {
                for (Statement stmt : body) {
                    stmt.execute(runtime);
                }
                exp = (Boolean) expression.evaluate(runtime);
            }
        }finally {
            runtime.popScope();
        }
    }

    @Override
    public void transpile(StringBuilder javascript) {
        javascript.append("while(");
        expression.transpile(javascript);
        javascript.append(") {");
        for (Statement statement : body) {
            statement.transpile(javascript);
        }
        javascript.append("}");
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        Label start = code.createLabel("start");
        Label end = code.createLabel("end");
        code.addLabel(start);
        expression.compile(code);
        code.jumpIfZero(end);
        for(Statement statement : body){
            statement.compile(code);
        }

        code.jumpTo(start);
        code.addLabel(end);
    }
}
