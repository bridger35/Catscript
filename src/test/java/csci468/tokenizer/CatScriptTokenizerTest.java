package csci468.tokenizer;

import csci468.CatscriptTestBase;
import org.junit.jupiter.api.Test;
import java.util.List;

import static csci468.tokenizer.TokenType.*;
import static org.junit.jupiter.api.Assertions.*;

public class CatScriptTokenizerTest extends CatscriptTestBase {

    //Syntax===================================================================================================
    @Test
    public void syntaxTokenization(){
        assertAll(
                () -> assertTokensAre("(", LEFT_PAREN, EOF),
                () -> assertTokensAre(")", RIGHT_PAREN, EOF),
                () -> assertTokensAre("{", LEFT_BRACE, EOF),
                () -> assertTokensAre("}", RIGHT_BRACE, EOF),
                () -> assertTokensAre("[", LEFT_BRACKET, EOF),
                () -> assertTokensAre("]", RIGHT_BRACKET, EOF),
                () -> assertTokensAre(":", COLON, EOF),
                () -> assertTokensAre(",", COMMA, EOF),
                () -> assertTokensAre(".", DOT, EOF),
                () -> assertTokensAre("-", MINUS, EOF),
                () -> assertTokensAre("+", PLUS, EOF),
                () -> assertTokensAre("/", SLASH, EOF),
                () -> assertTokensAre("*", STAR, EOF),
                () -> assertTokensAre("!=", BANG_EQUAL, EOF),
                () -> assertTokensAre("=", EQUAL, EOF),
                () -> assertTokensAre("==", EQUAL_EQUAL, EOF),
                () -> assertTokensAre(">", GREATER, EOF),
                () -> assertTokensAre(">=", GREATER_EQUAL, EOF),
                () -> assertTokensAre("<", LESS, EOF),
                () -> assertTokensAre("<=", LESS_EQUAL, EOF)
        );
    }
    //Literals========================================================================
    @Test
    public void identifierTokenization(){
        assertAll(
                () -> assertTokensAre("asdf", IDENTIFIER, EOF),
                () -> assertTokensAre( "asdf", "asdf", "<EOF>"),

                () -> assertTokensAre("asdf asdf", IDENTIFIER, IDENTIFIER, EOF),
                () -> assertTokensAre( "asdf asdf", "asdf", "asdf", "<EOF>")
        );
    }

    @Test
    public void integerTokenization(){
        assertAll(
                () -> assertTokensAre("1", INTEGER, EOF),
                () -> assertTokensAre( "1", "1", "<EOF>"),
                () -> assertTokensAre("1 10 234234", INTEGER, INTEGER, INTEGER, EOF),
                () -> assertTokensAre("1 10 234234", "1", "10", "234234", "<EOF>")
        );
    }

    @Test
    public void stringTokenization(){
        assertAll(
                () -> assertTokensAre("\"asdf\"", STRING, EOF),
                () -> assertTokensAre( "\"asdf\"", "asdf", "<EOF>"),

                () -> assertTokensAre("\"asdf\"\"asdf\"", STRING, STRING, EOF),
                () -> assertTokensAre( "\"asdf\"\"asdf\"", "asdf", "asdf", "<EOF>")
        );
    }

    @Test
    public void escapedStringTokenization(){
        assertAll(
                // this is the string "asdf\"asdf", with an escaped quote in it
                () -> assertTokensAre("\"asdf\\\"asdf\"", STRING, EOF),
                // this is the string "He said \"what\"" with the quote (what) in it.
                () -> assertTokensAre(" \"He said \\\"what\\\" \" ", STRING, EOF)
        );
    }

    //Keywords========================================================================
    @Test
    public void keywordTokenization(){
        assertAll(
                () -> assertTokensAre("else", ELSE, EOF),
                () -> assertTokensAre("false", FALSE, EOF),
                () -> assertTokensAre("function", FUNCTION, EOF),
                () -> assertTokensAre("for", FOR, EOF),
                () -> assertTokensAre("if", IF, EOF),
                () -> assertTokensAre("in", IN, EOF),
                () -> assertTokensAre("not", NOT, EOF),
                () -> assertTokensAre("null", NULL, EOF),
                () -> assertTokensAre("print", PRINT, EOF),
                () -> assertTokensAre("return", RETURN, EOF),
                () -> assertTokensAre("true", TRUE, EOF),
                () -> assertTokensAre("var", VAR, EOF)
        );
    }
    //Errors==========================================================================
    @Test
    public void missingParenthesis(){
        assertAll(
                // this is the string "asdf\", with an escape at the end of in it
                () -> assertTokensAre("\"asdf\\", ERROR, EOF)
        );
    }

    @Test
    public void unterminatedStrings(){
        assertAll(
                () -> assertTokensAre("\"asdf", ERROR, EOF),
                () -> assertTokensAre("\"asdf\"\"asdf", STRING, ERROR, EOF),
                () -> assertTokensAre("\"asdf \"asdf\"", STRING, IDENTIFIER, ERROR, EOF)
        );
    }

    @Test
    public void escapeOutsideString(){
        assertTokensAre("\"asdf\"\\", STRING, ERROR, EOF);
    }

    @Test
    public void invalidEscape(){
        //-->["asdf\e]<-- invalid escape ERROR
        //-->["]<-- unterminated string ERROR
        assertTokensAre("\"asdf\\e\"", ERROR, ERROR, EOF);
    }

    @Test
    public void validEscapes(){
        assertAll(
                () -> assertTokensAre("\"asdf\\n\"", STRING, EOF),
                () -> assertTokensAre("\"asdf\\r\"", STRING, EOF),
                () -> assertTokensAre("\"asdf\\f\"", STRING, EOF),
                () -> assertTokensAre("\"asdf\\t\"", STRING, EOF),
                () -> assertTokensAre("\"asdf\\b\"", STRING, EOF)
        );
    }

    @Test
    public void negationError(){
        assertAll(
                () -> assertTokensAre("!", ERROR, EOF),
                () -> assertTokensAre("!>", ERROR, GREATER, EOF),
                () -> assertTokensAre("!=", BANG_EQUAL, EOF)
        );
    }


    //Expressions=====================================================================
    @Test
    public void additiveExpressionTokenization(){
        assertAll(
                () -> assertTokensAre("1 + 1", INTEGER, PLUS, INTEGER, EOF),
                () -> assertTokensAre("1 + 1", "1", "+", "1", "<EOF>"),
                () -> assertTokensAre("1   +   1", INTEGER, PLUS, INTEGER, EOF),
                () -> assertTokensAre("1   +   1", "1", "+", "1", "<EOF>")
        );
    }

    @Test
    public void expressionWithNewLine() {
        assertAll(
                () -> assertTokensAre("1  \n +  \n 1", INTEGER, PLUS, INTEGER, EOF),
                () -> assertTokensAre("1  \n +  \n 1", "1", "+", "1", "<EOF>")
        );
    }

    @Test
    public void listLiteralTokenization() {
        assertTokensAre("[1, 2, 3]", LEFT_BRACKET, INTEGER, COMMA, INTEGER, COMMA, INTEGER, RIGHT_BRACKET, EOF);
    }
    //Statements======================================================================
    @Test
    public void varStatementTokenization() {
        assertTokensAre("var x = 10",
                VAR, IDENTIFIER, EQUAL, INTEGER, EOF);
    }

    @Test
    public void whileStatementTokenization() {
        assertTokensAre("while (true) { print ( true ) }",
                WHILE, LEFT_PAREN, TRUE, RIGHT_PAREN, LEFT_BRACE,
                PRINT, LEFT_PAREN, TRUE, RIGHT_PAREN, RIGHT_BRACE, EOF);
    }

    @Test
    public void commentsAreIgnored(){
        assertTokensAre("/ //   //// asdfasdf \"asdf\"\n" +
                        "  / // asdf",
                SLASH, SLASH, EOF);
    }

    @Test
    public void compoundTokensTokenize() {
        assertAll(
                () -> assertTokensAre("1+2", INTEGER, PLUS, INTEGER, EOF),
                () -> assertTokensAre("\"\".\"\"", STRING, DOT, STRING, EOF)
        );
    }

    //Testing Line Offsets, Line is updated, Starts, Ends ==============================================================
    @Test
    public void linesAreCorrect() {
        final List<Token> tokenList = getTokensAsList("a\n b\n  c");
        assertAll(
                () -> assertEquals(1, tokenList.get(0).getLine()),
                () -> assertEquals(2, tokenList.get(1).getLine()),
                () -> assertEquals(3, tokenList.get(2).getLine())
        );
    }

    @Test
    public void lineOffsetsAreCorrect() {
        final List<Token> tokenList = getTokensAsList("a\n b\n  c d\nfoo");
        assertAll(
                () -> assertEquals(0, tokenList.get(0).getLineOffset()),
                () -> assertEquals(1, tokenList.get(1).getLineOffset()),
                () -> assertEquals(2, tokenList.get(2).getLineOffset()),
                () -> assertEquals(4, tokenList.get(3).getLineOffset()),
                () -> assertEquals(0, tokenList.get(4).getLineOffset())
        );
    }

    @Test
    public void startsAreCorrect() {
        final List<Token> tokenList = getTokensAsList("a\n b\n  c");
        assertAll(
                () -> assertEquals(0, tokenList.get(0).getStart()),
                () -> assertEquals(3, tokenList.get(1).getStart()),
                () -> assertEquals(7, tokenList.get(2).getStart())
        );
    }

    @Test
    public void endsAreCorrect() {
        List<Token> tokenList = getTokensAsList("a\n b\n  c");
        assertAll(
                () -> assertEquals(1, tokenList.get(0).getEnd()),
                () -> assertEquals(4, tokenList.get(1).getEnd()),
                () -> assertEquals(8, tokenList.get(2).getEnd())
        );
    }

    @Test
    public void correctEnds() {
        List<Token> tokenList = getTokensAsList("ayy\n bee\n  cee");
        assertAll(
                () -> assertEquals(3, tokenList.get(0).getEnd()),
                () -> assertEquals(8, tokenList.get(1).getEnd()),
                () -> assertEquals(14, tokenList.get(2).getEnd())
        );
    }
//End to End ===========================================================================================================
    @Test
    public void functionWithIfStatement() {
        assertTokensAre("""
                function guessTheBestNumber(x:int) :string {
                    var answer = "Nothing"
                    if (x == 254) {
                        answer = 254 + " is the best number."
                    } else {
                        answer = x + " is not correct"
                    }
                    return answer
                    }
                print(guessTheBestNumber(254))
                """,
                FUNCTION, IDENTIFIER, LEFT_PAREN, IDENTIFIER, COLON, IDENTIFIER, RIGHT_PAREN, COLON, IDENTIFIER, LEFT_BRACE,
                VAR, IDENTIFIER, EQUAL, STRING, IF, LEFT_PAREN, IDENTIFIER, EQUAL_EQUAL, INTEGER, RIGHT_PAREN, LEFT_BRACE,
                IDENTIFIER, EQUAL, INTEGER, PLUS, STRING,
                RIGHT_BRACE, ELSE, LEFT_BRACE,
                IDENTIFIER, EQUAL, IDENTIFIER, PLUS, STRING,
                RIGHT_BRACE,
                RETURN, IDENTIFIER,
                RIGHT_BRACE,
                PRINT, LEFT_PAREN, IDENTIFIER, LEFT_PAREN, INTEGER, RIGHT_PAREN, RIGHT_PAREN, EOF
        );
    }

}