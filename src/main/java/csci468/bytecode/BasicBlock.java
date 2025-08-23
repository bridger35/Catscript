package csci468.bytecode;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class BasicBlock {
    final Label label;
    final List<Instruction> instructions = new ArrayList<>();
    // the stack that this basic block expects
    final ArrayDeque<BCType> entryStack = new ArrayDeque<>();
    public boolean terminated = false;
    // the stack that this basic block produces
    ArrayDeque<BCType> tailStack = new ArrayDeque<>();

    public BasicBlock(Label label) {
        this.label = label;
    }

    public BasicBlock() {
        this(null);
    }
}
