package structures;

import java.util.NoSuchElementException;

/** Fixed-size circular queue of ints, e.g. a buffer holding the last N readings. */
public class CircularQueue {
    private final int[] data;
    private int head = 0;
    private int size = 0;

    public CircularQueue(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be positive");
        data = new int[capacity];
    }

    public boolean offer(int v) {
        if (size == data.length) return false;      // full
        data[(head + size) % data.length] = v;
        size++;
        return true;
    }

    public int poll() {
        if (size == 0) throw new NoSuchElementException("queue is empty");
        int v = data[head];
        head = (head + 1) % data.length;
        size--;
        return v;
    }

    /** Adds v; if the queue is full the oldest value is dropped first. */
    public void offerOverwrite(int v) {
        if (size == data.length) poll();
        offer(v);
    }

    public int[] snapshot() {                       // values from oldest to newest
        int[] out = new int[size];
        for (int i = 0; i < size; i++) out[i] = data[(head + i) % data.length];
        return out;
    }

    public boolean isEmpty() { return size == 0; }
    public boolean isFull() { return size == data.length; }
    public int size() { return size; }
}
