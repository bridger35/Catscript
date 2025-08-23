    private Expression parseEqualityExpression() {
        Expression leftHandSide = parseComparisonExpression();
        while (match(EQUAL_EQUAL, BANG_EQUAL)) {
            EqualityExpression equalityExpression = new EqualityExpression();

            Token operator = consumeToken();
            equalityExpression.setOperator(operator);

            equalityExpression.setLeftHandSide(leftHandSide);
            equalityExpression.setStart(leftHandSide.getStart());

            Expression rightHandSide = parseComparisonExpression();
            equalityExpression.setRightHandSide(rightHandSide);
            equalityExpression.setEnd(rightHandSide.getEnd());

            leftHandSide = equalityExpression;
        }
        return leftHandSide;
    }
