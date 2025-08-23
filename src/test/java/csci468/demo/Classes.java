package csci468.demo;

public class Classes {

    public static void main(String[] args) {
        Class strClass = String.class;
        boolean stringAssignableFromObject = String.class.isAssignableFrom(Object.class);
        boolean objectAssignableFromString = Object.class.isAssignableFrom(String.class);

        String bar = null;
        Object foo = bar;
    }
}
