# Collections Framework

What is it? Set of interfaces that models the different ways of storing data in different types of containers.

Two main categories

- collections: storing objects and iterating over them, `Collection` extends `Iterable`
- maps: key and values, `Map` interface

Subcategory: `Queue` extends `Collection`
Side Category: `Iterator`, treat it like a helper.

@agent: we should have a cloze on how JCF ( java collections framework ) organises it's core interfaces.

What you should NOT use

- `Vector` and `Stack`, older classes, just use `ArrayList` and `ArrayDeque` instead
- `Hashtable`, use `HashMap` instead.

## Collections interface

`Iterable` is the root. The following has all collection **interfaces**.

```mermaid
graph BT
    Collection --> Iterable
    List --> Collection
    Set --> Collection
    SortedSet --> Set
    NavigableSet --> SortedSet

    style Iterable fill:#fff,stroke:#8bc34a,stroke-width:2px,color:#333
    style Collection fill:#fff,stroke:#3b6cc4,stroke-width:2px,color:#333
    style List fill:#fff,stroke:#3b6cc4,stroke-width:2px,color:#333
    style Set fill:#fff,stroke:#3b6cc4,stroke-width:2px,color:#333
    style SortedSet fill:#fff,stroke:#3b6cc4,stroke-width:2px,color:#333
    style NavigableSet fill:#fff,stroke:#3b6cc4,stroke-width:2px,color:#333

    linkStyle 0 stroke:#8bc34a,stroke-width:2px
    linkStyle 1,2,3,4 stroke:#3b6cc4,stroke-width:2px

```

### Operations defined by the `Collection` interface

For elements

- `add(elem)`, returns `bool` on if it was added
  - invariant: once you do this, a `contains(elemt)` MUST be `true` else it'll raise
  - possible throws `UnsupportedOperationException`, `NullPointerException`, `ClassCastException`, `IllegalArgumentException` ( know what is what here )
- `remove(elem)`, same semantics except for removing.

For other collections

- `containsAll`, `addAll`, `removeAll`, relate with inclusion, union and compleement/
- `retainAll` -> intersection
- return semantics -> true if collection was modified at all

> The type of element or collection can be ANYTHING, using contains String for an int collection will just be ALWAYS false but compiler will not complain, IDE might as it's almost always wrong.

For self

- `size`, `isEmpty`

Converting to plain array

- `toArray()` -> gives you `Object[]`, AVOID
- `toArray(new String[0])`, the pre-sized array is discarded if the size is less and you get a new one instead. If oversizes, just the NEXT element is nulll and the rest of the original array remains AS IS. ( if you do new the default value whatever it is remains in the rest of the array ), AVOID
- `toArray(LAMDBA here)`, PREFER, this is the `Streams` way and does not make a throwaway array, lambda can be
  - `(size -> new String[size])`
  - `String[]::new`, `::` is a `method reference operator`, and just return a reference to the contructor `new` of the array.

> **Correction:** Default `Collection.toArray(IntFunction)` calls `generator.apply(0)` and delegates to `toArray(T[])`, so it does not guarantee avoiding a temporary array. Prefer `String[]::new` for readability and type clarity.

Filtering

- collection level -> `removeIf(Predicate)`, PREFER for a collection
- iterator level -> you can do it in a loop and call `remove` on the iterator guarded by an if check `iter.remove()`
  - AVOID as you can't do a for each loop. Must then use an `iter.hasNext()` loop
  - WHAT if you use the collection level remove? throws `ConcurrentModificationException`.

_KNOWLEDGE CHECK_

- ArrayList has a 2nd last element quirk with iterator level remove. It skips the last element.
- What about concurrent iterators? "Snapshot" like behavior so you see the elements as they were when the iteration started ( won't see any updates till it ends ).

> **Correction:**
> - **Penultimate-element skip:** caused by **direct `list.remove(...)`** inside an iterator/`for-each` loop, not `it.remove()` (which updates `cursor` and `expectedModCount`).
> - **Concurrent iterators:** snapshot behavior is specific to implementations like `CopyOnWriteArrayList`. Concurrent iterators in general can be weakly consistent (e.g., `ConcurrentHashMap`).

Iterating over elements

- `for-each` -> for(T elem: Collection)`
- using an iterator, `for(Iterator<T> iter = coll.iterator(); iter.hasNext();)`

### Iterable as an interface

```java
class Whatever implements Iterable<Integer> {
    @Override
    public Iterator<Integer> iterator() {
        return new Iterator<>() {

            @Override
            public boolean hasNext() {
            }

            public Integer next() {
            }
        };
    }
}
```

# List interface

Has two implementations

- `ArrayList`
- `LinkedList` - remeber pointer chasing and cpu cache misses

What List interace adds over collection

- index access
  - `add(index, element)`, `get(index)`, `set(index, elem)`, `remove(index)`
  - `IndexOutOfBoundsException`
  - find? `indexOf(elem)`, `lastIndexOf(elem)`, missing is -1 return
  - `addAll(idx, collection)`
- `subList(start, end)`, invalid throws out of bounds exception. This is a VIEW so any ops to modify will modify the original as well.
- `reversed()` a list VIEW

Sorting

- older way was `Collections.sort(null)`, but now sort is part of the `List` interface
  - null will need the elements to be `Comparable`, can also do `Comparator.naturalOrder` to avoid null in code

> **Correction:** The older static helper is `Collections.sort(list)` (not `Collections.sort(null)`). The instance method is `list.sort(null)`.

`ListIterator` extends `Iterator` adding

- `hasPrevious` and `previous`
- `nextIndex()` and `previousIndex()`
- `add(elem)` will insert BEFORE the `next()` element.

Creating a list

- `List<can ignore type here as will be inferred>.of(1, 2, 3)` -> returns an unmodifiable list
- you need to instead do `new ArrayList<>(List.of(1, 2, 3));`
  - iterates over whole list twice
  - copying is shallow ( obj references ) so that is fine
- `new ArrayList<T>(initial size)`

# Set interface

No new methods added over collections interace. `HashSet` is the concrete impl ( which internally is backed by a `HashMap` ). `HashSet` just adds behavior of no duplicates. No iteration order guarantees ( impl chooses ).

## SortedSet interface

keeps elems sorted per some order, concrete impl is a `TreeSet`
iteration order is sorter iteration

- you can provide a `Comparator` or have the elements be `Comparable`, if you do both, naturally the explicit `Comparator` is preferred.

What `SortedSet` adds?

- `first()`, `last()`
- `headSet(toElem)` -> subset with elems < toElem
  - `tailSet(fromElem)` -> subset with elems >= fromElem
  - `subet(from, To)` -> merged behavior ^
  - these args need not be part of the set
  - returned values are VIEWS, and remember the limits they were built with so can't add something to them
    that breaks those limits ( `IllegalArgumentException` )

## NavigableSet

Extensions to SortedSet. The same `TreeSet` is also a `NavigableSet` ( was retrofitted ).

- subet funcs have additional args for limit control ( inclusive, exclusive )
- new methods
  - `ceiling(elem)`, first >= elem
  - `floor(elem)`, last <= elem
  - `lower(elem)` last < elem
  - `higher(elem)` first > elem
  - `pollFirst()` and `pollLast`, remove and return

Additions to iteration

- `descendingIterator` to get an iterator or `descendingSet` to get a VIEW in descending order.

# Creating collections

The two main types, `List` and `Set` have a `.of(comma sep elements)`

- what impl do I get in return if I use the interfaces?
  - depends on number of elements, MUST NOT rely on this
  - unmodifiable
  - no nulls allowed
  - `Set` will throw if you put in duplicates at this stage
- what if you already have elements in a collection and want unmodifiable copy?
  - `List.copyOf` or `Set.copyOf` will MAKE A COPY
  - `Collections.unmodifiableList(strings);` if you just want a VIEW
- wrapping

TODO: `Arrays` class, `Colelections` class helpers
TODO: [This](https://dev.java/learn/api/collections-and-streams/collections-framework/arraylist-vs-linkedlist/) is a slight discusion over the internals of `ArrayList` vs `LinkedList`.
