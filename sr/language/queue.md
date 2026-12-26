# Queues and deques

<!-- sr:java-queue-full-insert -->

For a capacity-restricted queue that is full, ⟦`offer(e)` returns `false`⟧ and ⟦`add(e)` throws `IllegalStateException`⟧.

<!-- sr:java-queue-empty-remove -->

When a queue is empty, ⟦`poll()` returns `null`⟧ and ⟦`remove()` throws `NoSuchElementException`⟧.

<!-- sr:java-queue-empty-inspect -->

When a queue is empty, ⟦`peek()` returns `null`⟧ and ⟦`element()` throws `NoSuchElementException`⟧. These methods leave the queue unchanged.

<!-- sr:java-deque-end-methods -->

To enqueue at the tail and dequeue from the head of a `Deque` using sentinel-returning operations, use ⟦`offerLast(e)`⟧ and ⟦`pollFirst()`⟧.

<!-- sr:java-deque-stack-end -->

`Deque.push(e)` adds at the ⟦front⟧, and `Deque.pop()` removes from the ⟦front⟧.

<!-- sr:java-arraydeque-default-implementation -->

The resizable-array implementation of `Deque` you can use for FIFO queues or LIFO stacks is ⟦`ArrayDeque`⟧.

# Edge cases

<!-- sr:java-priorityqueue-head-order -->

Without a comparator, the head of a `PriorityQueue<Integer>` is ⟦the smallest integer currently in the queue⟧.

<!-- sr:java-priorityqueue-iteration-order -->
<details>
<summary>How can you retrieve a priority queue's contents in priority order while keeping the original?</summary>

Make a copy with `new PriorityQueue<>(original)`, then repeatedly poll the copy. Iteration over a priority queue has no guaranteed order.

</details>

<!-- sr:java-arraydeque-null -->

`ArrayDeque.offer(null)` throws ⟦`NullPointerException`⟧.
