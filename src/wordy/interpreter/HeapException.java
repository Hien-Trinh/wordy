package wordy.interpreter;

/**
 * A Wordy program misused the heap in a way the interpreter detected.
 */
public class HeapException extends RuntimeException {
    public HeapException(String message) {
        super(message);
    }
}
