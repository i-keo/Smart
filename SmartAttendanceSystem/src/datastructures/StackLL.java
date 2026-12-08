package datastructures;

public class StackLL<T> {
    private Node<T> top;
    private int size;

    public StackLL() {
        top = null;
        size = 0;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int size() {
        return size;
    }

    // O(1) — insert at head = push
    public void push(T item) {
        Node<T> newNode = new Node<>(item);
        newNode.next = top;
        top = newNode;
        size++;
    }

    // O(1) — remove from head = pop
    public T pop() {
        if (isEmpty()) {
            System.out.println("Stack Underflow: stack is empty.");
            return null;
        }
        T value = top.data;
        top = top.next;
        size--;
        return value;
    }

    // O(1)
    public T peek() {
        if (isEmpty()) {
            System.out.println("Stack is empty.");
            return null;
        }
        return top.data;
    }

    public void visualize() {
        if (isEmpty()) {
            System.out.println("Stack is empty.");
            return;
        }
        System.out.println("TOP");
        Node<T> p = top;
        while (p != null) {
            System.out.println(" | " + p.data + " |");
            p = p.next;
        }
        System.out.println("-----");
    }
}