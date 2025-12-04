package csci468.parser.statements;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.eval.ReturnException;
import csci468.parser.CatscriptInvokable;
import csci468.parser.CatscriptType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;
import csci468.parser.expressions.TypeLiteral;

import java.util.*;

public class FunctionDefinitionStatement extends Statement implements CatscriptInvokable {
    private String name;
    private CatscriptType returnType;
    private List<CatscriptType> parameterTypes = new ArrayList<>();
    private List<String> argumentNames = new ArrayList<>();
    private LinkedList<Statement> body;

    public void setReturnType(TypeLiteral typeLiteral) {
        addChild(typeLiteral);
        returnType = typeLiteral.getType();
    }

    public void setReturnTypeToVoid() {
        returnType = CatscriptType.VOID;
    }

    public CatscriptType getReturnType() {
        return returnType;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addParameter(String name, TypeLiteral parameterType) {
        addChild(parameterType);
        argumentNames.add(name);
        parameterTypes.add(parameterType.getType());
    }

    public void addParameter(String name) {
        argumentNames.add(name);
        parameterTypes.add(CatscriptType.OBJECT);
    }

    public String getParameterName(int i) {
        return argumentNames.get(i);
    }

    public CatscriptType getParameterType(int i) {
        return parameterTypes.get(i);
    }

    public int getParameterCount() {
        return argumentNames.size();
    }

    public void setBody(List<Statement> statements) {
        this.body = new LinkedList<>();
        for (Statement statement : statements) {
            this.body.add(addChild(statement));
        }
    }

    public List<Statement> getBody() {
        return body;
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        symbolTable.pushScope();
        for (int i = 0; i < getParameterCount(); i++) {
            var paramName = getParameterName(i);
            if (symbolTable.hasSymbol(paramName)) {
                addError(ParseErrorKind.DUPLICATE_NAME, paramName);
            } else {
                symbolTable.registerSymbol(paramName, getParameterType(i));
            }
        }
        for (Statement statement : body) {
            statement.validate(symbolTable);
        }
        symbolTable.popScope();
        if (!returnType.equals(CatscriptType.VOID)) {
            if (!validateReturnCoverage(body)) {
                addError(ParseErrorKind.MISSING_RETURN_STATEMENT);
            }
        }
    }

    protected boolean validateReturnCoverage(List<Statement> statements) {
        // TODO - implement return coverage checking

        if(statements.getLast() instanceof ReturnStatement){
            return true;
        }else {
            if (statements.getLast() instanceof IfStatement) {
                Boolean trueStmts;
                Boolean elseStmts;
                if(((IfStatement) statements.getLast()).getElseStatements().size() != 0) {
                    elseStmts = validateReturnCoverage(((IfStatement) statements.getLast()).getElseStatements());
                }else{
                    elseStmts= false;
                }
                if(((IfStatement) statements.getLast()).getTrueStatements().size() != 0){
                    trueStmts = validateReturnCoverage(((IfStatement) statements.getLast()).getTrueStatements());
                }else{
                    trueStmts = false;
                }
                return trueStmts & elseStmts;
            }else if (statements.getLast() instanceof WhileStatement) {
                return validateReturnCoverage(((WhileStatement) statements.getLast()).getBody());
            }else{
                for(Statement stmts : statements){
                    if(stmts instanceof ReturnStatement){
                        return false;
                    }
                }
            }
        }

        return false;
    }

    public Object invoke(CatscriptRuntime runtime, List<Object> args) {
        runtime.pushScope();
        int parameterCount = getParameterCount();
        for (int i = 0; i < parameterCount; i++) {
            runtime.setValue(getParameterName(i), args.get(i));
        }
        Object returnVal = null;
        try {
            for (Statement statement : body) {
                statement.execute(runtime);
            }
        } catch (ReturnException re) {
            returnVal = re.getValue();
        } finally {
            runtime.popScope();
        }
        return returnVal;
    }

    //==============================================================
    // Implementation
    //==============================================================
    @Override
    public void execute(CatscriptRuntime runtime) {return;
    }

    @Override
    public void transpile(StringBuilder javascript) {
        javascript.append("function ").append(name).append("(");
        for (int i = 0; i < argumentNames.size(); i++) {
            if (i > 0) {
                javascript.append(",");
            }
            javascript.append(argumentNames.get(i));
        }
        javascript.append(") {");
        for (Statement statement : body) {
            statement.transpile(javascript);
        }
        javascript.append("}");
    }

    List<Class<?>> argumentTypes() {
        List<Class<?>> arguments = new ArrayList<>(parameterTypes.size());
        for (CatscriptType type : parameterTypes) {
            if (type.equals(CatscriptType.INT)) {
                arguments.add(int.class);
            } else if (type.equals(CatscriptType.BOOLEAN)) {
                arguments.add(boolean.class);
            } else {
                arguments.add(type.getJavaType());
            }
        }
        return arguments;
    }

    Class<?> returnType() {
        if (returnType.equals(CatscriptType.INT)) {
            return int.class;
        } else if (returnType.equals(CatscriptType.BOOLEAN)) {
            return boolean.class;
        } else {
            return this.returnType.getJavaType();
        }
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        System.out.println("FunctionDEFSTMT");
        code.printCurrentStack();
        List<Class<?>> argumentTypes = new ArrayList<>(argumentTypes());
        System.out.println(argumentTypes);

        code.startFunction(name,argumentTypes,returnType.getJavaType());
        int argNo = 0;
        for (String arg : argumentNames) {
            code.setArgName(argNo,arg);
            argNo++;
        }
        for (Statement statement : body) {
            statement.compile(code);
        }
        if(!code.isTerminated()){
            if(getReturnType().equals(CatscriptType.VOID)){
                code.returnVoid();
            }else if (getReturnType().isPrimitive()){
                if(getReturnType().equals(CatscriptType.INT)){
                    code.push(0);
                }else if (getReturnType().equals(CatscriptType.BOOLEAN)){
                    code.push(false);
                }

                code.returnInt();
            }else{
                code.pushNull();
                code.returnObj();
            }
        }
        code.endFunction();
        code.printCurrentStack();
        System.out.println("FunctionDEFSTMT -- END");
    }

    public List<CatscriptType> getParameterTypes() {
        return parameterTypes;
    }
}
