package m02_lists;

import harness.TestSuite;
import m02_lists.ListsMastery.MinMax;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;

import static harness.TestSuite.*;

public final class ListsMasteryTest {

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void insertRawInteger(List list) {
        list.add(123);
    }

    public static void main(String[] args) {
        TestSuite suite = new TestSuite("Module 02: Lists, SubLists, Iterators & Collections")
                .test("removeConsecutiveDuplicates works on LinkedList and preserves nulls cleanly", () -> {
                    List<String> ll = new LinkedList<>(Arrays.asList("a", "a", null, null, "b", "a", "a"));
                    ListsMastery.removeConsecutiveDuplicates(ll);
                    assertEquals(Arrays.asList("a", null, "b", "a"), ll, "consecutive duplicates removed");
                })
                .test("normalizeAndCollapseAdjacent trims, drops blanks/nulls, and collapses", () -> {
                    List<String> list = new ArrayList<>(Arrays.asList("  hi ", null, "hi", "  \t ", "bye  ", "bye", "hi"));
                    ListsMastery.normalizeAndCollapseAdjacent(list);
                    assertEquals(List.of("hi", "bye", "hi"), list, "normalized and collapsed");
                })
                .test("reverseSliceInPlace and deleteRangeInPlace mutate via subList", () -> {
                    List<Integer> nums = new ArrayList<>(List.of(10, 20, 30, 40, 50));
                    ListsMastery.reverseSliceInPlace(nums, 1, 4);
                    assertEquals(List.of(10, 40, 30, 20, 50), nums, "middle slice reversed");

                    List<String> words = new ArrayList<>(List.of("a", "b", "c", "d", "e"));
                    ListsMastery.deleteRangeInPlace(words, 1, 4);
                    assertEquals(List.of("a", "e"), words, "range deleted");
                })
                .test("rotateInPlace, moveElementViaSublistRotate, and swapInPlace", () -> {
                    List<String> items = new ArrayList<>(List.of("A", "B", "C", "D", "E"));
                    ListsMastery.rotateInPlace(items, 2);
                    assertEquals(List.of("D", "E", "A", "B", "C"), items, "rotated right by 2");

                    List<String> seq = new ArrayList<>(List.of("A", "B", "C", "D", "E"));
                    ListsMastery.moveElementViaSublistRotate(seq, 3, 1);
                    assertEquals(List.of("A", "D", "B", "C", "E"), seq, "moved D from 3 to 1");

                    ListsMastery.moveElementViaSublistRotate(seq, 1, 4);
                    assertEquals(List.of("A", "B", "C", "E", "D"), seq, "moved D from 1 to 4");

                    ListsMastery.swapInPlace(seq, 0, 4);
                    assertEquals(List.of("D", "B", "C", "E", "A"), seq, "swapped ends");
                })
                .test("findSublistFirstAndLast, repeatedImmutable, replaceNullsInPlace", () -> {
                    List<Integer> src = List.of(1, 2, 3, 2, 3, 4);
                    assertArrayEquals(new int[]{1, 3},
                            ListsMastery.findSublistFirstAndLast(src, List.of(2, 3)), "sublist bounds");
                    assertArrayEquals(new int[]{-1, -1},
                            ListsMastery.findSublistFirstAndLast(src, List.of(9, 9)), "absent sublist");

                    List<String> copies = ListsMastery.repeatedImmutable(4, "ok");
                    assertEquals(List.of("ok", "ok", "ok", "ok"), copies, "nCopies");
                    assertThrows(UnsupportedOperationException.class, () -> copies.set(0, "x"), "immutable nCopies");

                    List<String> withNulls = new ArrayList<>(Arrays.asList("a", null, "b", null));
                    ListsMastery.replaceNullsInPlace(withNulls, "NONE");
                    assertEquals(List.of("a", "NONE", "b", "NONE"), withNulls, "nulls replaced");
                })
                .test("minAndMax, checkedStringList, and shuffledCopy", () -> {
                    MinMax<String> mm = ListsMastery.minAndMax(
                            List.of("pear", "fig", "watermelon"), Comparator.comparingInt(String::length));
                    assertEquals(new MinMax<>("fig", "watermelon"), mm, "min/max by length");
                    assertThrows(NoSuchElementException.class,
                            () -> ListsMastery.minAndMax(List.<String>of(), Comparator.naturalOrder()),
                            "empty throws");

                    List<String> checked = ListsMastery.checkedStringList(new ArrayList<>());
                    checked.add("valid");
                    assertThrows(ClassCastException.class,
                            () -> insertRawInteger(checked),
                            "checkedList rejects raw-type heap pollution immediately");

                    List<Integer> original = List.of(1, 2, 3, 4, 5, 6);
                    List<Integer> s1 = ListsMastery.shuffledCopy(original, 42L);
                    List<Integer> s2 = ListsMastery.shuffledCopy(original, 42L);
                    assertEquals(s1, s2, "same seed produces identical shuffle");
                    assertEquals(List.of(1, 2, 3, 4, 5, 6), original, "source unmutated");
                })
                .test("unmodifiableLiveView vs unmodifiableSnapshot semantics", () -> {
                    List<String> backing = new ArrayList<>(List.of("x", "y"));
                    List<String> view = ListsMastery.unmodifiableLiveView(backing);
                    List<String> snap = ListsMastery.unmodifiableSnapshot(backing);
                    backing.add("z");
                    assertEquals(List.of("x", "y", "z"), view, "live view sees backing change");
                    assertEquals(List.of("x", "y"), snap, "snapshot is detached");
                    assertThrows(UnsupportedOperationException.class, () -> view.add("w"), "view unmodifiable");
                    assertThrows(NullPointerException.class,
                            () -> ListsMastery.unmodifiableSnapshot(Arrays.asList("a", null)),
                            "List.copyOf rejects null elements");
                })
                .test("interleaveWithReversed, chunkDetached, and findOrInsertSorted", () -> {
                    var first = new ArrayDeque<>(List.of("a", "b"));
                    var second = new LinkedHashSet<>(List.of("1", "2", "3"));
                    assertEquals(List.of("a", "3", "b", "2", "1"),
                            ListsMastery.interleaveWithReversed(first, second), "interleaved with reversed");

                    List<Integer> src = new ArrayList<>(List.of(1, 2, 3, 4, 5));
                    List<List<Integer>> chunks = ListsMastery.chunkDetached(src, 2);
                    src.clear();
                    assertEquals(List.of(List.of(1, 2), List.of(3, 4), List.of(5)), chunks, "detached chunks");

                    List<Integer> sorted = new ArrayList<>(List.of(10, 20, 30));
                    assertEquals(1, ListsMastery.findOrInsertSorted(sorted, 20), "existing index");
                    assertEquals(2, ListsMastery.findOrInsertSorted(sorted, 25), "inserted at index 2");
                    assertEquals(List.of(10, 20, 25, 30), sorted, "inserted in order");
                });

        System.exit(suite.runAndReport() == 0 ? 0 : 1);
    }
}
