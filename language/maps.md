# Map

It follows the same heirarchy as a Set.
Map <- SortedMap <- NavigableMap

Implementations

- `HashMap` is what you will mostly need
- `LinkedHashMap` keeps an insertion order too ( LRU like )
- `IdentityHashMap`, compares key object references. AVOID unless you know what you're doing.

Creation

- similar to List or Set, `Map.of(key1, val1, key2, val2...)`
  - only 10 kv at max allowed via this way, else use the below way
- or `Map.ofEntries(Map.entry(k, v), ...)`

## Map as an interface

- `Map.Entry` is a member interface
  - defines `getKey`, `getValue` and `setValue`
  - basically entry is view onto the internals of `Map`
- return semantics -> previous value OR null
- `put(key, value)`
- `get`
- `containsKey`, `containsValue`
- `clear()`
- `putAll`

Since it's a collection the usual `remove(key)` works as well.
Same for `size()` and `isEmpty()`.

> **Correction:** `Map` does **not** extend `Collection` (or `Iterable`). It defines its own `remove(Object)`, `size()`, and `isEmpty()`.

Conditional operations

- `getOrDefault`
- `putIfAbsent`
- `remove(k, v)` -> only removes if value is same
- `replace(k, v)` -> only replace is key exists, `replace(k, oldV, newV)`
- `compute(k, fn)`, `computeifAbsent`, `computeIfPresent`
- `merge(k, v, fn)` -> insert or do an op on old value, v and then add it. Think sum.

Views

- `map.keySet()` ( set ), `map.values` ( collection ), `map.entrySet()` ( Set of Map.Entry )
  - all are VIEWS

ForEach

- `map.forEach((key, value) -> ...)`, foreach is defined at an interface level too on maps
  - Rem: for lists this foreach comes from the interface, but note for the case of map the args are not an entry rather it's a biconsumer. **A map is NOT an iterable**.

## Extensions: SortedMap and Navigable Map

keeps keys in a sorted order. `TreeMap` is the impl, internally it's a red-black tree.

Similar to set you have

- `firstKey`, `lastKey` ( remember that the sorting is on key so you have that as a suffix )
- `headMap`, `tailMap`, `subMap`
- plus all the others as a NavigableSet will have

## What makes a Key in map?

`equals` and `hashCode`. Even if you never define them explicitly, they are present at an `Object` level so you ALWAYS have some impl. It could be logically incorrect for what you're trying to do though, as the default `equals` uses reference equality.

hashcode vs equals semantics

- hashcode collisions are POSSIBLE and are permitted, it's just a perf optim
- equals is the last resort check

what a map does internally to match keys is `storedHash == hash && (storedKey == key || key.equals(storedKey))`

- basically check if hash matches for a quick skip if we can. Then do a quick reference check falling back to `equals`.
- a map internally will not store your key object reference. Rather only it's hashcode ( hence you need a good one )
  - this is also why is you use mutable keys it's possible to [lose the value of that key](https://dev.java/learn/api/collections-and-streams/collections-framework/choosing-keys/)
  - so just use immutable keys and if you really need mutable ones as a type, don't mutate them.

> **Correction:** `HashMap.Node` stores **both** the cached `hash` and the `key` reference (needed for `==`/`equals` checks and `keySet()`). Mutable keys break lookup because the stored hash stays at its insertion-time value while lookup re-hashes the mutated key.
