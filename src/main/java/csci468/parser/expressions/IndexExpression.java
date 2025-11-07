package csci468.parser.expressions;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.eval.ExpandoArray;
import csci468.parser.CatscriptType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class IndexExpression extends Expression {
    private Expression expression;
    private Expression index;

    public void setExpression(Expression expression) {
        this.expression = addChild(expression);
    }

    public Expression getExpression() {
        return expression;
    }

    public void setIndex(Expression index) {
        this.index = addChild(index);
    }

    public Expression getIndex() {
        return index;
    }

    @Override
    public CatscriptType getType() {
        return ((CatscriptType.ListType) expression.getType()).getComponentType();
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        //TODO: Validate expression and index
        expression.validate(symbolTable);
        index.validate(symbolTable);
        //TODO: Ensure index type equals CatscriptType.INT
        if(index.getType() != CatscriptType.INT){
            addError(ParseErrorKind.INCOMPATIBLE_TYPES);
        }
        //TODO: Ensure expression is an instance of listType
        if(!(expression.getType() instanceof CatscriptType.ListType)){
            addError(ParseErrorKind.INCOMPATIBLE_TYPES);
        }
    }

    @Override
    public Object evaluate(CatscriptRuntime runtime) {
        ArrayList exp = (ArrayList) expression.evaluate(runtime);
        Integer ind = (Integer) index.evaluate(runtime);
        if(exp.size() == 0){
            return null;
        }
        CatscriptType type = expression.getType();
        if(exp.size() < ind+1){
            if(getType().toString().contains("object")){
                return null;
            }
            if(getType().toString().contains("bool")){
                return false;
            }
            return 0;
        }
       return exp.get(ind);
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        super.compile(code);
    }
}
