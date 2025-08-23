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
