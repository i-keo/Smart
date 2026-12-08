package datastructures;

public class SinglyLL<T> {
    Node<T> head;
    private int size;

    public SinglyLL() {
        head = null;
        size = 0;
    }

    public boolean isEmpty() {
        return head == null;
    }
    public Node<T> getHead() { return head; }
    public int size() {
        return size;
    }

    // O(1)
    public void insertFirst(T data) {
        Node<T> newNode = new Node<>(data);
        newNode.next = head;
        head = newNode;
        size++;
    }

    // O(n) — no tail, must traverse
    public void insertLast(T data) {
        Node<T> newNode = new Node<>(data);
        if (isEmpty()) {
            head = newNode;
            size++;
            return;
        }
        Node<T> p = head;
        while (p.next != null) {
            p = p.next;
        }
        p.next = newNode;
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

    // Visual with HEAD label
    public void visualize() {
        System.out.print("HEAD -> ");
        Node<T> p = head;
        while (p != null) {
            System.out.print("[" + p.data + "] -> ");
            p = p.next;
        }
        System.out.println("NULL");
    }
}