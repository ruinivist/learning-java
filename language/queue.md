# Queue

not withing collections interface, instead extends `Collection`

interfaces

- `Queue`, FIFO

> **Correction:** FIFO is not universal to `Queue` — for example, `PriorityQueue` orders by priority rather than insertion order.
  - PUSH
    - `add(elem)` CAN RAISE
    - `offer(elem)` returns false if can't add ( full already)
  - POLL
    - `remove()`, `poll()` ( returns null )
  - PEEK
    - `element()`, `peek()` ( returns null )
- `Deque`
  - the same functions except they all have a `Last` or `First` suffix
  - `addFirst`, `peekLast` etc

concrete implementations

- Queue + Deque ( so it has both the suffix versions as well as normal )
  - `ArrayDeque`, `LinkedList`
- `PriorityQueue` ( Queue only )

> don't use Stack class which is a specialising of Vector which is deprecated as well. Basically it's not part of collections interfaces and synchronises internally every op so you don't have control on that

> **Correction:** `Stack` and `Vector` are legacy classes, not formally `@Deprecated`. Both do implement `List` (and therefore `Collection`), though `Stack` extends synchronized `Vector` and exposes non-LIFO indexed operations.
