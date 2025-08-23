@Override
public void execute(CatscriptRuntime runtime) {
    if (expression != null) {
        println(expression.evaluate(runtime));
    } else {
        for (Statement statement : statements) {
            statement.execute(runtime);
        }
    }
}