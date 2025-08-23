private void checkNumberOperand(Token operator, Object operand) {
    if (operand instanceof  Double) return;
    throw new RuntimeError(Operator, "Operand must be a number.");
}