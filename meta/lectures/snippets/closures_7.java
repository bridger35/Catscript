@Test
void closureDemo1() throws Exception {
    int count = 0;
    Callable<Integer> callable = new Callable<Integer>() {
        @Override
        public Integer call() throws Exception {
            return count++;
        }
    };
    System.out.println(callable.call());
    System.out.println(callable.call());
    System.out.println(callable.call());
}