package csci468.parser.statements;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.eval.ExpandoArray;
import csci468.parser.CatscriptType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;
import csci468.parser.expressions.Expression;
import csci468.tokenizer.Token;

import java.util.List;

public class IndexAssignmentStatement extends Statement {
    private Token variable;
    private Expression index;
    private Expression value;

    public String getVariableName() {
        return variable.getStringValue();
    }

    public Token getVariable() {
        return variable;
    }

    public void setVariableName(Token variableName) {
        this.variable = variableName;
    }

    public Expression getIndex() {
        return index;
    }

    public void setIndex(Expression index) {
        this.index = addChild(index);
    }

    public Expression getValue() {
        return value;
    }

    public void setValue(Expression value) {
        this.value = addChild(value);
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        //TODO: Ensure index and value are validated
        index.validate(symbolTable);
        value.validate(symbolTable);
        //TODO: Ensure variable name is in symbolTable
        if(!symbolTable.hasSymbol(variable.getStringValue())){
            addError(ParseErrorKind.UNKNOWN_NAME,getVariableName());
        }else {
            //TODO: Ensure types of CatscriptType.INT and index.getType are compatible
            if (index.getType() != CatscriptType.INT) {
                addError(ParseErrorKind.INCOMPATIBLE_TYPES);
            }
            //TODO: Ensure type of variable name is a listType
            if (!(symbolTable.getSymbolType(variable.getStringValue()) instanceof CatscriptType.ListType)) {
                addError(ParseErrorKind.INCOMPATIBLE_TYPES);
            }
            //TODO: Ensure list component type is compatible with the value type

            if (!(symbolTable.getSymbolType(variable.getStringValue()).isAssignableFrom(value.getType().getListType()))) {
                addError(ParseErrorKind.INCOMPATIBLE_TYPES);
            }
        }
   }

    @Override
    public void execute(CatscriptRuntime runtime) {
       Object val = value.evaluate(runtime);
       Integer ind = (Integer) index.evaluate(runtime);
       List list = (List) runtime.getValue(getVariableName());
       if(ind+1 < list.size()) {
           list.set(ind, val);
       }else{
           while(ind+1 > list.size()){
               list.add(0);
           }
           list.set(ind,val);
       }
       runtime.setValue(getVariableName(),list);
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        System.out.println("INDEX ASSIGNMENT");

        if(code.hasSlot(getVariableName())) {
            int slot = code.getSlot(getVariableName());
            code.aLoad(slot);
        }else{
            code.aLoad(0);
            code.getField(getVariableName());
        }
        code.printCurrentStack();
        index.compile(code);


        value.compile(code);
        code.printCurrentStack();
        if(value.getType().isPrimitive()){
            code.box(value.getType());
        }
        code.printCurrentStack();

        code.invokeVirtual(ExpandoArray.class,"set", List.of(int.class, Object.class),Object.class);
        code.printCurrentStack();
        code.pop();
        System.out.println("INDEX ASSIGNMENT--end");
    }
}
