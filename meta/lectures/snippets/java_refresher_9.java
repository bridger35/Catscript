public class SymbolTable {

    LinkedList<Map<String, CatscriptType>> symbolStack = new LinkedList<>();

    public SymbolTable(){
        HashMap<String, CatscriptType> globalScope = new HashMap<>();
        symbolStack.add(globalScope);
    }
