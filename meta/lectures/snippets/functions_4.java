public <T extends Statement> T addStatement(T child) {
    T statement = addChild(child);
    statements.add(statement);
    if (statement instanceof FunctionDefinitionStatement function) {
        if(functions.containsKey(function.getName())) {
            function.addError(ParseErrorKind.DUPLICATE_NAME, function.getName());
        } else {
            functions.put(function.getName(), function);
        }
    }
    return statement;
}