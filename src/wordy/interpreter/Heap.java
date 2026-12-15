package wordy.interpreter;

/**
 * A fixed-size heap with manual memory management (allocate + free) for Wordy programs.
 *
 * All bookkeeping lives inside one double[], not in Java objects, so the JVM's garbage collector
 * does none of the work:
 *
 * - Cell 0 is never handed out, so address 0 can mean "null". - Every block is one header cell
 * followed by its payload cells. The header holds the payload size: positive if the block is in
 * use, negative if it is free. - Blocks sit back to back, so adding a block's size to its header
 * index finds the next header.
 *
 * An address given to a Wordy program is the index of a block's first payload cell.
 *
 * Like C, the heap does not check how a program uses it: reading freed memory, freeing twice, or
 * writing over a header all go through silently. You can write unsafe Wordy now, you welcome :)
 */
public class Heap {
    private final double[] cells;

    public Heap(int size) {
        if (size < 3)
            throw new IllegalArgumentException("Heap needs at least 3 cells");
        cells = new double[size];
        cells[1] = -(size - 2);  // one big free block: header at 1, payload fills the rest
    }

    /**
     * Reserves a block with (at least) the given number of payload cells, using first-fit.
     *
     * @return The address of the block's first payload cell, or 0 if no free block is big enough.
     */
    public double allocate(double requestedSize) {
        int n = (int) requestedSize;
        if (n != requestedSize || n < 1)
            throw new HeapException("Cannot allocate " + requestedSize + " cells");

        // ponytail: walks used blocks too, O(blocks) per allocate; thread a free list if it gets slow
        for (int h = 1; h < cells.length - 1; h += 1 + size(h)) {
            if (cells[h] > 0)
                continue;  // in use

            // Merge any free blocks right after this one into it
            for (int next = h + 1 + size(h); next < cells.length - 1 && cells[next] <= 0; next = h + 1 + size(h))
                cells[h] -= 1 + size(next);

            int size = size(h);
            if (size >= n) {  // first fit: take the first free block that is big enough
                if (size - n >= 2) {  // room left over for another header + 1 cell: split
                    cells[h + 1 + n] = -(size - n - 1);
                    size = n;
                }
                cells[h] = size;  // positive size marks the block as in use
                return h + 1;
            }
        }
        return 0;
    }

    /**
     * Marks a block as free. Neighboring free blocks are merged the next time allocate walks by.
     */
    public void free(double address) {
        int h = index(address) - 1;
        cells[h] = -size(h);
    }

    public double read(double address) {
        return cells[index(address)];
    }

    public void write(double address, double value) {
        cells[index(address)] = value;
    }

    private int size(int header) {
        return (int) Math.abs(cells[header]);
    }

    /** Converts a Wordy value to a cell index, rejecting anything outside the heap ("segfault"). */
    private int index(double address) {
        int i = (int) address;
        if (i != address || i < 1 || i >= cells.length)
            throw new HeapException("Invalid address " + address + (address == 0 ? " (null pointer)" : ""));
        return i;
    }
}
