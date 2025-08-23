package csci468.parser.builtins;

import csci468.parser.CatscriptInvokable;
import csci468.parser.CatscriptType;
import csci468.parser.statements.CatScriptProgram;

import java.util.List;

public abstract class BuiltInFunction implements CatscriptInvokable {
    private final CatScriptProgram program;
    private final String name;
    private final List<CatscriptType> parameterTypes;
    private final CatscriptType returnType;

    public BuiltInFunction(CatScriptProgram program, String name, List<CatscriptType> parameterTypes, CatscriptType returnType) {
        this.name = name;
        this.program = program;
        this.parameterTypes = parameterTypes;
        this.returnType = returnType;
    }

    public CatScriptProgram getProgram() {
        return program;
    }

    @Override
    public String getName() {
        return name;
    }

    public List<CatscriptType> getParameterTypes() {
        return parameterTypes;
    }

    public CatscriptType getReturnType() {
        return returnType;
    }
}
