package csci468.parser.expressions;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;
import csci468.tokenizer.Token;
import csci468.tokenizer.TokenType;

public class FactorExpression extends Expression {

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

    public boolean isMultiply() {
        return operator.getType() == TokenType.STAR;
    }

    public boolean isDivide() {
        return operator.getType() == TokenType.SLASH;
    }

    public boolean isRemainder() {
        return operator.getType() == TokenType.PERCENT;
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

    @Override
    public void validate(SymbolTable symbolTable) {
        //TODO: validate left and right sides
        leftHandSide.validate(symbolTable);
        rightHandSide.validate(symbolTable);
        //TODO: Ensure leftHandSide and rightHandSide is INT
        if(rightHandSide.getType() != CatscriptType.INT){
            rightHandSide.addError(ParseErrorKind.INCOMPATIBLE_TYPES);
        }
        if(leftHandSide.getType() != CatscriptType.INT){
            leftHandSide.addError(ParseErrorKind.INCOMPATIBLE_TYPES);
        }
    }

    @Override
    public CatscriptType getType() {
        return CatscriptType.INT;
    }

    //==============================================================
    // Implementation
    //==============================================================

    @Override
    public Object evaluate(CatscriptRuntime runtime) {
        Integer rhs = (Integer) rightHandSide.evaluate(runtime);
        Integer lhs = (Integer) leftHandSide.evaluate(runtime);
        if(isMultiply()){
            return lhs*rhs;
        }
        if(isDivide()){
            return lhs/rhs;
        }
        if(isRemainder()){
            return lhs%rhs;
        }
        return super.evaluate(runtime);
    }

    @Override
    public void transpile(StringBuilder javascript) {
        leftHandSide.transpile(javascript);
        javascript.append(operator.getStringValue());
        rightHandSide.transpile(javascript);
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        leftHandSide.compile(code);
        rightHandSide.compile(code);
        if(isMultiply()){
            code.iMul();
        }else if(isDivide()){
            code.iDiv();
        }else{
            code.iMod();
        }
    }
}
