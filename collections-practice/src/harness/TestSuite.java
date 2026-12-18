package harness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Minimal zero-dependency test runner & assertion library.
 * Distinguishes unimplemented TODOs from assertion failures and unexpected errors.
 */
public final class TestSuite {

    @FunctionalInterface
    public interface TestCase {
        void run() throws Exception;
    }

    private record Entry(String name, TestCase test) {}

    private final String suiteName;
    private final List<Entry> entries = new ArrayList<>();

    public TestSuite(String suiteName) {
        this.suiteName = suiteName;
    }

    public TestSuite test(String name, TestCase tc) {
        entries.add(new Entry(name, tc));
        return this;
    }

    public int runAndReport() {
        int passed = 0;
        int todo = 0;
        int failed = 0;

        System.out.println("=== " + suiteName + " ===");
        for (Entry entry : entries) {
            try {
                entry.test().run();
                passed++;
                System.out.printf("  [PASS] %s%n", entry.name());
            } catch (UnsupportedOperationException uoe) {
                if (isTodo(uoe)) {
                    todo++;
                    System.out.printf("  [TODO] %s%n", entry.name());
                } else {
                    failed++;
                    System.out.printf("  [FAIL] %s -> unexpected UnsupportedOperationException: %s%n",
                            entry.name(), uoe.getMessage());
                }
            } catch (AssertionError ae) {
                failed++;
                System.out.printf("  [FAIL] %s -> %s%n", entry.name(), ae.getMessage());
            } catch (Throwable t) {
                failed++;
                System.out.printf("  [FAIL] %s -> %s: %s%n",
                        entry.name(), t.getClass().getSimpleName(), t.getMessage());
            }
        }
        System.out.printf("Summary (%s): %d passed, %d todo, %d failed (total %d)%n%n",
                suiteName, passed, todo, failed, entries.size());
        return failed;
    }

    private static boolean isTodo(UnsupportedOperationException uoe) {
        String msg = uoe.getMessage();
        return msg != null && msg.startsWith("TODO");
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " | expected: " + expected + ", actual: " + actual);
        }
    }

    public static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " | expected: " + expected + ", actual: " + actual);
        }
    }

    public static void assertEquals(long expected, long actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " | expected: " + expected + ", actual: " + actual);
        }
    }

    public static void assertEquals(double expected, double actual, double eps, String message) {
        if (Double.isNaN(expected) ? !Double.isNaN(actual) : Math.abs(expected - actual) > eps) {
            throw new AssertionError(message + " | expected: " + expected + ", actual: " + actual);
        }
    }

    public static void assertArrayEquals(int[] expected, int[] actual, String message) {
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError(message
                    + " | expected: " + Arrays.toString(expected)
                    + ", actual: " + Arrays.toString(actual));
        }
    }

    public static void assertArrayEquals(String[] expected, String[] actual, String message) {
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError(message
                    + " | expected: " + Arrays.toString(expected)
                    + ", actual: " + Arrays.toString(actual));
        }
    }

    public static void assertDeepArrayEquals(int[][] expected, int[][] actual, String message) {
        if (!Arrays.deepEquals(expected, actual)) {
            throw new AssertionError(message
                    + " | expected: " + Arrays.deepToString(expected)
                    + ", actual: " + Arrays.deepToString(actual));
        }
    }

    public static <T extends Throwable> T assertThrows(Class<T> expectedType, TestCase action, String message) {
        try {
            action.run();
        } catch (UnsupportedOperationException uoe) {
            if (isTodo(uoe)) {
                throw uoe;
            }
            if (expectedType.isInstance(uoe)) {
                return expectedType.cast(uoe);
            }
            throw new AssertionError(message + " | expected " + expectedType.getSimpleName()
                    + " but threw " + uoe.getClass().getSimpleName());
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                return expectedType.cast(t);
            }
            throw new AssertionError(message + " | expected " + expectedType.getSimpleName()
                    + " but threw " + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
        throw new AssertionError(message + " | expected " + expectedType.getSimpleName() + " but nothing was thrown");
    }

    /**
     * Marker used in exercise stubs so callers and tests distinguish TODOs from real UnsupportedOperationExceptions.
     */
    public static UnsupportedOperationException todo() {
        return new UnsupportedOperationException("TODO: implement this method");
    }
}
