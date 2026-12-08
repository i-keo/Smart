package analysis;

import datastructures.QueueArray;
import datastructures.QueueLL;
import datastructures.SinglyLL;
import datastructures.SinglyLLWithTail;
import datastructures.StackArray;
import datastructures.StackLL;

import java.util.function.IntToLongFunction;

public class PerformanceTester {
    private static final int[] SIZES = {100, 1000, 10000};

    // 3 warm-up runs (JVM warm-up), then the best of 5 timed runs
    private long measureNano(Runnable op) {
        for (int i = 0; i < 3; i++) op.run();
        long best = Long.MAX_VALUE;
        for (int i = 0; i < 5; i++) {
            long start = System.nanoTime();
            op.run();
            long time = System.nanoTime() - start;
            if (time < best) best = time;
        }
        return best;
    }

    // O(n) per insert -> O(n^2) total
    public long testInsertLastNoTail(int n) {
        return measureNano(() -> {
            SinglyLL<Integer> list = new SinglyLL<>();
            for (int i = 0; i < n; i++) list.insertLast(i);
        });
    }

    // O(1) per insert -> O(n) total
    public long testInsertLastWithTail(int n) {
        return measureNano(() -> {
            SinglyLLWithTail<Integer> list = new SinglyLLWithTail<>();
            for (int i = 0; i < n; i++) list.insertLast(i);
        });
    }

    public long testStackArray(int n) {
        return measureNano(() -> {
            StackArray<Integer> s = new StackArray<>(n);
            for (int i = 0; i < n; i++) s.push(i);
            for (int i = 0; i < n; i++) s.pop();
        });
    }

    public long testStackLinkedList(int n) {
        return measureNano(() -> {
            StackLL<Integer> s = new StackLL<>();
            for (int i = 0; i < n; i++) s.push(i);
            for (int i = 0; i < n; i++) s.pop();
        });
    }

    public long testQueueArray(int n) {
        return measureNano(() -> {
            QueueArray<Integer> q = new QueueArray<>(n);
            for (int i = 0; i < n; i++) q.enqueue(i);
            for (int i = 0; i < n; i++) q.dequeue();
        });
    }

    public long testQueueLinkedList(int n) {
        return measureNano(() -> {
            QueueLL<Integer> q = new QueueLL<>();
            for (int i = 0; i < n; i++) q.enqueue(i);
            for (int i = 0; i < n; i++) q.dequeue();
        });
    }

    // Worst case: the searched element is the last one. 100 searches to smooth timing noise.
    public long testLinearSearch(int n) {
        SinglyLLWithTail<Integer> list = new SinglyLLWithTail<>();
        for (int i = 0; i < n; i++) list.insertLast(i);
        return measureNano(() -> {
            for (int k = 0; k < 100; k++) list.search(n - 1);
        });
    }

    // Worst case: ascending values, every insert walks to the end
    public long testSortedInsert(int n) {
        return measureNano(() -> {
            SinglyLLWithTail<Integer> list = new SinglyLLWithTail<>();
            for (int i = 0; i < n; i++) list.sortedInsert(i, (a, b) -> Integer.compare(a, b));
        });
    }

    private void printRow(String name, IntToLongFunction test) {
        System.out.println(String.format("%-34s %12d %12d %12d",
                name, test.applyAsLong(SIZES[0]), test.applyAsLong(SIZES[1]), test.applyAsLong(SIZES[2])));
    }

    public void runAll() {
        System.out.println("=== Performance (nanoseconds, System.nanoTime) ===");
        System.out.println(String.format("%-34s %12s %12s %12s", "Operation", "n=100", "n=1,000", "n=10,000"));
        printRow("SinglyLL insertLast (no tail)", this::testInsertLastNoTail);
        printRow("SinglyLL insertLast (with tail)", this::testInsertLastWithTail);
        printRow("Stack Array push+pop", this::testStackArray);
        printRow("Stack LinkedList push+pop", this::testStackLinkedList);
        printRow("Queue Array enqueue+dequeue", this::testQueueArray);
        printRow("Queue LinkedList enqueue+dequeue", this::testQueueLinkedList);
        printRow("Linear search x100 (worst)", this::testLinearSearch);
        printRow("sortedInsert (worst)", this::testSortedInsert);
        System.out.println("Each test: 3 warm-up runs, then best of 5. Values vary slightly per run.");
    }

    public void printComplexityTable() {
        System.out.println("=== Complexity ===");
        System.out.println(String.format("%-28s %-10s %-10s %-8s", "Operation", "Best", "Worst", "Space"));
        System.out.println(String.format("%-28s %-10s %-10s %-8s", "insertLast (no tail)", "O(1)*", "O(n)", "O(1)"));
        System.out.println(String.format("%-28s %-10s %-10s %-8s", "insertLast (with tail)", "O(1)", "O(1)", "O(1)"));
        System.out.println(String.format("%-28s %-10s %-10s %-8s", "Linear search", "O(1)", "O(n)", "O(1)"));
        System.out.println(String.format("%-28s %-10s %-10s %-8s", "Stack push/pop (Array)", "O(1)", "O(1)", "O(n)"));
        System.out.println(String.format("%-28s %-10s %-10s %-8s", "Stack push/pop (LL)", "O(1)", "O(1)", "O(n)"));
        System.out.println(String.format("%-28s %-10s %-10s %-8s", "Queue enq/deq (Array)", "O(1)", "O(1)", "O(n)"));
        System.out.println(String.format("%-28s %-10s %-10s %-8s", "Queue enq/deq (LL)", "O(1)", "O(1)", "O(n)"));
        System.out.println(String.format("%-28s %-10s %-10s %-8s", "sortedInsert", "O(1)", "O(n)", "O(1)"));
        System.out.println("* best case: empty list. Space = extra space per operation; structure itself is O(n).");
    }
}