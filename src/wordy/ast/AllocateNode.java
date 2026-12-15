package wordy.ast;

import java.io.PrintWriter;
import java.util.Map;

import wordy.interpreter.EvaluationContext;

/**
 * An allocation (“allocate <size>”): reserves a heap block and evaluates to its address.
 *
 * Interpreter only: the Wordy-to-Java compiler does not support the heap.
 */
public final class AllocateNode extends ExpressionNode {
    private final ExpressionNode size;

    public AllocateNode(ExpressionNode size) {
        this.size = size;
    }

    @Override
    public Map<String, ASTNode> getChildren() {
        return Map.of("size", size);
    }

    @Override
    protected double doEvaluate(EvaluationContext context) {
        return context.heap().allocate(size.evaluate(context));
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
        return "AllocateNode" + getChildren();
    }
}
