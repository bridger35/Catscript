package csci468.bytecode;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.IOException;
import java.io.Writer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import static csci468.bytecode.ByteCodeGenerator.qnameFor;

public interface Instruction extends Cloneable {
    List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots);

    List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots);

    StackTraceElement source();

    void compile(ClassWriter cw, MethodVisitor mw);

    void display(Writer w) throws IOException;

    record Load(int opcode, int slot_, Class<?> type, StackTraceElement source) implements Instruction {
        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of();
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            var slotType = slots.get(slot_);
            if (!BCType.of(type).isAssignableFrom(slotType)) {
                throw new IllegalArgumentException("cannot LOAD type '" + slotType.getSimpleName() + "' as '" + type.getSimpleName() + "'\n  at: " + source);
            }

            return List.of(slotType);
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            mw.visitVarInsn(opcode, slot_);
        }

        @Override
        public void display(Writer w) throws IOException {
            if (opcode == Opcodes.ILOAD) w.write("ILOAD");
            else if (opcode == Opcodes.ALOAD) w.write("ALOAD");
            else w.write("?LOAD");
            w.write(' ');
            w.write(String.valueOf(slot_));
        }
    }

    record Store(int opcode, int slot_, Class<?> type, StackTraceElement source) implements Instruction {
        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            if (stack.isEmpty()) {
                throw new IllegalArgumentException("STORE requires at least one value on the stack but the stack is empty\n  at: " + source());
            }

            var valType = stack.getLast();
            if (!BCType.of(type).isAssignableFrom(valType)) {
                throw new IllegalArgumentException("cannot STORE type '" + valType.getSimpleName() + "' into '" + type.getSimpleName() + "' slot\n  at: " + source);
            }

            var slotType = slots.get(slot_);
            if (!slotType.isAssignableFrom(valType)) {
                throw new IllegalArgumentException("cannot STORE type '" + valType.getSimpleName() + "' to a '" + slotType.getSimpleName() + "' slot\n  at: " + source);
            }

            return List.of(valType);
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of();
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            mw.visitVarInsn(opcode, slot_);
        }

        @Override
        public void display(Writer w) throws IOException {
            if (opcode == Opcodes.ISTORE) w.write("ISTORE");
            else if (opcode == Opcodes.ASTORE) w.write("ASTORE");
            else w.write("?STORE");
            w.write(' ');
            w.write(String.valueOf(slot_));
        }
    }

    class Basic implements Instruction {
        final int opcode;
        final List<Class<?>> consumes;
        final List<Class<?>> produces;
        final StackTraceElement source;

        public Basic(int opcode, List<Class<?>> consumes, List<Class<?>> produces, StackTraceElement source) {
            this.opcode = opcode;
            this.consumes = consumes;
            this.produces = produces;
            this.source = source;
        }

        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return BCType.of(consumes);
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return BCType.of(produces);
        }

        @Override
        public StackTraceElement source() {
            return source;
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            mw.visitInsn(opcode);
        }

        @Override
        public void display(Writer w) throws IOException {
            if (opcode == Opcodes.IADD) w.write("IADD");
            else if (opcode == Opcodes.ISUB) w.write("ISUB");
            else if (opcode == Opcodes.IMUL) w.write("IMUL");
            else if (opcode == Opcodes.IREM) w.write("IREM");
            else if (opcode == Opcodes.IDIV) w.write("IDIV");
            else if (opcode == Opcodes.INEG) w.write("INEG");
            else if (opcode == Opcodes.I2B) w.write("I2B");
            else if (opcode == Opcodes.IXOR) w.write("IXOR");
            else if (opcode == Opcodes.IAND) w.write("IAND");
            else if (opcode == Opcodes.IOR) w.write("IOR");
            else w.write("?BASIC?");
        }
    }

    record Dup(StackTraceElement source) implements Instruction {
        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            if (stack.isEmpty()) {
                throw new IllegalArgumentException("DUP requires at least one value on the stack but no value was found!\n  at: " + source());
            }
            return List.of(stack.getLast());
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            if (stack.isEmpty()) {
                throw new IllegalArgumentException("DUP requires at least one value on the stack but no value was found!\n  at: " + source());
            }
            var ty = stack.getLast();
            return List.of(ty, ty);
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            mw.visitInsn(Opcodes.DUP);
        }

        @Override
        public void display(Writer w) throws IOException {
            w.write("DUP");
        }
    }

    record Pop(StackTraceElement source) implements Instruction {
        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            if (stack.isEmpty()) {
                throw new IllegalArgumentException("POP requires at least one value on the stack but no value was found!\n  at: " + source());
            }
            return List.of(stack.getLast());
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of();
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            mw.visitInsn(Opcodes.POP);
        }

        @Override
        public void display(Writer w) throws IOException {
            w.write("POP");
        }
    }

    record Swap(StackTraceElement source) implements Instruction {
        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            if (stack.size() < 2) throw new IllegalArgumentException("SWAP expects two values on the stack!\n  at: " + source);
            var s = new ArrayDeque<>(stack);
            var fst = s.removeLast();
            var snd = s.removeLast();
            return List.of(fst, snd);
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            if (stack.size() < 2) throw new IllegalArgumentException("SWAP expects two values on the stack!\n  at: " + source);
            var s = new ArrayDeque<>(stack);
            var fst = s.removeLast();
            var snd = s.removeLast();
            return List.of(fst, snd);
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            mw.visitInsn(Opcodes.SWAP);
        }

        @Override
        public void display(Writer w) throws IOException {
            w.write("SWAP");
        }
    }

    record New(Class<?> clazz, StackTraceElement source) implements Instruction {
        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of();
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of(BCType.of(clazz));
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            mw.visitTypeInsn(Opcodes.NEW, qnameFor(clazz));
        }

        @Override
        public void display(Writer w) throws IOException {
            w.write("NEW " + clazz.getSimpleName());
        }
    }

    record Return(int opcode, Class<?> type, StackTraceElement source) implements Instruction {
        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            if (type == null) return List.of();
            return List.of(BCType.of(type));
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            throw new IllegalStateException("this instruction does not produce anything! (it returns)\n  at: " + source);
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            mw.visitInsn(opcode);
        }

        @Override
        public void display(Writer w) throws IOException {
            if (opcode == Opcodes.IRETURN) w.write("IRETURN");
            else if (opcode == Opcodes.ARETURN) w.write("ARETURN");
            else if (opcode == Opcodes.RETURN) w.write("RETURN");
            else w.write("?RETURN?");
        }
    }

    record LDC(Object value, StackTraceElement source) implements Instruction {
        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of();
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return switch (value) {
                case Integer ignored -> List.of(BCType.of(int.class));
                case Boolean ignored -> List.of(BCType.of(boolean.class));
                case String ignored -> List.of(BCType.of(String.class));
                default -> throw new IllegalStateException("don't know how to LDC " + value.getClass().getSimpleName() + "\n  at: " + source);
            };
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            mw.visitLdcInsn(value);
        }

        @Override
        public void display(Writer w) throws IOException {
            w.write("LDC ");
            w.write(String.valueOf(value));
        }
    }

    record InvokeVirtualUnchecked(String name, BCType.ProgramType programType, List<Class<?>> args, Class<?> ret,
                                  StackTraceElement source) implements Instruction {

        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            var out = new ArrayList<BCType>();
            out.add(programType); // null means the current class lmao
            out.addAll(BCType.of(args));
            return out.reversed();
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            if (ret == null || ret.equals(void.class)) return List.of();
            return List.of(BCType.of(ret));
        }

        @Override
        public StackTraceElement source() {
            return source;
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            var desc = ByteCodeGenerator.descriptorFor(args, ret);
            mw.visitMethodInsn(Opcodes.INVOKEVIRTUAL, BCType.qnameFor(programType), name, desc, false);
        }

        @Override
        public void display(Writer w) throws IOException {
            w.write("INVOKEVIRTUAL ");
            w.write(programType.getSimpleName());
            w.write("#");
            w.write(name);
            w.write(" (");
            for (int i = 0; i < args.size(); i++) {
                var arg = args.get(i);
                if (i > 0) w.write(", ");
                w.write(arg.getSimpleName());
            }
            w.write("): ");
            w.write(ret.getSimpleName());
        }
    }

    record InvokeVirtual(Class<?> owner, String method, List<Class<?>> args, Class<?> result,
                         StackTraceElement source) implements Instruction {

        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            var out = new ArrayList<BCType>();
            out.add(BCType.of(owner));
            out.addAll(BCType.of(args));
            return out.reversed();
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            if (result == null || result == void.class) return List.of();
            return List.of(BCType.of(result));
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            var desc = ByteCodeGenerator.descriptorFor(args, result);
            mw.visitMethodInsn(Opcodes.INVOKEVIRTUAL, qnameFor(owner), method, desc, false);

        }

        @Override
        public void display(Writer w) throws IOException {
            w.write("INVOKEVIRTUAL ");
            w.write(owner.getSimpleName());
            w.write("#");
            w.write(method);
            w.write(" (");
            for (int i = 0; i < args.size(); i++) {
                var arg = args.get(i);
                if (i > 0) w.write(", ");
                w.write(arg.getSimpleName());
            }
            w.write("): ");
            w.write(result.getSimpleName());
        }
    }

    record InvokeStatic(Class<?> owner, String method, List<Class<?>> args, Class<?> result,
                        StackTraceElement source) implements Instruction {

        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return BCType.of(args).reversed();
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            if (result == null || result == void.class) return List.of();
            return List.of(BCType.of(result));
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            var desc = ByteCodeGenerator.descriptorFor(args, result);
            mw.visitMethodInsn(Opcodes.INVOKESTATIC, qnameFor(owner), method, desc, false);

        }

        @Override
        public void display(Writer w) throws IOException {
            w.write("INVOKESTATIC ");
            w.write(owner.getSimpleName());
            w.write("::");
            w.write(method);
            w.write(" (");
            for (int i = 0; i < args.size(); i++) {
                var arg = args.get(i);
                if (i > 0) w.write(", ");
                w.write(arg.getSimpleName());
            }
            w.write("): ");
            w.write(result.getSimpleName());
        }
    }

    record InvokeInterface(Class<?> owner, String method, List<Class<?>> args, Class<?> result,
                           StackTraceElement source) implements Instruction {

        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            var out = new ArrayList<BCType>();
            out.add(BCType.of(owner));
            out.addAll(BCType.of(args));
            return out.reversed();
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            if (result == null || result == void.class) return List.of();
            return List.of(BCType.of(result));
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            var desc = ByteCodeGenerator.descriptorFor(args, result);
            mw.visitMethodInsn(Opcodes.INVOKEINTERFACE, qnameFor(owner), method, desc, true);
        }

        @Override
        public void display(Writer w) throws IOException {
            w.write("INVOKEINTERFACE ");
            w.write(owner.getSimpleName());
            w.write("#");
            w.write(method);
            w.write(" (");
            for (int i = 0; i < args.size(); i++) {
                var arg = args.get(i);
                if (i > 0) w.write(", ");
                w.write(arg.getSimpleName());
            }
            w.write("): ");
            w.write(result.getSimpleName());
        }
    }

    record InvokeSpecial(Class<?> owner, String method, List<Class<?>> args, Class<?> result,
                         StackTraceElement source) implements Instruction {

        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            var out = new ArrayList<BCType>();
            out.add(BCType.of(owner));
            out.addAll(BCType.of(args));
            return out.reversed();
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            if (result == null || result == void.class) return List.of();
            return List.of(BCType.of(result));
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            var desc = ByteCodeGenerator.descriptorFor(args, result);
            mw.visitMethodInsn(Opcodes.INVOKESPECIAL, qnameFor(owner), method, desc, false);

        }

        @Override
        public void display(Writer w) throws IOException {
            w.write("INVOKESPECIAL ");
            w.write(owner.getSimpleName());
            w.write("#");
            w.write(method);
            w.write(" (");
            for (int i = 0; i < args.size(); i++) {
                var arg = args.get(i);
                if (i > 0) w.write(", ");
                w.write(arg.getSimpleName());
            }
            w.write("): ");
            w.write(result.getSimpleName());
        }
    }

    record Branch(int opcode, Label target, List<Class<?>> consumes, StackTraceElement source) implements Instruction {
        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return BCType.of(consumes);
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of();
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            mw.visitJumpInsn(opcode, target.inner);
        }

        @Override
        public void display(Writer w) throws IOException {
            if (opcode == Opcodes.GOTO) w.write("GOTO ");
            else if (opcode == Opcodes.IF_ICMPEQ) w.write("IF_ICMPEQ ");
            else if (opcode == Opcodes.IF_ICMPNE) w.write("IF_ICMPNE ");
            else if (opcode == Opcodes.IF_ICMPLT) w.write("IF_ICMPGE ");
            else if (opcode == Opcodes.IF_ICMPLE) w.write("IF_ICMPLE ");
            else if (opcode == Opcodes.IF_ICMPGT) w.write("IF_ICMPGT ");
            else if (opcode == Opcodes.IF_ICMPGE) w.write("IF_ICMPGE ");
            else if (opcode == Opcodes.IFEQ) w.write("IFEQ ");
            else if (opcode == Opcodes.IFNE) w.write("IFNE ");
            else if (opcode == Opcodes.IFLT) w.write("IFLT ");
            else if (opcode == Opcodes.IFLE) w.write("IFLE ");
            else if (opcode == Opcodes.IFGT) w.write("IFGT ");
            else if (opcode == Opcodes.IFGE) w.write("IFGE ");
            else w.write("?BRANCH? ");
            w.write(target.name);
            w.write(" : ");
            w.write(target.source.toString());
        }
    }

    record GetField(BCType programType, String name, Class<?> type, StackTraceElement source) implements Instruction {
        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of(programType);
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of(BCType.of(type));
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            mw.visitFieldInsn(Opcodes.GETFIELD, BCType.qnameFor(programType), name, ByteCodeGenerator.descriptorFor(type));
        }

        @Override
        public void display(Writer w) throws IOException {
            w.write("GETFIELD ");
            w.write(programType.getSimpleName());
            w.write(".");
            w.write(name);
            w.write(" : ");
            w.write(type.getSimpleName());
        }
    }

    record PutField(BCType programType, String name, Class<?> type, StackTraceElement source) implements Instruction {
        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of(BCType.of(type), programType);
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of();
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            mw.visitFieldInsn(Opcodes.PUTFIELD, BCType.qnameFor(programType), name, ByteCodeGenerator.descriptorFor(type));
        }

        @Override
        public void display(Writer w) throws IOException {
            w.write("PUTFIELD ");
            w.write(programType.getSimpleName());
            w.write(".");
            w.write(name);
            w.write(" : ");
            w.write(type.getSimpleName());
        }
    }

    record InstanceOf(Class<?> type, StackTraceElement source) implements Instruction {
        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of(BCType.of(Object.class));
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of(BCType.of(boolean.class));
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            mw.visitTypeInsn(Opcodes.INSTANCEOF, qnameFor(type));
        }

        @Override
        public void display(Writer w) throws IOException {
            w.write("INSTANCEOF ");
            w.write(type.getSimpleName());
        }
    }

    record Checkcast(Class<?> type, StackTraceElement source) implements Instruction {
        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            if (stack.isEmpty()) {
                throw new IllegalArgumentException("CHECKCAST expects a value on the stack but none was found\n  at: " + source);
            }
            return List.of(stack.peekLast());
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of(BCType.of(type));
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            mw.visitTypeInsn(Opcodes.CHECKCAST, ByteCodeGenerator.qnameFor(type));
        }

        @Override
        public void display(Writer w) throws IOException {
            w.write("CHECKCAST ");
            w.write(type.getSimpleName());
        }
    }

    record AConstNull(StackTraceElement source) implements Instruction {
        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of();
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of(BCType.NULL);
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            mw.visitInsn(Opcodes.ACONST_NULL);
        }

        @Override
        public void display(Writer w) throws IOException {
            w.write("ACONST_NULL");
        }
    }
}