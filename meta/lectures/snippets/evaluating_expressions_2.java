public abstract class Expression extends ParseElement {

    public Object evaluate(CatscriptRuntime runtime) {
        throw new UnsupportedOperationException(
                "evaluate needs to be implemented for "
                        + this.getClass().getName());
    }