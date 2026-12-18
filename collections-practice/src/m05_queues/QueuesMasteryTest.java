package m05_queues;

import harness.TestSuite;
import m05_queues.QueuesMastery.MedianFinder;
import m05_queues.QueuesMastery.Task;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

import static harness.TestSuite.*;

public final class QueuesMasteryTest {

    public static void main(String[] args) {
        TestSuite suite = new TestSuite("Module 05: Queues, ArrayDeque & PriorityQueue")
                .test("isBalancedBrackets validates nested and mismatched brackets", () -> {
                    assertTrue(QueuesMastery.isBalancedBrackets("a + (b * [c - {d}])"), "balanced");
                    assertTrue(QueuesMastery.isBalancedBrackets(""), "empty balanced");
                    assertFalse(QueuesMastery.isBalancedBrackets("([)]"), "interleaved");
                    assertFalse(QueuesMastery.isBalancedBrackets("]"), "leading closer");
                })
                .test("boundedAppend and pollUpTo exercise special-value Queue/Deque methods", () -> {
                    Deque<Integer> buf = new ArrayDeque<>();
                    assertEquals(null, QueuesMastery.boundedAppend(buf, 2, 10), "no eviction");
                    assertEquals(null, QueuesMastery.boundedAppend(buf, 2, 20), "no eviction at capacity");
                    assertEquals(Integer.valueOf(10), QueuesMastery.boundedAppend(buf, 2, 30), "evicts 10");
                    assertEquals(List.of(20, 30), List.copyOf(buf), "buffer holds [20, 30]");

                    Queue<String> q = new ArrayDeque<>(List.of("x", "y"));
                    assertEquals(List.of("x", "y"), QueuesMastery.pollUpTo(q, 5), "safely stops when empty");
                    assertTrue(q.isEmpty(), "queue emptied");
                })
                .test("slidingWindowMax computes O(n) window maxima", () -> {
                    assertArrayEquals(new int[]{3, 3, 5, 5, 6, 7},
                            QueuesMastery.slidingWindowMax(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3),
                            "window k=3");
                    assertArrayEquals(new int[]{},
                            QueuesMastery.slidingWindowMax(new int[]{}, 2), "empty input");
                })
                .test("topKLargest, kSmallest, and heapifyAndPeekMin", () -> {
                    assertEquals(List.of(9, 7, 5),
                            QueuesMastery.topKLargest(new int[]{3, 9, 1, 7, 5, 2}, 3), "top 3 desc");
                    assertEquals(List.of(1, 2, 3),
                            QueuesMastery.kSmallest(new int[]{3, 9, 1, 7, 5, 2}, 3), "smallest 3 asc");
                    assertEquals(List.of(Integer.MIN_VALUE, 0, Integer.MAX_VALUE),
                            QueuesMastery.kSmallest(new int[]{Integer.MAX_VALUE, Integer.MIN_VALUE, 0}, 3),
                            "kSmallest overflow-safe");

                    assertEquals(Integer.valueOf(2),
                            QueuesMastery.heapifyAndPeekMin(List.of(9, 4, 2, 7)), "heapify min");
                    assertEquals(null, QueuesMastery.heapifyAndPeekMin(List.of()), "empty heapify peek");
                })
                .test("mergeKSortedLists merges sorted sublists with empties", () -> {
                    List<List<Integer>> lists = List.of(
                            List.of(1, 4, 5), List.of(), List.of(1, 3, 4), List.of(2, 6));
                    assertEquals(List.of(1, 1, 2, 3, 4, 4, 5, 6),
                            QueuesMastery.mergeKSortedLists(lists), "k-way merge");
                })
                .test("drainInPriorityOrder polls in strict order and empties queue", () -> {
                    PriorityQueue<Task> pq = new PriorityQueue<>(
                            Comparator.comparingInt(Task::priority).thenComparing(Task::name));
                    pq.add(new Task("low", 10));
                    pq.add(new Task("urgent-b", 1));
                    pq.add(new Task("urgent-a", 1));
                    pq.add(new Task("mid", 5));
                    assertEquals(List.of(
                            new Task("urgent-a", 1),
                            new Task("urgent-b", 1),
                            new Task("mid", 5),
                            new Task("low", 10)),
                            QueuesMastery.drainInPriorityOrder(pq), "sorted priority order");
                    assertTrue(pq.isEmpty(), "queue emptied");
                })
                .test("MedianFinder maintains streaming median and avoids int overflow", () -> {
                    MedianFinder mf = new MedianFinder();
                    assertThrows(IllegalStateException.class, mf::findMedian, "empty throws");
                    mf.addNum(1);
                    mf.addNum(2);
                    assertEquals(1.5, mf.findMedian(), 1e-9, "median of [1,2]");
                    mf.addNum(3);
                    assertEquals(2.0, mf.findMedian(), 1e-9, "median of [1,2,3]");

                    MedianFinder big = new MedianFinder();
                    big.addNum(Integer.MAX_VALUE);
                    big.addNum(Integer.MAX_VALUE);
                    assertEquals((double) Integer.MAX_VALUE, big.findMedian(), 1e-6, "no overflow");
                });

        System.exit(suite.runAndReport() == 0 ? 0 : 1);
    }
}
