code.addMethodInstruction(Opcodes.INVOKESTATIC,
        internalNameFor(String.class),
        valueOf, "(Ljava/lang/Object;)Ljava/lang/String;");

code.addMethodInstruction(Opcodes.INVOKEVIRTUAL,
        internalNameFor(String.class),
        "concat", "(Ljava/lang/String;)Ljava/lang/String;");
