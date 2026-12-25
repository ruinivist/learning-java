# Queue

not withing collections interface, instead extends `Collection`

interfaces

- `Queue`, FIFO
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
