package csci468.parser.statements;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.eval.ReturnException;
import csci468.parser.*;
import csci468.parser.expressions.Expression;

import java.util.List;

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
        ParseElement pointer = getParent();

        while( pointer != null && !(pointer instanceof FunctionDefinitionStatement)){
            pointer = pointer.getParent();
        }
        if(pointer instanceof FunctionDefinitionStatement){
            FunctionDefinitionStatement func = (FunctionDefinitionStatement) pointer;
            return func;
        }


        return null;
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        //TODO: Implement getFunctionDefinitionStatement()
        FunctionDefinitionStatement function = getFunctionDefinitionStatement();
        if (function == null) {
            //TODO: add error
            addError(ParseErrorKind.INVALID_RETURN_STATEMENT);
        } else {
            // TODO - if there is an expression associated with this return statement
            //  ensure it is compatible with function.getReturnType() or add ParseErrorKind.INCOMPATIBLE_TYPES error
            if(expression != null){
                expression.validate(symbolTable);

                CatscriptType returnType = function.getReturnType();

                CatscriptType exprType = expression.getType();



                if(!returnType.isAssignableFrom(exprType)){
                    addError(ParseErrorKind.INCOMPATIBLE_TYPES);
                }
            }else if(function.getReturnType() != CatscriptType.VOID){
                addError(ParseErrorKind.INCOMPATIBLE_TYPES);
            }
        }
    }

    //==============================================================
    // Implementation
    //==============================================================
    @Override
    public void execute(CatscriptRuntime runtime) {
        throw new ReturnException(expression.evaluate(runtime));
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
        FunctionDefinitionStatement function = getFunctionDefinitionStatement();


        if (function == null) {
            return;
        }

        CatscriptType returnType = function.getReturnType();

        if (returnType == CatscriptType.VOID) {
            code.returnVoid();
            return;
        }


        expression.compile(code);

        if (returnType.isPrimitive()) {
            code.box(returnType);
            code.returnObj();
        } else {
            System.out.println(expression.getType()+" Rturntyp: "+returnType);
            code.printCurrentStack();
            if(expression.getType().isPrimitive()){
                if(expression.getType().toString().contains("int")) {
                    code.invokeStatic(Integer.class, "valueOf", List.of(int.class), Integer.class);
                }else if(expression.getType().toString().contains("bool")) {
                    code.invokeStatic(Boolean.class, "valueOf", List.of(boolean.class), Boolean.class);
                }
            }
            code.returnObj();
        }
    }
}