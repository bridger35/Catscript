package csci468.parser;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

public class SymbolTable {

    LinkedList<Map<String, CatscriptType>> symbolStack = new LinkedList<>();

    public SymbolTable(){
        HashMap<String, CatscriptType> globalScope = new HashMap<>();
        symbolStack.add(globalScope);
    }

    public boolean hasSymbol(String name) {
        return getSymbolType(name) != null;
    }

    public boolean isSymbolGlobal(String name) {
        return symbolStack.getLast().containsKey(name);
    }

    public CatscriptType getSymbolType(String name) {
        for (Map<String, CatscriptType> stringObjectMap : symbolStack) {
            if (stringObjectMap.containsKey(name)) {
                return stringObjectMap.get(name);
            }
        }
        return null;
    }

    public void registerSymbol(String name, CatscriptType type) {
        symbolStack.getFirst().put(name, type);
    }

    public void pushScope() {
        symbolStack.push(new HashMap<>());
    }

    public void popScope() {
        symbolStack.pop();
    }
}
