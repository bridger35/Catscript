package csci468.parser.statements;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.builtins.LengthFunction;
import csci468.parser.builtins.ParseIntFunction;
import csci468.parser.builtins.PromptFunction;
import csci468.parser.*;
import csci468.parser.expressions.Expression;

import java.util.*;
import java.util.function.Consumer;

public class CatScriptProgram extends Statement {

    private List<Consumer<String>> outputListeners = new ArrayList<>();
    private StringBuffer output = new StringBuffer();
    private Scanner stdin = null;
    private List<Statement> statements = new LinkedList<>();
    private Map<String, CatscriptInvokable> functions = new HashMap<>();
    private Expression expression;

    public CatScriptProgram() {
        // Register builtin Functions
        functions.put("prompt", new PromptFunction(this));
        functions.put("length", new LengthFunction(this));
        functions.put("parseInt",new ParseIntFunction(this));
    }

    public void println(Object v) {
        String value = String.valueOf(v) + "\n";
        output.append(value);
        for (Consumer<String> outputListener : outputListeners) {
            outputListener.accept(value);
        }
    }

    public void print(Object v) {
        String value = String.valueOf(v);
        output.append(value);
        for (Consumer<String> outputListener : outputListeners) {
            outputListener.accept(value);
        }
    }

    public String prompt(String prompt) {
        String value = prompt + " ";
        print(value);
        var res = stdin.nextLine();
        println(res);
        return res;
    }

    public int parseInt(String str, int radix) {
        return Integer.parseInt(str, radix);
    }

    public int length(Object o) {
        if(o instanceof String str) {
            return str.length();
        } else if(o instanceof List list) {
            return list.size();
        } else {
            throw new IllegalArgumentException("Object is not a list or string");
        }
    }

    public String getOutput(){
        return output.toString();
    }

    public void addListener(Consumer<String> listener) {
        outputListeners.add(listener);
    }

    public <T extends Statement> T addStatement(T child) {
        T statement = addChild(child);
        statements.add(statement);
        if (statement instanceof FunctionDefinitionStatement function) {
            if(functions.containsKey(function.getName())) {
                function.addError(ParseErrorKind.DUPLICATE_NAME, function.getName());
            } else {
                functions.put(function.getName(), function);
            }
        }
        return statement;
    }

    public void setExpression(Expression expression) {
        this.expression = addChild(expression);
    }

    public void setStdin(Readable r) {
        this.stdin = new Scanner(r);
    }

    public Expression getExpression() {
        return expression;
    }

    public List<Statement> getStatements() {
        return statements;
    }

    public boolean isExpression() {
        return expression != null;
    }

    private void registerFunctions(SymbolTable symbolTable) {
        for (CatscriptInvokable functionDefinitionStatement : functions.values()) {
            var functionType = CatscriptType.getFunctionType(functionDefinitionStatement.getParameterTypes(),
                    functionDefinitionStatement.getReturnType());
            symbolTable.registerSymbol(functionDefinitionStatement.getName(), functionType);
        }
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        registerFunctions(symbolTable);
        if (expression != null) {
            expression.validate(symbolTable);
        } else {
            for (Statement statement : statements) {
                statement.validate(symbolTable);
            }
        }
    }

    public void execute() {
        CatscriptRuntime runtime = new CatscriptRuntime();
        for (Map.Entry<String, CatscriptInvokable> functions : functions.entrySet()) {
            runtime.setValue(functions.getKey(), functions.getValue());
        }
        execute(runtime);
    }

    //==============================================================
    // Implementation
    //==============================================================
    @Override
    public void execute(CatscriptRuntime runtime) {
        if (expression != null) {
            println(expression.evaluate(runtime));
        } else {
            for (Statement statement : statements) {
                statement.execute(runtime);
            }
        }
    }

    @Override
    public void transpile(StringBuilder javascript) {
        if (isExpression()) {
            javascript.append("print(");
            expression.transpile(javascript);
            javascript.append(");\n");
        } else {
            for (Statement statement : statements) {
                statement.transpile(javascript);
            }
        }
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        code.startFunction("execute", List.of(), void.class);

        if (isExpression()) {
            code.aLoad(0);
            getExpression().compile(code);
            CatscriptType type = getExpression().getType();
            if (type.isPrimitive()) {
                code.box(type);
            }
            code.invokeVirtual("println", List.of(Object.class), void.class);
        } else {
            for (Statement statement : statements) {
                statement.compile(code);
                code.checkStackIsEmpty();
            }
        }

        if (!code.isTerminated()) {
            code.returnVoid();
        }
        code.endFunction();
    }
}
