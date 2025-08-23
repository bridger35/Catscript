@Override
public Object evaluate(CatscriptRuntime runtime) {
    return expression.evaluate(runtime);
}

@Override
public void transpile(StringBuilder javascript) {
    javascript.append("(");
    expression.transpile(javascript);
    javascript.append(")");
}

@Override
public void compile(ByteCodeGenerator code) {
    expression.compile(code);
}