package structures;

/** A queue (first in, first out) built on our linked list, e.g. alerts waiting to be sent. */
public class LinkedQueue<T> {
    private final SinglyLinkedList<T> list = new SinglyLinkedList<>();

    public void enqueue(T v) { list.addLast(v); }
    public T dequeue() { return list.removeFirst(); }
    public T peek() { return list.peekFirst(); }
    public boolean isEmpty() { return list.isEmpty(); }
    public int size() { return list.size(); }
}
