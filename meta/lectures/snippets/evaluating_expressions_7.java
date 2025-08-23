public Object evaluate(CatscriptRuntime runtime) {
    //TODO: Handle String Case
    Integer lhsValue = (Integer) leftHandSide.evaluate(runtime);
    Integer rhsValue = (Integer) rightHandSide.evaluate(runtime);
    if (isAdd()) {
        return lhsValue + rhsValue;
    } else {
        return lhsValue - rhsValue;
    }
}