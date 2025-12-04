package csci468.parser.statements;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.SymbolTable;
import csci468.parser.expressions.Expression;
import csci468.parser.expressions.FunctionCallExpression;

import java.util.List;

public class FunctionCallStatement extends Statement {
    private FunctionCallExpression expression;

    public void setExpression(FunctionCallExpression expression) {
        addChild(expression);
        this.expression = expression;
    }

    public List<Expression> getArguments() {
        return expression.getArguments();
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        //TODO: validate expression
        expression.validate(symbolTable);
    }

    public String getName() {
        return expression.getName();
    }

    //==============================================================
    // Implementation
    //==============================================================
    @Override
    public void execute(CatscriptRuntime runtime) {
        expression.evaluate(runtime);
    }

    @Override
    public void transpile(StringBuilder javascript) {
        expression.transpile(javascript);
        javascript.append(";");
    }

    @Override
    public void compile(ByteCodeGenerator code) {

       expression.compile(code);

       code.printCurrentStack();
        if (expression.getType() != CatscriptType.VOID) {
            code.pop();
        }


    }
}
