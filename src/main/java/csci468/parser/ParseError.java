package csci468.parser;

import csci468.tokenizer.Token;
import csci468.tokenizer.TokenType;

public class ParseError {

    Token UNKNOWN_LOCATION = new Token(0, 0, 0, 0, "<unknown>", TokenType.ERROR, null){
        @Override
        public String getLineContent() {
            return "<unknown>";
        }
    };

    private Token location;
    private ParseErrorKind errorType;
    private String message;
    private StackTraceElement source;
    private Class<?> owner;

    public ParseError(Token location, Class<?> owner, ParseErrorKind errorType, Object... args) {
        this.location = location;
        this.errorType = errorType;
        this.message = String.format(errorType.toString(), args);
        this.owner = owner;

        var trace = Thread.currentThread().getStackTrace();
        int idx = 0;
        for (var t : trace) {
            idx = idx + 1;

            final var cn = t.getClassName();
            if (cn.equals(ParseError.class.getName())) continue;
            if (cn.startsWith("java.")) continue;
            final var mn = t.getMethodName();
            if (cn.equals(ParseElement.class.getName()) && mn.equals("addError")) continue;
            if (cn.equals(CatScriptParser.class.getName()) && mn.equals("require")) continue;

            break;
        }
        this.source = trace[idx - 1];
    }

    public Token getLocation() {
        return location == null ? UNKNOWN_LOCATION : location;
    }

    public ParseErrorKind getErrorType() {
        return errorType;
    }

    public String getFullMessage() {
        StringBuilder sb = new StringBuilder();
        String lineStart = "Line " + getLocation().getLine() + ":";
        sb.append("\n");
        sb.append(lineStart);
        sb.append(getLocation().getLineContent());
        sb.append("\n");
        var offset = lineStart.length() + getLocation().getLineOffset();
        sb.append(" ".repeat(offset));
        sb.append("^ ");
        sb.append(message);
        sb.append("\n");
        sb.append(" ".repeat(offset));
        sb.append("throw from ");
        sb.append(source);
        sb.append("\n");
        sb.append(" ".repeat(offset));
        sb.append("by ");
        sb.append(owner.getName());
        return sb.toString();
    }
}
