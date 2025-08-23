package csci468.parser.expressions;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptInvokable;
import csci468.parser.CatscriptType;
import csci468.parser.CatscriptType.CatscriptFunctionType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;

import java.util.ArrayList;
import java.util.List;

public class FunctionCallExpression extends Expression {
    private String name;
    List<Expression> arguments;
    private CatscriptType type;
    CatscriptFunctionType functionType;

    public String getName() {
        return name;
    }

    public CatscriptFunctionType getFunctionType() {return functionType;}

    public void setName(String name) {
        this.name = name;
    }

    public void setArguments(List<Expression> arguments) {
        arguments.forEach(this::addChild);
        this.arguments = arguments;
    }

    public List<Expression> getArguments() {
        return arguments;
    }

    @Override
    public CatscriptType getType() {
        return type;
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        //TODO: Ensure symbol type is not null, If symbol type is of function type
        // set this.type and this.functionType, else ensure error

        //TODO: If symbol type is of function type ensure that arguments match parameters

        //TODO: If symbol type is of function type validate each argument and ensure
        // parameterType is compatible with argument type.
    }

    //==============================================================
    // Implementation
    //==============================================================

    @Override
    public Object evaluate(CatscriptRuntime runtime) {
       return super.evaluate(runtime);
    }

    @Override
    public void transpile(StringBuilder javascript) {
        javascript.append(name).append("(");
        for (int i = 0; i < arguments.size(); i++) {
            if (i > 0) {
                javascript.append(",");
            }
            Expression argument = arguments.get(i);
            argument.transpile(javascript);
        }
        javascript.append(")");
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        super.compile(code);
    }
}
