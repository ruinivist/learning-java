# Collections framework

<!-- sr:jcf-core-hierarchy -->

The Java Collections Framework has [two](#scope) main branches:

- ⟦`Collection<E>`⟧ models [groups of elements](#key) and extends ⟦`Iterable<E>`⟧. Its [three core families](#scope) are ⟦`List`⟧, ⟦`Set`⟧, and ⟦`Queue`⟧.
- ⟦`Map<K,V>`⟧ models [key–value mappings](#key) and has its [own hierarchy](#key).

<!-- sr:jcf-legacy-replacements -->

Replace these [three legacy classes](#warn) with their modern equivalents:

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
<summary>What does [`add(e)`](#focus) return when a [`Set`](#scope) [already contains](#scope) an equal element?</summary>

`false`. The set leaves its contents [unchanged](#key).

</details>

<!-- sr:jcf-collection-add-exceptions -->
<details>
<summary>Match the [four](#scope) rejected [`Collection.add`](#focus) cases to their exceptions: unsupported operation, forbidden null, incompatible type, and invalid element property.</summary>

- Unsupported operation → [`UnsupportedOperationException`](#warn)
- Forbidden null → [`NullPointerException`](#warn)
- Incompatible type → [`ClassCastException`](#warn)
- Invalid element property → [`IllegalArgumentException`](#warn)

</details>

<!-- sr:jcf-collection-bulk-ops -->

For [sets](#scope), each bulk method [mutates `a`](#warn):

- `a.addAll(b)` computes the ⟦union⟧.
- `a.removeAll(b)` computes the ⟦difference $a \setminus b$⟧.
- `a.retainAll(b)` computes the ⟦intersection⟧.

<!-- sr:jcf-collection-bulk-return -->

The `boolean` returned by [`addAll`, `removeAll`, or `retainAll`](#focus) reports ⟦whether the receiver changed⟧.

<!-- sr:jcf-collection-contains-type -->
<details>
<summary>Why does `List<Integer>.contains("x")` [compile without error](#warn), and what does it return?</summary>

[`contains`](#focus) accepts [`Object`](#key) rather than `E`, so the compiler allows any type and the call returns [`false`](#warn).

</details>

<!-- sr:jcf-collection-to-array -->

Convert a [`Collection<String>`](#scope) `names` to a `String[]` without a throwaway array:

```java
String[] result = names.toArray(⟦String[]::new⟧);
```

<!-- sr:jcf-collection-oversized-array -->
<details>
<summary>What does `List.of("a").toArray(buffer)` return and leave in `buffer` if it starts as `{"x", "y", "z"}`?</summary>

It returns the [same array](#key), now `{"a", null, "z"}`. The slot right after the copied elements becomes [`null`](#warn); later slots keep their old values.

</details>

<!-- sr:jcf-collection-remove-if -->

Remove every empty string from a [mutable collection](#scope) that supports removal:

```java
names.⟦removeIf(String::isEmpty)⟧;
```

<!-- sr:jcf-iterator-remove -->

During explicit iterator traversal, after `it.next()`, remove the current element with ⟦`it.remove()`⟧. Calling the collection's own `remove` instead can trigger [`ConcurrentModificationException`](#warn).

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

<!-- sr:jcf-arraylist-vs-linkedlist -->
<details>
<summary>Why does [`ArrayList`](#focus) typically outperform [`LinkedList`](#focus) in practice?</summary>

[`ArrayList`](#focus) stores elements contiguously for [cache locality](#key). [`LinkedList`](#focus) suffers from [pointer chasing](#warn) and CPU cache misses.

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

<!-- sr:jcf-list-reversed-view -->

On [Java 21+](#scope), get a [live reverse-order view](#key) of a `List` named `list`:

```java
var rev = ⟦list.reversed()⟧;
```

<!-- sr:jcf-list-natural-sort -->

Sort a [mutable list](#scope) of `Comparable` elements in natural order without passing `null`:

```java
list.sort(⟦Comparator.naturalOrder()⟧);
```

<!-- sr:jcf-list-iterator-add -->

[`ListIterator.add(e)`](#focus) inserts the element ⟦immediately before the element `next()` would return⟧ (or at the end if there is none).

<!-- sr:jcf-list-integer-remove -->
<details>
<summary>On a [mutable](#scope) `List<Integer>` holding `[10, 20, 30]`, what does `list.remove(1)` do?</summary>

It removes and returns `20` via the [index overload](#warn). To remove [by value](#key), call `list.remove(Integer.valueOf(1))`.

</details>

<!-- sr:jcf-list-mutable-from-of -->

Create a [mutable](#scope) `ArrayList` initialized with `1, 2, 3` from a list factory:

```java
var numbers = ⟦new ArrayList<>(List.of(1, 2, 3))⟧;
```

<!-- sr:jcf-arraylist-initial-capacity -->

Immediately after `new ArrayList<String>(100)`, the list's [size](#focus) is ⟦`0`⟧; the argument sets only its [initial capacity](#key).

# Sets

<!-- sr:jcf-hashset-backing -->

[`HashSet`](#focus) is backed by a ⟦`HashMap`⟧, enforces [no duplicates](#key), and gives ⟦unspecified⟧ iteration order.

<!-- sr:jcf-sortedset-hierarchy -->

The [sorted set hierarchy](#focus) has three types: ⟦`NavigableSet`⟧ extends ⟦`SortedSet`⟧, and ⟦`TreeSet`⟧ implements both.

<!-- sr:jcf-sortedset-precedence -->

When a [`TreeSet`](#focus) has [both](#scope) `Comparable` elements and an explicit `Comparator`, ordering uses ⟦the explicit `Comparator`⟧.

<!-- sr:jcf-sortedset-bounds -->

The [two-argument](#scope) [`SortedSet.subSet(from, to)`](#focus) includes elements matching ⟦`from <= element < to`⟧.

<!-- sr:jcf-sortedset-view-range-error -->

For a [natural-order](#scope) `TreeSet<Integer> s`, calling `s.headSet(10).add(10)` throws ⟦`IllegalArgumentException`⟧ because [`headSet(10)`](#focus) enforces its [upper bound](#key).

<!-- sr:jcf-navigableset-neighbors -->

Name the [four](#scope) [`NavigableSet`](#focus) neighbor methods for `x`:

- Greatest `< x`: ⟦`lower(x)`⟧
- Greatest `<= x`: ⟦`floor(x)`⟧
- Least `>= x`: ⟦`ceiling(x)`⟧
- Least `> x`: ⟦`higher(x)`⟧

<!-- sr:jcf-navigableset-descending-poll -->

On a [`NavigableSet`](#focus), get a [live descending view](#key) with ⟦`descendingSet()`⟧, and [remove and return](#key) the least element (`null` if empty) with ⟦`pollFirst()`⟧.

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
