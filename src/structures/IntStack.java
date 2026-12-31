package structures;

import java.util.Arrays;
import java.util.NoSuchElementException;

/** Our own stack of ints (array based, grows when full). */
public class IntStack {
    private int[] data = new int[16];
    private int top = 0;

    public void push(int v) {
        if (top == data.length) data = Arrays.copyOf(data, data.length * 2);
        data[top++] = v;
    }

    public int pop() {
        if (top == 0) throw new NoSuchElementException("stack is empty");
        return data[--top];
    }

    public int peek() {
        if (top == 0) throw new NoSuchElementException("stack is empty");
        return data[top - 1];
    }

    public boolean isEmpty() { return top == 0; }
    public int size() { return top; }
}
