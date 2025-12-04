package csci468.parser.statements;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;
import csci468.parser.expressions.Expression;

import java.lang.reflect.Type;
import java.util.List;

public class AssignmentStatement extends Statement {
    private Expression expression;
    private String variableName;
    private CatscriptType type;
    private boolean global;

    public void setExpression(Expression expression) {
        this.expression = addChild(expression);
    }

    public Expression getExpression() {
        return expression;
    }

    public void setVariableName(String variableName) {
        this.variableName = variableName;
    }

    public String getVariableName() {
        return variableName;
    }

    public CatscriptType getType() {
        return type;
    }

    public boolean isGlobal() {
        return global;
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        //TODO: Ensure variable type is not null
        expression.validate(symbolTable);
        if(symbolTable.hasSymbol(variableName)) {
            type = symbolTable.getSymbolType(variableName);
            if(type == null){
                addError(ParseErrorKind.INCOMPATIBLE_TYPES);
            }
            if(!type.isAssignableFrom(expression.getType())){
                addError(ParseErrorKind.INCOMPATIBLE_TYPES);
            }
        }else{
            addError(ParseErrorKind.UNKNOWN_NAME,variableName);
        }


        //TODO: set global

        if(symbolTable.isSymbolGlobal(variableName)){
            global = true;
        }else{
            global = false;
        }
        //TODO: Ensure expression type is compatible with variable type


    }

    //==============================================================
    // Implementation
    //==============================================================
    @Override
    public void execute(CatscriptRuntime runtime) {
        Object exp = expression.evaluate(runtime);
        runtime.setValue(variableName,exp);
    }

    @Override
    public void transpile(StringBuilder javascript) {
        javascript.append(getVariableName()).append("=");
        expression.transpile(javascript);
        javascript.append(";");
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        System.out.println(isGlobal());
        if(isGlobal()) {
            code.aLoad(0);
            expression.compile(code);
            CatscriptType ty = getType();
            code.printCurrentStack();
            if(expression.getType().isPrimitive()){
                code.box(expression.getType());
            }
            code.printCurrentStack();
            code.putField(variableName);
        }else{
            int slot = 0;
            if(code.hasSlot(variableName)){
                slot = code.getSlot(variableName);
            }else {
                slot = code.createSlot(variableName, type.getJavaType());
            }

            expression.compile(code);
            code.printCurrentStack();

            if (type.isPrimitive()) {
                code.iStore(slot);
            } else {
                if(expression.getType().isPrimitive()){
                    code.invokeStatic(Integer.class, "valueOf", List.of(int.class), Integer.class);
                }
                code.aStore(slot);
            }
        }
    }
}
