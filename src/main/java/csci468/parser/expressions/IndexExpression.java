package csci468.parser.expressions;

import csci468.bytecode.ByteCodeGenerator;
import csci468.bytecode.Label;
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
        Label end_int_null = code.createLabel("end_int_null");
        Label end_int = code.createLabel("end_int");
        Label end_bool = code.createLabel("end_bool");
        Label end_bool_null = code.createLabel("end_bool_null");
        expression.compile(code);
        code.printCurrentStack();
        index.compile(code);
        code.printCurrentStack();
        code.invokeInterface(List.class,"get",List.of(int.class),Object.class);
        if(expression.getType().toString().contains("int")){
            code.printCurrentStack();
            code.checkcast(Integer.class);
            code.dup();
            code.pushNull();
            code.printCurrentStack();
            code.invokeStatic(java.util.Objects.class, "equals", List.of(Object.class, Object.class), boolean.class);
            code.printCurrentStack();
            code.jumpIfNotZero(end_int_null);
            code.invokeVirtual(Integer.class, "intValue",List.of(),int.class);
            code.jumpTo(end_int);
            code.addLabel(end_int_null);
            code.pop();
            code.push(0);
            code.addLabel(end_int);
        }
        if(expression.getType().toString().contains("bool")){
            code.printCurrentStack();
            code.checkcast(Boolean.class);
            code.dup();
            code.pushNull();
            code.printCurrentStack();
            code.invokeStatic(java.util.Objects.class, "equals", List.of(Object.class, Object.class), boolean.class);
            code.printCurrentStack();
            code.jumpIfNotZero(end_bool_null);
            code.invokeVirtual(Boolean.class, "booleanValue",List.of(),boolean.class);
            code.jumpTo(end_bool);
            code.addLabel(end_bool_null);
            code.pop();
            code.push(false);
            code.addLabel(end_bool);
        }
        if(!expression.getType().toString().contains("int") && !expression.getType().toString().contains("bool")){
            code.checkcast(getType().getJavaType());
        }
        code.printCurrentStack();









    }
}
