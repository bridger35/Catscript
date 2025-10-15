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
//function_declaration = 'function', IDENTIFIER, '(', parameter_list, ')' +
//                       [ ':' + type_expression ], '{',  { statement },  '}';

    private FunctionDefinitionStatement parseFunctionDefinition() {
        if(match(FUNCTION)){
            FunctionDefinitionStatement functionDefinitionStatement = new FunctionDefinitionStatement();
            functionDefinitionStatement.setStart(consumeToken());
            Token funcName = require(IDENTIFIER, functionDefinitionStatement);

            functionDefinitionStatement.setName(funcName.getStringValue());

            require(LEFT_PAREN,functionDefinitionStatement);
            Token identifier;
            while(hasMoreTokens() && !match(RIGHT_PAREN)){
                identifier= require(IDENTIFIER,functionDefinitionStatement);
                if(matchAndConsume(COLON)){
                    TypeLiteral expr = parseTypeLiteral();
                    functionDefinitionStatement.addParameter(identifier.getStringValue(),expr);

                }else if(!functionDefinitionStatement.hasErrors()){
                    functionDefinitionStatement.addParameter(identifier.getStringValue());
                }else{
                    break;
                }
                if(!match(RIGHT_PAREN)){
                    require(COMMA,functionDefinitionStatement);
                }
            }

            require(RIGHT_PAREN,functionDefinitionStatement);
            if(matchAndConsume(COLON)) {
                TypeLiteral expr = parseTypeLiteral();
                functionDefinitionStatement.setReturnType(expr);
            }else{
                functionDefinitionStatement.setReturnTypeToVoid();
            }
            require(LEFT_BRACE,functionDefinitionStatement);
            List<Statement> statements = new LinkedList<>();
            if(!match(RIGHT_BRACE)) {
                Statement statement = parseStatement();
                if (statement != null) {
                    statements.add(statement);
                }
                while (hasMoreTokens() && statement != null && !match(RIGHT_BRACE)) {
                    statement = parseStatement();
                    if (statement != null) {
                        statements.add(statement);
                    }
                }
            }
            functionDefinitionStatement.setBody(statements);
            Token end = require(RIGHT_BRACE, functionDefinitionStatement);
            functionDefinitionStatement.setEnd(end);
            //parameter_list = [ parameter, {',' parameter } ];
            //
            //parameter = IDENTIFIER [ , ':', type_expression ];
            return functionDefinitionStatement;

        } else{
            return null;
        }
    }

    private Statement parseStatement() {
        Statement statement = parseForStatement();
        if (statement != null) {
            return statement;
        }
        statement = parseWhileStatement();
        if (statement != null) {
            return statement;
        }
        statement = parseIfStatement();
        if (statement != null) {
            return statement;
        }
        statement = parsePrintStatement();
        if (statement != null) {
            return statement;
        }
        statement = parseVarStatement();
        if(statement != null){
            return statement;
        }
        statement = parseFunctionCallOrAssignment();
        if(statement != null){
            return statement;
        }
        statement = parseRetrunStatement();
        if(statement!= null){
            return statement;
        }

        return new SyntaxErrorStatement(consumeToken());
    }

    private Statement parseForStatement() {
        if(match(FOR)){
            ForStatement forStatement = new ForStatement();
            forStatement.setStart(consumeToken());
            require(LEFT_PAREN,forStatement);
            Token indentifier = require(IDENTIFIER, forStatement);
            forStatement.setVariableName(indentifier.getStringValue());
            require(IN, forStatement);
            Expression expr = parseExpression();
            forStatement.setExpression(expr);
            require(RIGHT_PAREN,forStatement);
            require(LEFT_BRACE,forStatement);
            Statement statement;
            List<Statement> statements = new LinkedList<>();

            do{
                if(!match(RIGHT_BRACE)) {
                    statement = parseStatement();

                    statements.add(statement);
                }


            }while(hasMoreTokens() && !match(RIGHT_BRACE));
            forStatement.setBody(statements);
            Token token = require(RIGHT_BRACE,forStatement);
            forStatement.setEnd(token);
            return forStatement;

        }else{
            return null;
        }
    }
    //while_statement = 'while', '(', expression ')',
    //                '{', { statement }, '}';
    private Statement parseWhileStatement() {
        if(match(WHILE)){
            WhileStatement whileStatement = new WhileStatement();
            whileStatement.setStart(consumeToken());
            require(LEFT_PAREN,whileStatement);
            Expression expr = parseExpression();
            whileStatement.setExpression(expr);
            require(RIGHT_PAREN,whileStatement);
            require(LEFT_BRACE,whileStatement);
            Statement statement;
            List<Statement> statements = new LinkedList<>();

            do{
                if(!match(RIGHT_BRACE)) {
                    statement = parseStatement();

                    statements.add(statement);
                }


            }while(hasMoreTokens() && !match(RIGHT_BRACE));
            whileStatement.setBody(statements);
            Token token = require(RIGHT_BRACE,whileStatement);

            whileStatement.setEnd(token);

            return whileStatement;

        }else{
            return null;
        }
    }
//if_statement = 'if', '(', expression, ')', '{',
//                    { statement },
//               '}' [ 'else', ( if_statement | '{', { statement }, '}' ) ];
    private Statement parseIfStatement(){
        if(match(IF)){
            IfStatement ifStatement = new IfStatement();
            ifStatement.setStart(consumeToken());
            require(LEFT_PAREN,ifStatement);
            Expression expr = parseExpression();
            ifStatement.setExpression(expr);
            require(RIGHT_PAREN,ifStatement);
            require(LEFT_BRACE,ifStatement);
            Statement statement;
            List<Statement> statements = new LinkedList<>();

            do{
                if(!match(RIGHT_BRACE)) {
                    statement = parseStatement();

                    statements.add(statement);
                }


            }while(hasMoreTokens() && !match(RIGHT_BRACE));
            ifStatement.setTrueStatements(statements);
            Token token =  require(RIGHT_BRACE,ifStatement);
            if(matchAndConsume(ELSE)){
                statements = new LinkedList<>();
                if(match(IF)){
                    Statement elseStatement = parseIfStatement();
                    statements.add(elseStatement);
                    ifStatement.setElseStatements(statements);
                }else{
                    require(LEFT_BRACE,ifStatement);


                    statements = new LinkedList<>();

                    do{
                        if(!match(RIGHT_BRACE)&&hasMoreTokens()) {
                            statement = parseStatement();

                            statements.add(statement);
                        }


                    }while(hasMoreTokens() && !match(RIGHT_BRACE));
                    ifStatement.setElseStatements(statements);
                    Token end = require(RIGHT_BRACE,ifStatement);
                    ifStatement.setEnd(end);
                }
            }else{

                ifStatement.setEnd(token);
            }
            return ifStatement;

        }else{
            return null;
        }
    }

    private Statement parsePrintStatement() {
        if(match(PRINT)){
            PrintStatement printStatement = new PrintStatement();
            printStatement.setStart(consumeToken());
            require(LEFT_PAREN,printStatement);
            Expression expr = parseExpression();
            printStatement.setExpression(expr);
            Token end = require(RIGHT_PAREN,printStatement);
            printStatement.setEnd(end);
            return printStatement;
        }else{
            return null;
        }
    }

    private Statement parseVarStatement() {
        if(match(VAR)){
            VariableStatement variableStatement = new VariableStatement();
            variableStatement.setStart(consumeToken());
            Token identifier = require(IDENTIFIER, variableStatement);
            variableStatement.setVariableName(identifier.getStringValue());

            if(matchAndConsume(COLON)){

                TypeLiteral typeLiteral = new TypeLiteral();
                Token type = require(IDENTIFIER,typeLiteral);

                if("int".equals(type.getStringValue())){
                    typeLiteral.setType(CatscriptType.INT);
                    typeLiteral.setToken(type);
                }else if("string".equals(type.getStringValue())){
                    typeLiteral.setType(CatscriptType.STRING);
                    typeLiteral.setToken(type);
                }else if("bool".equals(type.getStringValue())){
                    typeLiteral.setType(CatscriptType.BOOLEAN);
                    typeLiteral.setToken(type);
                }else if("list".equals(type.getStringValue())){
                    if(matchAndConsume(LESS)) {
                        TypeLiteral listType = parseTypeLiteral();
                        CatscriptType catscriptType = listType.getType().getListType();
                        require(GREATER,typeLiteral);
                        typeLiteral.setType(catscriptType);
                    }else{
                        typeLiteral.setType(CatscriptType.OBJECT);
                    }


                    typeLiteral.setToken(type);
                }else if("object".equals(type.getStringValue())){
                    typeLiteral.setType(CatscriptType.OBJECT);
                    typeLiteral.setToken(type);
                }else{
                    typeLiteral.setType(CatscriptType.OBJECT);
                    typeLiteral.setToken(type);
                    variableStatement.addError(ParseErrorKind.BAD_TYPE_NAME);
                }

                variableStatement.setExplicitType(typeLiteral.getType());

            }
            require(EQUAL, variableStatement);
            Expression expr = parseExpression();
            variableStatement.setExpression(expr);
            variableStatement.setEnd(expr.getEnd());
            return variableStatement;
        }else{
            return null;
        }
    }
    private Statement parseRetrunStatement(){
        if(match(RETURN)){
            ReturnStatement returnStatement = new ReturnStatement();
            Token start = getCurrentToken();
            returnStatement.setStart(consumeToken());
            if(!match(RIGHT_BRACE)){
                Expression expr = parseExpression();
                returnStatement.setExpression(expr);
                returnStatement.setEnd(expr.getEnd());
            }else{
                returnStatement.setEnd(start);
            }
            return returnStatement;
        }else{
            return null;
        }
    }

    //function_call = IDENTIFIER, '(', argument_list , ')'
    //assignment_statement = IDENTIFIER, '=', expression;
    private Statement parseFunctionCallOrAssignment(){
        if(match(IDENTIFIER)) {
            Token start = consumeToken();

            if (match(LEFT_PAREN)) {
                FunctionCallStatement functionCallStatement = new FunctionCallStatement();
                FunctionCallExpression expr = new FunctionCallExpression();
                require(LEFT_PAREN,expr);
                expr.setStart(start);
                expr.setName(start.getStringValue());
                List<Expression> arguments = new ArrayList<>();
                if (match(RIGHT_PAREN)) {
                    expr.setEnd(consumeToken());
                    expr.setArguments(arguments);

                } else {

                    Expression args = parseExpression();
                    if(args != null){
                        arguments.add(args);
                    }

                    while (hasMoreTokens() && !match(RIGHT_PAREN)) {
                        if(!match(RIGHT_PAREN)) {
                            require(COMMA, expr);

                            args = parseExpression();
                            if (args != null) {
                                arguments.add(args);
                            }
                        }else{
                            break;
                        }

                    }
                    expr.setArguments(arguments);
                    Token end = require(RIGHT_PAREN,expr);;
                    expr.setEnd(end);




                }
                functionCallStatement.setStart(expr.getStart());

                functionCallStatement.setExpression(expr);
                functionCallStatement.setEnd(expr.getEnd());
                return functionCallStatement;
            }else{


                if(matchAndConsume(LEFT_BRACKET)){
                    IndexAssignmentStatement indexAssignmentStatement = new IndexAssignmentStatement();
                    indexAssignmentStatement.setStart(start);
                    indexAssignmentStatement.setVariableName(start);
                    Expression expr = parseExpression();
                    indexAssignmentStatement.setIndex(expr);
                    require(RIGHT_BRACKET,indexAssignmentStatement);
                    require(EQUAL,indexAssignmentStatement);
                    expr= parseExpression();
                    indexAssignmentStatement.setValue(expr);
                    indexAssignmentStatement.setEnd(expr.getEnd());
                    return indexAssignmentStatement;

                }else if(matchAndConsume(EQUAL)){
                    AssignmentStatement assignmentStatement = new AssignmentStatement();
                    assignmentStatement.setStart(start);
                    assignmentStatement.setVariableName(start.getStringValue());

                    Expression expr = parseExpression();
                    assignmentStatement.setExpression(expr);
                    assignmentStatement.setEnd(expr.getEnd());
                    return assignmentStatement;
                }
            }
            
        
        }else{
            return null;
        }
        return null;
    }

     //============================================================
    //  Expressions
    //============================================================

    private TypeLiteral parseTypeLiteral(){

            TypeLiteral typeLiteral = new TypeLiteral();
            Token type = require(IDENTIFIER,typeLiteral);

            if("int".equals(type.getStringValue())){
                typeLiteral.setType(CatscriptType.INT);
                typeLiteral.setToken(type);
            }else if("string".equals(type.getStringValue())){
                typeLiteral.setType(CatscriptType.STRING);
                typeLiteral.setToken(type);
            }else if("bool".equals(type.getStringValue())){
                typeLiteral.setType(CatscriptType.BOOLEAN);
                typeLiteral.setToken(type);
            }else if("list".equals(type.getStringValue())){
                if(matchAndConsume(LESS)) {
                    TypeLiteral listType = parseTypeLiteral();
                    CatscriptType catscriptType = listType.getType().getListType();
                    require(GREATER,typeLiteral);
                    typeLiteral.setType(catscriptType);
                }else{
                    typeLiteral.setType(CatscriptType.OBJECT.getListType());
                }


                typeLiteral.setToken(type);
            }else if("object".equals(type.getStringValue())){
                typeLiteral.setType(CatscriptType.OBJECT);
                typeLiteral.setToken(type);
            }else{
                typeLiteral.setType(CatscriptType.OBJECT);
                typeLiteral.setToken(type);
                typeLiteral.addError(ParseErrorKind.BAD_TYPE_NAME);
            }
            return typeLiteral;

    }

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
