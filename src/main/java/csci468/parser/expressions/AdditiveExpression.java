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
        leftHandSide.validate(symbolTable);
        rightHandSide.validate(symbolTable);
        //TODO: Handel Strings
        if(leftHandSide.getType() == CatscriptType.STRING || rightHandSide.getType() == CatscriptType.STRING){
            if(leftHandSide.getType() != CatscriptType.STRING){
                if(leftHandSide.getType() != CatscriptType.INT) {
                    if(leftHandSide.getType() != CatscriptType.NULL) {
                        leftHandSide.addError(ParseErrorKind.INCOMPATIBLE_TYPES);
                    }
                }
            }else if(rightHandSide.getType() != CatscriptType.STRING){
                if(rightHandSide.getType() != CatscriptType.INT) {
                    if(rightHandSide.getType() != CatscriptType.NULL){
                        rightHandSide.addError(ParseErrorKind.INCOMPATIBLE_TYPES);
                    }
                }
            }
            type = CatscriptType.STRING;
        }else{
            type = CatscriptType.INT;
        }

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
        if(rightHandSide.getType().equals(CatscriptType.STRING) || leftHandSide.getType().equals(CatscriptType.STRING)){
            Object rhs = rightHandSide.evaluate(runtime);
            Object lhs = leftHandSide.evaluate(runtime);
            if(lhs == null){
                lhs = "null";
            }
            if(rhs == null){
                rhs = "null";
            }
            return lhs.toString()+rhs.toString();
        }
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


        if(isAdd()){
            if(leftHandSide.getType().equals(CatscriptType.STRING) || rightHandSide.getType().equals(CatscriptType.STRING)){
                getLeftHandSide().compile(code);
                if (leftHandSide.getType().equals(CatscriptType.INT)) {
                    code.invokeStatic(Integer.class, "valueOf", List.of(int.class), Integer.class);
                }
                code.invokeStatic(String.class,"valueOf",List.of(Object.class),String.class);
                getRightHandSide().compile(code);
                if(rightHandSide.getType().equals(CatscriptType.INT)){
                    code.invokeStatic(Integer.class, "valueOf", List.of(int.class), Integer.class);
                }
                code.invokeStatic(String.class,"valueOf",List.of(Object.class),String.class);
                code.invokeVirtual(String.class,"concat",List.of(String.class),String.class);

            }else {
                getLeftHandSide().compile(code);
                getRightHandSide().compile(code);
                code.iAdd();
            }

        }else{
            getLeftHandSide().compile(code);
            getRightHandSide().compile(code);
            code.iSub();
        }
    }
}
