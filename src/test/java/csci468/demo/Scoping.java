package csci468.demo;

public class Scoping {

    public static int foo;
    public int bar;
    public static ThreadLocal<Integer> THREAD_LOCAL = new ThreadLocal<>();

    public void foo() {
        int foo = 10;
        int bar = 10;
        Scoping.foo = foo;
        this.bar = bar;
    }

    public static void main(String[] args) {
        for (int i = 0; i < 5; i++) {
            Thread thread = new Thread(() -> {
                THREAD_LOCAL.set(0);
                while(true) {
                    try {
                        Thread.sleep((int) (5000 * Math.random()));
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    Integer currentVal = THREAD_LOCAL.get();
                    System.out.println("Value in Thread" + Thread.currentThread().getName() + ": " + currentVal);
                    THREAD_LOCAL.set(currentVal + 1);
                }
            }, "Thread " + i);
            thread.start();
        }
    }


}
