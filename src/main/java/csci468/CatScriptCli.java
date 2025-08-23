package csci468;

import csci468.bytecode.ByteCodeGenerator;
import csci468.parser.CatScriptParser;
import csci468.parser.ParseErrorException;
import csci468.parser.statements.CatScriptProgram;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class CatScriptCli {
    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.out.println("Usage: catscript <filename>");
            System.exit(1);
        }

        String filename = args[0];
        String source = Files.readString(Path.of(filename));
        CatScriptProgram program = new CatScriptParser().parse(source);
        try {
            program.verify();
            ByteCodeGenerator code = new ByteCodeGenerator();
            program.compile(code);
            System.out.println(code.display());

            CatScriptProgram catScriptProgram = code.compileAndLoad();
            catScriptProgram.addListener(System.out::println);
            catScriptProgram.execute();
        } catch (ParseErrorException parseErrorException) {
            parseErrorException.printStackTrace();
            System.err.println(parseErrorException.getMessage());
        }
    }
}
