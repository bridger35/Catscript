package csci468.parser.expressions;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.SymbolTable;
import csci468.tokenizer.Token;
import csci468.tokenizer.TokenType;

import java.util.List;
import java.util.Objects;

public class EqualityExpression extends Expression {

    private Token operator;
    private Expression leftHandSide;
    private Expression rightHandSide;

    public Token getOperator() {
        return operator;
    }

    public void setOperator(Token operator) {
        this.operator = operator;
    }

    public void setLeftHandSide(Expression leftHandSide) {
        addChild(leftHandSide);
        this.leftHandSide = leftHandSide;
    }

    public void setRightHandSide(Expression rightHandSide) {
        addChild(rightHandSide);
        this.rightHandSide = rightHandSide;
    }

    public Expression getLeftHandSide() {
        return leftHandSide;
    }

    public Expression getRightHandSide() {
        return rightHandSide;
    }

    @Override
    public String toString() {
        return super.toString() + "[" + operator.getStringValue() + "]";
    }

    public boolean isEqual() {
        return operator.getType().equals(TokenType.EQUAL_EQUAL);
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        //TODO: Validate leftHandSide and rightHandSide
        leftHandSide.validate(symbolTable);
        rightHandSide.validate(symbolTable);
    }

    @Override
    public CatscriptType getType() {
        return CatscriptType.BOOLEAN;
    }

    //==============================================================
    // Implementation
    //==============================================================

    @Override
    public Object evaluate(CatscriptRuntime runtime) {
        Object rhs = rightHandSide.evaluate(runtime);
        Object lhs = leftHandSide.evaluate(runtime);
        if(isEqual()){
            return rhs == lhs;
        }else{
            return rhs != lhs;
        }
    }

    @Override
    public void transpile(StringBuilder javascript) {
        leftHandSide.transpile(javascript);
        javascript.append(operator.getStringValue());
        rightHandSide.transpile(javascript);
    }

    @Override
    public void compile(ByteCodeGenerator code) {
       super.compile(code);
    }
}
