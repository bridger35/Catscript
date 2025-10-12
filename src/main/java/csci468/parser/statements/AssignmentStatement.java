package csci468.parser.statements;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;
import csci468.parser.expressions.Expression;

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
        type = symbolTable.getSymbolType(variableName);
        expression.validate(symbolTable);
        if(type == null){
            addError(ParseErrorKind.INCOMPATIBLE_TYPES);
        }
        //TODO: set global
        if(isGlobal()){
            global = true;
        }else{
            global = false;
        }
        //TODO: Ensure expression type is compatible with variable type
        if(!type.isAssignableFrom(expression.getType())){
            addError(ParseErrorKind.INCOMPATIBLE_TYPES);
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
        javascript.append(getVariableName()).append("=");
        expression.transpile(javascript);
        javascript.append(";");
    }

    @Override
    public void compile(ByteCodeGenerator code) {
       super.compile(code);
    }
}
