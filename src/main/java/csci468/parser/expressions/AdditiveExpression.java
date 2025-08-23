package csci468.parser.expressions;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;
import csci468.tokenizer.Token;
import csci468.tokenizer.TokenType;

import java.util.List;

public class AdditiveExpression extends Expression {

    private Token operator;
    private Expression leftHandSide;
    private Expression rightHandSide;
    private CatscriptType type;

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

    public boolean isAdd() {
        return operator.getType() == TokenType.PLUS;
    }

    @Override
    public CatscriptType getType() {
        return type;
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        //TODO: validate leftHandSide and rightHandSide
        //TODO: Handel Strings

        if (getType().equals(CatscriptType.INT)) {
            if (!leftHandSide.getType().equals(CatscriptType.INT)) {
                leftHandSide.addError(ParseErrorKind.INCOMPATIBLE_TYPES);
            }
            if (!rightHandSide.getType().equals(CatscriptType.INT)) {
                rightHandSide.addError(ParseErrorKind.INCOMPATIBLE_TYPES);
            }
        }
    }


    @Override
    public String toString() {
        return super.toString() + "[" + operator.getStringValue() + "]";
    }

    //==============================================================
    // Implementation
    //==============================================================

    @Override
    public Object evaluate(CatscriptRuntime runtime) {
        //TODO: Handle String Case
        Integer lhsValue = (Integer) leftHandSide.evaluate(runtime);
        Integer rhsValue = (Integer) rightHandSide.evaluate(runtime);
        if (isAdd()) {
            return lhsValue + rhsValue;
        } else {
            return lhsValue - rhsValue;
        }
    }

    @Override
    public void transpile(StringBuilder javascript) {
        getLeftHandSide().transpile(javascript);
        javascript.append(operator.getStringValue());
        getRightHandSide().transpile(javascript);
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        super.compile(code);
    }
}
