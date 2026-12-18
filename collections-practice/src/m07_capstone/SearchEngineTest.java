package m07_capstone;

import harness.TestSuite;
import m07_capstone.SearchEngine.TermFrequency;

import java.util.List;

import static harness.TestSuite.*;

public final class SearchEngineTest {

    public static void main(String[] args) {
        TestSuite suite = new TestSuite("Module 07 (Capstone): Search & Analytics Engine")
                .test("intersectSorted and unionSorted merge primitive sorted posting arrays", () -> {
                    assertArrayEquals(new int[]{2, 5},
                            SearchEngine.intersectSorted(new int[]{1, 2, 4, 5, 8}, new int[]{2, 3, 5, 9}),
                            "intersection");
                    assertArrayEquals(new int[]{1, 2, 3, 4, 5, 8, 9},
                            SearchEngine.unionSorted(new int[]{1, 2, 4, 5, 8}, new int[]{2, 3, 5, 9}),
                            "union deduplicated");
                    assertArrayEquals(new int[]{},
                            SearchEngine.intersectSorted(new int[]{}, new int[]{1, 2}),
                            "empty intersection");
                })
                .test("indexDocument, searchAnd ranking, and re-index cleanup", () -> {
                    SearchEngine engine = new SearchEngine(2);
                    engine.indexDocument(10, "Java Collections and Arrays!", 5);
                    engine.indexDocument(3, "Java Streams mastery", 10);
                    engine.indexDocument(7, "Arrays and Streams in Java", 10);

                    // Both 3 and 7 contain "java" and "streams" with weight 10; 3 < 7
                    assertEquals(List.of(3, 7),
                            engine.searchAnd(List.of("Java", "STREAMS"), 5),
                            "ranked by weight desc then docId asc");

                    // Re-index doc 3 without "streams"
                    engine.indexDocument(3, "Java only now", 10);
                    assertEquals(List.of(7),
                            engine.searchAnd(List.of("java", "streams"), 5),
                            "stale token removed on re-index");
                })
                .test("removeDocument cleans up postings and invalidates cache", () -> {
                    SearchEngine engine = new SearchEngine(4);
                    engine.indexDocument(1, "alpha beta", 1);
                    engine.indexDocument(2, "alpha gamma", 2);
                    assertEquals(List.of(2, 1), engine.searchAnd(List.of("alpha"), 2), "before remove");

                    assertTrue(engine.removeDocument(2), "doc 2 removed");
                    assertFalse(engine.removeDocument(2), "second remove returns false");
                    assertEquals(List.of(1), engine.searchAnd(List.of("alpha"), 2), "cache invalidated on remove");
                })
                .test("LRU query cache tracks hits, capacity, and canonical keys", () -> {
                    SearchEngine engine = new SearchEngine(2);
                    engine.indexDocument(1, "java map set", 1);
                    engine.indexDocument(2, "java list", 2);

                    engine.searchAnd(List.of("java", "map"), 5);
                    engine.searchAnd(List.of("MAP", "java", "map"), 5); // canonicalized -> cache hit!
                    assertEquals(1, engine.cacheHits(), "canonical query hits cache");
                    assertEquals(1, engine.cacheSize(), "one cached entry");

                    engine.searchAnd(List.of("java"), 5);
                    engine.searchAnd(List.of("list"), 5); // capacity 2 -> evicts ("java","map")
                    assertEquals(2, engine.cacheSize(), "cache bounded at 2");
                })
                .test("topFrequentTerms ranks by docFrequency desc then term asc", () -> {
                    SearchEngine engine = new SearchEngine(2);
                    engine.indexDocument(1, "java java arrays", 1); // java counted once for doc 1!
                    engine.indexDocument(2, "java maps", 1);
                    engine.indexDocument(3, "arrays maps", 1);

                    // doc frequencies: arrays=2, java=2, maps=2
                    assertEquals(List.of(
                            new TermFrequency("arrays", 2),
                            new TermFrequency("java", 2)),
                            engine.topFrequentTerms(2),
                            "top 2 tie-broken alphabetically");
                })
                .test("allowRequest enforces per-client sliding window rate limit", () -> {
                    SearchEngine engine = new SearchEngine(2);
                    assertTrue(engine.allowRequest("u1", 100, 2, 1000), "1st allowed");
                    assertTrue(engine.allowRequest("u1", 500, 2, 1000), "2nd allowed");
                    assertFalse(engine.allowRequest("u1", 900, 2, 1000), "3rd rejected inside window");
                    assertTrue(engine.allowRequest("u2", 900, 2, 1000), "separate client allowed");
                    assertTrue(engine.allowRequest("u1", 1100, 2, 1000), "ts=100 evicted at 1100");
                });

        System.exit(suite.runAndReport() == 0 ? 0 : 1);
    }
}
