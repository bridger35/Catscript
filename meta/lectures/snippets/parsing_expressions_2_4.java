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
