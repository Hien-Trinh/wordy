package wordy.ast;

import java.io.PrintWriter;
import java.util.Map;

import wordy.interpreter.EvaluationContext;

/**
 * A deallocation (“Free <address>”): returns a heap block to the allocator.
 *
 * Interpreter only: the Wordy-to-Java compiler does not support the heap.
 */
public final class FreeNode extends StatementNode {
    private final ExpressionNode address;

    public FreeNode(ExpressionNode address) {
        this.address = address;
    }

    @Override
    public Map<String, ASTNode> getChildren() {
        return Map.of("address", address);
    }

    @Override
    protected void doRun(EvaluationContext context) {
        context.heap().free(address.evaluate(context));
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
        return "FreeNode" + getChildren();
    }
}
