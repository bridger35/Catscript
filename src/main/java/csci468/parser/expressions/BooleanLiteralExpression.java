package csci468.parser.expressions;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.SymbolTable;

public class BooleanLiteralExpression extends Expression {
    private boolean booleanValue;


    public void setValue(boolean booleanValue) {
        this.booleanValue = booleanValue;
    }

    public boolean getValue() {
        return booleanValue;
    }

    @Override
    public void validate(SymbolTable symbolTable) {}

    @Override
    public CatscriptType getType() {
        return CatscriptType.BOOLEAN;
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
        javascript.append(booleanValue);
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        super.compile(code);
    }
}
