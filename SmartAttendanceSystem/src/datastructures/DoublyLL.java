package datastructures;

public class DoublyLL<T> {
    DNode<T> head;
    DNode<T> current;  // pointer used during attendance session
    private int size;

    public DoublyLL() {
        head = null;
        current = null;
        size = 0;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public int size() {
        return size;
    }

    // O(1)
    public void insertFirst(T data) {
        DNode<T> newNode = new DNode<>(data);
        if (isEmpty()) {
            head = newNode;
        } else {
            newNode.next = head;
            head.prev = newNode;
            head = newNode;
        }
        size++;
    }

    // O(n) — no tail, must traverse
    public void insertLast(T data) {
        DNode<T> newNode = new DNode<>(data);
        if (isEmpty()) {
            head = newNode;
            size++;
            return;
        }
        DNode<T> p = head;
        while (p.next != null) {
            p = p.next;
        }
        p.next = newNode;
        newNode.prev = p;
        size++;
    }

    public DNode<T> getHead() { return head; }

    // O(n)
    public boolean delete(T data) {
        if (isEmpty()) {
            System.out.println("List is empty.");
            return false;
        }
        DNode<T> p = head;
        while (p != null && !p.data.equals(data)) {
            p = p.next;
        }
        if (p == null) {
            System.out.println("Element not found.");
            return false;
        }
        if (p == head) {
            head = head.next;
            if (head != null) head.prev = null;
        } else {
            p.prev.next = p.next;
            if (p.next != null) p.next.prev = p.prev;
        }
        size--;
        return true;
    }

    // O(n) linear search
    public DNode<T> search(T data) {
        DNode<T> p = head;
        while (p != null) {
            if (p.data.equals(data)) return p;
            p = p.next;
        }
        return null;
    }

    // --- Navigation methods for attendance session ---

    public void resetToHead() {
        current = head;
    }

    public DNode<T> getCurrent() {
        return current;
    }

    // Move to next student
    public DNode<T> moveNext() {
        if (current != null && current.next != null) {
            current = current.next;
        } else {
            System.out.println("Already at last student.");
        }
        return current;
    }

    // Move to previous student
    public DNode<T> movePrev() {
        if (current != null && current.prev != null) {
            current = current.prev;
        } else {
            System.out.println("Already at first student.");
        }
        return current;
    }

    // O(n) forward display
    public void display() {
        DNode<T> p = head;
        System.out.print("[");
        while (p != null) {
            System.out.print(p.data);
            if (p.next != null) System.out.print(", ");
            p = p.next;
        }
        System.out.println("]");
    }

    // O(n) backward display — no tail, must find last node first
    public void displayBackward() {
        if (isEmpty()) {
            System.out.println("[]");
            return;
        }
        DNode<T> p = head;
        while (p.next != null) {
            p = p.next;
        }
        System.out.print("[");
        while (p != null) {
            System.out.print(p.data);
            if (p.prev != null) System.out.print(", ");
            p = p.prev;
        }
        System.out.println("]");
    }

    // Visual with HEAD, CURRENT labels
    public void visualize() {
        System.out.print("HEAD -> ");
        DNode<T> p = head;
        while (p != null) {
            System.out.print("[" + p.data + "]");
            if (p == current) System.out.print("(*CURRENT*)");
            if (p.next != null) System.out.print(" <-> ");
            p = p.next;
        }
        System.out.println(" -> NULL");
    }
}