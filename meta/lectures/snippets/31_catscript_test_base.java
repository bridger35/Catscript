protected String compile(String src, String input) {
    final CatScriptParser parser = new CatScriptParser();
    final CatScriptProgram program = parser.parse(src);
    program.verify();

    ByteCodeGenerator code = new ByteCodeGenerator();
    program.compile(code);
    System.out.println(code.display());
    CatScriptProgram catScriptProgram = code.compileAndLoad();
    if (input != null) {
        catScriptProgram.setStdin(new StringReader(input));
    }
    catScriptProgram.execute();
    return catScriptProgram.getOutput();
}