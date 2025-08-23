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
        //TODO: Implement proper scoping (See ForStatement for help)
        //TODO: Ensure type of expression is Boolean
        //TODO: Validate statements in body
    }


    //==============================================================
    // Implementation
    //==============================================================
    @Override
    public void execute(CatscriptRuntime runtime) {
        super.execute(runtime);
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
        super.compile(code);
    }
}
