package csci468.parser;

import csci468.bytecode.ByteCodeGenerator;
import csci468.parser.statements.CatScriptProgram;
import csci468.parser.statements.FunctionDefinitionStatement;
import csci468.tokenizer.Token;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

public abstract class ParseElement {

    protected ParseElement parent;
    private Token start;
    private Token end;
    private List<ParseElement> children;
    private List<ParseError> errors;

    public ParseElement() {
        this.errors = new LinkedList<>();
        this.children = new LinkedList<>();
    }

    public void setStart(Token start) {
        this.start = start;
    }

    public void setEnd(Token end) {
        this.end = end;
    }

    public void setToken(Token token) {
        setStart(token);
        setEnd(token);
    }

    public ParseElement getParent() {
        return parent;
    }

    public Token getStart() {
        return start;
    }

    public Token getEnd() {
        return end;
    }

    public List<ParseError> getErrors() {
        return errors;
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public void addError(ParseErrorKind errorType, Object... args) {
        addError(errorType, getStart(), args);
    }

    public void addError(ParseErrorKind errorMessage, Token token, Object... args) {
        errors.add(new ParseError(token, getClass(), errorMessage, args));
    }

    protected <T extends ParseElement> T addChild(T element) {
        if(element.parent != null) {
            throw new IllegalArgumentException("Element already has a parent! " + element);
        }
        element.parent = this;
        children.add(element);
        return element;
    }

    public List<ParseElement> getChildren() {
        return children;
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName();
    }

    public boolean hasError(ParseErrorKind errorMessage) {
        return errors.stream().anyMatch(parseError -> Objects.equals(parseError.getErrorType(), errorMessage));
    }


    public void verify() {
        SymbolTable symbolTable = new SymbolTable();
        validate(symbolTable);

        final LinkedList<ParseError> collector = new LinkedList<>();
        collectErrors(collector, this);
        if (collector.size() > 0) {
            throw new ParseErrorException(collector);
        }
    }

    public abstract void validate(SymbolTable symbolTable);

    private void collectErrors(LinkedList<ParseError> collector, ParseElement parseElement){
        collector.addAll(parseElement.getErrors());
        for (ParseElement child : parseElement.getChildren()) {
            collectErrors(collector, child);
        }
    }

    public void transpile(StringBuilder javascript) {
        throw new UnsupportedOperationException("transpile needs to be implemented for " + this.getClass().getName());
    }

    public void compile(ByteCodeGenerator code) {
        throw new UnsupportedOperationException("compile needs to be implemented for " + this.getClass().getName());
    }

}
