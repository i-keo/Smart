package datastructures;

public class QueueArray<T> {
    private Object[] data;
    private int front;
    private int rear;
    private int count;
    private int capacity;

    public QueueArray(int capacity) {
        this.capacity = capacity;
        this.data = new Object[capacity];
        this.front = 0;
        this.rear = 0;
        this.count = 0;
    }

    public boolean isEmpty() {
        return count == 0;
    }

    public boolean isFull() {
        return count == capacity;
    }

    public int size() {
        return count;
    }

    // O(1) — circular array
    public boolean enqueue(T item) {
        if (isFull()) {
            System.out.println("Queue Overflow: queue is full.");
            return false;
        }
        data[rear] = item;
        rear = (rear + 1) % capacity;
        count++;
        return true;
    }

    // O(1)
    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) {
            System.out.println("Queue Underflow: queue is empty.");
            return null;
        }
        T value = (T) data[front];
        front = (front + 1) % capacity;
        count--;
        return value;
    }

    // O(1)
    @SuppressWarnings("unchecked")
    public T front() {
        if (isEmpty()) return null;
        return (T) data[front];
    }

    public void print() {
        if (isEmpty()) {
            System.out.println("Queue is empty.");
            return;
        }
        int idx = front;
        for (int i = 0; i < count; i++) {
            System.out.print(data[idx] + "\t");
            idx = (idx + 1) % capacity;
        }
        System.out.println();
    }

    public void visualize() {
        if (isEmpty()) {
            System.out.println("Queue is empty.");
            return;
        }
        System.out.print("FRONT -> ");
        int idx = front;
        for (int i = 0; i < count; i++) {
            System.out.print("[" + data[idx] + "] -> ");
            idx = (idx + 1) % capacity;
        }
        System.out.println("<- REAR");
    }
}