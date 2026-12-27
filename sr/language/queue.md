# Queues and deques

<!-- sr:jcf-queue-api-matrix -->

Choose the [`Queue<E>`](#focus) method for each failure policy. Assume `e` is valid and insertion can fail because the queue is full.

| Operation | Throw on failure | Return a special value |
| --- | --- | --- |
| Insert `e` when space permits | `q.⟦add⟧(e)` | `q.⟦offer⟧(e)` returns `false` if full |
| Remove and return the head | `q.⟦remove⟧()` | `q.⟦poll⟧()` returns `null` if empty |
| Read the head without removing it | `q.⟦element⟧()` | `q.⟦peek⟧()` returns `null` if empty |

<details>
<summary>Explanation</summary>

A full bounded queue causes `add` to throw `IllegalStateException`. The two throwing head operations use `NoSuchElementException` for an empty queue. Avoid storing `null` even if an implementation allows it, since the special return value would be ambiguous.

The head is whatever the queue selects for removal. The `Queue` interface [does not require FIFO](#warn).

</details>

<!-- sr:jcf-deque-idiomatic-ops -->

Use a [`Deque`](#focus) first as a FIFO queue, then as a LIFO stack. Use explicit end names for the queue and the short stack methods for the stack.

```java
Deque<Integer> d = new ArrayDeque<>();

// Insert 1 at the back, returning false if there is no space.
d.⟦offerLast⟧(1);
// Take the oldest item from the front, returning null if empty.
Integer oldest = d.⟦pollFirst⟧();

// Put 2 on top of the stack.
d.⟦push⟧(2);
// Take the top item off the stack, throwing if empty.
int top = d.⟦pop⟧();
```

<details>
<summary>Explanation</summary>

`Deque` extends `Queue` with operations at both ends. `push` is `addFirst` and `pop` is `removeFirst`. To inspect without removing, `getFirst()` and `getLast()` throw on empty, while `peekFirst()` and `peekLast()` return `null`.

`ArrayDeque` grows as needed and its usual end operations take amortized $O(1)$. `LinkedList` also implements `Deque`.

</details>

<!-- sr:jcf-priorityqueue-order -->
<details>
<summary>For a nonempty `PriorityQueue<Integer>` built without a comparator, is enhanced `for` [guaranteed](#scope) to visit values in ascending order? How can you print them in ascending order while preserving the original queue?</summary>

[No](#warn). Only the head is guaranteed to be the smallest remaining integer. Repeatedly remove the head from a copy.

```java
var copy = new PriorityQueue<>(original);
while (!copy.isEmpty()) {
    System.out.println(copy.poll());
}
```

<details>
<summary>Explanation</summary>

The heap keeps the least element at the root without sorting the entire array. `peek()` takes $O(1)$, inserting or polling takes $O(\log n)$, and removing an arbitrary object can cost $O(n)$ to find it. Draining the copy takes $O(n \log n)$ time overall and $O(n)$ extra space.

`new PriorityQueue<Integer>(Comparator.reverseOrder())` puts the largest integer at the head.

</details>
</details>

# Algorithms

<!-- sr:jcf-queue-bfs -->

Traverse a graph [breadth-first](#focus) starting at `start`. Enqueue each reachable node at most once, even when the graph has cycles.

```java
var queue = new ArrayDeque<Node>();
var seen = new HashSet<Node>();

queue.offerLast(start);
seen.add(start);

while (!queue.isEmpty()) {
    Node cur = queue.pollFirst();

    for (Node next : cur.neighbors()) {
        // Record discovery and enqueue only on the first visit.
        if (⟦seen.add(next)⟧) {
            queue.offerLast(next);
        }
    }
}
```

<details>
<summary>Explanation</summary>

`Set.add` returns `true` only when `next` was not already present, combining check and insert in one call. Marking nodes [on enqueue](#key) rather than on dequeue prevents two neighbors from queuing the same node multiple times before it is processed.

Runs in $O(V + E)$ time and $O(V)$ space.

</details>

<!-- sr:jcf-priorityqueue-topk -->

Maintain the [`k` largest](#focus) integers seen so far in `nums`, assuming `k >= 1`.

```java
// Keep the smallest retained integer at the head.
var top = ⟦new PriorityQueue<Integer>()⟧;

for (int x : nums) {
    top.offer(x);

    if (top.size() > k) {
        // Discard the smallest of the k + 1 candidates.
        top.⟦poll⟧();
    }
}
```

<details>
<summary>Explanation</summary>

For `k = 3` and input `[8, 2, 5, 9]`, inserting `9` leaves four candidates; `poll()` evicts `2`, keeping `{5, 8, 9}`.

Using a **min-heap** exposes the weakest retained candidate at the head in $O(1)$, so the loop runs in $O(n \log(k + 1))$ time and $O(k)$ space. (To keep the `k` *smallest*, pass `Comparator.reverseOrder()` for a max-heap.)

</details>
