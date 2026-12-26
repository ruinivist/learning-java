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

<!-- sr:jcf-map-foreach-not-iterable -->

A [`Map`](#focus) is [not `Iterable`](#warn). `map.forEach` takes a ⟦`BiConsumer`⟧ of `(key, value)`, and an enhanced `for` loop iterates over ⟦`map.entrySet()`⟧.

<!-- sr:jcf-map-conditional-remove -->

Remove key `k` [only if](#scope) it is currently mapped to `expected`:

```java
⟦map.remove(k, expected)⟧;
```

<!-- sr:jcf-map-compute-if-absent -->

On a [mutable](#scope) `Map<String, List<String>>`, create a list [only when missing](#scope), then append `value`:

```java
groups.⟦computeIfAbsent(key, k -> new ArrayList<>())⟧.add(value);
```

<!-- sr:jcf-map-merge-count -->

Increment `word`'s count in a [mutable](#scope) `Map<String, Integer>`, starting at `1`:

```java
counts.merge(word, ⟦1, Integer::sum⟧);
```

<!-- sr:jcf-map-merge-null-removes -->

If the remapping function in [`map.merge(k, v, fn)`](#focus) returns [`null`](#warn), the map ⟦removes the mapping for `k`⟧.

<!-- sr:jcf-map-equals-hashcode -->
<details>
<summary>For [`Map`](#focus) keys, if `a.equals(b)` is `true`, what must hold for `hashCode()`? Can [unequal keys](#scope) share a hash code?</summary>

[Equal keys](#scope) must have [equal hash codes](#key). Unequal keys [may collide](#key); `hashCode()` narrows the lookup and `equals()` breaks ties.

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
