package csci468.bytecode;

import java.util.List;

public record BytecodeFunction(
        String name,
        List<Class<?>> parameterTypes,
        Class<?> returnType,
        boolean isStatic
) { }
