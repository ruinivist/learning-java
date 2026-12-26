# Collections framework

<!-- sr:jcf-core-hierarchy -->

The Java Collections Framework has [two](#scope) main branches:

- ⟦`Collection<E>`⟧ models [groups of elements](#key) and extends ⟦`Iterable<E>`⟧. Its [three core families](#scope) are ⟦`List`⟧, ⟦`Set`⟧, and ⟦`Queue`⟧.
- ⟦`Map<K,V>`⟧ models [key–value mappings](#key) and has its [own hierarchy](#key).

<!-- sr:jcf-legacy-replacements -->

For [single-threaded](#scope) code (and [non-null elements](#scope) for `ArrayDeque`), replace these [three legacy classes](#warn) with their modern equivalents:

- `Vector` → ⟦`ArrayList`⟧
- `Stack` → ⟦`ArrayDeque`⟧
- `Hashtable` → ⟦`HashMap`⟧

<!-- sr:jcf-iterable-contract -->

To support [enhanced `for`](#key) on a custom [`Iterable<T>`](#focus), implement:

```java
⟦Iterator<T> iterator()⟧
```

<!-- sr:jcf-collection-add-duplicate -->
<details>
<summary>What does [`add(e)`](#focus) return when a [`HashSet`](#scope) [already contains](#scope) an equal element?</summary>

`false`. The set leaves its contents [unchanged](#key).

</details>

<!-- sr:jcf-collection-add-exceptions -->

Match the [five](#scope) rejected [`Collection.add`](#focus) cases to their exceptions:

| Failure reason | Exception |
| --- | --- |
| Unsupported operation | ⟦`UnsupportedOperationException`⟧ |
| Forbidden `null` | ⟦`NullPointerException`⟧ |
| Incompatible element type | ⟦`ClassCastException`⟧ |
| Invalid element property | ⟦`IllegalArgumentException`⟧ |
| Insertion restriction (e.g. full queue) | ⟦`IllegalStateException`⟧ |

<!-- sr:jcf-collection-bulk-ops -->

For [sets](#scope), fill in the [three](#scope) set operations (each method [mutates `a`](#warn)) and what the `boolean` return value reports:

| Method | Set operation |
| --- | --- |
| `a.addAll(b)` | ⟦union⟧ |
| `a.removeAll(b)` | ⟦difference $a \setminus b$⟧ |
| `a.retainAll(b)` | ⟦intersection⟧ |

The returned `boolean` tells you ⟦whether the receiver changed⟧.

<!-- sr:jcf-collection-contains-type -->
<details>
<summary>Given `var xs = new ArrayList<Integer>();`, why does `xs.contains("x")` [compile without error](#warn), and what does it return?</summary>

[`contains`](#focus) accepts [`Object`](#key) rather than `E`, so the compiler allows any type and `ArrayList` returns [`false`](#warn).

</details>

<!-- sr:jcf-collection-oversized-array -->
<details>
<summary>What does `List.of("a").toArray(buffer)` return and leave in `buffer` if it starts as `{"x", "y", "z"}`?</summary>

It returns the [same array](#key), now `{"a", null, "z"}`. The slot right after the copied elements becomes [`null`](#warn); later slots keep their old values.

</details>

<!-- sr:jcf-iterator-remove -->

During explicit traversal of an [`ArrayList`](#scope), after `it.next()`, remove the current element with ⟦`it.remove()`⟧. Calling the list's own `remove` instead can trigger [`ConcurrentModificationException`](#warn). (Support on `Iterator.remove()` is [optional](#scope); e.g. `CopyOnWriteArrayList` iterators reject it.)

<!-- sr:jcf-arraylist-fail-fast -->

When code [structurally modifies](#warn) an [`ArrayList`](#focus) directly during iteration, its [fail-fast](#key) check throws ⟦`ConcurrentModificationException`⟧ on a [best-effort](#scope) basis.

<!-- sr:jcf-arraylist-penultimate-remove -->
<details>
<summary>Why can an enhanced `for` loop over an [`ArrayList`](#focus) [end silently](#warn) after removing the [second-to-last element](#scope) directly from the list?</summary>

The removal shrinks `size` to the iterator's cursor, so `hasNext()` returns [`false`](#warn). The loop never calls `next()`, skipping both the fail-fast check and the shifted last element.

</details>

<!-- sr:jcf-snapshot-iterator -->

A [snapshot-style](#key) concurrent iterator (e.g. [`CopyOnWriteArrayList`](#focus)) sees the elements as of ⟦when the iterator was created⟧, ignoring [later updates](#warn) during that traversal.

# Lists

<!-- sr:jcf-list-idiomatic-build-filter -->

Create and normalize a [mutable `List`](#focus) using [idiomatic Java APIs](#key) (no manual index loops):

```java
// mutable ArrayList seeded from "Cat", "apple", ""
var words = ⟦new ArrayList<>(List.of("Cat", "apple", ""))⟧;

// remove every empty string
words.⟦removeIf(String::isEmpty)⟧;

// lowercase every element in place (locale-independent)
words.⟦replaceAll(s -> s.toLowerCase(Locale.ROOT))⟧;
```

<!-- sr:jcf-list-idiomatic-sort-view -->

Sort a [mutable `List<String>`](#focus) `words`, view it reversed, and export a typed array:

```java
// sort by length, then natural order (no null comparator)
words.sort(
    ⟦Comparator.comparingInt(String::length)
        .thenComparing(Comparator.naturalOrder())⟧);

// live reverse-order view (Java 21+)
var rev = ⟦words.reversed()⟧;

// convert to String[] using an array constructor reference
String[] out = words.toArray(⟦String[]::new⟧);
```

<!-- sr:jcf-sequenced-collection-api -->

On [Java 21+](#scope), fill in the [five](#scope) [`SequencedCollection`](#focus) operations and the [insertion-ordered](#key) `Set` implementation:

| Operation | Method |
| --- | --- |
| Read first / last element | ⟦`getFirst()`⟧ / ⟦`getLast()`⟧ |
| Remove first / last element | ⟦`removeFirst()`⟧ / ⟦`removeLast()`⟧ |
| Live reverse-order view | ⟦`reversed()`⟧ |

Insertion-ordered `Set` implementing `SequencedSet`: ⟦`LinkedHashSet`⟧.

<!-- sr:jcf-arraylist-vs-linkedlist -->
<details>
<summary>Why does [`ArrayList`](#focus) typically outperform [`LinkedList`](#focus) in practice?</summary>

[`ArrayList`](#focus) stores [references contiguously](#key) for cache locality. [`LinkedList`](#focus) suffers from [pointer chasing](#warn) and CPU cache misses.

</details>

<!-- sr:jcf-list-index-of-missing -->

When an element is [absent](#scope), both [`indexOf` and `lastIndexOf`](#focus) return ⟦`-1`⟧.

<!-- sr:jcf-list-sublist-view -->
<details>
<summary>What happens to `list` after `list.subList(1, 3).clear()` on an [`ArrayList`](#focus)?</summary>

Elements originally at indices `1` and `2` are [removed from `list`](#warn). The half-open range `[1, 3)` is a [live view](#key) backed by the original list.

</details>

<!-- sr:jcf-list-sublist-backing-edit -->
<details>
<summary>What happens if you use a [`List.subList`](#focus) view after a [direct structural change](#warn) to the backing list?</summary>

Its behavior is [undefined](#warn). Make structural changes through the sublist while relying on that view.

</details>

<!-- sr:jcf-list-iterator-add -->

[`ListIterator.add(e)`](#focus) inserts the element ⟦immediately before the element `next()` would return⟧ (or at the end if there is none).

<!-- sr:jcf-list-integer-remove -->
<details>
<summary>On a [mutable](#scope) `List<Integer>` holding `[10, 20, 30]`, what does `list.remove(1)` do?</summary>

It removes and returns `20` via the [index overload](#warn). To remove [by value](#key), call `list.remove(Integer.valueOf(1))`.

</details>

<!-- sr:jcf-arraylist-initial-capacity -->

Immediately after `new ArrayList<String>(100)`, the list's [size](#focus) is ⟦`0`⟧; the argument sets only its [initial capacity](#key).

# Sets

<!-- sr:jcf-hashset-backing -->

[`HashSet`](#focus) is backed by a ⟦`HashMap`⟧, enforces [no duplicates](#key), and gives ⟦unspecified⟧ iteration order.

<!-- sr:jcf-sortedset-hierarchy -->

The [sorted set hierarchy](#focus) has three types: ⟦`NavigableSet`⟧ extends ⟦`SortedSet`⟧, and ⟦`TreeSet`⟧ implements both.

<!-- sr:jcf-sortedset-precedence -->

When a [`TreeSet`](#focus) has [both](#scope) `Comparable` elements and an explicit `Comparator`, ordering uses ⟦the explicit `Comparator`⟧.

<!-- sr:jcf-treeset-compare-equivalence -->
<details>
<summary>A [`TreeSet<String>`](#focus) compares strings [only by length](#scope). After adding `"cat"`, what happens when you call `add("dog")`?</summary>

It returns [`false`](#warn). [`TreeSet`](#focus) tests equivalence using [`compare == 0`](#key) rather than `equals`, so `"cat"` and `"dog"` count as duplicates.

</details>

<!-- sr:jcf-sortedset-view-range-error -->

For a [natural-order](#scope) `TreeSet<Integer> s`, calling `s.headSet(10).add(10)` throws ⟦`IllegalArgumentException`⟧ because [`headSet(10)`](#focus) enforces its [upper bound](#key).

<!-- sr:jcf-navigableset-api -->

Fill in the [seven](#scope) [`SortedSet` / `NavigableSet`](#focus) bounds, neighbor, and view entries:

| Behavior | Method / Range |
| --- | --- |
| `subSet(from, to)` default bounds | ⟦`from <= e < to`⟧ |
| Greatest `< x` | ⟦`lower(x)`⟧ |
| Greatest `<= x` | ⟦`floor(x)`⟧ |
| Least `>= x` | ⟦`ceiling(x)`⟧ |
| Least `> x` | ⟦`higher(x)`⟧ |
| Live descending view (`NavigableSet` API, pre-Java 21 name) | ⟦`descendingSet()`⟧ |
| Remove and return least (`null` if empty) | ⟦`pollFirst()`⟧ |

# Factories and copies

<!-- sr:jcf-factory-null-duplicate -->

In [`List.of` and `Set.of`](#focus), passing [`null`](#warn) throws ⟦`NullPointerException`⟧, and passing [duplicate elements](#warn) to `Set.of` throws ⟦`IllegalArgumentException`⟧.

<!-- sr:jcf-copyof-vs-unmodifiable-view -->
<details>
<summary>Given a [mutable list](#scope) `xs`, which reflects [later additions](#scope) to `xs`: `List.copyOf(xs)` or `Collections.unmodifiableList(xs)`?</summary>

`Collections.unmodifiableList(xs)` is a [live view](#key). `List.copyOf(xs)` returns an [unmodifiable copy](#key) of the element references at call time.

</details>

<!-- sr:jcf-copyof-shallow -->
<details>
<summary>If you mutate a `StringBuilder` inside a list [after](#scope) calling [`List.copyOf`](#focus), what does the copy show?</summary>

The [updated contents](#warn) of the same `StringBuilder`. `List.copyOf` makes a [shallow copy](#key) of element references.

</details>

<!-- sr:jcf-set-copyof-duplicates -->

Unlike [`Set.of`](#warn), `Set.copyOf(List.of("a", "a"))` returns ⟦an unmodifiable set containing one `"a"`⟧.

<!-- sr:jcf-arrays-as-list-vs-of -->
<details>
<summary>For a reference array `String[] arr`, compare [`Arrays.asList(arr)`](#focus) and [`List.of(arr)`](#focus) on mutability, nulls, and backing array writes.</summary>

- `Arrays.asList(arr)`: fixed-size [write-through view](#key) of `arr` (`set` mutates `arr`; size-changing operations throw), allows `null`.
- `List.of(arr)`: [unmodifiable](#key) independent copy, forbids `null`.

</details>

<!-- sr:jcf-arrays-as-list-primitive -->
<details>
<summary>What are the [element type](#focus) and [size](#focus) of `Arrays.asList(new int[]{1, 2, 3})`?</summary>

Element type [`int[]`](#warn) and size [`1`](#warn). Primitives cannot satisfy generic varargs `T...`, so the whole array becomes one element.

</details>

# Cross-cutting contracts

<!-- sr:jcf-null-rules -->

Fill in [`null`](#focus) support for these [six](#scope) common collection types:

| Type / Factory | Null allowed? |
| --- | --- |
| `HashMap` | ⟦one `null` key, any `null` values⟧ |
| `HashSet` | ⟦one `null` element⟧ |
| `ArrayDeque` | ⟦no (`NullPointerException`)⟧ |
| `TreeSet` / `TreeMap` ([natural order](#scope)) | keys/elements: ⟦no (`NullPointerException`)⟧; `TreeMap` values: ⟦yes⟧ |
| `List.of` / `Set.of` / `Map.of` | ⟦no (`NullPointerException`)⟧ |
| `Arrays.asList` | ⟦yes⟧ |

<!-- sr:jcf-nonobvious-complexity -->

Fill in the [six](#scope) [non-obvious](#key) time complexities in Java collections:

| Operation | Complexity |
| --- | --- |
| `HashMap.containsValue(v)` | ⟦$O(\text{capacity} + \text{size})$⟧ |
| `PriorityQueue.remove(obj)` | ⟦$O(n)$⟧ |
| `PriorityQueue.poll()` | ⟦$O(\log n)$⟧ |
| `CopyOnWriteArrayList.add(e)` | ⟦$O(n)$⟧ |
| `ArrayList.remove(0)` | ⟦$O(n)$⟧ |
| `TreeSet.contains(e)` | ⟦$O(\log n)$⟧ |
