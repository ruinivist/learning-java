# Queues and deques

<!-- sr:jcf-queue-api-matrix -->

Fill in the [`Queue`](#focus) [throws vs. special value](#key) method matrix:

| Operation | Throws exception | Returns `false` / `null` |
| --- | --- | --- |
| Insert ([full](#scope) bounded queue) | ⟦`add(e)` (`IllegalStateException`)⟧ | ⟦`offer(e)` (`false`)⟧ |
| Remove ([empty](#scope)) | ⟦`remove()` (`NoSuchElementException`)⟧ | ⟦`poll()` (`null`)⟧ |
| Inspect ([empty](#scope), no remove) | ⟦`element()` (`NoSuchElementException`)⟧ | ⟦`peek()` (`null`)⟧ |

<!-- sr:jcf-deque-idiomatic-ops -->

Complete these [FIFO](#key) and [LIFO](#key) [`Deque`](#focus) operations:

```java
Deque<Integer> d = new ArrayDeque<>();

// FIFO: use explicit Last/First methods, false/null on failure
d.⟦offerLast⟧(1);
Integer next = d.⟦pollFirst⟧();

// LIFO stack: push inserts at ⟦front⟧, pop removes from ⟦front⟧
d.push(2);
Integer top = d.pop();
```

<!-- sr:jcf-queue-implementations -->

Name the [two](#scope) non-concurrent `java.util` [`Deque`](#focus) implementations and the [queue-only](#scope) heap implementation:

- Resizable array `Deque`: ⟦`ArrayDeque`⟧
- Doubly linked list `Deque`: ⟦`LinkedList`⟧
- Queue-only heap: ⟦`PriorityQueue`⟧

<!-- sr:jcf-priorityqueue-order -->
<details>
<summary>Without a comparator, what is the head of a [`PriorityQueue<Integer>`](#focus), and how do you drain all elements [in priority order](#key) [without mutating](#scope) the original?</summary>

The head is the [smallest integer](#key). Copy it with `new PriorityQueue<>(original)` and repeatedly call `poll()` on the copy.

<details>
<summary>Explanation</summary>

Iterating over a [`PriorityQueue`](#focus) gives [no guaranteed priority order](#warn).

</details>
</details>

<!-- sr:jcf-stack-legacy -->
<details>
<summary>Why should you avoid [`java.util.Stack`](#warn) and use [`ArrayDeque`](#focus) instead?</summary>

`Stack` inherits [`Vector`](#warn)'s synchronization and exposes [unrelated indexed-list operations](#warn), unlike `Deque`.

</details>
