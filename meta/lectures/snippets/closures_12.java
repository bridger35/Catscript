private Callable<Integer> createAdderWithLambda() {
    final int[] count = {0};
    return () -> return count[0]++;
}