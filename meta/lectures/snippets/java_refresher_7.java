public ListLiteralExpression(List<Expression> values) {
    this.values = new LinkedList<>();
    for (Expression value : values) {
        this.values.add(addChild(value));
    }
}

