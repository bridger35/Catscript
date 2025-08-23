public class FunctionDefinitionStatement extends Statement implements CatscriptInvokable {
    private String name;
    private CatscriptType returnType;
    private List<CatscriptType> parameterTypes = new ArrayList<>();
    private List<String> argumentNames = new ArrayList<>();
    private LinkedList<Statement> body;

    @Override
    public void validate(SymbolTable symbolTable) {...}
    
    public Object invoke(CatscriptRuntime runtime, List<Object> args) {}
    
    @Override
    public void execute(CatscriptRuntime runtime) {...}

    @Override
    public void transpile(StringBuilder javascript) {...}

    @Override
    public void compile(ByteCodeGenerator code) {...}