@Override
public void validate(SymbolTable symbolTable) {
    for (Expression value : values) {
        value.validate(symbolTable);
    }
    if (!values.isEmpty()) {
        CatscriptType type1 = values.getFirst().getType();
        // TODO - generalize this looking at all objects in list
        type = type1.getListType();
    } else {
        type = CatscriptType.OBJECT.getListType();
    }
}