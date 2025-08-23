package csci468.parser;

import ... 

public class CatScriptParser {

    private List<Token> tokens;
    int currentToken = 0;

    public CatScriptProgram parse(String source) {
        tokens = new CatScriptTokenizer(source).tokenize();

        // first parse an expression
        CatScriptProgram program = new CatScriptProgram();
        program.setStart(getCurrentToken());
        Expression expression = null;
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
