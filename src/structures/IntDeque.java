package structures;

import java.util.NoSuchElementException;

/** Our own double-ended queue of ints (circular array, grows when full). */
public class IntDeque {
    private int[] data = new int[16];
    private int head = 0;
    private int size = 0;

    private void grow() {
        int[] bigger = new int[data.length * 2];
        for (int i = 0; i < size; i++) bigger[i] = data[(head + i) % data.length];
        data = bigger;
        head = 0;
    }

    public void addLast(int v) {
        if (size == data.length) grow();
        data[(head + size) % data.length] = v;
        size++;
    }

    public void addFirst(int v) {
        if (size == data.length) grow();
        head = (head - 1 + data.length) % data.length;
        data[head] = v;
        size++;
    }

    public int removeFirst() {
        if (size == 0) throw new NoSuchElementException("deque is empty");
        int v = data[head];
        head = (head + 1) % data.length;
        size--;
        return v;
    }

    public int removeLast() {
        if (size == 0) throw new NoSuchElementException("deque is empty");
        int v = data[(head + size - 1) % data.length];
        size--;
        return v;
    }

    public int peekFirst() {
        if (size == 0) throw new NoSuchElementException("deque is empty");
        return data[head];
    }

    public int peekLast() {
        if (size == 0) throw new NoSuchElementException("deque is empty");
        return data[(head + size - 1) % data.length];
    }

    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }
}
