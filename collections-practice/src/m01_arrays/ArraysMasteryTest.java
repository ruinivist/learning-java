package m01_arrays;

import harness.TestSuite;
import m01_arrays.ArraysMastery.DeepInfo;

import java.util.Arrays;
import java.util.List;

import static harness.TestSuite.*;

public final class ArraysMasteryTest {

    public static void main(String[] args) {
        TestSuite suite = new TestSuite("Module 01: Arrays & java.util.Arrays")
                .test("rotateRight handles positive, wrap-around, negative, and empty", () -> {
                    int[] a = {1, 2, 3, 4, 5};
                    ArraysMastery.rotateRight(a, 2);
                    assertArrayEquals(new int[]{4, 5, 1, 2, 3}, a, "rotate right by 2");
                    ArraysMastery.rotateRight(a, 10);
                    assertArrayEquals(new int[]{4, 5, 1, 2, 3}, a, "rotate by multiple of length");
                    ArraysMastery.rotateRight(a, -1);
                    assertArrayEquals(new int[]{5, 1, 2, 3, 4}, a, "negative k rotates left");
                    int[] empty = {};
                    ArraysMastery.rotateRight(empty, 3);
                    assertArrayEquals(new int[]{}, empty, "empty array unchanged");
                })
                .test("dutchFlagPartition groups <, ==, > pivot", () -> {
                    int[] a = {5, 3, 2, 3, 1, 4, 3, 0};
                    ArraysMastery.dutchFlagPartition(a, 3);
                    int i = 0;
                    while (i < a.length && a[i] < 3) i++;
                    int eqStart = i;
                    while (i < a.length && a[i] == 3) i++;
                    int gtStart = i;
                    while (i < a.length && a[i] > 3) i++;
                    assertEquals(a.length, i, "all elements partitioned");
                    assertEquals(3, eqStart, "three elements < 3");
                    assertEquals(6, gtStart, "three elements == 3");
                    int[] sortedCheck = a.clone();
                    Arrays.sort(sortedCheck);
                    assertArrayEquals(new int[]{0, 1, 2, 3, 3, 3, 4, 5}, sortedCheck, "same multiset");
                })
                .test("mergeSorted merges two sorted arrays including empty and duplicates", () -> {
                    assertArrayEquals(new int[]{1, 2, 2, 3, 5, 6},
                            ArraysMastery.mergeSorted(new int[]{1, 2, 5}, new int[]{2, 3, 6}), "standard merge");
                    assertArrayEquals(new int[]{1, 2},
                            ArraysMastery.mergeSorted(new int[]{}, new int[]{1, 2}), "left empty");
                })
                .test("lowerBound returns leftmost index >= target", () -> {
                    int[] a = {1, 2, 2, 2, 5, 9};
                    assertEquals(1, ArraysMastery.lowerBound(a, 2), "first duplicate");
                    assertEquals(0, ArraysMastery.lowerBound(a, -5), "smaller than all");
                    assertEquals(4, ArraysMastery.lowerBound(a, 3), "between 2 and 5");
                    assertEquals(6, ArraysMastery.lowerBound(a, 100), "greater than all");
                })
                .test("insertIntoSorted inserts present and absent values cleanly", () -> {
                    assertArrayEquals(new int[]{1, 3, 4, 7},
                            ArraysMastery.insertIntoSorted(new int[]{1, 4, 7}, 3), "insert middle");
                    assertArrayEquals(new int[]{1, 4, 4, 7},
                            ArraysMastery.insertIntoSorted(new int[]{1, 4, 7}, 4), "insert duplicate");
                    assertArrayEquals(new int[]{42},
                            ArraysMastery.insertIntoSorted(new int[]{}, 42), "insert into empty");
                })
                .test("sortSubrange sorts only [from, to)", () -> {
                    int[] a = {9, 5, 1, 4, 2, 8};
                    ArraysMastery.sortSubrange(a, 1, 5);
                    assertArrayEquals(new int[]{9, 1, 2, 4, 5, 8}, a, "middle subrange sorted");
                })
                .test("parallelSortCaseInsensitiveStable sorts and preserves relative order of ties", () -> {
                    String bLower = new String("b");
                    String bUpper = new String("B");
                    String[] words = {"c", bUpper, "a", bLower};
                    ArraysMastery.parallelSortCaseInsensitiveStable(words);
                    assertArrayEquals(new String[]{"a", "B", "b", "c"}, words, "case-insensitive sorted");
                    assertTrue(words[1] == bUpper && words[2] == bLower, "TimSort stability preserved");
                })
                .test("compareSlices, slicesEqual, and compareUnsignedBytes", () -> {
                    int[] a = {99, 1, 2, 3, 99};
                    int[] b = {1, 2, 3};
                    assertTrue(ArraysMastery.slicesEqual(a, 1, 4, b, 0, 3), "slices equal");
                    assertEquals(0, ArraysMastery.compareSlices(a, 1, 4, b, 0, 3), "compare slices == 0");
                    assertTrue(ArraysMastery.compareSlices(a, 1, 3, b, 0, 3) < 0, "prefix slice < full");

                    byte[] highUnsigned = {(byte) 0xFF}; // 255 unsigned, -1 signed
                    byte[] lowUnsigned = {(byte) 0x01};  // 1
                    assertTrue(ArraysMastery.compareUnsignedBytes(highUnsigned, lowUnsigned) > 0,
                            "0xFF > 0x01 unsigned");
                })
                .test("firstDiffCoordinates handles equal, jagged, null rows, and outer length diff", () -> {
                    int[][] a = {{1, 2}, {3, 4, 5}};
                    int[][] b = {{1, 2}, {3, 4, 5}};
                    assertEquals(null, ArraysMastery.firstDiffCoordinates(a, b), "deeply equal");
                    assertArrayEquals(new int[]{1, 1},
                            ArraysMastery.firstDiffCoordinates(a, new int[][]{{1, 2}, {3, 9, 5}}), "element diff");
                    assertArrayEquals(new int[]{1, 2},
                            ArraysMastery.firstDiffCoordinates(a, new int[][]{{1, 2}, {3, 4}}), "row prefix diff");
                    assertArrayEquals(new int[]{2, 0},
                            ArraysMastery.firstDiffCoordinates(a, new int[][]{{1, 2}, {3, 4, 5}, {6}}), "extra row");
                    assertArrayEquals(new int[]{1, 0},
                            ArraysMastery.firstDiffCoordinates(a, new int[][]{{1, 2}, null}), "null row");
                })
                .test("resizeWithZeroPadding and extractPaddedSlice", () -> {
                    assertArrayEquals(new int[]{1, 2, 0, 0},
                            ArraysMastery.resizeWithZeroPadding(new int[]{1, 2}, 4), "zero-padded");
                    assertArrayEquals(new int[]{1},
                            ArraysMastery.resizeWithZeroPadding(new int[]{1, 2, 3}, 1), "truncated");
                    assertArrayEquals(new String[]{"b", "c", "PAD", "PAD"},
                            ArraysMastery.extractPaddedSlice(new String[]{"a", "b", "c"}, 1, 5, "PAD"),
                            "copyOfRange padded past end");
                })
                .test("generateSquares, prefixSumsInPlace, and sumRangeAsLong", () -> {
                    assertArrayEquals(new int[]{0, 1, 4, 9, 16},
                            ArraysMastery.generateSquares(5), "squares via setAll");
                    int[] arr = {1, 2, 3, 4};
                    ArraysMastery.prefixSumsInPlace(arr);
                    assertArrayEquals(new int[]{1, 3, 6, 10}, arr, "parallelPrefix sums");

                    int[] big = {Integer.MAX_VALUE, Integer.MAX_VALUE, 10};
                    assertEquals(2L * Integer.MAX_VALUE,
                            ArraysMastery.sumRangeAsLong(big, 0, 2), "no int overflow on slice sum");
                })
                .test("fillRangeViaListView mutates underlying array and rejects bad ranges", () -> {
                    String[] words = {"a", "b", "c", "d", "e"};
                    ArraysMastery.fillRangeViaListView(words, 1, 4, "X");
                    assertArrayEquals(new String[]{"a", "X", "X", "X", "e"}, words, "slice filled in place");
                    assertThrows(IllegalArgumentException.class,
                            () -> ArraysMastery.fillRangeViaListView(words, 3, 1, "Z"), "from > to throws");
                })
                .test("toUnmodifiableBoxedList, toPrimitiveArray, and toTypedArray", () -> {
                    int[] src = {10, 20, 30};
                    List<Integer> list = ArraysMastery.toUnmodifiableBoxedList(src);
                    src[0] = 999;
                    assertEquals(List.of(10, 20, 30), list, "detached from source array");
                    assertThrows(UnsupportedOperationException.class, () -> list.add(40), "unmodifiable add");

                    assertArrayEquals(new int[]{4, 5, 6},
                            ArraysMastery.toPrimitiveArray(List.of(4, 5, 6)), "toPrimitiveArray");
                    assertThrows(NullPointerException.class,
                            () -> ArraysMastery.toPrimitiveArray(Arrays.asList(1, null, 3)), "null element throws");
                    assertArrayEquals(new String[]{"x", "y"},
                            ArraysMastery.toTypedArray(List.of("x", "y")), "toTypedArray");
                })
                .test("triggerArrayStoreException and deepFormatAndHash", () -> {
                    assertThrows(ArrayStoreException.class,
                            ArraysMastery::triggerArrayStoreException, "array covariance runtime check");
                    int[][] m1 = {{1, 2}, {3}};
                    int[][] m2 = {{1, 2}, {3}};
                    DeepInfo i1 = ArraysMastery.deepFormatAndHash(m1);
                    DeepInfo i2 = ArraysMastery.deepFormatAndHash(m2);
                    assertEquals("[[1, 2], [3]]", i1.deepString(), "deepToString");
                    assertEquals(i2.deepHashCode(), i1.deepHashCode(), "deepHashCode matches structurally");
                })
                .test("sortByFrequencyThenDescValue handles ties and extreme int values", () -> {
                    int[] input = {4, 4, 1, 2, 2, 3, 1};
                    assertArrayEquals(new int[]{3, 4, 4, 2, 2, 1, 1},
                            ArraysMastery.sortByFrequencyThenDescValue(input), "freq asc, value desc");
                    int[] extremes = {Integer.MIN_VALUE, Integer.MAX_VALUE, 0};
                    assertArrayEquals(new int[]{Integer.MAX_VALUE, 0, Integer.MIN_VALUE},
                            ArraysMastery.sortByFrequencyThenDescValue(extremes), "no int subtraction overflow");
                })
                .test("transpose transposes rectangular matrices and rejects jagged", () -> {
                    int[][] m = {{1, 2, 3}, {4, 5, 6}};
                    assertDeepArrayEquals(new int[][]{{1, 4}, {2, 5}, {3, 6}},
                            ArraysMastery.transpose(m), "2x3 -> 3x2");
                    assertDeepArrayEquals(new int[][]{}, ArraysMastery.transpose(new int[0][0]), "0x0");
                    assertThrows(IllegalArgumentException.class,
                            () -> ArraysMastery.transpose(new int[][]{{1, 2}, {3}}), "jagged throws");
                });

        System.exit(suite.runAndReport() == 0 ? 0 : 1);
    }
}
