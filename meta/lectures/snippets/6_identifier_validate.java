@Override
public void validate(SymbolTable symbolTable) {
    CatscriptType type = symbolTable.getSymbolType(getName());
    if (type == null) {
        addError(ParseErrorKind.UNKNOWN_NAME, getName());
    } else {
        this.type = type;
    }
}