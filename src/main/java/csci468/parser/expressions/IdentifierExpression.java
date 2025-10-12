package csci468.parser.expressions;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;

public class IdentifierExpression extends Expression {
    private String name;
    private CatscriptType type;

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public CatscriptType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        //TODO: Ensure type is not null and set type
        type = symbolTable.getSymbolType(name);
        if(type == null){
            addError(ParseErrorKind.UNKNOWN_NAME,name);
        }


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
        javascript.append(name);
    }

    @Override
    public void compile(ByteCodeGenerator code) {
       super.compile(code);
    }
}
