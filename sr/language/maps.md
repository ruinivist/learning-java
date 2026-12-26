# Maps

<!-- sr:java-map-sorted-hierarchy -->

⟦`NavigableMap`⟧ extends ⟦`SortedMap`⟧, and ⟦`TreeMap`⟧ implements both, ordering entries by key.

<!-- sr:java-map-factory-more-than-ten -->

When you have more than ten key–value pairs, use ⟦`Map.ofEntries(Map.entry(k1, v1), ...)`⟧ to build an unmodifiable map.

<!-- sr:java-map-put-previous-value -->

`Map.put(k, v)` returns ⟦the previous value for `k`, or `null` if there was no previous mapping⟧.

<!-- sr:java-map-backed-views -->

The three live views of a `Map<K,V>` are:

- ⟦`keySet()`⟧ → `Set<K>`
- ⟦`values()`⟧ → `Collection<V>`
- ⟦`entrySet()`⟧ → `Set<Map.Entry<K,V>>`

<!-- sr:java-map-foreach-biconsumer -->

`Map.forEach` takes a ⟦`BiConsumer`⟧ whose two arguments are ⟦the key and value⟧.

<!-- sr:java-map-enhanced-for-entries -->
<details>
<summary>What expression goes after the colon in an enhanced <code>for</code> loop over a map's key–value pairs?</summary>

`map.entrySet()`. The entry set is iterable and each element exposes `getKey()` and `getValue()`.

</details>

<!-- sr:java-map-conditional-remove -->

Remove `k` only if it's currently mapped to `expected` with ⟦`map.remove(k, expected)`⟧.

<!-- sr:java-map-compute-if-absent -->

On a mutable `Map<String, List<String>>`, create a list only when needed, then use it:

```java
groups.⟦computeIfAbsent(key, k -> new ArrayList<>())⟧.add(value);
```

<!-- sr:java-map-merge-count -->

Increment the count for `word` in a mutable `Map<String, Integer>`, using `1` as the initial count:

```java
counts.merge(word, ⟦1, Integer::sum⟧);
```

<!-- sr:java-map-equals-hashcode-contract -->
<details>
<summary>If two keys are equal by <code>equals</code>, what must be true of their hash codes? Can unequal keys share a hash code?</summary>

Equal keys must have equal hash codes. Unequal keys may share a hash code.

</details>

<!-- sr:java-hashmap-mutable-key -->
<details>
<summary>Why can <code>HashMap.get(key)</code> miss an entry after a field used by <code>key.hashCode()</code> changes, even with the original key object?</summary>

Lookup uses the key's current hash. OpenJDK's entry retains the hash computed at insertion as well as the key reference. A changed hash can keep lookup from finding that entry.

</details>

<!-- sr:java-identityhashmap-key-comparison -->

`IdentityHashMap` checks whether keys are the same object using ⟦`==`⟧.

# Edge cases

<!-- sr:java-map-null-vs-absent -->
<details>
<summary><code>HashMap.get(k)</code> returns null. How do you tell whether the map actually contains <code>k</code>?</summary>

Call `containsKey(k)`. `true` means the key is explicitly mapped to `null`.

</details>

<!-- sr:java-map-get-or-default-present-null -->

When `k` is explicitly mapped to `null` in a `HashMap`, `getOrDefault(k, fallback)` returns ⟦`null`⟧.

<!-- sr:java-map-merge-null-result-removes -->

If the remapping function passed to `map.merge(k, v, fn)` returns `null`, the map ⟦removes the mapping for `k`⟧.

<!-- sr:java-linkedhashmap-access-order -->
<details>
<summary>Which <code>LinkedHashMap</code> constructor option makes a successful <code>get(k)</code> move the entry to the most-recently-used end?</summary>

Pass `true` as the third argument, `accessOrder`, in `new LinkedHashMap<>(initialCapacity, loadFactor, true)`.

</details>

<!-- sr:java-map-values-remove -->
<details>
<summary>For a mutable <code>HashMap</code> with exactly one entry whose value equals <code>v</code>, what does <code>map.values().remove(v)</code> do?</summary>

It removes that whole mapping, including the key. `values()` is backed by the map.

</details>
