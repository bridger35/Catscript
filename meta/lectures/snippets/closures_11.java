private Callable<Integer> createAdderWithLambda2() {
    final int[] count = {0};
    return () -> {
        return count[0]++;
    };
}