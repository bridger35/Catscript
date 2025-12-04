package csci468.parser.expressions;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.eval.ExpandoArray;
import csci468.parser.CatscriptInvokable;
import csci468.parser.CatscriptType;
import csci468.parser.CatscriptType.CatscriptFunctionType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;
import csci468.parser.statements.FunctionDefinitionStatement;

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
        if(symbolTable.hasSymbol(name)) {
            CatscriptType symbolType = symbolTable.getSymbolType(name);
            if (symbolType == null) {
                addError(ParseErrorKind.INCOMPATIBLE_TYPES);
            }
            if (symbolType instanceof CatscriptFunctionType) {
                this.type = ((CatscriptFunctionType) symbolType).getReturnType();
                CatscriptFunctionType funcType = new CatscriptFunctionType(((CatscriptFunctionType) symbolType).getParameterTypes(), ((CatscriptFunctionType) symbolType).getReturnType());
                this.functionType = funcType;
            } else {
                addError(ParseErrorKind.INCOMPATIBLE_TYPES);
            }

            //TODO: If symbol type is of function type ensure that arguments match parameters
            if (symbolType instanceof CatscriptFunctionType) {
                if (arguments.size() != ((CatscriptFunctionType) symbolType).getParameterTypes().size()) {
                    addError(ParseErrorKind.ARG_MISMATCH);
                }else {
                    int i = 0;
                    List<CatscriptType> parameterTypes = getFunctionType().getParameterTypes();
                    for (Expression arg : arguments) {
                        arg.validate(symbolTable);
                        if (!parameterTypes.get(i).isAssignableFrom(arg.getType())) {
                            arg.addError(ParseErrorKind.INCOMPATIBLE_TYPES);
                        }
                        i++;
                    }
                }
            }
        }else{
            addError(ParseErrorKind.UNKNOWN_NAME,name);
        }
        //TODO: If symbol type is of function type validate each argument and ensure
        // parameterType is compatible with argument type.

    }

    //==============================================================
    // Implementation
    //==============================================================

    @Override
    public Object evaluate(CatscriptRuntime runtime) {
        runtime.pushScope();
        Object returnval = null;
        try {
            List<Object> args = new ArrayList<>();
            for (Expression expr : arguments) {
                args.add(expr.evaluate(runtime));
            }
            CatscriptInvokable func = (CatscriptInvokable) runtime.getValue(name);
             returnval = func.invoke(runtime, args);
        }finally {
            runtime.popScope();
        }
       return returnval;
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
        if (name.equals("parseInt")) {
            arguments.get(0).compile(code);
            arguments.get(1).compile(code);
            code.invokeStatic(Integer.class, "parseInt", List.of(String.class, int.class), int.class);
            return;
        }else if(name.equals("length")){
            arguments.get(0).compile(code);
            code.printCurrentStack();
            if(arguments.get(0).getType().toString().contains("list")) {
                code.invokeVirtual(ExpandoArray.class, "size",List.of(),int.class);
            }else{
                code.invokeVirtual(String.class, "length",List.of(),int.class);
            }
            return;
        }

        List<CatscriptType> expectedTypes = functionType.getParameterTypes();

        code.aLoad(0);
        List<Class<?>> objs = new ArrayList();
        int x =0;
        for(Expression arg : arguments) {
            arg.compile(code);
            System.out.println("Arg: "+arg.getType()+", Parm: "+expectedTypes.get(x));

            CatscriptType type = expectedTypes.get(x);
            if(type.equals(CatscriptType.INT)) {
                objs.add(int.class);
            }else if(type.equals(CatscriptType.BOOLEAN)) {
                objs.add(boolean.class);
            }else if(type.equals(CatscriptType.STRING)){
                objs.add(String.class);
            }else if(type.toString().contains("list")) {
                objs.add(ExpandoArray.class);
            }else{
                if(arg.getType().isPrimitive()){

                    code.invokeStatic(Integer.class, "valueOf", List.of(int.class), Integer.class);

                }
                objs.add(Object.class);
            }

            x++;
        }


        code.invokeVirtual(name, objs, functionType.getReturnType().getJavaType());
        CatscriptType returnType = functionType.getReturnType();
        if (returnType.equals(CatscriptType.INT)) {

            code.invokeVirtual(Integer.class, "intValue", List.of(), int.class);
        } else if (returnType.equals(CatscriptType.BOOLEAN)) {

            code.invokeVirtual(Boolean.class, "booleanValue", List.of(), boolean.class);
        }

    }
}
