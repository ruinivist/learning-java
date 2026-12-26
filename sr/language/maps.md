# Maps

<!-- sr:jcf-map-sorted-hierarchy -->

The [sorted map hierarchy](#focus) mirrors sets: ⟦`NavigableMap`⟧ extends ⟦`SortedMap`⟧, and ⟦`TreeMap`⟧ implements both as a [red–black tree](#key) ordered by key.

<!-- sr:jcf-map-implementations -->

Match each of the [three](#scope) common [`Map`](#focus) implementations to its key behavior:

- General-purpose hash table: ⟦`HashMap`⟧
- Keeps insertion (or access) order: ⟦`LinkedHashMap`⟧
- Compares keys by reference (`==`): ⟦`IdentityHashMap`⟧

<!-- sr:jcf-map-factory-limit -->

[`Map.of`](#focus) accepts at most ⟦`10`⟧ key–value pairs; for more, build an [unmodifiable map](#key) with ⟦`Map.ofEntries(Map.entry(k, v), ...)`⟧.

<!-- sr:jcf-map-put-return -->

[`Map.put(k, v)`](#focus) returns ⟦the previous value for `k`, or `null` if there was no prior mapping⟧.

<!-- sr:jcf-map-backed-views -->

Name the [three](#scope) [live views](#key) of a [`Map<K,V>`](#focus):

- ⟦`keySet()`⟧ → `Set<K>`
- ⟦`values()`⟧ → `Collection<V>`
- ⟦`entrySet()`⟧ → `Set<Map.Entry<K,V>>`

<!-- sr:jcf-map-values-remove -->
<details>
<summary>On a [mutable](#scope) `HashMap` with one entry whose value equals `v`, what does [`map.values().remove(v)`](#focus) do?</summary>

It removes the [entire mapping](#warn), including its key. `values()` is a [live view](#key) backed by the map.

</details>

<!-- sr:jcf-map-entry-set-value -->

During traversal of a [`HashMap`](#scope)'s `entrySet()`, update the current mapping's value [in place](#key) with:

```java
entry.⟦setValue(newValue)⟧;
```

Support for `setValue` is [optional](#scope) for general `Map.Entry` implementations.

<!-- sr:jcf-map-idiomatic-ops -->

Complete these [idiomatic `Map`](#focus) operations (`Map` is [not `Iterable`](#warn)):

```java
// create list when absent or null, then append value
groups.⟦computeIfAbsent⟧(key, k -> new ArrayList<>()).add(value);

// increment word count from 1 using an Integer method reference
counts.merge(word, ⟦1, Integer::sum⟧);

// remove key only if currently mapped to expected
map.⟦remove⟧(k, expected);

// forEach takes a ⟦BiConsumer⟧ of (key, value)
map.forEach((k, v) -> System.out.println(k + "=" + v));

// enhanced for over key-value pairs
for (var entry : ⟦map.entrySet()⟧) { }
```

<!-- sr:jcf-map-put-vs-compute-absent -->
<details>
<summary>When populating a map of lists, why prefer [`computeIfAbsent`](#focus) over [`putIfAbsent(k, new ArrayList<>())`](#warn)?</summary>

`putIfAbsent` evaluates its argument [eagerly](#warn) and allocates a throwaway list even when `k` is already mapped to a [non-null list](#scope). `computeIfAbsent` runs the lambda [lazily](#key) only when `k` is absent or mapped to `null`.

</details>

<!-- sr:jcf-map-compute-merge-nulls -->

Fill in the [three](#scope) [`Map` computation `null` rules](#focus):

| Case | Effect on map |
| --- | --- |
| `computeIfAbsent(k, fn)` where `fn` returns `null` | ⟦no new mapping is added⟧ |
| `merge(k, v, fn)` where `k` is absent or mapped to `null` | ⟦installs `v` without calling `fn`⟧ |
| `merge(k, v, fn)` where `fn` returns `null` | ⟦removes the mapping for `k`⟧ |

<!-- sr:jcf-map-equals-hashcode -->
<details>
<summary>For [`HashMap`](#scope) keys, if `a.equals(b)` is `true`, what must hold for `hashCode()`? Can [unequal keys](#scope) share a hash code?</summary>

[Equal keys](#scope) must have [equal hash codes](#key). Unequal keys [may collide](#key); `hashCode()` narrows the bucket lookup and `equals()` breaks ties.

</details>

<!-- sr:jcf-map-lookup-mutable-key -->
<details>
<summary>Why can [`HashMap.get(key)`](#focus) [miss an entry](#warn) after mutating a field used by `key.hashCode()`, even with the original key reference?</summary>

The entry retains the [hash computed at insertion](#key), while lookup hashes the key's [current state](#warn). A changed hash can look in the wrong bucket.

</details>

<!-- sr:jcf-map-null-vs-absent -->
<details>
<summary>[`HashMap.get(k)`](#focus) returns [`null`](#warn). How do you distinguish an [absent key](#scope) from one [mapped to `null`](#scope), and what does `getOrDefault(k, fallback)` return in the second case?</summary>

Check [`containsKey(k)`](#key) (`true` means explicitly mapped to `null`). In that case, `getOrDefault(k, fallback)` returns [`null`](#warn), not `fallback`.

</details>

<!-- sr:jcf-linkedhashmap-lru -->

To build a bounded [LRU cache](#key) of size `cap` with [`LinkedHashMap`](#focus):

```java
// 3rd arg enables accessOrder (get moves entry to end)
new LinkedHashMap<>(initialCapacity, loadFactor, ⟦true⟧) {
    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        // runs after insertion; evict when over cap
        return ⟦size() > cap⟧;
    }
}
```

<details>
<summary>Explanation</summary>

`removeEldestEntry` runs [after insertion](#scope), so `size() >= cap` would evict [one entry too early](#warn).

</details>
