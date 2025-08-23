package csci468.bytecode;

import java.util.Objects;

public class Label {
    public final String name;
    public final StackTraceElement source;
    final org.objectweb.asm.Label inner = new org.objectweb.asm.Label();

    Label(String name, StackTraceElement source) {
        Objects.requireNonNull(name);
        if (name.isBlank()) throw new IllegalArgumentException("name was blank!\n  at: " + source);
        this.name = name;
        this.source = source;
    }
}
