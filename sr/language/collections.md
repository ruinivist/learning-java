# Collections framework

<!-- sr:java-collections-core-hierarchy -->

The Java Collections Framework has two main branches:

- ⟦`Collection<E>`⟧ models groups of elements and extends ⟦`Iterable<E>`⟧. Its main families include ⟦`List`, `Set`, and `Queue`⟧.
- ⟦`Map<K,V>`⟧ models key–value mappings and has its own interface hierarchy.

<!-- sr:java-sequenced-collection-interface -->

Since Java 21, ⟦`SequencedCollection`⟧ models collections with a defined encounter order and provides first/last operations and `reversed()`. It is a direct superinterface of `List`.

<!-- sr:java-iterable-iterator-method -->

To support enhanced `for` on a custom `Iterable<T>`, implement ⟦`Iterator<T> iterator()`⟧.

<!-- sr:java-collections-legacy-replacements -->

Common modern choices for a resizable list, a stack, and a hash map:

- `Vector` → ⟦`ArrayList`⟧
- `Stack` → ⟦`ArrayDeque`⟧
- `Hashtable` → ⟦`HashMap`⟧

<!-- sr:java-collection-add-false -->
<details>
<summary>What does <code>add(e)</code> return when a set already has an equal element?</summary>

`false`. The set already contains the element and its contents stay the same.

</details>

<!-- sr:java-collection-add-exceptions -->
<details>
<summary>Which exception matches each rejected <code>add</code> call: unsupported operation, forbidden null, incompatible type, or invalid element property?</summary>

- Unsupported operation → `UnsupportedOperationException`
- Forbidden null → `NullPointerException`
- Incompatible type → `ClassCastException`
- Invalid element property → `IllegalArgumentException`

</details>

<!-- sr:java-collection-bulk-set-operations -->

For sets, `a.addAll(b)` computes ⟦the union⟧, `a.removeAll(b)` computes ⟦the difference $a \setminus b$⟧, and `a.retainAll(b)` computes ⟦the intersection⟧, each by mutating `a`.

<!-- sr:java-collection-bulk-return -->

The boolean from `addAll`, `removeAll`, or `retainAll` tells you ⟦whether the receiver changed⟧.

<!-- sr:java-collection-typed-array -->

Convert a `Collection<String> names` to a `String[]` with an array constructor reference:

```java
String[] result = names.toArray(⟦String[]::new⟧);
```

<!-- sr:java-collection-oversized-array -->
<details>
<summary>What does <code>List.of("a").toArray(buffer)</code> return and leave in <code>buffer</code> if it starts as <code>{"x", "y", "z"}</code>?</summary>

It returns the same array, now `{"a", null, "z"}`. The first slot after the copied elements becomes `null`. Subsequent slots keep their old values.

</details>

<!-- sr:java-collection-remove-if -->

Remove every empty string from a mutable collection that supports removal:

```java
names.⟦removeIf(String::isEmpty)⟧;
```

<!-- sr:java-iterator-remove-current -->

After calling `it.next()`, remove the returned element during traversal with ⟦`it.remove()`⟧, if the iterator supports removal.

<!-- sr:java-copy-on-write-iterator-snapshot -->

A `CopyOnWriteArrayList` iterator sees the list contents as of ⟦the moment the iterator was created⟧.

<!-- sr:java-arraylist-fail-fast-best-effort -->

When code structurally modifies an `ArrayList` directly while traversing it with an iterator, its fail-fast check reports ⟦`ConcurrentModificationException`⟧ on a best-effort basis.

# Lists

<!-- sr:java-list-index-of-missing -->

When an element is absent, both `indexOf` and `lastIndexOf` return ⟦`-1`⟧.

<!-- sr:java-list-sublist-view -->
<details>
<summary>What happens to <code>list</code> when you call <code>list.subList(1, 3).clear()</code> on an <code>ArrayList</code>?</summary>

Elements originally at indices `1` and `2` are removed. The half-open range `[1, 3)` is a view backed by the original list.

</details>

<!-- sr:java-list-reversed-view -->

On Java 21+, to get a live reverse-order view of an `ArrayList` named `list`, call ⟦`list.reversed()`⟧.

<!-- sr:java-list-natural-sort -->

Sort a mutable list of comparable elements in natural order with `list.sort(⟦Comparator.naturalOrder()⟧)`.

<!-- sr:java-list-iterator-add-position -->

`ListIterator.add(e)` inserts the element ⟦immediately before the element a subsequent `next()` would return, or at the end if there is none⟧.

<!-- sr:java-list-factory-mutable-copy -->

Create a mutable `ArrayList` initialized with `1, 2, 3` using a list factory:

```java
var numbers = ⟦new ArrayList<>(List.of(1, 2, 3))⟧;
```

<!-- sr:java-arraylist-initial-capacity -->

Immediately after `new ArrayList<String>(100)`, the list size is ⟦`0`⟧. The constructor argument sets initial capacity.

# Sets

<!-- sr:java-set-hashset-order -->

`HashSet` is backed by a ⟦`HashMap`⟧ and its iteration order is ⟦unspecified⟧.

<!-- sr:java-set-sorted-hierarchy -->

⟦`NavigableSet`⟧ extends ⟦`SortedSet`⟧, and ⟦`TreeSet`⟧ implements both.

<!-- sr:java-sortedset-default-bounds -->

The two-argument `SortedSet.subSet(from, to)` includes elements with ⟦`from <= element < to`⟧ under the set's ordering.

<!-- sr:java-sortedset-view-out-of-range -->

For a mutable natural-order `TreeSet<Integer> s`, `s.headSet(10).add(10)` throws ⟦`IllegalArgumentException`⟧.

<!-- sr:java-navigableset-neighbor-methods -->

The `NavigableSet` method for each neighbor of `x`:

- Greatest `< x`: ⟦`lower(x)`⟧
- Greatest `<= x`: ⟦`floor(x)`⟧
- Least `>= x`: ⟦`ceiling(x)`⟧
- Least `> x`: ⟦`higher(x)`⟧

<!-- sr:java-navigableset-descending-view -->

Get a live descending-order view of a `NavigableSet` with ⟦`descendingSet()`⟧.

<!-- sr:java-navigableset-poll-first -->

To remove and return the least element of a `TreeSet`, or get `null` if empty, call ⟦`pollFirst()`⟧.

# Factories and views

<!-- sr:java-collection-factory-null -->

Passing a null element to `List.of` or `Set.of` throws ⟦`NullPointerException`⟧.

<!-- sr:java-set-factory-duplicate -->

`Set.of("a", "a")` throws ⟦`IllegalArgumentException`⟧.

<!-- sr:java-list-unmodifiable-view-snapshot -->
<details>
<summary>Given a mutable list <code>xs</code>, which result reflects later additions to <code>xs</code>: <code>List.copyOf(xs)</code> or <code>Collections.unmodifiableList(xs)</code>?</summary>

`Collections.unmodifiableList(xs)` is a live view. `List.copyOf(xs)` captures the original element references in an unmodifiable list.

</details>

# Edge cases

<!-- sr:java-arraylist-fail-fast-penultimate -->
<details>
<summary>On OpenJDK 25, why can an enhanced <code>for</code> over an <code>ArrayList</code> end silently after you remove the second-to-last item directly from the list while visiting it?</summary>

The removal shrinks the list to the iterator's current cursor. `hasNext()` returns `false`, so the loop never calls `next()`, which checks for concurrent modification. The shifted last item goes unvisited.

</details>

<!-- sr:java-list-integer-remove-overload -->
<details>
<summary>Given a mutable <code>List&lt;Integer&gt;</code> containing <code>[10, 20, 30]</code>, what does <code>list.remove(1)</code> do?</summary>

It removes and returns `20` via the index overload. To remove by value, use `list.remove(Integer.valueOf(1))`.

</details>

<!-- sr:java-list-sublist-backing-structural-change -->
<details>
<summary>What does the <code>List.subList</code> contract say about using the view after a direct structural change to its backing list?</summary>

The view's behavior is undefined. Make structural changes through the sublist while you rely on that view.

</details>

<!-- sr:java-treeset-comparator-equivalence -->
<details>
<summary>A <code>TreeSet&lt;String&gt;</code> compares strings only by length. After adding <code>"cat"</code>, what happens when you add <code>"dog"</code>?</summary>

`add("dog")` returns `false`. The comparator returns zero, so the set treats the two strings as the same element.

</details>

<!-- sr:java-list-copy-of-shallow -->
<details>
<summary>If you mutate a <code>StringBuilder</code> stored in a list after calling <code>List.copyOf</code>, what does the copied list show?</summary>

The updated contents of the same builder. The copy captures element references.

</details>

<!-- sr:java-arrays-as-list-write-through -->
<details>
<summary>You wrap a <code>String[]</code> with <code>Arrays.asList(array)</code>. What happens if you call <code>set(0, "new")</code> on the resulting list?</summary>

`array[0]` becomes `"new"`. The list is a fixed-size view of the array and supports replacement.

</details>

<!-- sr:java-arrays-as-list-primitive-array -->
<details>
<summary>What are the element type and size of <code>Arrays.asList(new int[]{1, 2, 3})</code>?</summary>

The element type is `int[]` and the size is `1`. The whole primitive array is a single argument to the generic varargs method.

</details>

<!-- sr:java-set-copy-of-duplicates -->

`Set.copyOf(List.of("a", "a"))` returns ⟦an unmodifiable set containing one `"a"`⟧.
