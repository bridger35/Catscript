package csci468.parser.statements;

import csci468.bytecode.ByteCodeGenerator;
import csci468.bytecode.Label;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;
import csci468.parser.expressions.Expression;

import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ForStatement extends Statement {
    private Expression expression;
    private String variableName;
    private List<Statement> body;

    public void setExpression(Expression expression) {
        this.expression = addChild(expression);
    }

    public void setBody(List<Statement> statements) {
        this.body = new LinkedList<>();
        for (Statement statement : statements) {
            this.body.add(addChild(statement));
        }
    }

    public Expression getExpression() {
        return expression;
    }

    public String getVariableName() {
        return variableName;
    }

    public List<Statement> getBody() {
        return body;
    }

    public void setVariableName(String variableName) {
        this.variableName = variableName;
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        symbolTable.pushScope();
        //TODO: Ensure variableName not already in symbolTable
        if (symbolTable.hasSymbol(variableName)) {
            addError(ParseErrorKind.DUPLICATE_NAME, variableName);
        }
        //TODO: Ensure expression type is a listType
        expression.validate(symbolTable);
        if(!(expression.getType() instanceof CatscriptType.ListType)){
            addError(ParseErrorKind.INCOMPATIBLE_TYPES);
        }else{
            symbolTable.registerSymbol(variableName, ((CatscriptType.ListType) expression.getType()).getComponentType());
        }
        //TODO: Register variable component type in symbol table

        //TODO: Validate statements in body
        for(Statement statement : body){
            statement.validate(symbolTable);
        }
        symbolTable.popScope();
    }

    private CatscriptType getComponentType() {
        return ((CatscriptType.ListType) expression.getType()).getComponentType();
    }

    //==============================================================
    // Implementation
    //==============================================================
    @Override
    public void execute(CatscriptRuntime runtime) {
        runtime.pushScope();
        try {
            List exp = (List) expression.evaluate(runtime);
            for (Object obj : exp) {
                runtime.setValue(variableName, obj);
                for (Statement stmt : body) {
                    stmt.execute(runtime);
                }
            }
        }finally {
            runtime.popScope();
        }
    }

    static AtomicInteger indexNum = new AtomicInteger();
    @Override
    public void transpile(StringBuilder javascript) {
        int uniqueInt = indexNum.incrementAndGet();
        String listVarName = "__tmp_val_" + uniqueInt;
        String iteratorIndexName = "_for_it_" + uniqueInt;

        // create temporary variable for list
        javascript.append("var ").append(listVarName).append("=");
        expression.transpile(javascript);
        javascript.append(";");

        //javascript for loop
        javascript.append("for(var ").append(iteratorIndexName).append(" = 0;")
                .append(iteratorIndexName).append(" < ").append(listVarName).append(".length;")
                .append(iteratorIndexName).append("++){");
        javascript.append("var ").append(variableName).append("=").append(listVarName).append("[").append(iteratorIndexName).append("];");
        for (Statement statement : body) {
            statement.transpile(javascript);
        }
        javascript.append("}");
    }
//teps needed: * Get iterator from list * Store iterator in anonymous slot * Check hasNext() * Get next(), store
//in loop variable * Compile body, jump back
//•
//•
//•
    @Override
    public void compile(ByteCodeGenerator code) {
       expression.compile(code);
       code.invokeInterface(List.class, "iterator",List.of(),Iterator.class);
       int iteratorSlot = code.createSlot("iteratorSlot",Iterator.class);
       code.aStore(iteratorSlot);
       Label labelBody = code.createLabel("body");
       Label done = code.createLabel("done");
       code.addLabel(labelBody);
       code.aLoad(iteratorSlot);
       code.invokeInterface(Iterator.class, "hasNext", List.of(), boolean.class);
       code.jumpIfZero(done);
       code.aLoad(iteratorSlot);
       code.invokeInterface(Iterator.class, "next", List.of(), Object.class);
       code.checkcast(getComponentType().getJavaType());
       int loopVar = 0;
       if(getComponentType() == CatscriptType.INT) {
           loopVar = code.createSlot(variableName, int.class);
       }else if(getComponentType() == CatscriptType.BOOLEAN){
           loopVar = code.createSlot(variableName, boolean.class);
       }else{
           loopVar = code.createSlot(variableName, Object.class);
       }

       System.out.println(getComponentType().getJavaType());
       if(getComponentType() == CatscriptType.INT){
           code.unbox(CatscriptType.INT);


           code.iStore(loopVar);
       }else if(getComponentType() == CatscriptType.BOOLEAN){
           code.unbox(CatscriptType.BOOLEAN);
           code.iStore(loopVar);
       }else {
           code.aStore(loopVar);
       }
       for(Statement stmt : body){
           code.printCurrentStack();
           stmt.compile(code);
       }
       code.jumpTo(labelBody);

       code.addLabel(done);

       code.printCurrentStack();
    }
}
