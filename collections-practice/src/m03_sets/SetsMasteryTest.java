package m03_sets;

import harness.TestSuite;
import m03_sets.SetsMastery.NeighborPair;
import m03_sets.SetsMastery.Permission;
import m03_sets.SetsMastery.SemVer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NavigableSet;
import java.util.Set;
import java.util.TreeSet;

import static harness.TestSuite.*;

public final class SetsMasteryTest {

    public static void main(String[] args) {
        TestSuite suite = new TestSuite("Module 03: Sets, Hashing, NavigableSet, EnumSet & IdentitySet")
                .test("SemVer compareTo is consistent with equals and orders major.minor.patch", () -> {
                    var v1 = new SemVer(1, 2, 0);
                    var v2 = new SemVer(1, 2, 1);
                    var v3 = new SemVer(2, 0, 0);
                    var v1Copy = new SemVer(1, 2, 0);
                    assertTrue(v1.compareTo(v2) < 0, "1.2.0 < 1.2.1");
                    assertTrue(v2.compareTo(v3) < 0, "1.2.1 < 2.0.0");
                    assertEquals(0, v1.compareTo(v1Copy), "equal versions compareTo == 0");
                    TreeSet<SemVer> set = new TreeSet<>(List.of(v3, v1, v2, v1Copy));
                    assertEquals(List.of(v1, v2, v3), List.copyOf(set), "sorted and deduplicated");
                })
                .test("deduplicatePreservingOrder keeps first occurrence including null", () -> {
                    List<String> input = Arrays.asList("b", "a", null, "b", "c", null, "a");
                    assertEquals(Arrays.asList("b", "a", null, "c"),
                            SetsMastery.deduplicatePreservingOrder(input), "order and null preserved");
                })
                .test("touchMostRecent repositions existing item and reports insertion vs move", () -> {
                    LinkedHashSet<String> set = new LinkedHashSet<>(List.of("a", "b", "c"));
                    assertFalse(SetsMastery.touchMostRecent(set, "a"), "existing item returns false");
                    assertEquals(List.of("b", "c", "a"), List.copyOf(set), "'a' moved to end");
                    assertTrue(SetsMastery.touchMostRecent(set, "d"), "new item returns true");
                    assertEquals(List.of("b", "c", "a", "d"), List.copyOf(set), "'d' added at end");
                })
                .test("nearestNeighbors, countInRange, and descendingRangeSnapshot", () -> {
                    NavigableSet<Integer> set = new TreeSet<>(List.of(10, 20, 30, 40, 50));
                    assertEquals(new NeighborPair(10, 20, 20, 30),
                            SetsMastery.nearestNeighbors(set, 20), "exact hit");
                    assertEquals(new NeighborPair(20, 20, 30, 30),
                            SetsMastery.nearestNeighbors(set, 25), "between elements");
                    assertEquals(3, SetsMastery.countInRange(set, 20, true, 40, true), "[20..40]");
                    assertEquals(1, SetsMastery.countInRange(set, 20, false, 40, false), "(20..40)");
                    assertEquals(0, SetsMastery.countInRange(set, 40, true, 20, true), "from > to returns 0");
                    assertEquals(List.of(40, 30, 20),
                            SetsMastery.descendingRangeSnapshot(set, 20, 45), "descending range");
                })
                .test("uniqueCaseInsensitivePreserveFirst preserves first casing and insertion order", () -> {
                    List<String> words = List.of("Alpha", "zeta", "alpha", "BETA", "Zeta", "beta");
                    assertEquals(List.of("Alpha", "zeta", "BETA"),
                            SetsMastery.uniqueCaseInsensitivePreserveFirst(words), "first-seen casing & order kept");
                })
                .test("symmetricDifference, intersectInPlace, subtractInPlace, removeMatchingAndCount", () -> {
                    Set<Integer> a = Set.of(1, 2, 3);
                    Set<Integer> b = Set.of(3, 4, 5);
                    assertEquals(Set.of(1, 2, 4, 5), SetsMastery.symmetricDifference(a, b), "sym diff");

                    Set<Integer> mut = new HashSet<>(Set.of(1, 2, 3, 4));
                    assertTrue(SetsMastery.intersectInPlace(mut, List.of(2, 4, 6)), "retainAll changed");
                    assertEquals(Set.of(2, 4), mut, "intersection result");
                    assertFalse(SetsMastery.intersectInPlace(mut, List.of(2, 4)), "no-op retainAll returns false");

                    assertTrue(SetsMastery.subtractInPlace(mut, List.of(4)), "removeAll changed");
                    assertEquals(Set.of(2), mut, "difference result");

                    List<String> items = new ArrayList<>(List.of("a", "bb", "ccc", "dd"));
                    assertEquals(2, SetsMastery.removeMatchingAndCount(items, s -> s.length() >= 2), "removed 2");
                    assertEquals(List.of("a"), items, "remaining after removeIf");
                })
                .test("areDisjoint, countOccurrences, and newIdentitySet", () -> {
                    assertTrue(SetsMastery.areDisjoint(List.of(1, 2), List.of(3, 4)), "disjoint");
                    assertFalse(SetsMastery.areDisjoint(List.of(1, 2), List.of(2, 3)), "not disjoint");
                    assertEquals(2, SetsMastery.countOccurrences(Arrays.asList("a", null, "b", null), null),
                            "null frequency");

                    Set<String> idSet = SetsMastery.newIdentitySet();
                    String s1 = new String("token");
                    String s2 = new String("token");
                    idSet.add(s1);
                    idSet.add(s2);
                    idSet.add(s1);
                    assertEquals(2, idSet.size(), "distinct references stored separately");
                    assertTrue(idSet.contains(s1) && idSet.contains(s2), "contains both refs");
                })
                .test("missingPermissionsInRange uses EnumSet range cleanly", () -> {
                    Set<Permission> granted = EnumSet.of(Permission.READ, Permission.WRITE);
                    EnumSet<Permission> missing = SetsMastery.missingPermissionsInRange(
                            granted, Permission.READ, Permission.DELETE);
                    assertEquals(EnumSet.of(Permission.COMMENT, Permission.DELETE), missing, "missing perms");
                });

        System.exit(suite.runAndReport() == 0 ? 0 : 1);
    }
}
