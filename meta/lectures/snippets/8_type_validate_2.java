@Override
public void validate(SymbolTable symbolTable) {
    type = symbolTable.getSymbolType(variableName);
    global = symbolTable.isSymbolGlobal(variableName);
    expression.validate(symbolTable);
    if (type == null) {
        addError(ParseErrorKind.UNKNOWN_NAME, variableName);
    } else {
        //TODO: - verify compatilibity of types
    }
}