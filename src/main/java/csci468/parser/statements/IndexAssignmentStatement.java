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
        //TODO: Ensure variable name is in symbolTable
        //TODO: Ensure types of CatscriptType.INT and index.getType are compatible
        //TODO: Ensure type of variable name is a listType
        //TODO: Ensure list component type is compatible with the value type
   }

    @Override
    public void execute(CatscriptRuntime runtime) {
       super.execute(runtime);
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        super.compile(code);
    }
}
