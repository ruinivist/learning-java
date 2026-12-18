# Mastering Java Arrays & the Collections Framework

A zero-dependency, test-driven curriculum built for OpenJDK 27 (`javac` / `java` only). Designed to cover 90%+ of real-world `java.util.Arrays`, sorting, `java.util.Collections`, `SequencedCollection`, `Map`/`Set`/`Queue`/`Deque`, and `Stream`/`Collectors` APIs and pitfalls.

## Running Exercises

```bash
./test.sh          # compile with -Xlint:all and run all modules
./test.sh 01       # run a single module (01..07)
```

Every stub throws `TestSuite.todo()`, so the runner prints `[PASS]`, `[TODO]`, or `[FAIL]` per test case without aborting on unimplemented exercises.

## Curriculum & Mastery Map

| Module | Package | Core Topics & APIs |
| :--- | :--- | :--- |
| **01** | `m01_arrays` | In-place O(1) rotation & 3-way partition, `Arrays.sort` subrange vs `parallelSort` stability (TimSort vs Dual-Pivot Quicksort), `Arrays.binarySearch` insertion points, `Arrays.compare`/`compareUnsigned`/`equals`/`mismatch` slices, `Arrays.copyOf`/`copyOfRange` padding, `Arrays.setAll`, `parallelPrefix`, `Arrays.stream(arr, start, end)`, `Arrays.asList` view & `int[]` pitfall, `toArray(T[]::new)`, `deepToString`/`deepHashCode`, `ArrayStoreException` covariance |
| **02** | `m02_lists` | `Iterator` & `ListIterator` O(n) structural mutation, `List.subList` live-view reverse/delete/rotate, `Collections.rotate`, `swap`, `shuffle`, `nCopies`, `indexOfSubList`/`lastIndexOfSubList`, `min`/`max`, `checkedList`, `replaceAll`, `Collections.unmodifiableList` (view) vs `List.copyOf` (snapshot), `SequencedCollection#reversed()`, `Collections.binarySearch` |
| **03** | `m03_sets` | `Comparable`/`equals`/`hashCode` consistency, `LinkedHashSet` & `SequencedSet#addLast`, `NavigableSet` (`lower`/`floor`/`ceiling`/`higher`/`subSet`/`descendingSet`), case-insensitive `TreeSet` filter idiom, `retainAll`/`removeAll`/`removeIf`, `Collections.disjoint`/`frequency`, `Collections.newSetFromMap(new IdentityHashMap<>())`, `EnumSet.range` |
| **04** | `m04_maps` | `Map.merge`, `computeIfAbsent` (lazy vs `putIfAbsent` & null-value semantics), `computeIfPresent`, `replaceAll`, live `entrySet().removeIf`, `Map.Entry.comparingByValue`/`comparingByKey`, `Map.ofEntries`, `Collections.synchronizedMap` safe snapshotting, `LinkedHashMap(cap, 0.75f, true)` + `removeEldestEntry` LRU cache, `NavigableMap.floorEntry`, `EnumMap` |
| **05** | `m05_queues` | `ArrayDeque` as stack/queue/bounded buffer/monotonic deque, throwing (`add`/`remove`/`element`) vs special-value (`offer`/`poll`/`peek`) methods, `PriorityQueue` min/max heaps, O(n) heapify constructor, overflow-safe comparators, `topKLargest`/`kSmallest`/k-way merge, `poll()` draining vs iterator trap, dual-heap `MedianFinder` |
| **06** | `m06_streams` | `Comparator` combinators (`comparing`, `thenComparing`, `nullsLast`), `groupingBy` + downstream collectors (`filtering`, `mapping`, `summingLong`, `counting`, `collectingAndThen`), `partitioningBy`, `toMap` merge functions, `teeing`, `joining`, `IntStream.range` & `summaryStatistics()`, `Stream.mapMulti`, `.toList()` |
| **07** | `m07_capstone` | **In-Memory Search & Analytics Engine**: `int[]` sorted posting-list intersection/union, inverted index (`Map<String, NavigableSet<Integer>>`), canonicalized `LinkedHashMap` LRU query cache, `PriorityQueue` top-K ranking, `ArrayDeque` sliding-window rate limiter |

## Rules of Thumb for Mastery

1. **Know live views vs detached snapshots**: `Arrays.asList`, `List.subList`, `Map.keySet`/`entrySet`, `NavigableSet.subSet`/`descendingSet`, and `SequencedCollection.reversed()` are *views* backed by the original structure. `List.copyOf`, `Set.copyOf`, `Map.copyOf`, and `toArray()` produce detached snapshots.
2. **Never use `a - b` in a `Comparator`**: Subtracting `int`s overflows on `Integer.MIN_VALUE - 1`. Use `Integer.compare(a, b)` or `Comparator.comparingInt(...)`.
3. **Never mutate a key's `equals`/`hashCode`/`compareTo` fields while stored in a `HashSet`, `HashMap`, `TreeSet`, or `TreeMap`**.
4. **Never use `Stack` or `LinkedList` for stacks/queues**: Use `ArrayDeque` unless you specifically need `null` elements or a `List` view.
5. **Compile cleanly**: `./test.sh` compiles with `-Xlint:all`. Eliminate raw types and unchecked warnings in your solutions.
