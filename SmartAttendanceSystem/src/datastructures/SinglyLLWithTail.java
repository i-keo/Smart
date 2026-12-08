package datastructures;

public class SinglyLLWithTail<T> {
    Node<T> head;
    Node<T> tail;
    private int size;

    public SinglyLLWithTail() {
        head = null;
        tail = null;
        size = 0;
    }
    public Node<T> getHead() { return head; }

    public boolean isEmpty() {
        return head == null;
    }

    public int size() {
        return size;
    }

    // O(1)
    public void insertFirst(T data) {
        Node<T> newNode = new Node<>(data);
        newNode.next = head;
        head = newNode;
        if (tail == null) {
            tail = newNode;
        }
        size++;
    }

    // O(1) — tail pointer makes this instant
    public void insertLast(T data) {
        if (isEmpty()) {
            insertFirst(data);
            return;
        }
        Node<T> newNode = new Node<>(data);
        tail.next = newNode;
        tail = newNode;
        size++;
    }

    // O(n)
    public boolean delete(T data) {
        if (isEmpty()) {
            System.out.println("List is empty.");
            return false;
        }
        if (head.data.equals(data)) {
            head = head.next;
            if (head == null) tail = null;
            size--;
            return true;
        }
        Node<T> p = head;
        while (p.next != null && !p.next.data.equals(data)) {
            p = p.next;
        }
        if (p.next == null) {
            System.out.println("Element not found.");
            return false;
        }
        if (p.next == tail) {
            tail = p;
        }
        p.next = p.next.next;
        size--;
        return true;
    }

    // O(n) linear search
    public Node<T> search(T data) {
        Node<T> p = head;
        while (p != null) {
            if (p.data.equals(data)) return p;
            p = p.next;
        }
        return null;
    }

    // Sorted insert ascending — O(n)
    public void sortedInsert(T data, java.util.Comparator<T> cmp) {
        Node<T> newNode = new Node<>(data);
        if (isEmpty() || cmp.compare(data, head.data) <= 0) {
            insertFirst(data);
            return;
        }
        Node<T> p = head;
        while (p.next != null && cmp.compare(data, p.next.data) > 0) {
            p = p.next;
        }
        newNode.next = p.next;
        if (p.next == null) {
            tail = newNode;
        }
        p.next = newNode;
        size++;
    }

    // O(n)
    public void display() {
        Node<T> p = head;
        System.out.print("[");
        while (p != null) {
            System.out.print(p.data);
            if (p.next != null) System.out.print(", ");
            p = p.next;
        }
        System.out.println("]");
    }

    // Visual with HEAD and TAIL labels
    public void visualize() {
        System.out.print("HEAD -> ");
        Node<T> p = head;
        while (p != null) {
            System.out.print("[" + p.data + "] -> ");
            p = p.next;
        }
        System.out.println("NULL");
        System.out.println("TAIL -> [" + (tail != null ? tail.data : "NULL") + "]");
    }
}