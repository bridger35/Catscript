package csci468.parser;

import csci468.parser.expressions.*;
import csci468.parser.statements.*;
import csci468.tokenizer.CatScriptTokenizer;
import csci468.tokenizer.Token;
import csci468.tokenizer.TokenType;

import java.util.ArrayList;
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
        return parseEqualityExpression();
    }
    private Expression parseEqualityExpression(){
        Expression leftHandSide = parseComparisonExpression();
        while (match(EQUAL_EQUAL,BANG_EQUAL)) {
            EqualityExpression equalityExpression = new EqualityExpression();

            Token operator = consumeToken();
            equalityExpression.setOperator(operator);

            equalityExpression.setLeftHandSide(leftHandSide);
            equalityExpression.setStart(leftHandSide.getStart());

            Expression rightHandSide = parseAdditiveExpression();
            equalityExpression.setRightHandSide(rightHandSide);
            equalityExpression.setEnd(rightHandSide.getEnd());

            leftHandSide = equalityExpression;
        }
        return leftHandSide;
    }

    private Expression parseComparisonExpression(){
        Expression leftHandSide = parseAdditiveExpression();
        while (match(GREATER,GREATER_EQUAL, LESS,LESS_EQUAL)) {
            ComparisonExpression comparisonExpression = new ComparisonExpression();

            Token operator = consumeToken();
            comparisonExpression.setOperator(operator);

            comparisonExpression.setLeftHandSide(leftHandSide);
            comparisonExpression.setStart(leftHandSide.getStart());

            Expression rightHandSide = parseAdditiveExpression();
            comparisonExpression.setRightHandSide(rightHandSide);
            comparisonExpression.setEnd(rightHandSide.getEnd());

            leftHandSide = comparisonExpression;
        }
        return leftHandSide;
    }

    private Expression parseAdditiveExpression() {
        Expression leftHandSide = parseFactorExpression();
        while (match(PLUS, MINUS)) {
            AdditiveExpression additiveExpression = new AdditiveExpression();

            Token operator = consumeToken();
            additiveExpression.setOperator(operator);

            additiveExpression.setLeftHandSide(leftHandSide);
            additiveExpression.setStart(leftHandSide.getStart());

            Expression rightHandSide = parseFactorExpression();
            additiveExpression.setRightHandSide(rightHandSide);
            additiveExpression.setEnd(rightHandSide.getEnd());

            leftHandSide = additiveExpression;
        }
        return leftHandSide;
    }
    private Expression parseFactorExpression() {
        Expression leftHandSide = parseUnaryExpression();
        while (match(SLASH, STAR,PERCENT)) {
            FactorExpression factorExpression = new FactorExpression();

            Token operator = consumeToken();
            factorExpression.setOperator(operator);

            factorExpression.setLeftHandSide(leftHandSide);
            factorExpression.setStart(leftHandSide.getStart());

            Expression rightHandSide = parseUnaryExpression();
            factorExpression.setRightHandSide(rightHandSide);
            factorExpression.setEnd(rightHandSide.getEnd());

            leftHandSide = factorExpression;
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
            return parseIndexExpression();
        }
    }
    //index_expression = primary_expression { '[' expression ']' }
    private Expression parseIndexExpression(){
        Expression primary = parsePrimaryExpression();
        while (match(LEFT_BRACKET)) {
            IndexExpression indexExpression = new IndexExpression();


            indexExpression.setStart(consumeToken());

            indexExpression.setExpression(primary);


            Expression index = parseExpression();
            indexExpression.setIndex(index);
            if(matchAndConsume(RIGHT_BRACKET)) {
                indexExpression.setEnd(lastToken());
            }else{
                SyntaxErrorExpression syntaxErrorExpression = new SyntaxErrorExpression();
                syntaxErrorExpression.setToken(lastToken());
                return syntaxErrorExpression;
            }

            primary = indexExpression;
        }
        return primary;

    }

    private Expression parsePrimaryExpression() {
        if (match(INTEGER)) {
            Token token = consumeToken();
            IntegerLiteralExpression expr = new IntegerLiteralExpression();
            expr.setToken(token);
            expr.setValue(Integer.parseInt(token.getStringValue()));

            return expr;
        } else if (match(STRING)) {
            Token token = consumeToken();
            StringLiteralExpression expr = new StringLiteralExpression();
            expr.setToken(token);
            expr.setValue(token.getStringValue());
            return expr;

        } else if (match(LEFT_PAREN)) {

            ParenthesizedExpression expr = new ParenthesizedExpression();
            expr.setStart(consumeToken());
            Expression exp = parseExpression();
            expr.setExpression(exp);


            if(match(RIGHT_PAREN)){
                expr.setEnd(consumeToken());
                return expr;
            }else{
                SyntaxErrorExpression syntaxErrorExpression = new SyntaxErrorExpression();
                syntaxErrorExpression.setToken(lastToken());
                return syntaxErrorExpression;
            }
        } else if (match(LEFT_BRACKET)) {

            ListLiteralExpression expr = new ListLiteralExpression();
            expr.setStart(consumeToken());
            List<Expression> Values = new ArrayList<>();
            if(match(RIGHT_BRACKET)){
                expr.setEnd(consumeToken());
                return expr;
            }else {
                Expression exp = parseExpression();
                Values.add(exp);

                while (matchAndConsume(COMMA)) {
                    exp = parseExpression();
                    Values.add(exp);
                }


                if (match(RIGHT_BRACKET)) {
                    expr.setEnd(consumeToken());
                    expr.setValues(Values);
                    return expr;
                } else {
                    SyntaxErrorExpression syntaxErrorExpression = new SyntaxErrorExpression();
                    syntaxErrorExpression.setToken(lastToken());
                    return syntaxErrorExpression;
                }
            }
        }else if (match(TRUE)) {
            Token token = consumeToken();
            BooleanLiteralExpression expr = new BooleanLiteralExpression();
            expr.setToken(token);
            expr.setValue(true);
            return expr;
        }else if (match(FALSE)) {
            Token token = consumeToken();
            BooleanLiteralExpression expr = new BooleanLiteralExpression();
            expr.setToken(token);
            expr.setValue(false);
            return expr;
        }else if (match(NULL)) {
            Token token = consumeToken();
            NullLiteralExpression expr = new NullLiteralExpression();
            expr.setToken(token);

            return expr;
        }else if (match(IDENTIFIER)) {
            Token token = consumeToken();
            if(matchAndConsume(LEFT_PAREN)){
                FunctionCallExpression expr = new FunctionCallExpression();
                expr.setStart(token);
                expr.setName(token.getStringValue());
                List<Expression> arguments = new ArrayList<>();
                if(match(RIGHT_PAREN)){
                    expr.setEnd(consumeToken());
                    expr.setArguments(arguments);
                    return expr;
                }else {

                    Expression args = parseExpression();
                    arguments.add(args);
                    while(matchAndConsume(COMMA)){
                        args=parseExpression();
                        arguments.add(args);
                    }
                    if(match(RIGHT_PAREN)){
                        expr.setArguments(arguments);
                        expr.setEnd(consumeToken());
                        return expr;
                    }else{
                        SyntaxErrorExpression syntaxErrorExpression = new SyntaxErrorExpression();
                        syntaxErrorExpression.setToken(lastToken());
                        return syntaxErrorExpression;
                    }
                }

            } else {
                IdentifierExpression expr = new IdentifierExpression();
                expr.setToken(token);
                expr.setName(token.getStringValue());
                return expr;
            }
        }else {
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
