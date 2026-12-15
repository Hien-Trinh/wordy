package wordy.interpreter;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static wordy.parser.WordyParser.parseProgram;

/**
 * Tests the heap directly, then runs the demo programs in res/heap.
 */
public class HeapTest {
    @Test
    void allocatorSplitsReusesAndMerges() {
        var heap = new Heap(12);  // null cell + header + 10 free cells
        double a = heap.allocate(3), b = heap.allocate(2);
        assertEquals(2, a);
        assertEquals(6, b);
        heap.free(a);
        assertEquals(0, heap.allocate(4));  // 6 cells free, but in two holes of 3
        assertEquals(2, heap.allocate(1));  // first fit: the hole at the front, split
        heap.free(2);
        heap.free(b);
        assertEquals(2, heap.allocate(10));  // everything merged back into one block
    }

    @Test
    void normalUse() {
        var context = run("normal", 32);
        assertEquals(30, context.get("total"));
        assertEquals(2, context.heap().allocate(30));  // the whole heap is free again
    }

    @Test
    void leakExhaustsHeap() {
        var context = run("leak", 32);
        assertEquals(6, context.get("count"));  // 6 blocks of (1 header + 4 cells), then allocate returns 0
        assertEquals(0, context.get("p"));
    }

    @Test
    void useAfterFree() {
        var context = run("use_after_free", 32);
        assertEquals(42, context.get("before"));  // the freed cell still holds the old value
        assertEquals(context.get("p"), context.get("q"));  // the freed block was handed out again
        assertEquals(99, context.get("after"));  // so p now reads q's data
    }

    @Test
    void fragmentation() {
        // 17 cells = null cell + exactly four blocks of (1 header + 3 cells)
        var context = run("fragmentation", 17);
        assertEquals(0, context.get("big"));  // 6 cells are free, but in two separate holes of 3
        assertEquals(2, context.get("merged"));  // freeing b let a + b + c merge into one hole of 11
    }

    @Test
    void wildAddressesFail() {
        var heap = new Heap(8);
        assertThrows(HeapException.class, () -> heap.read(0));
        assertThrows(HeapException.class, () -> heap.write(8, 1));
        assertThrows(HeapException.class, () -> heap.read(2.5));
        assertThrows(HeapException.class, () -> heap.allocate(0));
    }

    private EvaluationContext run(String demo, int heapSize) {
        var context = new EvaluationContext(new Heap(heapSize));
        try {
            parseProgram(Files.readString(Path.of("res/heap/" + demo + ".wordy"))).run(context);
        } catch(IOException e) {
            throw new RuntimeException(e);
        }
        return context;
    }
}
