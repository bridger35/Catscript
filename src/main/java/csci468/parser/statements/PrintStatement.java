package csci468.parser.statements;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.ParseElement;
import csci468.parser.SymbolTable;
import csci468.parser.expressions.Expression;
import csci468.parser.expressions.IdentifierExpression;

import java.util.List;

public class PrintStatement extends Statement {
    private Expression expression;

    public void setExpression(Expression parseExpression) {
        this.expression = addChild(parseExpression);
    }

    public Expression getExpression() {
        return expression;
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        //TODO: validate expression
        expression.validate(symbolTable);
    }

    //==============================================================
    // Implementation
    //==============================================================
    @Override
    public void execute(CatscriptRuntime runtime) {
        Object exp = expression.evaluate(runtime);
        getProgram().println(exp);
    }

    private CatScriptProgram getProgram() {
        ParseElement parentElt = getParent();
        while(parentElt != null) {
            if(parentElt instanceof CatScriptProgram) {
                return (CatScriptProgram) parentElt;
            } else {
                parentElt = parentElt.getParent();
            }
        }
        return null;
    }

    @Override
    public void transpile(StringBuilder javascript) {
        javascript.append("print(");
        expression.transpile(javascript);
        javascript.append(");");
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        code.aLoad(0);
        code.printCurrentStack();
        expression.compile(code);

        code.printCurrentStack();
        if(expression.getType().isPrimitive()) {
            if(expression.getType().toString().contains("int")) {
                code.invokeStatic(Integer.class, "valueOf", List.of(int.class), Integer.class);
            }else if(expression.getType().toString().contains("bool")) {
                code.invokeStatic(Boolean.class, "valueOf", List.of(boolean.class), Boolean.class);
            }
        }


        code.invokeVirtual("println", List.of(Object.class), void.class);
    }
}