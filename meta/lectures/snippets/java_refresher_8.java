public class CatScriptProgram extends Statement {

    private List<Consumer<String>> outputListeners = new ArrayList<>();
    private StringBuffer output = new StringBuffer();
    private Scanner stdin = null;
    private List<Statement> statements = new LinkedList<>();
    private Map<String, CatscriptInvokable> functions = new HashMap<>();
    private Expression expression;
