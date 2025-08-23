    public void verify() {
        SymbolTable symbolTable = new SymbolTable();
        validate(symbolTable);

        final LinkedList<ParseError> collector = new LinkedList<>();
        collectErrors(collector, this);
        if (collector.size() > 0) {
            throw new ParseErrorException(collector);
        }
    }
