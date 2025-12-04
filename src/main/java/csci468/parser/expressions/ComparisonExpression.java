package csci468.parser.expressions;

import csci468.bytecode.ByteCodeGenerator;
import csci468.bytecode.Label;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;
import csci468.tokenizer.Token;

import static csci468.tokenizer.TokenType.*;

public class ComparisonExpression extends Expression {

    private Token operator;
    private Expression leftHandSide;
    private Expression rightHandSide;

    public ComparisonExpression() {
    }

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

    public boolean isLessThan() {
        return operator.getType().equals(LESS);
    }
    public boolean isLessThanOrEqual() {
        return operator.getType().equals(LESS_EQUAL);
    }
    public boolean isGreaterThanOrEqual() {
        return operator.getType().equals(GREATER_EQUAL);
    }
    public boolean isGreater() {
        return operator.getType().equals(GREATER);
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        //TODO: validate leftHandSide and rightHandSide
        leftHandSide.validate(symbolTable);
        rightHandSide.validate(symbolTable);
        //TODO: Ensure leftHandSide and rightHandSide are of type INT
        if(leftHandSide.getType() != CatscriptType.INT ){
            leftHandSide.addError(ParseErrorKind.INCOMPATIBLE_TYPES);
        }
        if(rightHandSide.getType() != CatscriptType.INT){
            rightHandSide.addError(ParseErrorKind.INCOMPATIBLE_TYPES);
        }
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
        Integer lhsValue = (Integer) leftHandSide.evaluate(runtime);
        Integer rhsValue = (Integer) rightHandSide.evaluate(runtime);
        if(isGreater()){
            return lhsValue > rhsValue;
        }else if(isGreaterThanOrEqual()){
            return lhsValue >= rhsValue;
        }else if(isLessThan()){
            return lhsValue < rhsValue;
        }else{
            return lhsValue <= rhsValue;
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
        leftHandSide.compile(code);
        rightHandSide.compile(code);
        Label True = code.createLabel("True");
        Label end = code.createLabel("End");
        if(isGreaterThanOrEqual()){
            code.jumpIfGreaterThanOrEqual(True);

            code.push(false);
            code.jumpTo(end);
            code.addLabel(True);
            code.push(true);
            code.addLabel(end);

        }else if(isLessThan()){
            code.jumpIfLessThan(True);
            code.push(false);
            code.jumpTo(end);
            code.addLabel(True);
            code.push(true);
            code.addLabel(end);
        }else if(isGreater()){
            code.jumpIfGreaterThan(True);
            code.push(false);
            code.jumpTo(end);
            code.addLabel(True);
            code.push(true);
            code.addLabel(end);

        }else{
            code.jumpIfLessThanOrEqual(True);
            code.push(false);
            code.jumpTo(end);
            code.addLabel(True);
            code.push(true);
            code.addLabel(end);
        }
    }
}
