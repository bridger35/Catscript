TLexer lexer = new TLexer();

String source = args[0]

System.out.println("source: " + source);

lexer.setCharStream(new ANTLRStringsStream(source));

CommonTokenStream tokens = new CommonTokenStream(lecer);

Tree tree = parseSource(tokens);

printTree(tree, 0); //depth = 0
