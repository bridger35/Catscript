package csci468;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.js.JSTranspiler;
import csci468.parser.CatScriptParser;
import csci468.parser.ParseErrorKind;
import csci468.parser.ParseError;
import csci468.parser.ParseErrorException;
import csci468.parser.expressions.Expression;
import csci468.parser.statements.CatScriptProgram;
import csci468.parser.statements.Statement;
import csci468.tokenizer.CatScriptTokenizer;
import csci468.tokenizer.Token;
import csci468.tokenizer.TokenType;

import java.io.StringReader;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CatscriptTestBase {
    protected <T extends Expression> T parseExpression(String source) {
        return parseExpression(source, true);
    }

    protected  <T extends Expression> T parseExpression(String source, boolean verify) {
        final CatScriptParser parser = new CatScriptParser();
        final CatScriptProgram program = parser.parseAsExpression(source);
        if(verify) {
            program.verify();
        }
        return (T) program.getExpression();
    }

    protected <T extends Statement> T parseStatement(String source) {
        return parseStatement(source, true);
    }

    protected <T extends Statement> T parseStatement(String source, boolean verify) {
        return parseStatement(source, verify, 0);
    }

    protected <T extends Statement> T parseStatement(String source, int i) {
        return parseStatement(source, true, i);
    }

    protected <T extends Statement> T parseStatement(String source, boolean verify, int i) {
        final CatScriptParser parser = new CatScriptParser();
        final CatScriptProgram program = parser.parse(source);
        if(verify) {
            program.verify();
        }
        return (T) program.getStatements().get(i);
    }

    protected void assertTokensAre(String src, TokenType... expected) {
        List<Token> tokens = getTokenList(src);
        assertEquals(Arrays.asList(expected), tokens.stream().map(Token::getType).collect(Collectors.toList()));
    }

    protected List<Token> getTokenList(String src) {
        CatScriptTokenizer tokenizer = new CatScriptTokenizer(src);
        return tokenizer.tokenize();
    }

    protected List<Token> getTokensAsList(String src) {
        CatScriptTokenizer tokenizer = new CatScriptTokenizer(src);
        return tokenizer.tokenize();
    }

    protected void assertTokensAre(String src, String... expected) {
        List<Token> tokens = getTokenList(src);
        assertEquals(Arrays.asList(expected), tokens.stream().map(Token::getStringValue).collect(Collectors.toList()));
    }

    protected ParseErrorKind getFirstParseErrorKind(String src) {
        final CatScriptParser parser = new CatScriptParser();
        final CatScriptProgram program = parser.parse(src);
        try {
            program.verify();
            throw new IllegalStateException("The code " + src + " did not throw an error!");
        } catch (ParseErrorException parseErrorException) {
            return parseErrorException.getErrors().getFirst().getErrorType();
        }
    }

    protected ParseError getFirstParseError(String src) {
        final CatScriptParser parser = new CatScriptParser();
        final CatScriptProgram program = parser.parse(src);
        try {
            program.verify();
            throw new IllegalStateException("The code " + src + " did not throw an error!");
        } catch (ParseErrorException parseErrorException) {
            return parseErrorException.getErrors().getFirst();
        }
    }

    protected List<Statement> getProgramStatements(String src) {
        final CatScriptParser parser = new CatScriptParser();
        final CatScriptProgram program = parser.parse(src);
        try {
            program.verify();
            return program.getStatements();
        } catch (ParseErrorException parseErrorException) {
            return program.getStatements();
        }
    }

    protected Object evaluateExpression(String src) {
        final CatScriptParser parser = new CatScriptParser();
        final CatScriptProgram program = parser.parse(src);
        program.verify();
        return program.getExpression().evaluate(new CatscriptRuntime());
    }

    protected Object executeProgram(String src) {
        final CatScriptParser parser = new CatScriptParser();
        final CatScriptProgram program = parser.parse(src);
        program.verify();
        program.execute();
        return program.getOutput();
    }

    protected Object executeProgram(String src, String input) {
        final CatScriptParser parser = new CatScriptParser();
        final CatScriptProgram program = parser.parse(src);
        program.verify();
        program.setStdin(new StringReader(input));
        program.execute();
        return program.getOutput();
    }

    protected String transpile(String src) {
        final CatScriptParser parser = new CatScriptParser();
        final CatScriptProgram program = parser.parse(src);
        program.verify();
        JSTranspiler jsTranspiler = new JSTranspiler(program);
        System.out.println(jsTranspiler.getJavascriptSource());
        return jsTranspiler.evaluate();
    }

    protected String compile(String src, String input) {
        final CatScriptParser parser = new CatScriptParser();
        final CatScriptProgram program = parser.parse(src);
        program.verify();

        ByteCodeGenerator code = new ByteCodeGenerator();
        program.compile(code);
        System.out.println(code.display());
        CatScriptProgram catScriptProgram = code.compileAndLoad();
        if (input != null) {
            catScriptProgram.setStdin(new StringReader(input));
        }
        catScriptProgram.execute();
        return catScriptProgram.getOutput();
    }


    protected String compile(String src) {
        return compile(src, null);
    }

    protected List<ParseError> getErrors(String src) {
        final CatScriptParser parser = new CatScriptParser();
        final CatScriptProgram program = parser.parse(src);
        try {
            program.verify();
            return Collections.emptyList();
        } catch (ParseErrorException parseErrorException) {
            return parseErrorException.getErrors();
        }
    }

}
