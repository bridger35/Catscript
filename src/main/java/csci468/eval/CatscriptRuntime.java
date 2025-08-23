package csci468.eval;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

public class CatscriptRuntime {
    LinkedList<Map<String, Object>> scopes = new LinkedList<>();
    HashMap<String, Object> globalScope;

    public CatscriptRuntime(){
        globalScope = new HashMap<>();
        scopes.push(globalScope);
    }

    public Object getValue(String name) {
        for (Map<String, Object> scope : scopes) {
            if(scope.containsKey(name)) {
                return scope.get(name);
            }
        }
        return null;
    }

    public void setValue(String variableName, Object val) {
        // update if it exists
        for (Map<String, Object> scope : scopes) {
            if(scope.containsKey(variableName)) {
                scope.put(variableName, val);
                return;
            }
        }
        // otherwise create it in the current scope
        scopes.getFirst().put(variableName, val);
    }

    public void pushScope() {
        scopes.push(new HashMap<>());
    }

    public void popScope() {
        scopes.pop();
    }

}
