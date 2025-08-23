private Callable<Integer> createAdder() {
    int count = 0;
    return new Callable<Integer>() {
        public Integer call() throws Exception {
            return count++;
        }
    };
}