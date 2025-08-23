private Callable<Integer> createAdder() {
    final int[] count = {0};
    return new Callable<Integer>() {
        @Override
        public Integer call() throws Exception {
            return count[0]++;
        }
    };
}