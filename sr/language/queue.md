# Queues and deques

<!-- sr:jcf-queue-full-insert -->

When a [capacity-restricted](#scope) [`Queue`](#focus) is [full](#scope):

- ⟦`offer(e)`⟧ returns `false`.
- ⟦`add(e)`⟧ throws [`IllegalStateException`](#warn).

<!-- sr:jcf-queue-empty-remove -->

When a [`Queue`](#focus) is [empty](#scope) and you want to [remove](#key) the head:

- ⟦`poll()`⟧ returns `null`.
- ⟦`remove()`⟧ throws [`NoSuchElementException`](#warn).

<!-- sr:jcf-queue-empty-inspect -->

When a [`Queue`](#focus) is [empty](#scope) and you want to [inspect without removing](#key):

- ⟦`peek()`⟧ returns `null`.
- ⟦`element()`⟧ throws [`NoSuchElementException`](#warn).

<!-- sr:jcf-deque-fifo-ends -->

For a [FIFO](#key) [`Deque`](#focus) using [sentinel-returning](#scope) methods, enqueue at the tail with ⟦`offerLast(e)`⟧ and dequeue from the head with ⟦`pollFirst()`⟧.

<!-- sr:jcf-deque-stack-ends -->

When using a [`Deque`](#focus) as a [LIFO stack](#key), `push(e)` inserts at the ⟦front⟧ and `pop()` removes from the ⟦front⟧.

<!-- sr:jcf-queue-implementations -->

Name the [two](#scope) concrete [`Deque`](#focus) implementations and the [queue-only](#scope) heap implementation:

- `Deque` implementations: ⟦`ArrayDeque`⟧ and ⟦`LinkedList`⟧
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

`Stack` extends [`Vector`](#warn) (legacy) and [synchronizes every operation](#warn) internally, adding lock overhead you don't control.

</details>
