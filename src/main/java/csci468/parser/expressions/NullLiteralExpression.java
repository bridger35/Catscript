package csci468.parser.expressions;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.SymbolTable;

public class NullLiteralExpression extends Expression {

    @Override
    public CatscriptType getType() {
        return CatscriptType.NULL;
    }

    @Override
    public void validate(SymbolTable symbolTable) {}

    //==============================================================
    // Implementation
    //==============================================================

    @Override
    public Object evaluate(CatscriptRuntime runtime) {
        return super.evaluate(runtime);
    }

    @Override
    public void transpile(StringBuilder javascript) {
        javascript.append("null");
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        super.compile(code);
    }
}
