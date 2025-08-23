package csci468.parser.builtins;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.expressions.TypeLiteral;
import csci468.parser.statements.CatScriptProgram;
import csci468.parser.statements.FunctionDefinitionStatement;
import csci468.parser.statements.Statement;

import java.util.List;

public class ParseIntFunction extends BuiltInFunction {
    public ParseIntFunction(CatScriptProgram program) {
        super(program, "parseInt", List.of(CatscriptType.STRING, CatscriptType.INT), CatscriptType.INT);
    }

    @Override
    public Object invoke(CatscriptRuntime runtime, List<Object> args) {
        return getProgram().parseInt((String) args.getFirst(), (Integer) args.get(1));
    }
}
