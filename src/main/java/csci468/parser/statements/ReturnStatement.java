package csci468.parser.statements;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.eval.ReturnException;
import csci468.parser.*;
import csci468.parser.expressions.Expression;

public class ReturnStatement extends Statement {
    private Expression expression;

    public void setExpression(Expression parseExpression) {
        this.expression = addChild(parseExpression);
    }

    public Expression getExpression() {
        return expression;
    }

    public FunctionDefinitionStatement getFunctionDefinitionStatement() {
        // TODO implement - recurse up the parent hierarchy and find a FunctionDefinitionStatement
        //  use the `instanceof` operator in java
        //  if there are none, return null
        return null;
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        //TODO: Implement getFunctionDefinitionStatement()
        FunctionDefinitionStatement function = getFunctionDefinitionStatement();
        if (function == null) {
            //TODO: add error
        } else {
            // TODO - if there is an expression associated with this return statement
            //  ensure it is compatible with function.getReturnType() or add ParseErrorKind.INCOMPATIBLE_TYPES error
        }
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
        javascript.append("return ");
        if (expression != null) {
            expression.transpile(javascript);
        }
        javascript.append(";");
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        super.compile(code);
    }
}