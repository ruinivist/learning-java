# Choosing a collection

<!-- sr:jcf-core-hierarchy -->

Which Java interfaces fit these roles? Use the [core interfaces](#focus), leaving out intermediate types.

- A group of elements is a ⟦`Collection<E>`⟧. It inherits support for enhanced `for` from ⟦`Iterable<E>`⟧.
- Its three main families are ⟦`List`⟧ for indexed positions, ⟦`Set`⟧ for unique elements and ⟦`Queue`⟧ for elements waiting to be processed.
- The separate interface that associates each key with one value is ⟦`Map<K,V>`⟧.

<details>
<summary>Explanation</summary>

`Map` extends [neither](#warn) `Collection` nor `Iterable`. To loop over a map with enhanced `for`, choose which part of each mapping you need.

`Collection` is an interface. `Collections` is a utility class with static methods.

</details>

<!-- sr:jcf-legacy-replacements -->

Choose the usual replacement in [single-threaded](#scope) Java code. Assume the stack never needs to hold `null`.

| Legacy class | Concrete replacement |
| --- | --- |
| `Vector` for an indexed list | ⟦`ArrayList`⟧ |
| `Stack` for a resizable array stack | ⟦`ArrayDeque`⟧ |
| `Hashtable` for ordinary key lookup | ⟦`HashMap`⟧ |

<details>
<summary>Explanation</summary>

These classes are [legacy](#warn), not formally deprecated. `Stack` inherits indexed operations from `Vector`, so callers can edit the middle of a stack. A `Deque` variable expresses the intended operations more clearly.

`Vector` and `Hashtable` synchronize individual operations. That overhead is usually unnecessary here, and separate calls still do not form one atomic operation.

</details>

<!-- sr:jcf-collection-add-exceptions -->
<details>
<summary>What happens when `List.of("tea").add("milk")` runs? Why can you call [`add`](#focus) on this list at all?</summary>

It compiles because `List` declares `add` as part of the `Collection` contract. The list from `List.of` is [unmodifiable](#key), so the call throws [`UnsupportedOperationException`](#warn).

<details>
<summary>Explanation</summary>

An optional operation is part of the interface, but an implementation can reject it. A normal return from `Collection.add(e)` means the collection now contains `e`. The boolean says whether the collection changed.

Other reasons insertion can fail include the following.

| Example | Exception |
| --- | --- |
| Add `null` to a collection that forbids it | `NullPointerException` |
| Add an integer to a natural-order tree of strings through a raw reference | `ClassCastException` |
| Add a negative weight to a custom collection that requires positive weights | `IllegalArgumentException` |
| Call `add` on a full bounded queue | `IllegalStateException` |

</details>
</details>

<!-- sr:jcf-collection-contains-type -->
<details>
<summary>Given `List<Integer> ids = new ArrayList<>(List.of(1, 2))`, why does [`ids.contains("x")`](#focus) compile? What does it return?</summary>

The parameter type is [`Object`](#key). The string equals neither integer, so this `ArrayList` returns `false`.

<details>
<summary>Explanation</summary>

`ids.add("x")` would fail to compile because insertion requires an `Integer`. A membership test can accept a wider type. Some collections can still throw `ClassCastException` for an incompatible lookup.

</details>
</details>

<!-- sr:jcf-collection-null-rules -->

Which [`Collection`](#focus) implementations accept a [`null` element](#focus) on insertion? Assume [natural ordering](#scope) for `TreeSet`.

| Collection | Accepts `null`? |
| --- | --- |
| `HashSet` | ⟦yes⟧ |
| `TreeSet` | ⟦no⟧ |
| `ArrayDeque` and `PriorityQueue` | ⟦no⟧ |
| `Set.of` | ⟦no⟧ |

<details>
<summary>Explanation</summary>

A forbidden `null` throws [`NullPointerException`](#warn). `HashSet` allows at most one `null` (it is backed by `HashMap`).

`ArrayDeque` and `PriorityQueue` reserve `null` as the empty sentinel for `poll()`/`peek()`. A `TreeSet` with natural ordering calls `compareTo`, which throws on `null`; an explicit comparator can accept `null` if it handles it (e.g., via `Comparator.nullsFirst`/`nullsLast`). Map key/value rules live in `maps.md`.

</details>

# Arrays, copies and views

<!-- sr:jcf-arrays-as-list-vs-of -->

Start each test with a fresh `String[] a = {"red", "blue"}`. Compare the two ways to make a [`List<String>`](#focus).

| Test | `Arrays.asList(a)` | `List.of(a)` |
| --- | --- | --- |
| Can `list.add("green")` grow it? | ⟦no⟧ | ⟦no⟧ |
| Can `list.set(0, "pink")` replace an element? | ⟦yes⟧ | ⟦no⟧ |
| After `a[0] = "gold"`, what is `list.get(0)`? | ⟦`"gold"`⟧ | ⟦`"red"`⟧ |
| Can the input array contain a `null` element? | ⟦yes⟧ | ⟦no⟧ |

<details>
<summary>Explanation</summary>

`Arrays.asList` gives a [fixed-size view](#key). Replacement writes through to the array, and edits to array slots show up in the list. `List.of` keeps its own element references and rejects a `null` element with `NullPointerException`. Unsupported list edits throw `UnsupportedOperationException`.

</details>

<!-- sr:jcf-arrays-as-list-primitive -->
<details>
<summary>For `var xs = Arrays.asList(new int[]{1, 2, 3})`, what type does Java infer for [`xs`](#focus), and how many elements does it contain?</summary>

`List<int[]>` with [one element](#key), the entire array.

<details>
<summary>Explanation</summary>

The type parameter in `Arrays.asList(T... items)` must be a reference type. `int[]` qualifies, but `int` does not. Java does not box every element of an array for this call.

```java
int[] ids = {1, 2, 3};
List<Integer> boxed = Arrays.stream(ids).boxed().toList();
```

</details>
</details>

<!-- sr:jcf-copyof-vs-unmodifiable-view -->

What does each line print after both changes to the [original list](#focus)?

```java
var names = new ArrayList<StringBuilder>();
names.add(new StringBuilder("Jo"));
var a = List.copyOf(names);
var b = Collections.unmodifiableList(names);

names.get(0).append("e");
names.add(new StringBuilder("Sam"));

System.out.println(a);
System.out.println(b);
```

- `a` prints ⟦`[Joe]`⟧.
- `b` prints ⟦`[Joe, Sam]`⟧.

<details>
<summary>Explanation</summary>

`List.copyOf` keeps the element references present at the call. `Collections.unmodifiableList` is a [live view](#key), so it reflects later additions. Both still refer to the same mutable builder. Neither list lets the caller add or replace elements through it.

</details>

<!-- sr:jcf-collection-typed-array -->

Export [`Collection<String>`](#focus) elements into a `String[]` without supplying a buffer.

```java
Collection<String> labels = List.of("low", "high");
// Supply an array constructor reference for the result type.
String[] result = labels.toArray(⟦String[]::new⟧);
```

<details>
<summary>Explanation</summary>

`String[]::new` means `n -> new String[n]`. The no-argument `toArray()` returns an `Object[]`.

The [default implementation](#scope) calls the generator with `0` and passes that array to `toArray(T[])`. The result has the requested array type, but Java can still allocate a temporary array.

</details>

<!-- sr:jcf-collection-oversized-array -->

What does [`toArray`](#focus) do with this particular buffer?

```java
String[] buffer = {"x", "y", "z"};
String[] result = List.of("a").toArray(buffer);
```

`result == buffer` is ⟦`true`⟧. The three slots of `buffer` now hold ⟦`{"a", null, "z"}`⟧.

<details>
<summary>Explanation</summary>

If the array fits, Java reuses it. If there is spare room, Java sets [only the next slot](#key) to `null` and leaves later slots untouched. A too-small buffer causes allocation of a larger array with the same runtime component type.

</details>

# Traversal

<!-- sr:jcf-iterable-contract -->

Complete this [`Iterable`](#focus) so each enhanced `for` loop counts down from `start` to `1`.

```java
record Countdown(int start) implements Iterable<Integer> {
    // Give each loop its own traversal.
    public Iterator<Integer> ⟦iterator⟧() {
        return new Iterator<>() {
            int remaining = start;

            // Report whether another number is available.
            public boolean ⟦hasNext⟧() {
                return remaining > 0;
            }

            // Return one number or signal exhaustion.
            public Integer ⟦next⟧() {
                if (remaining <= 0) throw new NoSuchElementException();
                return remaining--;
            }
        };
    }
}
```

<details>
<summary>Explanation</summary>

`for (int n : new Countdown(3))` requests one iterator, then alternates testing and advancing. The counter belongs to the iterator, so nested loops advance independently. Calling `next()` after exhaustion must throw [`NoSuchElementException`](#warn).

</details>

<!-- sr:jcf-iterator-audit-removal -->

Remove expired sessions from an [`ArrayList`](#focus) during a single traversal. Log each expired ID before deleting that session.

```java
record Session(int id, boolean expired) {}

void purge(ArrayList<Session> sessions) {
    for (var it = sessions.iterator(); it.hasNext(); ) {
        var session = it.next();
        if (session.expired()) {
            System.out.println(session.id());
            // Delete exactly the session just visited and keep iterating.
            it.⟦remove⟧();
        }
    }
}
```

<details>
<summary>Explanation</summary>

The iterator remembers the position it just returned. It adjusts its cursor after deletion, so the element that shifted left is still visited. This also works for [consecutive matches](#key). Call `remove()` at most once per successful `next()`.

</details>

<!-- sr:jcf-arraylist-penultimate-remove -->

Trace this loop using [OpenJDK 21](#scope)'s `ArrayList.Itr`. Which letters print, and does this run throw?

```java
var letters = new ArrayList<>(List.of("A", "B", "C"));
for (String letter : letters) {
    System.out.print(letter);
    if (letter.equals("B")) letters.remove(letter);
}
```

The output is ⟦`AB`⟧. Does it throw? ⟦No.⟧ The loop stops because ⟦the iterator's cursor equals the new size, so `hasNext()` returns `false`⟧.

<details>
<summary>Explanation</summary>

After `B`, the cursor is `2`. Direct removal shifts `C` to index `1` and shrinks the size to `2`. Here is the relevant logic, simplified.

```java
boolean hasNext() { return cursor != size; }

// At the start of next()
if (modCount != expectedModCount)
    throw new ConcurrentModificationException();
```

The list increments `modCount` on removal. The iterator's `expectedModCount` still holds the old count, but the loop never calls `next()` again. [Best effort](#key) means a direct structural edit can trigger `ConcurrentModificationException` without guaranteeing detection. Do not rely on this output across implementations. The iterator's own `it.remove()` resets the cursor and updates the expected count, so it avoids this skip.

</details>

<!-- sr:jcf-snapshot-iterator -->

Which names does this [`CopyOnWriteArrayList`](#focus) iterator print, in order?

```java
var users = new CopyOnWriteArrayList<>(List.of("Ada", "Lin"));
var it = users.iterator();
users.set(0, "Jo");
users.add("Kim");
it.forEachRemaining(System.out::println);
```

It prints ⟦`Ada` then `Lin`⟧.

<details>
<summary>Explanation</summary>

The iterator holds the array in use [at creation](#key). It does not copy the array itself. An append copies $O(n)$ references into a new array, so frequent reads and rare writes suit this list. Iterator removal throws `UnsupportedOperationException`.

Other concurrent iterators can be weakly consistent. For example, an iterator over `ConcurrentHashMap` keys may see some later changes.

</details>

# Working with lists

<!-- sr:jcf-arraylist-vs-linkedlist -->
<details>
<summary>You append records to a list, then repeatedly read records at arbitrary indices. Which fits better, [`ArrayList`](#focus) or [`LinkedList`](#focus)? What does each indexed read cost?</summary>

Choose `ArrayList`. Indexed reads take $O(1)$, while `LinkedList` can take $O(n)$ to reach an index.

<details>
<summary>Explanation</summary>

`ArrayList` stores references together in an array. Appends cost amortized $O(1)$. If you expect 1,000 records, `new ArrayList<Record>(1000)` reserves space but starts at [size zero](#key). Removing index `0` costs $O(n)$ because the remaining references shift.

`LinkedList` walks nodes from the nearer end. Following pointers can cause cache misses. Relinking is cheap once an iterator is already at the right node.

</details>
</details>

<!-- sr:jcf-list-idiomatic-build-filter -->

Prepare a [mutable list](#focus) of lowercase search terms. Keep the original input unchanged.

```java
var input = List.of("Cat", "APPLE", "", "Dog");
// Start with a resizable array-backed copy.
var terms = ⟦new ArrayList<>⟧(input);

// Delete every empty string in place.
terms.⟦removeIf⟧(String::isEmpty);

// Lowercase each remaining term in place, independent of locale.
terms.⟦replaceAll⟧(s -> s.toLowerCase(Locale.ROOT));
```

<details>
<summary>Explanation</summary>

The result is `[cat, apple, dog]`. `removeIf` drops elements for which the predicate returns `true`. `replaceAll` stores each function result back into the corresponding slot. The copy and both passes take linear time for a fixed maximum term length.

</details>

<!-- sr:jcf-list-indexed-edit -->

In a resizable playlist, insert `"Ad"` immediately before the [last occurrence](#scope) of `"Intro"`. Append `"Ad"` if there is no match.

```java
void insertAd(List<String> tracks) {
    // Find the final matching index.
    int i = tracks.⟦lastIndexOf⟧("Intro");
    // Test the result Java returns when there is no match.
    if (i == ⟦-1⟧) {
        i = tracks.size();
    }
    // Insert at i without overwriting an existing track.
    tracks.⟦add⟧(i, "Ad");
}
```

<details>
<summary>Explanation</summary>

`indexOf` finds the first occurrence. Both searches return `-1` for a missing value. `add(i, x)` shifts later elements and accepts `i == size()`. `get(i)` and `set(i, x)` require an existing index. `set` returns the displaced value.

</details>

<!-- sr:jcf-list-integer-remove -->

What does the [first removal](#focus) return? How do you then remove the integer with value `1`?

```java
List<Integer> ids = new ArrayList<>(List.of(1, 20, 30));
var removed = ids.remove(1);

// Remove the first occurrence of the value 1.
boolean changed = ids.remove(⟦Integer.valueOf⟧(1));
```

`removed` is ⟦`20`⟧.

<details>
<summary>Explanation</summary>

The primitive `int` selects [`remove(int index)`](#warn), which returns the element at that index. Passing an `Integer` selects `remove(Object)`, which returns whether it found and removed a match. The final list is `[30]`.

</details>

<!-- sr:jcf-list-iterator-add -->

Trace the [`ListIterator`](#focus) after it inserts a stop. What is the route, and which stop does the next call return?

```java
var stops = new ArrayList<>(List.of("A", "C"));
var it = stops.listIterator();
it.next();
it.add("B");
var stop = it.next();
```

`stops` is ⟦`[A, B, C]`⟧. `stop` is ⟦`"C"`⟧.

<details>
<summary>Explanation</summary>

The cursor sits between elements. Insertion puts `B` before the old next element and leaves the cursor [after `B`](#key). Immediately after the insertion, `previous()` would return `B`. At that point `previousIndex()` is `1` and `nextIndex()` is `2`.

</details>

<!-- sr:jcf-list-sublist-view -->

What remains in [`jobs`](#focus) after this edit?

```java
var jobs = new ArrayList<>(List.of("a", "b", "c", "d"));
var batch = jobs.subList(1, 3);
batch.clear();
```

`jobs` now contains ⟦`[a, d]`⟧ because ⟦`batch` is backed by `jobs` and covers indices `1` and `2`⟧.

<details>
<summary>Explanation</summary>

`subList(from, to)` includes `from` and excludes `to`. To delete a range in one line, use `jobs.subList(from, to).clear()`.

While using the view, make structural edits [through the sublist](#key). If you add to or remove from the parent outside that view, the old view's behavior becomes undefined. Obtain a fresh sublist before continuing.

</details>

<!-- sr:jcf-list-reversed -->

In [Java 21+](#scope), which `List` method gives the opposite order, and what does the edit do to `log`?

```java
var log = new ArrayList<>(List.of("a", "b", "c"));
// Read newest first without sorting or allocating another list of elements.
var newest = log.⟦reversed⟧();
newest.set(0, "x");
```

`log` now contains ⟦`[a, b, x]`⟧.

<details>
<summary>Explanation</summary>

`reversed()` returns a [backed view](#key). Its first element is the original list's last. `Collections.reverse(log)` instead rearranges `log` itself.

`List` inherits both ends from `SequencedCollection`. For example, `newest.getFirst()` reads `log.getLast()`. On a mutable list with at least two elements, `removeFirst()` followed by `removeLast()` removes the two endpoints.

</details>

<!-- sr:jcf-list-natural-sort -->

Sort [`words`](#focus), a mutable `List<String>` containing only strings. Use the `List` instance method in both cases.

```java
// Use natural order without constructing or naming a comparator.
words.sort(⟦null⟧);

// Reverse natural order, using a Comparator factory.
words.sort(Comparator.⟦reverseOrder⟧());
```

<details>
<summary>Explanation</summary>

`words.sort(Comparator.naturalOrder())` makes the first choice explicit. The older static helper is `Collections.sort(words)`. Natural ordering comes from the elements' `Comparable.compareTo` method. A list sort is stable, so elements that compare equal keep their relative order.

</details>

<!-- sr:jcf-list-sort-length-ties -->

Sort `words`, a mutable `List<String>` of non-null strings, by [increasing length](#focus). Break ties using the strings' natural order.

```java
words.sort((a, b) -> {
    if (a.length() != b.length()) {
        // Compare the two lengths in ascending order.
        return ⟦Integer.compare⟧(a.length(), b.length());
    }
    // Put equal-length strings in ascending natural order.
    return a.⟦compareTo⟧(b);
});
```

<details>
<summary>Explanation</summary>

For `["pear", "cat", "ant"]` the result is `["ant", "cat", "pear"]`. These two alternatives give the same order.

```java
words.sort((a, b) -> a.length() != b.length()
    ? Integer.compare(a.length(), b.length())
    : a.compareTo(b));

words.sort(Comparator.comparingInt(String::length)
    .thenComparing(Comparator.naturalOrder()));
```

Subtracting arbitrary integers can overflow. Two string lengths are non-negative `int` values, so their difference fits in an `int`.

</details>

<!-- sr:jcf-list-null-order -->

Sort a mutable list of [customer names](#focus) alphabetically using natural string order. Put missing names after all real names.

```java
var names = new ArrayList<>(Arrays.asList("Zoe", null, "Ana"));
Comparator<String> byName = Comparator.naturalOrder();
// Wrap the existing comparator so missing names come last.
names.sort(Comparator.⟦nullsLast⟧(byName));
```

<details>
<summary>Explanation</summary>

`byName` only receives non-null strings. The wrapper handles missing names and treats two missing names as equal. With records such as `record Order(String customer) {}`, use the same comparator on the field.

```java
Comparator<String> customers = Comparator.nullsLast(byName);
orders.sort(Comparator.comparing(Order::customer, customers));
```

</details>

# Sets

<!-- sr:jcf-set-first-occurrences -->

Collect distinct IDs in [first-seen order](#scope) and report each repeat as it arrives.

```java
// Choose a hash-based set that preserves insertion order.
Set<String> seen = new ⟦LinkedHashSet⟧<>();
for (String id : List.of("b", "a", "b")) {
    // Try to insert this ID once. Enter the branch only for a repeat.
    if (⟦!seen.add⟧(id)) {
        System.out.println("Repeated " + id);
    }
}
```

<details>
<summary>Explanation</summary>

`add` returns `false` on a duplicate. The set ends as `[b, a]`. If order does not matter, `HashSet` uses a `HashMap` internally and gives no iteration-order guarantee. Both sets typically take $O(1)$ per insertion or membership test with well-distributed hashes.

</details>

<!-- sr:jcf-set-copyof-duplicates -->

What does each [set factory](#focus) do with repeated input? Give the resulting elements or the exception type.

| Expression | Result |
| --- | --- |
| `Set.of("a", "a")` | ⟦`IllegalArgumentException`⟧ |
| `Set.copyOf(List.of("a", "a"))` | ⟦a set containing just `"a"`⟧ |

<details>
<summary>Explanation</summary>

Both factories return unmodifiable sets on success. `Set.of` treats a repeated argument as a mistake. `Set.copyOf` accepts a collection with duplicates and keeps one arbitrary representative of each group of equal elements.

</details>

<!-- sr:jcf-set-algebra -->

For each row, start with a fresh mutable [set `a`](#focus) and a separate set `b`. Which method performs the operation?

| Goal | Call |
| --- | --- |
| Test whether every member of `b` is in `a` | `a.⟦containsAll⟧(b)` |
| Keep everything in either set in `a` | `a.⟦addAll⟧(b)` |
| Keep only common elements in `a` | `a.⟦retainAll⟧(b)` |
| Delete every member of `b` from `a` | `a.⟦removeAll⟧(b)` |

<details>
<summary>Explanation</summary>

The first call leaves both sets alone. The other three return whether [`a` changed](#key). To compute the intersection without changing the inputs, start with `var common = new HashSet<>(a)` and call `common.retainAll(b)`.

</details>

<!-- sr:jcf-treeset-compare-equivalence -->

Does the last insertion succeed? What does this [`TreeSet`](#focus) contain in iteration order, and how does it detect duplicates?

```java
var words = new TreeSet<String>(
    (a, b) -> Integer.compare(a.length(), b.length()));
words.add("apple");
words.add("cat");
boolean added = words.add("dog");
```

`added` is ⟦`false`⟧. Iteration yields ⟦`cat` then `apple`⟧. The tree treats two strings as duplicates when ⟦the comparator returns zero⟧.

<details>
<summary>Explanation</summary>

The supplied comparator determines both order and membership. Here [`compare("cat", "dog") == 0`](#key) because the strings have equal lengths, even though `equals` disagrees. The tree keeps the first string. Use an ordering consistent with `equals` to satisfy the general `Set` contract.

`TreeSet` implements `NavigableSet`, which extends `SortedSet`. Search, insertion and removal each take $O(\log n)$ comparisons.

</details>

<!-- sr:jcf-sortedset-view-range-error -->

For `var s = new TreeSet<>(List.of(2, 5, 8, 10))`, give the [bounds](#focus) on every integer `x` each view accepts. Include integers currently missing from `s`.

| View | Allowed `x` |
| --- | --- |
| `s.headSet(8)` | ⟦`x < 8`⟧ |
| `s.tailSet(5)` | ⟦`x >= 5`⟧ |
| `s.subSet(5, 8)` | ⟦`5 <= x < 8`⟧ |

What happens on `s.headSet(8).add(8)`? ⟦It throws `IllegalArgumentException`.⟧

<details>
<summary>Explanation</summary>

Each view writes through to the tree but enforces its range even for an existing element. `s.subSet(5, false, 8, true)` changes the range to `5 < x <= 8`. Adding `6` through this view also puts it in `s`.

</details>

<!-- sr:jcf-navigableset-api -->

Given a [`NavigableSet<Integer>`](#focus) named `s` in ascending order, find one neighbor of `x` without removing it.

| Wanted | Call |
| --- | --- |
| Greatest element strictly below `x` | `s.⟦lower⟧(x)` |
| Greatest element at most `x` | `s.⟦floor⟧(x)` |
| Least element at least `x` | `s.⟦ceiling⟧(x)` |
| Least element strictly above `x` | `s.⟦higher⟧(x)` |

<details>
<summary>Explanation</summary>

All four return `null` if no neighbor qualifies. For `{2, 5, 8}` and `x = 5`, the four results are `2, 5, 5, 8`.

For the endpoints, `first()` and `last()` read them and throw if empty. `pollFirst()` and `pollLast()` remove them and return `null` if empty. `descendingSet()` gives a reverse-order view.

</details>
