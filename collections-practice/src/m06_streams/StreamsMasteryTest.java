package m06_streams;

import harness.TestSuite;
import m06_streams.StreamsMastery.Order;
import m06_streams.StreamsMastery.Summary;

import java.util.Arrays;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static harness.TestSuite.*;

public final class StreamsMasteryTest {

    public static void main(String[] args) {
        List<Order> sample = List.of(
                new Order("o1", "alice", "books", 1200, true),
                new Order("o2", "bob", "books", 5000, false),
                new Order("o3", "alice", "tech", 3000, true),
                new Order("o4", "carol", "music", 800, false),
                new Order("o5", "bob", "tech", 3000, true),
                new Order("o6", "bob", "tech", 1200, true)
        );

        TestSuite suite = new TestSuite("Module 06: Streams, Collectors & Comparators")
                .test("sortOrders handles paid, amount, null customer, id, and null Order", () -> {
                    List<Order> input = Arrays.asList(
                            new Order("o2", "bob", "books", 5000, false),
                            null,
                            new Order("o3", null, "tech", 3000, true),
                            new Order("o1", "alice", "tech", 3000, true),
                            new Order("o0", "alice", "tech", 3000, true)
                    );
                    List<Order> sorted = StreamsMastery.sortOrders(input);
                    assertEquals("o0", sorted.get(0).id(), "first");
                    assertEquals("o1", sorted.get(1).id(), "second");
                    assertEquals("o3", sorted.get(2).id(), "third: null customer");
                    assertEquals("o2", sorted.get(3).id(), "fourth: unpaid");
                    assertEquals(null, sorted.get(4), "last: null order");
                })
                .test("totalPaidRevenueByCustomer and unmodifiablePaidCountByCategory", () -> {
                    assertEquals(Map.of("alice", 4200L, "bob", 4200L),
                            StreamsMastery.totalPaidRevenueByCustomer(sample), "paid totals");

                    Map<String, Long> counts = StreamsMastery.unmodifiablePaidCountByCategory(sample);
                    assertEquals(Map.of("books", 1L, "tech", 3L), counts, "paid counts by category");
                    assertThrows(UnsupportedOperationException.class, () -> counts.put("x", 1L), "unmodifiable");
                })
                .test("paidOrderIdsByCategoryAllKeys preserves categories with zero paid orders", () -> {
                    Map<String, Set<String>> res = StreamsMastery.paidOrderIdsByCategoryAllKeys(sample);
                    assertEquals(Set.of("books", "tech", "music"), res.keySet(), "all categories present");
                    assertEquals(Set.of("o1"), res.get("books"), "books paid");
                    assertEquals(Set.of("o3", "o5", "o6"), res.get("tech"), "tech paid");
                    assertEquals(Set.of(), res.get("music"), "music has empty set");
                })
                .test("indexLatestAmountById, partitionPaidVsUnpaidTotal, paidSummarySinglePass", () -> {
                    List<Order> dups = List.of(
                            new Order("x", "a", "c", 100, true),
                            new Order("y", "a", "c", 200, true),
                            new Order("x", "a", "c", 999, false));
                    assertEquals(Map.of("x", 999L, "y", 200L),
                            StreamsMastery.indexLatestAmountById(dups), "latest amount wins");

                    assertEquals(Map.of(true, 8400L, false, 5800L),
                            StreamsMastery.partitionPaidVsUnpaidTotal(sample), "paid vs unpaid sums");
                    assertEquals(new Summary(8400L, 4),
                            StreamsMastery.paidSummarySinglePass(sample), "4 paid orders totaling 8400");
                })
                .test("normalizeAndFlattenTags and topSpendingCustomer", () -> {
                    List<List<String>> tags = Arrays.asList(
                            Arrays.asList(" Java ", null, "streams"),
                            null,
                            Arrays.asList("  ", "JAVA", "Collections"));
                    assertEquals(List.of("collections", "java", "streams"),
                            StreamsMastery.normalizeAndFlattenTags(tags), "flattened sorted unique tags");
                    assertEquals(Optional.of("alice"),
                            StreamsMastery.topSpendingCustomer(sample), "alice and bob tied, alice < bob");
                })
                .test("intArrayStats, firstIndexByWord, joinQuotedBracketed, expandPositiveCopies", () -> {
                    IntSummaryStatistics stats = StreamsMastery.intArrayStats(new int[]{2, 4, 6, 8});
                    assertEquals(4L, stats.getCount(), "count");
                    assertEquals(20L, stats.getSum(), "sum");
                    assertEquals(2, stats.getMin(), "min");
                    assertEquals(8, stats.getMax(), "max");
                    assertEquals(5.0, stats.getAverage(), 1e-9, "avg");

                    assertEquals(Map.of("a", 0, "b", 1, "c", 3),
                            StreamsMastery.firstIndexByWord(List.of("a", "b", "a", "c", "b")),
                            "first index via IntStream.range");

                    assertEquals("[\"alpha\", \"beta\"]",
                            StreamsMastery.joinQuotedBracketed(Arrays.asList("alpha", null, "beta")),
                            "quoted joining");

                    assertEquals(List.of(2, 2, 3, 3, 3),
                            StreamsMastery.expandPositiveCopies(Arrays.asList(2, null, 0, -1, 3)),
                            "mapMulti expansion");
                });

        System.exit(suite.runAndReport() == 0 ? 0 : 1);
    }
}
