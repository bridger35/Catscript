package csci468.parser.builtins;

import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.statements.CatScriptProgram;

import java.util.List;

public class PromptFunction extends BuiltInFunction {
    public PromptFunction(CatScriptProgram program) {
        super(program, "prompt", List.of(CatscriptType.STRING), CatscriptType.STRING);
    }

    @Override
    public Object invoke(CatscriptRuntime runtime, List<Object> args) {
        return getProgram().prompt((String) args.getFirst());
    }
}
