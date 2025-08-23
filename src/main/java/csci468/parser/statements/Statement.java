package csci468.parser.statements;

import csci468.eval.CatscriptRuntime;
import csci468.parser.ParseElement;

public abstract class Statement extends ParseElement {

    public void execute(CatscriptRuntime runtime) {
        throw new UnsupportedOperationException("execute needs to be implemented for " + this.getClass().getName());
    }

}
