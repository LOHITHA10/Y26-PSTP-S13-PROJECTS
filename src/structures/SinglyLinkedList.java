package structures;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/** Our own singly linked list (used for the reading history of a station). */
public class SinglyLinkedList<T> {

    private static class Node<T> {
        T value;
        Node<T> next;
        Node(T value) { this.value = value; }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void addFirst(T v) {
        Node<T> n = new Node<>(v);
        n.next = head;
        head = n;
        if (tail == null) tail = n;
        size++;
    }

    public void addLast(T v) {
        Node<T> n = new Node<>(v);
        if (tail == null) head = tail = n;
        else { tail.next = n; tail = n; }
        size++;
    }

    public T removeFirst() {
        if (head == null) throw new NoSuchElementException("list is empty");
        T v = head.value;
        head = head.next;
        if (head == null) tail = null;
        size--;
        return v;
    }

    public T peekFirst() {
        if (head == null) throw new NoSuchElementException("list is empty");
        return head.value;
    }

    public T get(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException("index " + index);
        Node<T> cur = head;
        for (int i = 0; i < index; i++) cur = cur.next;
        return cur.value;
    }

    /** Reverses the list in place in O(n). */
    public void reverse() {
        Node<T> prev = null, cur = head;
        tail = head;
        while (cur != null) {
            Node<T> next = cur.next;
            cur.next = prev;
            prev = cur;
            cur = next;
        }
        head = prev;
    }

    public List<T> toList() {
        List<T> out = new ArrayList<>();
        for (Node<T> cur = head; cur != null; cur = cur.next) out.add(cur.value);
        return out;
    }

    /** The last k elements, oldest first. */
    public List<T> lastN(int k) {
        List<T> all = toList();
        return all.subList(Math.max(0, all.size() - k), all.size());
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }
}
