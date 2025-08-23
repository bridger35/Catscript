public Object invoke(CatscriptRuntime runtime, List<Object> args) {
    runtime.pushScope();
    int parameterCount = getParameterCount();
    for (int i = 0; i < parameterCount; i++) {
        runtime.setValue(getParameterName(i), args.get(i));
    }
    Object returnVal = null;
    try {
        for (Statement statement : body) {
            statement.execute(runtime);
        }
    } catch (ReturnException re) {
        returnVal = re.getValue();
    } finally {
        runtime.popScope();
    }
    return returnVal;
}