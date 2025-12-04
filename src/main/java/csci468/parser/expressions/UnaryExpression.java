package csci468.parser.expressions;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;
import csci468.tokenizer.Token;
import csci468.tokenizer.TokenType;

import java.util.List;

public class UnaryExpression extends Expression {

    private Token operator;
    private Expression rightHandSide;

    public Token getOperator() {
        return operator;
    }

    public void setOperator(Token operator) {
        this.operator = operator;
    }

    public void setRightHandSide(Expression rightHandSide) {
        addChild(rightHandSide);
        this.rightHandSide = rightHandSide;
    }

    public boolean isMinus() {
        return operator.getType().equals(TokenType.MINUS);
    }

    public boolean isNot() {
        return !isMinus();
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
        //TODO: validate rightHandSide
        //TODO: Ensure if isNot() that rightHandSide is Boolean
        //TODO: Ensure if isMinus() that rightHandSide is INT
        rightHandSide.validate(symbolTable);
        if(isNot() && !rightHandSide.getType().equals(CatscriptType.BOOLEAN)){
            addError(ParseErrorKind.INCOMPATIBLE_TYPES);
        }
        if(isMinus() && !rightHandSide.getType().equals(CatscriptType.INT)){
            addError(ParseErrorKind.INCOMPATIBLE_TYPES);
        }

    }

    @Override
    public CatscriptType getType() {
        if (isMinus()) {
            return CatscriptType.INT;
        } else {
            return CatscriptType.BOOLEAN;
        }
    }

    //==============================================================
    // Implementation
    //==============================================================

    @Override
    public Object evaluate(CatscriptRuntime runtime) {
        if(CatscriptType.INT.equals(rightHandSide.getType())){
            Integer rhs = (Integer) rightHandSide.evaluate(runtime);
            if(operator.getStringValue().equals("-")){
                return -rhs;
            }
            return rhs;
        }
        if(CatscriptType.BOOLEAN.equals(rightHandSide.getType())){
            Boolean rhs = (Boolean) rightHandSide.evaluate(runtime);
            if(operator.getStringValue().equals("not")){
                return !rhs;
            }
        }

        return super.evaluate(runtime);
    }

    @Override
    public void transpile(StringBuilder javascript) {
        if (isMinus()) {
            javascript.append("-");
            rightHandSide.transpile(javascript);
        } else {
            javascript.append("!");
            rightHandSide.transpile(javascript);
        }
    }

    @Override
    public void compile(ByteCodeGenerator code) {
      rightHandSide.compile(code);
      if(getType().equals(CatscriptType.INT)){
        code.iNeg();
      }else{
          code.push(1);
          code.xor();
      }
    }
}
