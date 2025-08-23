package csci468.bytecode;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.IOException;
import java.io.Writer;
import java.util.*;

public class BytecodeBuilder {
    final ByteCodeGenerator generator;
    final BytecodeFunction function;

    final BasicBlock entry;
    final LinkedHashSet<BasicBlock> blocks = new LinkedHashSet<>();
    final HashMap<Label, BasicBlock> labeledBlocks = new HashMap<>();
    final HashMap<String, Integer> vars = new HashMap<>();
    final ArrayList<BCType> varTypes = new ArrayList<>();

    BasicBlock incoming;

    BytecodeBuilder(ByteCodeGenerator generator, BytecodeFunction func) {
        this.generator = generator;
        this.function = func;
        var entry = new BasicBlock();
        this.entry = entry;
        blocks.add(entry);
        incoming = entry;

        if (!func.isStatic()) varTypes.add(generator.getProgramType());
        varTypes.addAll(BCType.of(func.parameterTypes()));
    }

    ArrayDeque<BCType> checkInstruction(BasicBlock block, Instruction instruction) {
        var consumes = instruction.consumes(block.tailStack, varTypes);

        if (consumes.size() > block.tailStack.size()) {
            var msg = new StringBuilder().append("instruction expected ").append(consumes.size()).append(" values on the stack:");
            for (int i = 0; i < consumes.size(); i++) {
                var ty = consumes.get(i);
                if (i > 0) msg.append(", ");
                msg.append(ty.getSimpleName());
            }
            msg.append("\n  at: ").append(instruction.source());
            throw new IllegalArgumentException(msg.toString());
        }

        var stack = new ArrayDeque<>(block.tailStack);
        for (BCType expected : consumes) {
            var ty = stack.removeLast();
            if (!expected.isAssignableFrom(ty)) {
                throw new IllegalArgumentException(ty.getSimpleName() + " is not assignable to " + expected.getSimpleName() + "\n  at: " + instruction.source());
            }
        }
        return stack;
    }

    boolean isTerminated() {
        return incoming == null || incoming.terminated;
    }

    void pump(Instruction instruction) {
        if (incoming == null || incoming.terminated) {
            throw new IllegalStateException("current block has jumped or returned, please select a new block by calling `switchTo(Label)` or closing the current function." + " If you're trying to add a return/jump after compiling something, try checking `code.isTerminated()` first" + "\n at: " + generator.getSource());
        }

        var newStack = checkInstruction(incoming, instruction);
        incoming.instructions.add(instruction);

        if (instruction instanceof Instruction.Return) {
            incoming.terminated = true;
            incoming = null;
            return;
        }

        if (instruction instanceof Instruction.Branch br) {
            var block = labeledBlocks.get(br.target());
            if (block == null) {
                assert incoming.label != br.target();
                block = new BasicBlock(br.target());
                block.entryStack.addAll(newStack);
                block.tailStack.addAll(newStack);
                blocks.add(block);
                labeledBlocks.put(br.target(), block);
            } else {
                checkStacks(block.entryStack, newStack, instruction.source());
            }

            incoming.tailStack = newStack;
            if (br.opcode() == Opcodes.GOTO) {
                incoming.terminated = true;
                incoming = null;
                return;
            }
        }

        var produces = instruction.produces(incoming.tailStack, varTypes);
        newStack.addAll(produces);
        incoming.tailStack = newStack;
    }

    static void checkStacks(ArrayDeque<BCType> expected, ArrayDeque<BCType> incoming, StackTraceElement source) {
        if (expected.size() != incoming.size()) {
            var msg = new StringBuilder();
            msg.append("incompatible stacks!\n");
            msg.append("expected the following stack:\n");
            int i = 0;
            for (BCType bcType : expected) {
                msg.append("  ").append(i++).append(" ").append(bcType.getSimpleName()).append('\n');
            }
            msg.append('\n');
            msg.append("instead found:\n");
            i = 0;
            for (var type : incoming) {
                msg.append("  ").append(i++).append(" ").append(type.getSimpleName()).append('\n');
            }
            msg.append("at: ").append(source);
            throw new IllegalArgumentException(msg.toString());
        }

        var iter = incoming.iterator();
        for (var ty : expected) {
            var ty2 = iter.next();
            if (!ty.isAssignableFrom(ty2)) {
                var msg = new StringBuilder();
                msg.append("incompatible stacks!\n");
                msg.append("  ").append("incompatible types: ").append(ty2.getSimpleName()).append(" is not assignable to ").append(ty.getSimpleName());
                msg.append("expected the following stack:\n");
                int j = 0;
                for (BCType bcType : expected) {
                    msg.append("  ").append(j++).append(" ").append(bcType.getSimpleName()).append('\n');
                }
                msg.append('\n');
                msg.append("instead found:\n");
                j = 0;
                for (var type : incoming) {
                    msg.append("  ").append(j++).append(" ").append(type.getSimpleName()).append('\n');
                }
                msg.append("at: ").append(source);
                throw new IllegalArgumentException("type " + ty.getSimpleName() + " is not assignable from " + ty2.getSimpleName() + "\n  at: " + source);
            }
        }
    }

    void setLabel(Label label, StackTraceElement source) {
        var block = labeledBlocks.get(label);
        if (block != null) {
            if (!block.instructions.isEmpty()) {
                throw new IllegalArgumentException("this block associated with this label has already been built!\n  at: " + block.label.name + ":" + block.label.source);
            }

            if (incoming != null && !incoming.terminated) {
                checkStacks(incoming.tailStack, block.entryStack, source);
                incoming.terminated = true;
                incoming.instructions.add(new JumpImplicit(block));
            }
        } else {
            block = new BasicBlock(label);
            if (incoming != null && !incoming.terminated) {
                block.entryStack.addAll(incoming.tailStack);
                block.tailStack.addAll(incoming.tailStack);
                incoming.terminated = true;
                incoming.instructions.add(new JumpImplicit(block));
            }

            blocks.add(block);
            labeledBlocks.put(label, block);
        }
        block.instructions.add(new SetLabel(label));
        incoming = block;
    }

    public void finish() {
        if (incoming != null && !incoming.terminated) {
            throw new IllegalStateException("current block is not terminated, please add a return or jump!");
        }

        for (var block : blocks) {
            if (block.instructions.isEmpty()) {
                throw new IllegalArgumentException("block was never built for label " + block.label);
            }

            if (!block.terminated) {
                throw new IllegalArgumentException("some block was never terminated! (unreachable?)");
            }

            var insr = block.instructions.getLast();
            if (insr instanceof Instruction.Return || insr instanceof JumpImplicit || (insr instanceof Instruction.Branch br && br.opcode() == Opcodes.GOTO)) {
                continue;
            }
            throw new IllegalStateException("block never terminated (double checking!)");
        }
    }

    public int createVar(String name, Class<?> type) {
        if (vars.containsKey(name)) {
            throw new IllegalArgumentException("there is already a local variable named " + name);
        }
        int slot = varTypes.size();
        vars.put(name, slot);
        varTypes.add(BCType.of(type));
        return slot;
    }

    public void setArgName(int argno, String name) {
        if (vars.containsKey(name)) throw new IllegalArgumentException("there is already a variable named " + name);
        if (argno < 0 || argno >= function.parameterTypes().size())
            throw new IllegalArgumentException("invalid argument number " + argno);
        int slot = (function.isStatic() ? 0 : 1) + argno;
        vars.put(name, slot);
    }

    public Integer getSlot(String name) {
        return vars.get(name);
    }

    public void printSlots() {
        var sb = new StringBuilder();
        sb.append("  slots:\n");
        for (int i = 0; i < varTypes.size(); i++) {
            var ty = varTypes.get(i);
            sb.append("    ");
            sb.append(i);
            sb.append(" ");
            int j = 0;
            for (var entry : vars.entrySet()) {
                if (entry.getValue() == i) {
                    if (j > 0) sb.append(", ");
                    sb.append(entry.getValue());
                    j += 1;
                }
            }

            sb.append(j > 0 ? " : " : ": ");
            sb.append(ty.getQualifiedName());
            sb.append('\n');
        }
        System.out.println(sb);
    }

    public void printCurrentStack() {
        if (incoming == null) {
            System.out.println("the current block is null, no stack!");
        } else {
            System.out.println("current stack: (top to bottom)");
            int i = 0;
            for (BCType clazz : incoming.tailStack) {
                System.out.println(" " + i + ": " + clazz.getSimpleName());
                i++;
            }
            if (i == 0) {
                System.out.println("  (empty)");
            }
            System.out.println();
        }
    }

    public void compile(ClassWriter writer, MethodVisitor methodWriter) {
        for (var block : blocks) {
            for (var instruction : block.instructions) {
                instruction.compile(writer, methodWriter);
            }
        }
    }

    record JumpImplicit(BasicBlock link) implements Instruction {
        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of();
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of();
        }

        @Override
        public StackTraceElement source() {
            return null;
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
        }

        @Override
        public void display(Writer w) throws IOException {
            w.write("(jump-implicit) ");
            w.write(link.label.name);
            w.write(" : ");
            w.write(link.label.source.toString());
        }
    }

    record SetLabel(Label label) implements Instruction {
        @Override
        public List<BCType> consumes(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of();
        }

        @Override
        public List<BCType> produces(ArrayDeque<BCType> stack, ArrayList<BCType> slots) {
            return List.of();
        }

        @Override
        public StackTraceElement source() {
            return null;
        }

        @Override
        public void compile(ClassWriter cw, MethodVisitor mw) {
            mw.visitLabel(label.inner);
        }

        @Override
        public void display(Writer w) {
        }
    }
}