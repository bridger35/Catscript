@Override
public void validate(SymbolTable symbolTable) {
    //TODO: validate leftHandSide and rightHandSide
    //TODO: Handel Strings

    if (getType().equals(CatscriptType.INT)) {
        if (!leftHandSide.getType().equals(CatscriptType.INT)) {
            leftHandSide.addError(ParseErrorKind.INCOMPATIBLE_TYPES);
        }
        if (!rightHandSide.getType().equals(CatscriptType.INT)) {
            rightHandSide.addError(ParseErrorKind.INCOMPATIBLE_TYPES);
        }
    }
}