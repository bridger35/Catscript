package csci468.parser.expressions;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;

public class SyntaxErrorExpression extends Expression {

    public SyntaxErrorExpression() {
        addError(ParseErrorKind.UNEXPECTED_TOKEN);
    }

    @Override
    public CatscriptType getType() {
        return CatscriptType.OBJECT;
    }

    @Override
    public void validate(SymbolTable symbolTable) {}

    //==============================================================
    // Implementation
    //==============================================================

    @Override
    public Object evaluate(CatscriptRuntime runtime) {
        throw new IllegalStateException("Bad token : " + getStart());
    }

    @Override
    public void transpile(StringBuilder javascript) {
        throw new IllegalStateException("Bad token : " + getStart());
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        throw new IllegalStateException("Bad token : " + getStart());
    }
}
