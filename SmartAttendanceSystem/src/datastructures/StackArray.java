package datastructures;

public class StackArray<T> {
    private Object[] data;
    private int top;
    private int capacity;

    public StackArray(int capacity) {
        this.capacity = capacity;
        this.data = new Object[capacity];
        this.top = -1;
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public boolean isFull() {
        return top == capacity - 1;
    }

    public int size() {
        return top + 1;
    }

    // O(1)
    public void push(T item) {
        if (isFull()) {
            System.out.println("Stack Overflow: cannot push " + item);
            return;
        }
        data[++top] = item;
    }

    // O(1)
    @SuppressWarnings("unchecked")
    public T pop() {
        if (isEmpty()) {
            System.out.println("Stack Underflow: stack is empty.");
            return null;
        }
        return (T) data[top--];
    }

    // O(1)
    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) {
            System.out.println("Stack is empty.");
            return null;
        }
        return (T) data[top];
    }

    public void visualize() {
        if (isEmpty()) {
            System.out.println("Stack is empty.");
            return;
        }
        System.out.println("TOP");
        for (int i = top; i >= 0; i--) {
            System.out.println(" | " + data[i] + " |");
        }
        System.out.println("-----");
    }
}