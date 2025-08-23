@Override
public void validate(SymbolTable symbolTable) {
    symbolTable.pushScope();
    for (int i = 0; i < getParameterCount(); i++) {
        var paramName = getParameterName(i);
        if (symbolTable.hasSymbol(paramName)) {
            addError(ParseErrorKind.DUPLICATE_NAME, paramName);
        } else {
            symbolTable.registerSymbol(paramName, getParameterType(i));
        }
    }
    for (Statement statement : body) {
        statement.validate(symbolTable);
    }
    symbolTable.popScope();
    if (!returnType.equals(CatscriptType.VOID)) {
        if (!validateReturnCoverage(body)) {
            addError(ParseErrorKind.MISSING_RETURN_STATEMENT);
        }
    }
}