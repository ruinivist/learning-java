# Creating and updating maps

<!-- sr:jcf-map-factory-limit -->

`Map.of` accepts at most ⟦10⟧ key–value pairs. Use the [unmodifiable factory](#focus) that also works for a longer list of pairs.

```java
// Build the map from individual entries.
var ports = Map.⟦ofEntries⟧(
    Map.entry("http", 80),
    Map.entry("https", 443)
);
```

<details>
<summary>Explanation</summary>

`Map.of("http", 80, "https", 443)` works for this short example. Both factories reject duplicate keys with `IllegalArgumentException`. Neither promises an iteration order. Use `new HashMap<>(ports)` if you need to edit the mappings.

</details>

<!-- sr:jcf-map-null-rules -->

Which positions in each [`Map`](#focus) accept [`null`](#focus) on insertion? Assume [natural ordering](#scope) for `TreeMap`.

| Map | Key | Value |
| --- | --- | --- |
| `HashMap` | ⟦yes⟧ | ⟦yes⟧ |
| `TreeMap` | ⟦no⟧ | ⟦yes⟧ |
| `ConcurrentHashMap` | ⟦no⟧ | ⟦no⟧ |
| `Map.of` | ⟦no⟧ | ⟦no⟧ |

<details>
<summary>Explanation</summary>

A forbidden `null` throws [`NullPointerException`](#warn). `HashMap` allows one `null` key and any number of `null` values.

`TreeMap` orders keys (not values), so natural ordering rejects `null` keys while still allowing `null` values; an explicit null-handling comparator can allow `null` keys too. `ConcurrentHashMap` forbids `null` so `get(k)` returning `null` unambiguously means absent under concurrency. Collection element rules live in `collections.md`.

</details>

<!-- sr:jcf-map-null-vs-absent -->

`seats.get(key)` returns `null` for both keys. How can you test whether the key was present [before the write](#scope)? What does the loop print?

```java
var seats = new HashMap<String, String>();
seats.put("A", null);

for (String key : List.of("A", "B")) {
    // Test whether this key already has a mapping, even with no seat.
    boolean known = seats.⟦containsKey⟧(key);
    String label = seats.getOrDefault(key, "unknown");
    String old = seats.put(key, "12C");
    System.out.println(known + " / " + label + " / " + old);
}
```

- For `"A"`, initially mapped to `null`, the output is ⟦`true / null / null`⟧.
- For `"B"`, initially absent, the output is ⟦`false / unknown / null`⟧.

<details>
<summary>Explanation</summary>

`getOrDefault` substitutes the fallback only for an absent key. `put` returns the previous value, or `null` if there was no mapping. After `put`, both keys exist, so checking then loses the distinction.

</details>

<!-- sr:jcf-map-conditional-updates -->

Change a job's status only if its [current value matches](#scope) the expected status. Use one `Map` call for each transition.

```java
Map<Integer, String> jobs = new HashMap<>();
jobs.put(7, "queued");

// Change job 7 to running only if it is still queued.
boolean started = jobs.⟦replace⟧(7, "queued", "running");

// Delete job 7 only if it is still running.
boolean cleared = jobs.⟦remove⟧(7, "running");
```

<details>
<summary>Explanation</summary>

Both calls return `false` and leave the mapping alone if the key is missing or the value differs. With `replace(k, newValue)`, any existing value qualifies. Plain `Map` does not guarantee atomicity across threads. Use a concurrent implementation with the required guarantees for shared state.

</details>

<!-- sr:jcf-map-put-vs-compute-absent -->

Group files by extension in [one pass](#scope). Allocate a new list only when the extension has no usable list yet.

```java
record FileInfo(String name, String extension) {}

Map<String, List<String>> group(List<FileInfo> files) {
    Map<String, List<String>> groups = new HashMap<>();
    for (var file : files) {
        // Reuse the list or create and store one, then append the name.
        groups.⟦computeIfAbsent⟧(file.extension(), k -> new ArrayList<>())
              .add(file.name());
    }
    return groups;
}
```

<details>
<summary>Explanation</summary>

The lambda runs only for an absent key or a `null` value. `putIfAbsent(key, new ArrayList<>())` evaluates the constructor on every call, even when the key already has a list. It also returns the previous value, which can be `null` when you need the new list.

</details>

<!-- sr:jcf-map-word-count -->

Count each word in one pass with [one map update](#scope) per occurrence.

```java
Map<String, Integer> counts = new HashMap<>();
for (String word : List.of("tea", "rice", "tea")) {
    // Start at 1 or add 1 to the stored count using an Integer method reference.
    counts.⟦merge⟧(word, 1, ⟦Integer::sum⟧);
}
```

<details>
<summary>Explanation</summary>

The first `"tea"` installs `1`. For the next `"tea"`, `merge` passes the old count and the incoming `1` to the combining function and stores `2`. The function receives [two values](#key), with no key argument.

</details>

<!-- sr:jcf-map-compute-merge-nulls -->

Update an existing [shopping cart](#focus) in one call. Ignore a missing quantity. Delete the line when the customer removes the last item.

```java
Map<String, Integer> cart = new HashMap<>();
cart.put("tea", 1);

// Run the update only for a product with a stored quantity.
cart.⟦computeIfPresent⟧("tea", (sku, qty) -> {
    // Signal that the mapping should disappear when the count reaches zero.
    if (qty == 1) return ⟦null⟧;
    return qty - 1;
});
```

<details>
<summary>Explanation</summary>

Here `"tea"` disappears. For a mutable `HashMap`, a non-null callback result is always stored. These are the rules for deciding when to call the function and what a `null` result means.

| Method | When the function runs and what it receives | Function returns `null` |
| --- | --- | --- |
| `computeIfAbsent` | Missing or null value, receives `key` | Leave the key as it was, including an existing null mapping |
| `computeIfPresent` | Non-null value, receives `key, old` | Remove the mapping |
| `compute` | Always, receives `key, old` with `old == null` for absence or a null value | Remove any mapping, leave absence unchanged |
| `merge` | Non-null old value, receives `old, incoming` | Remove the mapping |

If a callback is skipped, `computeIfAbsent` and `computeIfPresent` leave the map alone. `merge` installs the incoming value directly for an absent key or a null value. That incoming value and all four callback objects must be non-null.

</details>

# Traversal and indexing

<!-- sr:jcf-map-backed-views -->

Choose the three [`Map` accessors](#focus) for a mutable order book. Then predict the effect of the final line.

```java
Map<Integer, String> orders = new HashMap<>();
orders.put(7, "paid");
orders.put(8, "open");

// Get all order IDs.
Set<Integer> ids = orders.⟦keySet⟧();
// Get all statuses, including repeats.
Collection<String> states = orders.⟦values⟧();
// Get each ID together with its status.
Set<Map.Entry<Integer, String>> rows = orders.⟦entrySet⟧();

states.remove("paid");
```

The IDs left in `ids` are ⟦just `8`⟧.

<details>
<summary>Explanation</summary>

All three are [backed views](#key). Removing one status removes one entire matching mapping. If several IDs have that status, `remove` removes only one, with no specified choice for a `HashMap`.

`containsValue` can scan the table in $O(\text{capacity} + \text{size})$ time. Searching by key usually takes $O(1)$ with well-distributed hashes.

</details>

<!-- sr:jcf-map-entry-set-value -->

Apply a discount only to matching products during [`HashMap` traversal](#scope). Work through the current entry.

```java
var prices = new HashMap<>(Map.of("tea", 500, "rice", 800));
for (var entry : prices.entrySet()) {
    if (entry.getKey().equals("tea")) {
        // Write the discounted price back through this entry.
        entry.⟦setValue⟧(entry.getValue() - 50);
    }
}
```

<details>
<summary>Explanation</summary>

The price of tea is now `450`. A `HashMap` iterator's entry updates the mapping and returns the old value. This operation is [optional](#scope) on `Map.Entry`. For example, `Map.entry("tea", 500).setValue(450)` compiles but throws `UnsupportedOperationException`.

</details>

<!-- sr:jcf-map-foreach -->

Print each airport code and city with [`Map.forEach`](#focus). Complete the lambda's parameter list.

```java
Map<String, String> cities = Map.of("JFK", "New York", "LHR", "London");
// Bind the airport code and city in the order supplied by the map.
cities.forEach(⟦(code, city)⟧ ->
    System.out.println(city + " (" + code + ")"));
```

<details>
<summary>Explanation</summary>

The callback is a `BiConsumer<K,V>`. It receives [key first](#key) and value second, even though this line prints the city first. One output line is `New York (JFK)`. A lambda that takes just one entry will not compile here.

</details>

<!-- sr:jcf-map-collect-duplicates -->

Index products by SKU with [`Collectors.toMap`](#focus). The stream is ordered. Keep the later product when two products have the same SKU.

```java
record Product(String sku, int price) {}

Map<String, Product> index(List<Product> products) {
    return products.stream().collect(Collectors.toMap(
        Product::sku,
        Function.identity(),
        // Supply a two-argument lambda that keeps the later product.
        ⟦(first, later) -> later⟧
    ));
}
```

<details>
<summary>Explanation</summary>

The two-argument collector throws [`IllegalStateException`](#warn) for duplicate keys. The third argument combines conflicting values. Without a supplier, there is no guarantee of `HashMap` or of iteration order. A fourth argument such as `LinkedHashMap::new` chooses the result implementation.

</details>

# Keys and ordering

<!-- sr:jcf-map-equals-hashcode -->

If `a.equals(b)` is true, their hash codes must ⟦be equal⟧. Can unequal keys share a hash code? ⟦Yes.⟧

Complete the [OpenJDK 21 `HashMap`](#focus) test for a candidate node. `hash` and `storedHash` are the mixed hashes.

```java
// Test the candidate hash against the lookup hash.
boolean match = ⟦storedHash == hash⟧
    // After the identity check, test equality safely for any lookup key.
    && (storedKey == key || (⟦key != null && key.equals(storedKey)⟧));
```

<details>
<summary>Explanation</summary>

A `HashMap.Node` stores [both `hash` and `key`](#key), along with the value and a link to the next node. Different keys can collide, so a hash match alone is insufficient. Two null keys pass the reference check.

Override `hashCode` consistently when overriding `equals`. `Object` defaults to reference equality. `IdentityHashMap` deliberately uses reference equality even for types that override `equals`.

</details>

<!-- sr:jcf-map-lookup-mutable-key -->

What does this [OpenJDK 21 `HashMap`](#focus) print after the list changes? Why does it behave that way even though `get` receives the same object used by `put`?

```java
var key = new ArrayList<>(List.of("tea"));
var prices = new HashMap<List<String>, Integer>();
prices.put(key, 500);
key.add("large");
System.out.println(prices.get(key));
```

It prints ⟦`null`⟧ because ⟦the list's hash changed while the entry still carries the insertion-time hash⟧.

<details>
<summary>Explanation</summary>

Changing a key in a way that affects equality makes map behavior unspecified. The original object can still be present in the map while lookup follows a different bucket. Use immutable keys, or remove the mapping before editing the key and reinsert it afterward.

</details>

<!-- sr:jcf-map-price-history -->

A price applies from its timestamp until the next change. Find the price at time `t`, using the most recent change [at or before `t`](#scope).

```java
// Choose the standard tree implementation ordered by timestamp.
NavigableMap<Integer, Integer> prices = new ⟦TreeMap⟧<>();
prices.put(9, 120);
prices.put(12, 150);

int t = 11;
// Fetch the qualifying timestamp and price together, or null if none exists.
var change = prices.⟦floorEntry⟧(t);
Integer price = change == null ? null : change.getValue();
```

<details>
<summary>Explanation</summary>

The result is `120`. `floorEntry` finds the greatest qualifying key and returns its mapping. `floorKey` returns only the timestamp. Use `firstKey()` and `lastKey()` for the extremes, or `subMap(9, true, 12, false)` for the range from `9` up to but excluding `12`.

`NavigableMap` extends `SortedMap`. `TreeMap` uses a red–black tree ordered by key, with $O(\log n)$ lookup and update costs.

</details>

<!-- sr:jcf-linkedhashmap-lru -->

Build a [least recently used cache](#focus) with a positive limit of `cap` entries. A successful read must refresh the entry.

```java
Map<String, String> cache(int cap) {
    return new LinkedHashMap<String, String>(
        // Use access order so a hit moves the entry to the newest end.
        16, 0.75f, ⟦true⟧) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            // Evict only if this insertion took the cache over its limit.
            return ⟦size() > cap⟧;
        }
    };
}
```

<details>
<summary>Explanation</summary>

With capacity `2`, put `A`, put `B`, read `A`, then put `C`. The cache evicts [`B`](#key). Default insertion order would evict `A`. The hook runs after insertion, so `>=` would evict an entry one insertion too early. The constructor's `16` controls the initial table size, independent of the eviction limit.

</details>
