package csci468.bytecode;

import csci468.parser.CatscriptType;
import csci468.parser.statements.CatScriptProgram;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

public class ByteCodeGenerator {
    static int classNum = 0;
    static final DynamicClassLoader LOADER = new DynamicClassLoader();

    public final String className;
    private final BCType.ProgramType programType;
    private final HashMap<String, BytecodeFunction> methods = new HashMap<>();
    private final HashMap<BytecodeFunction, BytecodeBuilder> builders = new HashMap<>();
    private ArrayDeque<BytecodeBuilder> buildStack = new ArrayDeque<>();
    private final HashMap<String, Class<?>> fields = new HashMap<>();

    public ByteCodeGenerator() {
        className = "edu.montana.csci468.bytecode.CatScriptProgram" + classNum++;
        programType = new BCType.ProgramType(className);
    }

    public static String qnameFor(Class<?> clazz) {
        final var name = clazz.getName();
        return name.replace(".", "/");
    }

    public static String descriptorFor(Class<?> clazz) {
        if (clazz == int.class) {
            return "I";
        } else if (clazz == boolean.class) {
            return "Z";
        } else if (clazz == void.class) {
            return "V";
        } else {
            return "L" + qnameFor(clazz) + ";";
        }
    }

    public static String descriptorFor(List<Class<?>> params, Class<?> retType) {
        StringBuilder out = new StringBuilder();
        out.append('(');
        for (var param : params) {
            out.append(descriptorFor(param));
        }
        out.append(')');
        out.append(descriptorFor(retType));

        return out.toString();
    }

    public void startFunction(String name, List<Class<?>> parameters, Class<?> returnType) throws IllegalArgumentException {
        if (methods.containsKey(name)) {
            throw new IllegalArgumentException("there is already a function with the name " + name + " on this class!");
        }

        var func = new BytecodeFunction(name, parameters, returnType, false);
        var builder = new BytecodeBuilder(this, func);
        builders.put(func, builder);
        methods.put(name, func);
        buildStack.add(builder);
    }

    public void endFunction() {
        var builder = buildStack.getLast();
        builder.finish();
        buildStack.removeLast();
    }

    public byte[] compile() {
        if (!buildStack.isEmpty()) {
            throw new IllegalStateException("current function has not been finished, cannot compile until it is!");
        }

        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);
        writer.visit(Opcodes.V21, Opcodes.ACC_PUBLIC, className.replace(".", "/"), null, qnameFor(CatScriptProgram.class), null);

        for (var entry : fields.entrySet()) {
            var name = entry.getKey();
            var ty = entry.getValue();
            var descriptor = descriptorFor(ty);

            var fv = writer.visitField(Opcodes.ACC_PRIVATE, name, descriptor, null, null);
            fv.visitEnd();
        }

        { // a constructor for our class
            var mw = writer.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null);
            mw.visitVarInsn(Opcodes.ALOAD, 0);
            mw.visitMethodInsn(Opcodes.INVOKESPECIAL, qnameFor(CatScriptProgram.class), "<init>", "()V", false);
            mw.visitInsn(Opcodes.RETURN);
            mw.visitCode();
            mw.visitMaxs(0, 0);
            mw.visitEnd();
        }

        for (var method : methods.values()) {
            int access = Opcodes.ACC_PUBLIC;
            if (method.isStatic()) access |= Opcodes.ACC_STATIC;

            String descriptor = descriptorFor(method.parameterTypes(), method.returnType());
            var methodWriter = writer.visitMethod(access, method.name(), descriptor, null, null);
            methodWriter.visitCode();

            var builder = builders.get(method);
            builder.compile(writer, methodWriter);
            methodWriter.visitMaxs(0, 0);
            methodWriter.visitEnd();
        }

        writer.visitEnd();
        return writer.toByteArray();
    }

    public CatScriptProgram compileAndLoad() {
        var bytes = compile();
        printClassAsm(bytes);
        var clazz = LOADER.defineClass(className, bytes);
        try {
            var cons = clazz.getConstructor();
            return (CatScriptProgram) cons.newInstance();
        } catch (NoSuchMethodException | InvocationTargetException | InstantiationException |
                 IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private void printClassAsm(byte[] bytes) {
//        StringWriter sw = new StringWriter();
//        var visitor = new TraceClassVisitor(new PrintWriter(sw));
//        var cca = new CheckClassAdapter(visitor);
//        var reader = new ClassReader(bytes);
//        reader.accept(cca, 0);
//        String decompiledBC = sw.getBuffer().toString();
//        System.out.println(" JVM Bytecode ===================================\n");
//        System.out.println(decompiledBC);
//        System.out.println("\n ================================================");
    }

    public BCType.ProgramType getProgramType() {
        return programType;
    }

    // start jumble

    void check() {
        if (buildStack.isEmpty()) {
            throw new IllegalStateException("createFunction has not been called, there is no active method!");
        }
    }

    private BytecodeBuilder currentBuilder() {
        return buildStack.getLast();
    }

    public boolean isTerminated() {
        check();
        return currentBuilder().isTerminated();
    }

    public void checkStackIsEmpty() {
        Boolean buildStackIsEmpty = buildStack.isEmpty();
        if (!buildStack.isEmpty() &&
                buildStack.peek().incoming != null &&
                !buildStack.peek().incoming.tailStack.isEmpty()) {
            var value = buildStack.peek().incoming.tailStack.peek();
            throw new IllegalStateException(value.getSimpleName() + " left on stack");
        }
    }

    public void createField(String name, Class<?> type) {
        if (fields.containsKey(name)) {
            throw new IllegalArgumentException("a fields already uses the name " + name + "\n  at: " + getSource());
        }
        fields.put(name, type);
    }

    public int createSlot(String name, Class<?> type) {
        check();
        return currentBuilder().createVar(name, type);
    }

    public void setArgName(int argNo, String name) {
        check();
        currentBuilder().setArgName(argNo, name);
    }

    public boolean hasSlot(String name) {
        check();
        return currentBuilder().getSlot(name) != null;
    }

    public int getSlot(String name) {
        check();
        var slot = currentBuilder().getSlot(name);
        if (slot == null) throw new IllegalArgumentException("no such slot for " + name + "\n  at: " + getSource());
        return slot;
    }

    public int slotForArg(int argNo) {
        check();
        var currentFunc = currentBuilder().function;
        if (argNo < 0 || argNo >= currentFunc.parameterTypes().size()) {
            throw new IllegalArgumentException(currentFunc.name() + " only has " + currentFunc.parameterTypes().size() + " parameterTypes, " + argNo + " is an invalid index\n  at: " + getSource());
        }

        if (currentFunc.isStatic()) return argNo;
        return 1 + argNo; // slot 0 is the this-pointer in virtual methods
    }

    void checkSlotNo(int slot) {
        if (slot < 0) {
            throw new IllegalArgumentException("slot " + slot + " cannot be negative!\n  at: " + getSource());
        }

        var currentFunc = currentBuilder().function;
        int numSlots = currentFunc.parameterTypes().size();
        if (!currentFunc.isStatic()) {
            numSlots = 1 + numSlots; // the this-pointer
        }

        numSlots = numSlots + currentBuilder().vars.size();

        if (slot >= numSlots) {
            var msg = new StringBuilder();
            msg.append(currentFunc.name()).append(" only has ").append(numSlots).append(" slots");
            if (!currentFunc.isStatic()) msg.append(", ").append("the this-pointer");
            msg.append(", ").append(currentFunc.parameterTypes().size()).append(" parameterTypes");
            msg.append(", and ").append(currentBuilder().vars.size()).append(" locals");
            throw new IllegalArgumentException(msg.toString());
        }
    }

    StackTraceElement getSource() {
        StackTraceElement[] trace = Thread.currentThread().getStackTrace();
        int lastBCGIdx = 0, idx = 0;
        var className = getClass().getName();
        for (var t : trace) {
            if (t.getClassName().equals(className)) {
                lastBCGIdx = idx;
            }
            idx = idx + 1;
        }
        return trace[lastBCGIdx + 1];
    }

    public void iLoad(int slot) {
        check();
        checkSlotNo(slot);
        var source = getSource();
        var insr = new Instruction.Load(Opcodes.ILOAD, slot, int.class, source);
        currentBuilder().pump(insr);
    }
    public void iStore(int slot) {
        check();
        checkSlotNo(slot);
        var source = getSource();
        var insr = new Instruction.Store(Opcodes.ISTORE, slot, int.class, source);
        currentBuilder().pump(insr);
    }

    public void aLoad(int slot) {
        check();
        checkSlotNo(slot);
        var source = getSource();
        var insr = new Instruction.Load(Opcodes.ALOAD, slot, Object.class, source);
        currentBuilder().pump(insr);
    }

    public void aStore(int slot) {
        check();
        checkSlotNo(slot);
        var source = getSource();
        var insr = new Instruction.Store(Opcodes.ASTORE, slot, Object.class, source);
        currentBuilder().pump(insr);
    }

    public void iToB() {
        check();
        var source = getSource();
        var insr = new Instruction.Basic(Opcodes.I2B, List.of(int.class), List.of(boolean.class), source);
        currentBuilder().pump(insr);
    }

    public void dup() {
        check();
        var insr = new Instruction.Dup(getSource());
        currentBuilder().pump(insr);
    }

    public void pop() {
        check();
        var insr = new Instruction.Pop(getSource());
        currentBuilder().pump(insr);
    }

    public void swap() {
        check();
        var insr = new Instruction.Swap(getSource());
        currentBuilder().pump(insr);
    }

    public void newInstance(Class<?> type) {
        check();
        var insr = new Instruction.New(type, getSource());
        currentBuilder().pump(insr);
    }

    public void iAdd() {
        check();
        var source = getSource();
        var insr = new Instruction.Basic(Opcodes.IADD, List.of(int.class, int.class), List.of(int.class), source);
        currentBuilder().pump(insr);
    }

    public void iSub() {
        check();
        var source = getSource();
        var insr = new Instruction.Basic(Opcodes.ISUB, List.of(int.class, int.class), List.of(int.class), source);
        currentBuilder().pump(insr);
    }

    public void iMul() {
        check();
        var source = getSource();
        var insr = new Instruction.Basic(Opcodes.IMUL, List.of(int.class, int.class), List.of(int.class), source);
        currentBuilder().pump(insr);
    }

    public void iDiv() {
        check();
        var source = getSource();
        var insr = new Instruction.Basic(Opcodes.IDIV, List.of(int.class, int.class), List.of(int.class), source);
        currentBuilder().pump(insr);
    }

    public void iMod() {
        check();
        var source = getSource();
        var insr = new Instruction.Basic(Opcodes.IREM, List.of(int.class, int.class), List.of(int.class), source);
        currentBuilder().pump(insr);
    }

    public void iNeg() {
        check();
        var source = getSource();
        var insr = new Instruction.Basic(Opcodes.INEG, List.of(int.class), List.of(int.class), source);
        currentBuilder().pump(insr);
    }

    public void xor() {
        check();
        var source = getSource();
        var insr = new Instruction.Basic(Opcodes.IXOR, List.of(int.class, int.class), List.of(int.class), source);
        currentBuilder().pump(insr);
    }

    public void iAnd() {
        check();
        var source = getSource();
        var insr = new Instruction.Basic(Opcodes.IAND, List.of(int.class, int.class), List.of(int.class), source);
        currentBuilder().pump(insr);
    }

    public void iOr() {
        check();
        var source = getSource();
        var insr = new Instruction.Basic(Opcodes.IOR, List.of(int.class, int.class), List.of(int.class), source);
        currentBuilder().pump(insr);
    }

    public void returnVoid() {
        check();
        var source = getSource();
        var insr = new Instruction.Return(Opcodes.RETURN, null, source);
        currentBuilder().pump(insr);
    }

    public void returnObj() {
        check();
        var source = getSource();
        var insr = new Instruction.Return(Opcodes.ARETURN, Object.class, source);
        currentBuilder().pump(insr);
    }

    public void returnInt() {
        check();
        var source = getSource();
        var insr = new Instruction.Return(Opcodes.IRETURN, int.class, source);
        currentBuilder().pump(insr);
    }

    public void pushNull() {
        check();
        var insr = new Instruction.AConstNull(getSource());
        currentBuilder().pump(insr);
    }

    public void push(int value) {
        check();
        var insr = new Instruction.LDC(value, getSource());
        currentBuilder().pump(insr);
    }

    public void push(boolean value) {
        check();
        var insr = new Instruction.LDC(value, getSource());
        currentBuilder().pump(insr);
    }

    public void push(String value) {
        check();
        var insr = new Instruction.LDC(value, getSource());
        currentBuilder().pump(insr);
    }

    public void invokeVirtual(String methodName, List<Class<?>> args, Class<?> result) {
        check();
        var insr = new Instruction.InvokeVirtualUnchecked(methodName, programType, args, result, getSource());
        currentBuilder().pump(insr);
    }

    public void invokeVirtual(Class<?> owner, String methodName, List<Class<?>> args, Class<?> result) {
        check();
        var insr = new Instruction.InvokeVirtual(owner, methodName, args, result, getSource());
        currentBuilder().pump(insr);
    }

    public void invokeStatic(Class<?> owner, String methodName, List<Class<?>> args, Class<?> result) {
        check();
        var insr = new Instruction.InvokeStatic(owner, methodName, args, result, getSource());
        currentBuilder().pump(insr);
    }

    public void invokeInterface(Class<?> owner, String methodName, List<Class<?>> args, Class<?> result) {
        check();
        var insr = new Instruction.InvokeInterface(owner, methodName, args, result, getSource());
        currentBuilder().pump(insr);
    }

    public void invokeSpecial(Class<?> owner, String methodName, List<Class<?>> args, Class<?> result) {
        check();
        var insr = new Instruction.InvokeSpecial(owner, methodName, args, result, getSource());
        currentBuilder().pump(insr);
    }

    public void jumpIfLessThanOrEqual(Label target) {
        check();
        var insr = new Instruction.Branch(Opcodes.IF_ICMPLE, target, List.of(int.class, int.class), getSource());
        currentBuilder().pump(insr);
    }

    public void jumpIfGreaterThanOrEqual(Label target) {
        check();
        var insr = new Instruction.Branch(Opcodes.IF_ICMPGE, target, List.of(int.class, int.class), getSource());
        currentBuilder().pump(insr);
    }

    public void jumpIfLessThan(Label target) {
        check();
        var insr = new Instruction.Branch(Opcodes.IF_ICMPLT, target, List.of(int.class, int.class), getSource());
        currentBuilder().pump(insr);
    }

    public void jumpIfGreaterThan(Label target) {
        check();
        var insr = new Instruction.Branch(Opcodes.IF_ICMPGT, target, List.of(int.class, int.class), getSource());
        currentBuilder().pump(insr);
    }

    public void jumpIfEqual(Label target) {
        check();
        var insr = new Instruction.Branch(Opcodes.IF_ICMPEQ, target, List.of(int.class, int.class), getSource());
        currentBuilder().pump(insr);
    }

    public void jumpIfNotEqual(Label target) {
        check();
        var insr = new Instruction.Branch(Opcodes.IF_ICMPNE, target, List.of(int.class, int.class), getSource());
        currentBuilder().pump(insr);
    }

    public void jumpIfZero(Label target) {
        check();
        var insr = new Instruction.Branch(Opcodes.IFEQ, target, List.of(int.class), getSource());
        currentBuilder().pump(insr);
    }

    public void jumpIfNotZero(Label target) {
        check();
        var insr = new Instruction.Branch(Opcodes.IFNE, target, List.of(int.class), getSource());
        currentBuilder().pump(insr);
    }

    public void instanceOf(Class<?> type) {
        check();
        var source = getSource();
        var insr = new Instruction.InstanceOf(type, source);
        currentBuilder().pump(insr);
    }

    public void checkcast(Class<?> type) {
        check();
        var insr = new Instruction.Checkcast(type, getSource());
        currentBuilder().pump(insr);
    }

    public void jumpTo(Label target) {
        check();
        var insr = new Instruction.Branch(Opcodes.GOTO, target, List.of(), getSource());
        currentBuilder().pump(insr);
    }

    public void getField(String field) {
        check();
        var source = getSource();
        var ty = fields.get(field);
        if (ty == null) {
            throw new IllegalArgumentException("no such field " + field + "\n  at: " + source);
        }
        var insr = new Instruction.GetField(programType, field, ty, source);
        currentBuilder().pump(insr);
    }

    public void putField(String field) {
        check();
        var source = getSource();
        var ty = fields.get(field);
        if (ty == null) {
            throw new IllegalArgumentException("no such field " + field + "\n at: " + source);
        }
        var insr = new Instruction.PutField(programType, field, ty, source);
        currentBuilder().pump(insr);
    }

    public void printCurrentStack() {
        if (buildStack.isEmpty()) {
            System.out.println("the current builder is null, there is no stack");
        } else {
            currentBuilder().printCurrentStack();
        }
    }

    public void printFields() {
        var sb = new StringBuilder();
        for (var entry : fields.entrySet()) {
            var name = entry.getKey();
            var ty = entry.getValue();
            sb.append(name).append(" : ").append(ty.getSimpleName()).append("\n");
        }
        System.out.print(sb);
    }

    public void printSlots() {
        if (buildStack.isEmpty()) {
            System.out.println("the current builder is null, there are no slots");
        } else {
            currentBuilder().printSlots();
        }
    }

    public String display() {
        var w = new StringWriter();
        try {
            display(w);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return w.toString();
    }

    public void display(Writer writer) throws IOException {
        writer.write("class ");
        writer.write(className);
        writer.write(" extends ");
        writer.write(qnameFor(CatScriptProgram.class));
        writer.write('\n');
        for (var func : methods.values()) {
            writer.write('\n');
            writer.write("  fn ");
            writer.write(func.name());
            writer.write('(');
            for (int i = 0; i < func.parameterTypes().size(); i++) {
                var ty = func.parameterTypes().get(i);
                if (i > 0) writer.write(", ");
                writer.write(ty.getName());
            }
            writer.write("): ");
            writer.write(func.returnType().getName());
            writer.write('\n');

            writer.write("  slots:\n");
            final var builder = builders.get(func);
            for (int i = 0; i < builder.varTypes.size(); i++) {
                var ty = builder.varTypes.get(i);
                writer.write("    ");
                writer.write(String.valueOf(i));
                writer.write(" ");
                int j = 0;
                for (var entry : builder.vars.entrySet()) {
                    if (entry.getValue() == i) {
                        if (j > 0) writer.write(", ");
                        writer.write(entry.getValue());
                        j += 1;
                    }
                }

                writer.write(j > 0 ? " : " : ": ");
                writer.write(ty.getQualifiedName());
                writer.write('\n');
            }

            writer.write("  bytecode:\n");
            for (var block : builder.blocks) {
                if (block.label != null) {
                    writer.write("    ");
                    writer.write(block.label.name);
                    writer.write(" : from ");
                    writer.write(block.label.source.toString());
                    writer.write('\n');
                }
                for (var insr : block.instructions) {
                    if (insr instanceof BytecodeBuilder.SetLabel) continue;
                    writer.write("     ");
                    insr.display(writer);
                    writer.write('\n');
                }
            }
            writer.write("  end\n");
        }
        writer.write("end\n");
    }

    public Label createLabel(String name) {
        check();
        return new Label(name, getSource());
    }

    public void addLabel(Label label) {
        check();
        var source = getSource();
        this.currentBuilder().setLabel(label, source);
    }

    public void box(CatscriptType type) {
        if (CatscriptType.INT.equals(type)) {
            invokeStatic(Integer.class, "valueOf", List.of(int.class), Integer.class);
        } else if (CatscriptType.BOOLEAN.equals(type)) {
            invokeStatic(Boolean.class, "valueOf", List.of(boolean.class), Boolean.class);
        }
    }

    public void unbox(CatscriptType type) {
        if (CatscriptType.INT.equals(type)) {
            invokeVirtual(Integer.class, "intValue", List.of(), int.class);
        } else if (CatscriptType.BOOLEAN.equals(type)) {
            invokeVirtual(Boolean.class, "booleanValue", List.of(), boolean.class);
        } else {
            throw new IllegalArgumentException("Not a primitive type: " + type);
        }
    }
}
