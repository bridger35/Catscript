package csci468.parser.expressions;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.SymbolTable;

public class ParenthesizedExpression extends Expression {

    private Expression expression;

    public void setExpression(Expression expression) {
        this.expression = addChild(expression);
    }

    public Expression getExpression() {
        return expression;
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        //TODO: Validate expression
        expression.validate(symbolTable);
    }

    @Override
    public CatscriptType getType() {
        return expression.getType();
    }

    //==============================================================
    // Implementation
    //==============================================================

    @Override
    public Object evaluate(CatscriptRuntime runtime) {
        Object exp = expression.evaluate(runtime);
        return exp;
    }

    @Override
    public void transpile(StringBuilder javascript) {
        javascript.append("(");
        expression.transpile(javascript);
        javascript.append(")");
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        expression.compile(code);
    }
}
