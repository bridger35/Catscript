//==============================================================
// Implementation
//==============================================================

@Override
public Object evaluate(CatscriptRuntime runtime) {
    return value;
}

@Override
public void transpile(StringBuilder javascript) {
    javascript.append(value);
}

@Override
public void compile(ByteCodeGenerator code) {
    super.compile(code);
}
}