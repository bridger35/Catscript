package csci468.parser.builtins;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.eval.ExpandoArray;
import csci468.parser.CatscriptType;
import csci468.parser.expressions.TypeLiteral;
import csci468.parser.statements.CatScriptProgram;
import csci468.parser.statements.FunctionDefinitionStatement;
import csci468.parser.statements.Statement;

import java.util.List;

public class LengthFunction extends BuiltInFunction {
    public LengthFunction(CatScriptProgram program) {
        super(program, "length", List.of(CatscriptType.OBJECT), CatscriptType.INT);
    }

    @Override
    public Object invoke(CatscriptRuntime runtime, List<Object> args) {
        return getProgram().length(args.getFirst());
    }

}
