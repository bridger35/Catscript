package csci468.parser;

public enum ParseErrorKind {
    BAD_TYPE_NAME("Bad Type Name"),
    DUPLICATE_NAME("This name '%s' is already used in this program"),
    INCOMPATIBLE_TYPES("Incompatible types"),
    INVALID_RETURN_STATEMENT("Return statements must be within a function"),
    UNKNOWN_NAME("The symbol '%s' is not defined"),
    ARG_MISMATCH("Wrong number of arguments"),
    MISSING_RETURN_STATEMENT("Missing return statement in function"),
    UNEXPECTED_TOKEN("Unexpected Token");

    private final String message;

    ParseErrorKind(String string) {
        message = string;
    }

    @Override
    public String toString() {
        return message;
    }
}
