package csci468.parser.expressions;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.eval.ExpandoArray;
import csci468.parser.CatscriptType;
import csci468.parser.SymbolTable;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class ListLiteralExpression extends Expression {
    List<Expression> values = new LinkedList<>();
    private CatscriptType type;

    public List<Expression> getValues() {
        return values;
    }

    public void setValues(List<Expression> values) {
        values.forEach(this::addChild);
        this.values = values;
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        for (Expression value : values) {
            value.validate(symbolTable);
        }
        if (!values.isEmpty()) {
            CatscriptType type1 = values.getFirst().getType();
            for(Expression expr : values){
                if(type1 != expr.getType()){
                    type1 = CatscriptType.OBJECT;
                    break;
                }
            }
            type = type1.getListType();
        } else {
            type = CatscriptType.OBJECT.getListType();
        }
    }

    @Override
    public CatscriptType getType() {
        return type;
    }

    //==============================================================
    // Implementation
    //==============================================================

    @Override
    public Object evaluate(CatscriptRuntime runtime) {

        if(getType().toString().contains("int")){
            List<Integer> list = new ArrayList<>();
            for(Expression exp : values){
                list.add((Integer) exp.evaluate(runtime));
            }
            return list;
        }
        if(getType().toString().contains("string")){
            List<String> list= new ArrayList<>();
            for(Expression exp : values){
                list.add((String) exp.evaluate(runtime));
            }
            return list;
        }
        if(getType().toString().contains("bool")){
            List<Boolean> list= new ArrayList<>();
            for(Expression exp : values){
                list.add((Boolean) exp.evaluate(runtime));
            }
            return list;
        }
        if(getType().toString().contains("object")){
            List<Object> list= new ArrayList<>();
            for(Expression exp : values){
                list.add(exp.evaluate(runtime));
            }
            return list;
        }
        return super.evaluate(runtime);
    }

    @Override
    public void transpile(StringBuilder javascript) {
        javascript.append("[");
        for (Expression value : values) {
            value.transpile(javascript);
            javascript.append(",");
        }
        javascript.append("]");
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        code.newInstance(ExpandoArray.class);
        code.dup();
        code.invokeSpecial(ExpandoArray.class,"<init>",List.of(), void.class);
       for  (Expression value : values) {
           code.dup();
           value.compile(code);
           if(value.getType() == CatscriptType.INT) {
               code.invokeStatic(Integer.class, "valueOf", List.of(int.class), Integer.class);
           }else if(value.getType() == CatscriptType.BOOLEAN) {
               code.invokeStatic(Boolean.class, "valueOf", List.of(boolean.class), Boolean.class);
           }
           code.invokeVirtual(ExpandoArray.class, "add",List.of(Object.class),boolean.class);
           code.pop();
       }


    }

}
