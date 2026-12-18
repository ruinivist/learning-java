package m04_maps;

import harness.TestSuite;
import m04_maps.MapsMastery.LruCache;
import m04_maps.MapsMastery.Status;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;

import static harness.TestSuite.*;

public final class MapsMasteryTest {

    public static void main(String[] args) {
        TestSuite suite = new TestSuite("Module 04: Maps, Compute/Merge, Entry Combinators & LRU Cache")
                .test("wordFrequencies trims, ignores null/blank, and counts accurately", () -> {
                    Map<String, Integer> freq = MapsMastery.wordFrequencies(
                            Arrays.asList(" java ", null, "map", "  ", "java", "stream", "map"));
                    assertEquals(Map.of("java", 2, "map", 2, "stream", 1), freq, "word counts");
                })
                .test("groupDistinctSortedByLength orders outer keys and deduplicates/sorts buckets", () -> {
                    NavigableMap<Integer, List<String>> grouped = MapsMastery.groupDistinctSortedByLength(
                            List.of("cat", "a", "bat", "cat", "to", "ant"));
                    assertEquals(List.of(1, 2, 3), List.copyOf(grouped.keySet()), "lengths ascending");
                    assertEquals(List.of("ant", "bat", "cat"), grouped.get(3), "bucket 3 distinct & sorted");
                })
                .test("decrementOrRemove decrements and deletes key when <= 0", () -> {
                    Map<String, Integer> inv = new HashMap<>(Map.of("apples", 5, "pears", 2));
                    assertEquals(3, MapsMastery.decrementOrRemove(inv, "apples", 2), "5 - 2 = 3");
                    assertEquals(0, MapsMastery.decrementOrRemove(inv, "pears", 5), "2 - 5 removes key");
                    assertFalse(inv.containsKey("pears"), "pears removed from map");
                    assertEquals(0, MapsMastery.decrementOrRemove(inv, "missing", 1), "absent returns 0");
                })
                .test("pruneBelowThreshold mutates map via entrySet and returns removed count", () -> {
                    Map<String, Integer> scores = new HashMap<>(Map.of("a", 10, "b", 5, "c", 20, "d", 3));
                    int removed = MapsMastery.pruneBelowThreshold(scores, 10);
                    assertEquals(2, removed, "two entries removed");
                    assertEquals(Map.of("a", 10, "c", 20), scores, "remaining entries");
                })
                .test("topEntriesByValueThenKey, transformValuesInPlace, and getOrComputeLazily", () -> {
                    Map<String, Integer> scores = new HashMap<>(Map.of("b", 50, "a", 50, "c", 80, "d", 10));
                    assertEquals(List.of(Map.entry("c", 80), Map.entry("a", 50), Map.entry("b", 50)),
                            MapsMastery.topEntriesByValueThenKey(scores, 3), "value desc then key asc");

                    MapsMastery.transformValuesInPlace(scores, v -> v + 5);
                    assertEquals(Integer.valueOf(85), scores.get("c"), "replaceAll applied");

                    Map<String, String> cache = new HashMap<>();
                    cache.put("hit", "cached");
                    cache.put("nullVal", null);
                    AtomicInteger calls = new AtomicInteger();
                    assertEquals("cached", MapsMastery.getOrComputeLazily(cache, "hit", () -> {
                        calls.incrementAndGet();
                        return "computed";
                    }), "hit returns cached");
                    assertEquals(0, calls.get(), "supplier NOT invoked on hit");

                    assertEquals("computed", MapsMastery.getOrComputeLazily(cache, "nullVal", () -> {
                        calls.incrementAndGet();
                        return "computed";
                    }), "null value recomputed via computeIfAbsent");
                    assertEquals(1, calls.get(), "supplier invoked once");
                })
                .test("buildImmutableFromEntries and safeSnapshotOfSynchronizedMap", () -> {
                    Map<String, String> cfg = MapsMastery.buildImmutableFromEntries(
                            List.of(Map.entry("host", "localhost"), Map.entry("port", "8080")));
                    assertEquals(Map.of("host", "localhost", "port", "8080"), cfg, "built via ofEntries");
                    assertThrows(IllegalArgumentException.class,
                            () -> MapsMastery.buildImmutableFromEntries(
                                    List.of(Map.entry("k", "1"), Map.entry("k", "2"))),
                            "duplicate key throws");

                    Map<String, Integer> sync = Collections.synchronizedMap(new HashMap<>(Map.of("x", 1, "y", 2)));
                    Map<String, Integer> snap = MapsMastery.safeSnapshotOfSynchronizedMap(sync);
                    assertEquals(Map.of("x", 1, "y", 2), snap, "snapshot matches");
                    assertThrows(UnsupportedOperationException.class, () -> snap.put("z", 3), "unmodifiable");
                })
                .test("invertMultiMap, lookupFloorLabel, and countAllStatuses", () -> {
                    Map<String, String> roles = new LinkedHashMap<>();
                    roles.put("alice", "admin");
                    roles.put("bob", "viewer");
                    roles.put("carol", "admin");
                    Map<String, Set<String>> inverted = MapsMastery.invertMultiMap(roles);
                    assertEquals(List.of("alice", "carol"), List.copyOf(inverted.get("admin")), "admin users");

                    NavigableMap<Integer, String> bands = new TreeMap<>(Map.of(0, "F", 60, "D", 80, "B", 90, "A"));
                    assertEquals("D", MapsMastery.lookupFloorLabel(bands, 75), "75 -> D");
                    assertEquals(null, MapsMastery.lookupFloorLabel(bands, -1), "-1 -> null");

                    EnumMap<Status, Integer> counts = MapsMastery.countAllStatuses(
                            List.of(Status.RUNNING, Status.SUCCEEDED, Status.RUNNING));
                    assertEquals(Status.values().length, counts.size(), "all statuses present");
                    assertEquals(Integer.valueOf(2), counts.get(Status.RUNNING), "RUNNING == 2");
                    assertEquals(Integer.valueOf(0), counts.get(Status.FAILED), "FAILED == 0");
                })
                .test("LruCache promotes on get/put and evicts least recently used", () -> {
                    LruCache<String, Integer> cache = new LruCache<>(2);
                    cache.put("a", 1);
                    cache.put("b", 2);
                    assertEquals(Integer.valueOf(1), cache.get("a"), "accessing 'a' promotes it");
                    assertEquals(List.of("b", "a"), cache.keysInLruToMruOrder(), "b is LRU, a is MRU");

                    cache.put("c", 3);
                    assertEquals(null, cache.get("b"), "'b' evicted");
                    assertEquals(2, cache.size(), "size capped at 2");
                    assertEquals(List.of("a", "c"), cache.keysInLruToMruOrder(), "a then c");
                });

        System.exit(suite.runAndReport() == 0 ? 0 : 1);
    }
}
