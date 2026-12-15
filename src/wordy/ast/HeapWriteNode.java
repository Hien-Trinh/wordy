package wordy.ast;

import java.io.PrintWriter;
import java.util.Map;

import wordy.interpreter.EvaluationContext;

import static wordy.ast.Utils.orderedMap;

/**
 * A heap write (“Set value at <address> to <value>”): stores a value in one heap cell.
 *
 * Interpreter only: the Wordy-to-Java compiler does not support the heap.
 */
public final class HeapWriteNode extends StatementNode {
    private final ExpressionNode address;
    private final ExpressionNode value;

    public HeapWriteNode(ExpressionNode address, ExpressionNode value) {
        this.address = address;
        this.value = value;
    }

    @Override
    public Map<String, ASTNode> getChildren() {
        return orderedMap("address", address, "value", value);
    }

    @Override
    protected void doRun(EvaluationContext context) {
        context.heap().write(address.evaluate(context), value.evaluate(context));
    }

    @Override
    public void compile(PrintWriter out) {
        throw new UnsupportedOperationException("The heap is only supported by the interpreter");
    }

    @Override
    public boolean equals(Object o) {
        return this == o
            || o != null && getClass() == o.getClass() && getChildren().equals(((ASTNode) o).getChildren());
    }

    @Override
    public int hashCode() {
        return getChildren().hashCode();
    }

    @Override
    public String toString() {
        return "HeapWriteNode" + getChildren();
    }
}
