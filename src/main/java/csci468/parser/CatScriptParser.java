package csci468.parser;

import csci468.parser.expressions.*;
import csci468.parser.statements.*;
import csci468.tokenizer.CatScriptTokenizer;
import csci468.tokenizer.Token;
import csci468.tokenizer.TokenType;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import static csci468.tokenizer.TokenType.*;

public class CatScriptParser {

    private List<Token> tokens;
    int currentToken = 0;

    public CatScriptProgram parse(String source) {
        tokens = new CatScriptTokenizer(source).tokenize();

        // first parse an expression
        CatScriptProgram program = new CatScriptProgram();
        program.setStart(getCurrentToken());
        Expression expression = null;
        boolean hasStmtSyntax = false;
        try {
            expression = parseExpression();
        } catch (ParseException parseException) {
            //check expression is statement else throw
            reset();
            while (hasMoreTokens() && !hasStmtSyntax) {
                hasStmtSyntax = matchesStatementSyntax(consumeToken());
            }
            if (!hasStmtSyntax) {throw parseException;}
        }
        if (hasStmtSyntax || hasMoreTokens()) {
            reset();
            parseProgramStatements(program);
        } else {
            program.setExpression(expression);
        }

        program.setEnd(getCurrentToken());
        return program;
    }

    private void parseProgramStatements(CatScriptProgram program) {
        while (hasMoreTokens()) {
            program.addStatement(parseProgramStatement());
        }
    }

    public CatScriptProgram parseAsExpression(String source) {
        tokens = new CatScriptTokenizer(source).tokenize();
        CatScriptProgram program = new CatScriptProgram();
        program.setStart(getCurrentToken());
        Expression expression;
        try {
            expression = parseExpression();
        } catch (ParseException e) {
            SyntaxErrorExpression syntaxErrorExpression = new SyntaxErrorExpression();
            syntaxErrorExpression.setToken(getCurrentToken());
            expression = syntaxErrorExpression;
        }
        program.setExpression(expression);
        program.setEnd(getCurrentToken());
        return program;
    }

    //============================================================
    //  Statements
    //============================================================

    private Statement parseProgramStatement() {
        Statement statement = parseFunctionDefinition();
        if (statement != null) {
            return statement;
        }
        return parseStatement();
    }

    private FunctionDefinitionStatement parseFunctionDefinition() {
        return null;
    }

    private Statement parseStatement() {
        return null;
    }

     //============================================================
    //  Expressions
    //============================================================

    private Expression parseExpression() {
        return parseAdditiveExpression();
    }

    private Expression parseAdditiveExpression() {
        Expression leftHandSide = parseUnaryExpression();
        while (match(PLUS, MINUS)) {
            AdditiveExpression additiveExpression = new AdditiveExpression();

            Token operator = consumeToken();
            additiveExpression.setOperator(operator);

            additiveExpression.setLeftHandSide(leftHandSide);
            additiveExpression.setStart(leftHandSide.getStart());

            Expression rightHandSide = parseUnaryExpression();
            additiveExpression.setRightHandSide(rightHandSide);
            additiveExpression.setEnd(rightHandSide.getEnd());

            leftHandSide = additiveExpression;
        }
        return leftHandSide;
    }

    private Expression parseUnaryExpression() {
        if (match(MINUS, NOT)) {
            UnaryExpression unaryExpression = new UnaryExpression();
            Token token = consumeToken();
            unaryExpression.setOperator(token);
            unaryExpression.setStart(token);

            Expression rightHandSide = parseUnaryExpression();
            unaryExpression.setRightHandSide(rightHandSide);
            unaryExpression.setEnd(rightHandSide.getEnd());

            return unaryExpression;
        } else {
            return parsePrimaryExpression();
        }
    }

    private Expression parsePrimaryExpression() {
        if (match(INTEGER)) {
            Token token = consumeToken();
            IntegerLiteralExpression expr = new IntegerLiteralExpression();
            expr.setToken(token);
            expr.setValue(Integer.parseInt(token.getStringValue()));
            return expr;
        } else {
            SyntaxErrorExpression syntaxErrorExpression = new SyntaxErrorExpression();
            syntaxErrorExpression.setToken(consumeToken());
            return syntaxErrorExpression;
        }
    }

    public Token getCurrentToken() {
        return tokens.get(currentToken);
    }

    public Token lastToken() {
        return tokens.get(Math.max(0, currentToken - 1));
    }

    public Token consumeToken() {
        return tokens.get(currentToken++);
    }

    public boolean matchAndConsume(TokenType... type) {
        if (match(type)) {
            consumeToken();
            return true;
        } else {
            return false;
        }
    }

    public boolean match(String str) {
        Token currentToken = getCurrentToken();
        boolean identifier = currentToken.getType().equals(IDENTIFIER);
        boolean matches = currentToken.getStringValue().equals(str);
        return identifier && matches;
    }

    public boolean match(TokenType... type) {
        for (TokenType tokenType : type) {
            if (getCurrentToken().getType().equals(tokenType)) {
                return true;
            }
        }
        return false;
    }

    public void reset() {
        currentToken = 0;
    }

    public boolean hasMoreTokens() {
        return !getCurrentToken().getType().equals(EOF);
    }

    public Token require(TokenType type, ParseElement elt) {
        return require(type, elt, ParseErrorKind.UNEXPECTED_TOKEN);
    }

    public Token require(TokenType type, ParseElement elt, ParseErrorKind msg) {
        if(match(type)){
            return consumeToken();
        } else {
            elt.addError(msg, getCurrentToken());
            return getCurrentToken();
        }
    }

    public static boolean matchesStatementSyntax(Token token) {
        TokenType tokenType = token.getType();
        List<TokenType> stmtSyntaxTypes = Arrays.asList(
                ELSE, FUNCTION, FOR, WHILE, IF, IN, PRINT, RETURN, VAR, EQUAL);
        for (TokenType type : stmtSyntaxTypes) {
            if (tokenType.equals(type)) {return true;}
        }
        return false;
    }

    @Override
    public String toString() {
        if (tokens != null) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < tokens.size(); i++) {
                Token token = tokens.get(i);
                if (i == currentToken) {
                    sb.append("-->[");
                }
                sb.append(token.getStringValue());
                if (i == currentToken) {
                    sb.append("]<--");
                }
                sb.append(" ");
            }
            return sb.toString();
        } else {
            return super.toString();
        }
    }

}
