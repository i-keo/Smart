package datastructures;

public class QueueLL <T>{
    private Node<T> front;
    private Node<T> rear;
    private int size;

    public QueueLL() {
        front = null;
        rear = null;
        size = 0;
    }

    public boolean isEmpty() {
        return front == null && rear == null;
    }

    public int size() {
        return size;
    }

    // O(1) — insert at rear
    public boolean enqueue(T item) {
        Node<T> newNode = new Node<>(item);
        if (isEmpty()) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
        return true;
    }

    // O(1) — remove from front
    public T dequeue() {
        if (isEmpty()) {
            System.out.println("Queue Underflow: queue is empty.");
            return null;
        }
        T value = front.data;
        if (front == rear) {
            front = null;
            rear = null;
        } else {
            front = front.next;
        }
        size--;
        return value;
    }

    // O(1)
    public T front() {
        if (isEmpty()) return null;
        return front.data;
    }

    public void print() {
        Node<T> p = front;
        while (p != null) {
            System.out.print(p.data + "\t");
            p = p.next;
        }
        System.out.println();
    }

    public void visualize() {
        if (isEmpty()) {
            System.out.println("Queue is empty.");
            return;
        }
        System.out.print("FRONT -> ");
        Node<T> p = front;
        while (p != null) {
            System.out.print("[" + p.data + "] -> ");
            p = p.next;
        }
        System.out.println("<- REAR");
    }
}
