package csci468.parser.expressions;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.eval.ExpandoArray;
import csci468.parser.CatscriptType;
import csci468.parser.SymbolTable;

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
       super.compile(code);
    }

}
