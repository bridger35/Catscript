package csci468.tokenizer;

import java.util.LinkedList;
import java.util.List;

import static csci468.tokenizer.TokenType.*;

public class CatScriptTokenizer {

    LinkedList<Token> tokenList;
    String src;
    int position = 0;

    //TODO: line and lineOffset are going to need to be updated when position changes (ie a character is consumed)
    //  line needs to be incremented if the character consumed is a newline
    //  lineOffset needs to be incremented or, if the character is consumed, reset to 0
    int line = 1;
    int lineOffset = 0;

    private String lastMatch;

    public CatScriptTokenizer(String source) {
        src = source;
        tokenList = new LinkedList<>();
    }

    public List<Token> tokenize() {
        consumeWhitespace();
        while (!tokenizationEnd()) {
            scanToken();
            consumeWhitespace();
        }
        addToken(EOF, "<EOF>", getCurrentPosition());
        return tokenList;
    }

    private void scanToken() {
        if(scanComment()) {
            return;
        } else if (scanNumber()) {
            return;
        } else if (scanString()) {
            return;
        } else if (scanIdentifier()) {
            return;
        }
        scanSyntax();
    }

    private boolean scanComment() {
        // IMPLEMENTED
        if(matchAndConsume('/','/')){
            while(peek() != '\n' && !tokenizationEnd()){
                takeChar();
            }
            return true;
        }
        return false;
    }

    private boolean scanString() {
        // TODO implement string scanning here!
        int start = getCurrentPosition();
        if(matchAndConsume('"')){
            while(!tokenizationEnd()){
                if(peek() == '\\' ){
                    takeChar();

                    if(peek() == '"'){
                        takeChar();
                    }else if(peek() == 'n'){
                        line++;
                        lineOffset=0;
                        continue;

                    }else if(peek() == 'r'){
                        continue;

                    }else if(peek() == 'f'){
                        continue;

                    }else if(peek() == 't'){
                        continue;

                    }else if(peek() == 'b'){
                        continue;

                    }else{
                        if(!tokenizationEnd()){
                            takeChar();

                        }
                        addToken(ERROR, src.substring(start, getCurrentPosition()), start );

                        return true;
                    }

                } else if(peek() == '"'){
                    break;
                }
                takeChar();

            }
            if(matchAndConsume('"')) {
                addToken(STRING, src.substring(start+1, getCurrentPosition()-1), start);

                return true;
            }else{
                addToken(ERROR, src.substring(start, getCurrentPosition()), start );

                return true;
            }

        }
        return false;
    }

    private boolean scanIdentifier() {
        // TODO implement identifier scanning here
        if(isAlphaNumericOrUnderscore(peek())){
            int start = getCurrentPosition();
            while(isAlphaNumericOrUnderscore(peek())){
                takeChar();

            }
            String sub = src.substring(start,getCurrentPosition());
            if(KEYWORDS.containsKey(sub)){
                addToken(KEYWORDS.get(sub), sub, start);
                //lineOffset=0;
            }else {
                addToken(IDENTIFIER, sub, start);
                //lineOffset=0;
            }
            return true;
        }
        return false;
    }

    private boolean scanNumber() {
        // IMPLEMENTED
        if(isDigit(peek())){
            int start = getCurrentPosition();
            while(isDigit(peek())){
                takeChar();
            }
            addToken(INTEGER, src.substring(start,getCurrentPosition()), start);
            return true;
        }
        return false;
    }

    private void scanSyntax() {
        int start = position;
        // TODO - implement rest of syntax scanning
        if (matchAndConsume('+')) {
            addToken(PLUS, getLastMatch(), start);
        } else if (matchAndConsume('/')) {
            addToken(SLASH, getLastMatch(), start);
        }else if (matchAndConsume('(')) {
            addToken(LEFT_PAREN, getLastMatch(), start);
        }else if (matchAndConsume(')')) {
            addToken(RIGHT_PAREN, getLastMatch(), start);
        }else if (matchAndConsume('{')) {
            addToken(LEFT_BRACE, getLastMatch(), start);
        }else if (matchAndConsume('}')) {
            addToken(RIGHT_BRACE, getLastMatch(), start);
        }else if (matchAndConsume('[')) {
            addToken(LEFT_BRACKET, getLastMatch(), start);
        }else if (matchAndConsume(']')) {
            addToken(RIGHT_BRACKET, getLastMatch(), start);
        }else if (matchAndConsume(':')) {
            addToken(COLON, getLastMatch(), start);
        }else if (matchAndConsume(',')) {
            addToken(COMMA, getLastMatch(), start);
        }else if (matchAndConsume('.')) {
            addToken(DOT, getLastMatch(), start);
        }else if (matchAndConsume('-')) {
            addToken(MINUS, getLastMatch(), start);
        }else if (matchAndConsume('*')) {
            addToken(STAR, getLastMatch(), start);
        }else if (matchAndConsume('%')) {
            addToken(PERCENT, getLastMatch(), start);
        }else if (matchAndConsume('!','=')) {
            addToken(BANG_EQUAL, getLastMatch(), start);
        }else if (matchAndConsume('=','=')) {
            addToken(EQUAL_EQUAL, getLastMatch(), start);
        }else if (matchAndConsume('>','=')) {
            addToken(GREATER_EQUAL, getLastMatch(), start);
        }else if (matchAndConsume('<','=')) {
            addToken(LESS_EQUAL, getLastMatch(), start);
        }else if (matchAndConsume('=')) {
            addToken(EQUAL, getLastMatch(), start);
        }else if (matchAndConsume('<')) {
            addToken(LESS, getLastMatch(), start);
        }else if (matchAndConsume('>')) {
            addToken(GREATER, getLastMatch(), start);
        }else {
            addToken(ERROR, "<Unexpected Token: [" + takeChar() + "]>", start);
        }
    }

    private void consumeWhitespace() {
        while (!tokenizationEnd()) {
            char c = peek();
            if (c == ' ' || c == '\r' || c == '\t') {
                position += 1;
                lineOffset++;
                continue;
            } else if (c == '\n') {
                position += 1;
                line++;
                lineOffset = 0;
                continue;
            }
            break;
        }
    }

    //===============================================================
    // Utility functions
    //===============================================================

    private char peek() {
        return peek(0);
    }

    private char peek(int offset) {
        if (getCurrentPosition() + offset >= src.length()) return '\0';
        return src.charAt(getCurrentPosition() + offset);
    }

    private boolean isAlpha(char c) {
        return Character.isAlphabetic(c);
    }

    private boolean isDigit(char c) {
        return Character.isDigit(c);
    }

    private boolean isAlphaNumericOrUnderscore(char c) {
        return isAlpha(c) || isDigit(c) || c == '_';
    }

    private char takeChar() {
        char c = src.charAt(getCurrentPosition());
        position++;
        lineOffset++;
        return c;
    }

    private boolean tokenizationEnd() {
        return getCurrentPosition() >= src.length();
    }

    private String getLastMatch() {
        return lastMatch;
    }

    public boolean matchAndConsume(char c1, char c2) {
        if(peek() == c1 && peek(1) == c2){
            takeChar();
            takeChar();
            lastMatch = String.valueOf(c1) + c2;
            return true;
        } else {
            lastMatch = null;
            return false;
        }
    }

    public boolean matchAndConsume(char c) {
        if (peek() == c) {
            takeChar();
            lastMatch = String.valueOf(c);
            return true;
        } else {
            lastMatch = null;
            return false;
        }
    }

    private int getCurrentPosition() {
        return position;
    }

    private void addToken(TokenType error, String stringValue, int startPosition) {
        int endPosition = getCurrentPosition();
        int tokenLength = endPosition - startPosition;
        int calculatedLineOffset = this.lineOffset - tokenLength;
        tokenList.add(new Token(startPosition, endPosition, line, calculatedLineOffset, stringValue, error, this));
    }

    @Override
    public String toString() {
        if (tokenizationEnd()) {
            return src + "-->[]<--";
        } else {
            return src.substring(0, getCurrentPosition()) + "-->[" + peek() + "]<--" + ((getCurrentPosition() == src.length() - 1) ? "" : src.substring(getCurrentPosition() + 1, src.length() - 1));
        }
    }

}